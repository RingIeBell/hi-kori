package com.ringlebell.signkorean.domain.usecase

import com.ringlebell.signkorean.domain.Favorite
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.catalog.CatalogManifest
import com.ringlebell.signkorean.domain.port.FavoriteStore
import com.ringlebell.signkorean.domain.port.WordCatalog
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class CoreUseCasesTest {
    @Test
    fun loadCatalogUsesCatalogPort() {
        val manifest = CatalogManifest(
            schemaVersion = 1,
            defaultLocale = com.ringlebell.signkorean.domain.LocaleTag.from("en"),
            cards = emptyList(),
            packs = emptyList(),
        )
        val useCase = LoadCatalog(object : WordCatalog {
            override fun load(): CatalogManifest = manifest
        })

        assertEquals(manifest, useCase())
    }

    @Test
    fun favoriteUseCasesWriteListAndRemoveThroughStorePort() = runBlocking {
        val store = FakeFavoriteStore()
        val cardId = SignCardId.from("vocab-01")
        val addFavorite = AddFavorite(store)
        val listFavorites = ListFavorites(store)
        val removeFavorite = RemoveFavorite(store)

        addFavorite(Favorite(cardId, addedAtEpochMillis = 100))
        assertEquals(listOf(Favorite(cardId, 100)), listFavorites())
        removeFavorite(cardId)
        assertEquals(emptyList<Favorite>(), listFavorites())
    }

    private class FakeFavoriteStore : FavoriteStore {
        private val favorites = linkedMapOf<SignCardId, Favorite>()

        override suspend fun getFavorites(): List<Favorite> = favorites.values.toList()
        override suspend fun setFavorite(favorite: Favorite) { favorites[favorite.cardId] = favorite }
        override suspend fun removeFavorite(cardId: SignCardId) { favorites.remove(cardId) }
    }
}
