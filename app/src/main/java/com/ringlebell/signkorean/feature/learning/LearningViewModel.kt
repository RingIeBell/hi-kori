package com.ringlebell.signkorean.feature.learning

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.LearningAction
import com.ringlebell.signkorean.domain.LearningChoice
import com.ringlebell.signkorean.domain.LearningScreenState
import com.ringlebell.signkorean.domain.LearningSession
import com.ringlebell.signkorean.domain.Favorite
import com.ringlebell.signkorean.domain.catalog.CatalogCard
import com.ringlebell.signkorean.domain.usecase.ApplyLearningAction
import com.ringlebell.signkorean.domain.usecase.EpochClock
import com.ringlebell.signkorean.domain.usecase.LoadLearningCard
import com.ringlebell.signkorean.domain.usecase.LoadLearningSummary
import com.ringlebell.signkorean.domain.usecase.ResumeLearningSession
import com.ringlebell.signkorean.domain.usecase.AddFavorite
import com.ringlebell.signkorean.domain.usecase.RemoveFavorite
import com.ringlebell.signkorean.domain.usecase.ListFavorites
import com.ringlebell.signkorean.domain.port.PronunciationPlayer
import com.ringlebell.signkorean.domain.port.SettingsStore
import com.ringlebell.signkorean.domain.port.AnswerFeedbackPlayer
import com.ringlebell.signkorean.domain.port.SystemMotionPreference
import com.ringlebell.signkorean.domain.SessionId
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface LearningUiState {
    data object Loading : LearningUiState
    data class Question(
        val sessionId: SessionId,
        val session: LearningSession,
        val card: CatalogCard,
        val currentIndex: Int,
        val totalCount: Int,
        val nextCardId: SignCardId?,
        val soundEffectsEnabled: Boolean = true,
        val reduceMotion: Boolean = false,
        val isFavorite: Boolean = false,
    ) : LearningUiState
    data class WordGuide(
        val session: LearningSession,
        val card: CatalogCard,
        val isFavorite: Boolean,
        val isPronunciationPlaying: Boolean = false,
    ) : LearningUiState
    data class Complete(val summary: com.ringlebell.signkorean.domain.usecase.LearningSummary) : LearningUiState
    data object Failed : LearningUiState
}

