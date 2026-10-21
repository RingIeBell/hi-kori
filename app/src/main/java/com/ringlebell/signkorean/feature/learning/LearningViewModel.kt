package com.ringlebell.signkorean.feature.learning

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.catalog.CatalogCard
import com.ringlebell.signkorean.domain.usecase.LoadLearningCard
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
        val card: CatalogCard,
        val currentIndex: Int,
        val totalCount: Int,
        val nextCardId: SignCardId?,
    ) : LearningUiState
    data object Failed : LearningUiState
}

@HiltViewModel
class LearningViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val loadLearningCard: LoadLearningCard,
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

    private companion object {
        const val SESSION_ID_ARGUMENT = "sessionId"
    }
}
