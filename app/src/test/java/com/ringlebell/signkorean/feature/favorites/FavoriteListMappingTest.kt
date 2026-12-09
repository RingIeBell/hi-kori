package com.ringlebell.signkorean.feature.favorites

import com.ringlebell.signkorean.domain.Favorite
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.catalog.CatalogCard
import com.ringlebell.signkorean.domain.catalog.CatalogImage
import com.ringlebell.signkorean.domain.catalog.MediaRightsStatus
import com.ringlebell.signkorean.domain.catalog.SourceAttribution
import com.ringlebell.signkorean.domain.catalog.CatalogManifest
import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.LocalizedMeaning
import com.ringlebell.signkorean.domain.catalog.CatalogPack
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteListMappingTest {
    @Test
    fun preservesStoreOrderDeduplicatesIdsAndDropsMissingCatalogEntries() {
        val first = card("first")
        val second = card("second")
        val favorites = listOf(
            Favorite(second.id, 300L),
            Favorite(first.id, 200L),
            Favorite(second.id, 100L),
            Favorite(SignCardId.from("missing"), 50L),
        )

        val result = mapFavoriteItems(favorites, listOf(first, second))

        assertEquals(listOf(second.id, first.id), result.map { it.card.id })
        assertEquals(2, result.map { it.card.id }.distinct().size)
    }

    private fun card(id: String) = CatalogCard(
        id = SignCardId.from(id), order = 1, koreanText = "단어", romanizedPronunciation = "dan-eo",
        meanings = mapOf(LocaleTag.from("en") to LocalizedMeaning(LocaleTag.from("en"), "Word", "A word")),
        image = CatalogImage("images/test.png", "Test sign"), audioReference = null,
        source = SourceAttribution("Test", "https://example.com", "CC0", MediaRightsStatus.VERIFIED),
    )
}
