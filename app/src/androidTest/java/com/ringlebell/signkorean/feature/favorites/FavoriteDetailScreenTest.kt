package com.ringlebell.signkorean.feature.favorites

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.ringlebell.signkorean.data.catalog.CatalogManifestJsonParser
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FavoriteDetailScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun detailShowsImageWordLocalizedMeaningContextSourceAudioAndFavorite() {
        val card = InstrumentationRegistry.getInstrumentation().targetContext.assets
            .open("catalog/manifest.v1.json").bufferedReader().use { CatalogManifestJsonParser.parse(it.readText()).cards.first() }
        val meaning = card.meanings.values.first()
        var toggled = false
        var played = false
        composeRule.setContent {
            SignKoreanTheme {
                FavoriteDetailScreen(
                    FavoriteDetailUiState.Ready(card, isFavorite = true),
                    onBack = {},
                    onToggleFavorite = { toggled = true },
                    onPlayPronunciation = { played = true },
                )
            }
        }

        composeRule.onNodeWithTag("favorite-detail-image").assertIsDisplayed()
        composeRule.onNodeWithTag("favorite-detail-korean").assertIsDisplayed()
        composeRule.onNodeWithTag("favorite-detail-meaning").assertIsDisplayed()
        composeRule.onNodeWithTag("favorite-detail-context").assertIsDisplayed()
        composeRule.onNodeWithText("Photo credit and license").assertIsDisplayed()
        composeRule.onNodeWithText(card.source.creator, substring = true).assertIsDisplayed()
        composeRule.onNodeWithText(card.source.sourceUrl).assertIsDisplayed()
        composeRule.onNodeWithText(meaning.label).assertIsDisplayed()
        composeRule.onNodeWithTag("favorite-detail-star").performClick()
        composeRule.onNodeWithTag("favorite-detail-play").performClick()
        assertEquals(true, toggled)
        assertEquals(true, played)
    }
}