@HiltViewModel
class LearningViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val loadLearningCard: LoadLearningCard,
    private val applyLearningAction: ApplyLearningAction,
    private val loadLearningSummary: LoadLearningSummary,
    private val resumeLearningSession: ResumeLearningSession,
    private val listFavorites: ListFavorites,
    private val addFavorite: AddFavorite,
    private val removeFavorite: RemoveFavorite,
    private val clock: EpochClock,
    private val pronunciationPlayer: PronunciationPlayer,
    private val settingsStore: SettingsStore,
    private val answerFeedbackPlayer: AnswerFeedbackPlayer,
    private val systemMotionPreference: SystemMotionPreference,
) : ViewModel() {
    private val _uiState = MutableStateFlow<LearningUiState>(LearningUiState.Loading)
    val uiState = _uiState.asStateFlow()
    private var autoPlayPronunciation = false
    private var soundEffectsEnabled = true
    private var appReduceMotion = false

    init {
        viewModelScope.launch {
            settingsStore.settings.collect {
                autoPlayPronunciation = it.autoPlayPronunciation
                soundEffectsEnabled = it.soundEffects
                appReduceMotion = it.reduceMotion
            }
        }
        val sessionId = savedStateHandle.get<String>(SESSION_ID_ARGUMENT)
            ?.let { runCatching { SessionId.from(it) }.getOrNull() }
        if (sessionId == null) {
            _uiState.value = LearningUiState.Failed
        } else {
            viewModelScope.launch {
                try {
                    val restored = withContext(Dispatchers.IO) { resumeLearningSession(sessionId) }
                    _uiState.value = when (restored) {
                        null -> LearningUiState.Failed
                        is LearningScreenState.Question -> question(restored.session)
                        is LearningScreenState.WordGuide -> {
                            val card = withContext(Dispatchers.IO) { loadLearningCard(sessionId)?.card }
                                ?: error("The restored guide card is missing from the catalog.")
                            wordGuide(restored.session, card)
                        }
                        is LearningScreenState.Complete -> completion(restored.session.id)
                    }
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    _uiState.value = LearningUiState.Failed
                }
            }
        }
    }

    fun answer(choice: LearningChoice) {
        val current = _uiState.value as? LearningUiState.Question ?: return
        answerFeedbackPlayer.play(choice, soundEffectsEnabled)
        viewModelScope.launch {
            try {
                val state = LearningScreenState.Question(current.session, current.card.id)
                val answeredAt = clock.now()
                val action = if (choice == LearningChoice.KNOWN) {
                    LearningAction.Known(answeredAt)
                } else {
                    LearningAction.NotSure(answeredAt)
                }
                val result = withContext(Dispatchers.IO) { applyLearningAction(state, action) }
                _uiState.value = when (val next = result.state) {
                    is LearningScreenState.Question -> question(next.session)
                    is LearningScreenState.WordGuide -> {
                        val card = withContext(Dispatchers.IO) { loadLearningCard(next.session.id)?.card }
                            ?: throw IllegalStateException("The answered card is missing.")
                        wordGuide(next.session, card)
                    }
                    is LearningScreenState.Complete -> completion(next.session.id)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = LearningUiState.Failed
            }
        }
    }

    fun toggleGuideFavorite() {
        val currentState = _uiState.value
        val card = when (currentState) {
            is LearningUiState.Question -> currentState.card
            is LearningUiState.WordGuide -> currentState.card
            else -> return
        }
        val wasFavorite = when (currentState) {
            is LearningUiState.Question -> currentState.isFavorite
            is LearningUiState.WordGuide -> currentState.isFavorite
            else -> false
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (wasFavorite) {
                        removeFavorite(card.id)
                    } else {
                        addFavorite(Favorite(card.id, clock.now()))
                    }
                }
                _uiState.value = when (val latest = _uiState.value) {
                    is LearningUiState.Question -> if (latest.card.id == card.id) latest.copy(isFavorite = !wasFavorite) else latest
                    is LearningUiState.WordGuide -> if (latest.card.id == card.id) latest.copy(isFavorite = !wasFavorite) else latest
                    else -> latest
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = LearningUiState.Failed
            }
        }
    }

    fun continueFromGuide() {
        val current = _uiState.value as? LearningUiState.WordGuide ?: return
        pronunciationPlayer.stop()
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    applyLearningAction(
                        LearningScreenState.WordGuide(current.session, current.card.id),
                        LearningAction.Next,
                    )
                }
                _uiState.value = when (val next = result.state) {
                    is LearningScreenState.Question -> question(next.session)
                    is LearningScreenState.Complete -> completion(next.session.id)
                    is LearningScreenState.WordGuide -> LearningUiState.Failed
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = LearningUiState.Failed
            }
        }
    }

    fun closeGuide() {
        val current = _uiState.value as? LearningUiState.WordGuide ?: return
        pronunciationPlayer.stop()
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    applyLearningAction(
                        LearningScreenState.WordGuide(current.session, current.card.id),
                        LearningAction.CloseGuide,
                    )
                }
                _uiState.value = when (val next = result.state) {
                    is LearningScreenState.Question -> question(next.session)
                    is LearningScreenState.WordGuide -> wordGuide(next.session, current.card)
                    is LearningScreenState.Complete -> completion(next.session.id)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = LearningUiState.Failed
            }
        }
    }

    private suspend fun wordGuide(session: LearningSession, card: CatalogCard): LearningUiState.WordGuide {
        val favorite = withContext(Dispatchers.IO) { listFavorites().any { it.cardId == card.id } }
        val guide = LearningUiState.WordGuide(session, card, favorite)
        _uiState.value = guide
        if (autoPlayPronunciation) {
            playPronunciation(guide)
            return _uiState.value as? LearningUiState.WordGuide ?: guide
        }
        return guide
    }

    fun playGuidePronunciation() {
        when (val state = _uiState.value) {
            is LearningUiState.WordGuide -> playPronunciation(state)
            is LearningUiState.Question -> pronunciationPlayer.play(
                koreanText = state.card.koreanText,
                assetReference = state.card.audioReference,
            )
            else -> Unit
        }
    }

    private fun playPronunciation(guide: LearningUiState.WordGuide) {
        _uiState.value = guide.copy(isPronunciationPlaying = true)
        pronunciationPlayer.play(
            koreanText = guide.card.koreanText,
            assetReference = guide.card.audioReference,
            onComplete = { setPronunciationPlaying(guide.card.id, false) },
            onFailure = { setPronunciationPlaying(guide.card.id, false) },
        )
    }

    private fun setPronunciationPlaying(cardId: SignCardId, playing: Boolean) {
        val current = _uiState.value as? LearningUiState.WordGuide ?: return
        if (current.card.id == cardId) _uiState.value = current.copy(isPronunciationPlaying = playing)
    }

    override fun onCleared() {
        pronunciationPlayer.stop()
        super.onCleared()
    }

    private suspend fun question(session: LearningSession): LearningUiState.Question {
        val content = withContext(Dispatchers.IO) { loadLearningCard(session.id) }
            ?: throw IllegalStateException("The learning card is missing.")
        val favorite = withContext(Dispatchers.IO) { listFavorites().any { it.cardId == content.card.id } }
        return LearningUiState.Question(
            sessionId = content.session.id,
            session = content.session,
            card = content.card,
            currentIndex = content.session.currentIndex,
            totalCount = content.session.cardIds.size,
            nextCardId = content.nextCardId,
            soundEffectsEnabled = soundEffectsEnabled,
            reduceMotion = shouldReduceMotion(appReduceMotion, systemMotionPreference.isReducedMotionEnabled()),
            isFavorite = favorite,
        )
    }

    private suspend fun completion(sessionId: SessionId): LearningUiState.Complete {
        val summary = withContext(Dispatchers.IO) { loadLearningSummary(sessionId) }
            ?: throw IllegalStateException("The completed learning summary is missing.")
        return LearningUiState.Complete(summary)
    }

    private companion object {
        const val SESSION_ID_ARGUMENT = "sessionId"
    }
}
