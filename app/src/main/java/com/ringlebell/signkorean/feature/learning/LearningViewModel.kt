package com.ringlebell.signkorean.feature.learning

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.LearningAction
import com.ringlebell.signkorean.domain.LearningChoice
import com.ringlebell.signkorean.domain.LearningScreenState
import com.ringlebell.signkorean.domain.LearningSession
import com.ringlebell.signkorean.domain.catalog.CatalogCard
import com.ringlebell.signkorean.domain.usecase.ApplyLearningAction
import com.ringlebell.signkorean.domain.usecase.EpochClock
import com.ringlebell.signkorean.domain.usecase.LoadLearningCard
import com.ringlebell.signkorean.domain.usecase.LoadLearningSummary
import com.ringlebell.signkorean.domain.SessionId
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    ) : LearningUiState
    data class AnswerSaved(val session: LearningSession, val card: CatalogCard) : LearningUiState
    data class Complete(val summary: com.ringlebell.signkorean.domain.usecase.LearningSummary) : LearningUiState
    data object Failed : LearningUiState
}

@HiltViewModel
class LearningViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val loadLearningCard: LoadLearningCard,
    private val applyLearningAction: ApplyLearningAction,
    private val loadLearningSummary: LoadLearningSummary,
    private val clock: EpochClock,
) : ViewModel() {
    private val _uiState = MutableStateFlow<LearningUiState>(LearningUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        val sessionId = savedStateHandle.get<String>(SESSION_ID_ARGUMENT)
            ?.let { runCatching { SessionId.from(it) }.getOrNull() }
        if (sessionId == null) {
            _uiState.value = LearningUiState.Failed
        } else {
            viewModelScope.launch {
                try {
                    val content = withContext(Dispatchers.IO) { loadLearningCard(sessionId) }
                    _uiState.value = content?.let {
                        LearningUiState.Question(
                            sessionId = it.session.id,
                            session = it.session,
                            card = it.card,
                            currentIndex = it.session.currentIndex,
                            totalCount = it.session.cardIds.size,
                            nextCardId = it.nextCardId,
                        )
                    } ?: LearningUiState.Failed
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
                        LearningUiState.AnswerSaved(next.session, card)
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

    fun continueAfterNotSure() {
        val current = _uiState.value as? LearningUiState.AnswerSaved ?: return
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

    private suspend fun question(session: LearningSession): LearningUiState.Question {
        val content = withContext(Dispatchers.IO) { loadLearningCard(session.id) }
            ?: throw IllegalStateException("The learning card is missing.")
        return LearningUiState.Question(
            sessionId = content.session.id,
            session = content.session,
            card = content.card,
            currentIndex = content.session.currentIndex,
            totalCount = content.session.cardIds.size,
            nextCardId = content.nextCardId,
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
