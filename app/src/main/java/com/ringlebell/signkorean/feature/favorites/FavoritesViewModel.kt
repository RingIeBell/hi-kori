package com.ringlebell.signkorean.feature.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ringlebell.signkorean.domain.Favorite
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.catalog.CatalogCard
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

data class FavoriteListItem(val favorite: Favorite, val card: CatalogCard)

sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState
    data object Empty : FavoritesUiState
    data class Ready(val items: List<FavoriteListItem>) : FavoritesUiState
    data object Failed : FavoritesUiState
}

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val listFavorites: ListFavorites,
    private val loadCatalog: LoadCatalog,
    private val removeFavorite: RemoveFavorite,
) : ViewModel() {
    private val _uiState = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = FavoritesUiState.Loading
            try {
                val favorites = withContext(Dispatchers.IO) { listFavorites() }
                val cards = withContext(Dispatchers.IO) { loadCatalog().cards }
                val items = mapFavoriteItems(favorites, cards)
                _uiState.value = if (items.isEmpty()) FavoritesUiState.Empty else FavoritesUiState.Ready(items)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = FavoritesUiState.Failed
            }
        }
    }

    fun remove(cardId: SignCardId) {
        val current = _uiState.value as? FavoritesUiState.Ready ?: return
        if (current.items.none { it.card.id == cardId }) return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { removeFavorite(cardId) }
                val latestItems = (_uiState.value as? FavoritesUiState.Ready)?.items.orEmpty()
                val remaining = latestItems.filterNot { it.card.id == cardId }
                _uiState.value = if (remaining.isEmpty()) FavoritesUiState.Empty else FavoritesUiState.Ready(remaining)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = FavoritesUiState.Failed
            }
        }
    }
}
