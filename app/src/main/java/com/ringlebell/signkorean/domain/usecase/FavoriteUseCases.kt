package com.ringlebell.signkorean.domain.usecase

import com.ringlebell.signkorean.domain.Favorite
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.port.FavoriteStore

class ListFavorites(private val store: FavoriteStore) {
    suspend operator fun invoke(): List<Favorite> = store.getFavorites()
}

class AddFavorite(private val store: FavoriteStore) {
    suspend operator fun invoke(favorite: Favorite) = store.setFavorite(favorite)
}

class RemoveFavorite(private val store: FavoriteStore) {
    suspend operator fun invoke(cardId: SignCardId) = store.removeFavorite(cardId)
}
