package com.ringlebell.signkorean.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ringlebell.signkorean.domain.AppSettings
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.port.SettingsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface AppUiState {
    data object Loading : AppUiState
    data class Ready(val settings: AppSettings) : AppUiState
    data object Failed : AppUiState
}

@HiltViewModel
class AppViewModel @Inject constructor(
    private val settingsStore: SettingsStore,
) : ViewModel() {
    private val _uiState = MutableStateFlow<AppUiState>(AppUiState.Loading)
    val uiState = _uiState.asStateFlow()
    private var onboardingCompleting = false

    init {
        viewModelScope.launch {
            try {
                settingsStore.settings.collect { _uiState.value = AppUiState.Ready(it) }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = AppUiState.Failed
            }
        }
    }

    fun completeOnboarding(language: LocaleTag, onComplete: () -> Unit) {
        if (onboardingCompleting) return
        val current = (_uiState.value as? AppUiState.Ready)?.settings ?: return
        onboardingCompleting = true
        viewModelScope.launch {
            try {
                val updated = current.copy(language = language, hasCompletedOnboarding = true)
                withContext(Dispatchers.IO) { settingsStore.update(updated) }
                _uiState.value = AppUiState.Ready(updated)
                onComplete()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                onboardingCompleting = false
                _uiState.value = AppUiState.Failed
            }
        }
    }
}
