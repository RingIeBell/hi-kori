package com.ringlebell.signkorean.domain.port

import com.ringlebell.signkorean.domain.Favorite
import com.ringlebell.signkorean.domain.SignCardId

interface FavoriteStore {
    suspend fun getFavorites(): List<Favorite>
    suspend fun setFavorite(favorite: Favorite)
    suspend fun removeFavorite(cardId: SignCardId)
}
