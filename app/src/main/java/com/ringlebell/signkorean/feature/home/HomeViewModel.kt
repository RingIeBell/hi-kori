package com.ringlebell.signkorean.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ringlebell.signkorean.domain.SessionId
import com.ringlebell.signkorean.domain.usecase.ListFavorites
import com.ringlebell.signkorean.domain.usecase.LoadCatalog
import com.ringlebell.signkorean.domain.usecase.ResumeLearningSession
import com.ringlebell.signkorean.domain.usecase.StartLearningSession
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Ready(
        val cardCount: Int,
        val favoriteCount: Int,
        val canResume: Boolean,
        val isStarting: Boolean = false,
    ) : HomeUiState
    data object Failed : HomeUiState
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val loadCatalog: LoadCatalog,
    private val listFavorites: ListFavorites,
    private val startSession: StartLearningSession,
    private val resumeSession: ResumeLearningSession,
) : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun startLearning(onReady: (SessionId) -> Unit) {
        viewModelScope.launch {
            val previous = _uiState.value
            val ready = previous as? HomeUiState.Ready
            if (ready?.isStarting == true || (ready == null && previous !is HomeUiState.Failed)) return@launch
            _uiState.value = ready?.copy(isStarting = true) ?: HomeUiState.Loading
            try {
                val state = withContext(Dispatchers.IO) { startSession() }
                if (ready != null) _uiState.value = ready.copy(canResume = true, isStarting = false)
                else refresh()
                onReady(state.session.id)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = HomeUiState.Failed
            }
        }
    }

    fun continueLearning(onReady: (SessionId) -> Unit) {
        viewModelScope.launch {
            try {
                val state = withContext(Dispatchers.IO) { resumeSession() }
                if (state != null) onReady(state.session.id) else refresh()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = HomeUiState.Failed
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            try {
                val summary = withContext(Dispatchers.IO) {
                    val cardCount = loadCatalog().cards.size
                    val favoriteCount = listFavorites().size
                    val canResume = resumeSession() != null
                    HomeUiState.Ready(cardCount, favoriteCount, canResume)
                }
                _uiState.value = summary
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = HomeUiState.Failed
            }
        }
    }
}
