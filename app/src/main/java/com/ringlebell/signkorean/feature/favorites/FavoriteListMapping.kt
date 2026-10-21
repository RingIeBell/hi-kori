package com.ringlebell.signkorean.feature.favorites

import com.ringlebell.signkorean.domain.Favorite
import com.ringlebell.signkorean.domain.catalog.CatalogCard

internal fun mapFavoriteItems(favorites: List<Favorite>, cards: List<CatalogCard>): List<FavoriteListItem> {
    val cardsById = cards.associateBy { it.id }
    return favorites.distinctBy { it.cardId }.mapNotNull { favorite ->
        cardsById[favorite.cardId]?.let { FavoriteListItem(favorite, it) }
    }
}
