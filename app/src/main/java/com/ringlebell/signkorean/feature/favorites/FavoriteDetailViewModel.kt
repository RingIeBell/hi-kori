package com.ringlebell.signkorean.feature.favorites

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ringlebell.signkorean.domain.Favorite
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.catalog.CatalogCard
import com.ringlebell.signkorean.domain.port.PronunciationPlayer
import com.ringlebell.signkorean.domain.usecase.AddFavorite
import com.ringlebell.signkorean.domain.usecase.EpochClock
import com.ringlebell.signkorean.domain.usecase.ListFavorites
import com.ringlebell.signkorean.domain.usecase.LoadCatalog
import com.ringlebell.signkorean.domain.usecase.RemoveFavorite
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface FavoriteDetailUiState {
    data object Loading : FavoriteDetailUiState
    data class Ready(
        val card: CatalogCard,
        val isFavorite: Boolean,
        val isPlaying: Boolean = false,
        val isFavoriteUpdating: Boolean = false,
    ) : FavoriteDetailUiState
    data object Failed : FavoriteDetailUiState
}

@HiltViewModel
class FavoriteDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val loadCatalog: LoadCatalog,
    private val listFavorites: ListFavorites,
    private val addFavorite: AddFavorite,
    private val removeFavorite: RemoveFavorite,
    private val clock: EpochClock,
    private val pronunciationPlayer: PronunciationPlayer,
) : ViewModel() {
    private val _uiState = MutableStateFlow<FavoriteDetailUiState>(FavoriteDetailUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        val cardId = savedStateHandle.get<String>("cardId")?.let { runCatching { SignCardId.from(it) }.getOrNull() }
        if (cardId == null) {
            _uiState.value = FavoriteDetailUiState.Failed
        } else {
            viewModelScope.launch {
                try {
                    val card = withContext(Dispatchers.IO) { loadCatalog().cards.firstOrNull { it.id == cardId } }
                        ?: throw IllegalStateException("Favorite card not found.")
                    val isFavorite = withContext(Dispatchers.IO) { listFavorites().any { it.cardId == cardId } }
                    _uiState.value = FavoriteDetailUiState.Ready(card, isFavorite)
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    _uiState.value = FavoriteDetailUiState.Failed
                }
            }
        }
    }

    fun toggleFavorite() {
        val current = _uiState.value as? FavoriteDetailUiState.Ready ?: return
        if (current.isFavoriteUpdating) return
        _uiState.value = current.copy(isFavoriteUpdating = true)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (current.isFavorite) removeFavorite(current.card.id)
                    else addFavorite(Favorite(current.card.id, clock.now()))
                }
                val latest = _uiState.value as? FavoriteDetailUiState.Ready ?: return@launch
                _uiState.value = latest.copy(isFavorite = !current.isFavorite, isFavoriteUpdating = false)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = current.copy(isFavoriteUpdating = false)
            }
        }
    }

    fun playPronunciation() {
        val current = _uiState.value as? FavoriteDetailUiState.Ready ?: return
        if (current.isPlaying) return
        _uiState.value = current.copy(isPlaying = true)
        pronunciationPlayer.play(
            koreanText = current.card.koreanText,
            assetReference = current.card.audioReference,
            onComplete = { finishPlayback(current.card.id) },
            onFailure = { finishPlayback(current.card.id) },
        )
    }

    private fun finishPlayback(cardId: SignCardId) {
        val latest = _uiState.value as? FavoriteDetailUiState.Ready ?: return
        if (latest.card.id == cardId) _uiState.value = latest.copy(isPlaying = false)
    }

    override fun onCleared() {
        pronunciationPlayer.stop()
        super.onCleared()
    }
}
