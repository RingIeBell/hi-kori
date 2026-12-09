package com.ringlebell.signkorean.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ringlebell.signkorean.domain.AppSettings
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.ThemeMode
import com.ringlebell.signkorean.domain.port.SettingsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed interface SettingsUiState {
    data object Loading : SettingsUiState
    data class Ready(val settings: AppSettings, val isSaving: Boolean = false, val saveFailed: Boolean = false) : SettingsUiState
    data object Failed : SettingsUiState
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsStore: SettingsStore,
) : ViewModel() {
    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState.Loading)
    val uiState = _uiState.asStateFlow()
    private val saveMutex = Mutex()

    init {
        viewModelScope.launch {
            try {
                _uiState.value = SettingsUiState.Ready(settingsStore.settings.first())
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = SettingsUiState.Failed
            }
        }
    }

    fun setAutoPlay(enabled: Boolean) = update { copy(autoPlayPronunciation = enabled) }
    fun setSoundEffects(enabled: Boolean) = update { copy(soundEffects = enabled) }
    fun setReduceMotion(enabled: Boolean) = update { copy(reduceMotion = enabled) }
    fun setLanguage(language: LocaleTag) = update { copy(language = language) }
    fun setThemeMode(mode: ThemeMode) = update { copy(themeMode = mode) }

    private fun update(transform: AppSettings.() -> AppSettings) {
        val current = _uiState.value as? SettingsUiState.Ready ?: return
        val updated = current.settings.transform()
        _uiState.value = SettingsUiState.Ready(updated, isSaving = true)
        viewModelScope.launch {
            saveMutex.withLock {
                try {
                    withContext(Dispatchers.IO) { settingsStore.update(updated) }
                    val latest = _uiState.value as? SettingsUiState.Ready
                    if (latest?.settings == updated) _uiState.value = latest.copy(isSaving = false, saveFailed = false)
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    val latest = _uiState.value as? SettingsUiState.Ready
                    if (latest?.settings == updated) _uiState.value = latest.copy(isSaving = false, saveFailed = true)
                }
            }
        }
    }
}
