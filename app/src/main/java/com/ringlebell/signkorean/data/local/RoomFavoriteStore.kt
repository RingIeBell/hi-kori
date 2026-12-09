package com.ringlebell.signkorean.data.local

import com.ringlebell.signkorean.domain.Favorite
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.port.FavoriteStore
import javax.inject.Inject

class RoomFavoriteStore @Inject constructor(
    private val dao: LearningStorageDao,
) : FavoriteStore {
    override suspend fun getFavorites(): List<Favorite> =
        dao.getFavorites().map { Favorite(SignCardId.from(it.cardId), it.addedAtEpochMillis) }

    override suspend fun setFavorite(favorite: Favorite) {
        dao.upsertFavorite(FavoriteEntity(favorite.cardId.value, favorite.addedAtEpochMillis))
    }

    override suspend fun removeFavorite(cardId: SignCardId) {
        dao.removeFavorite(cardId.value)
    }
}
