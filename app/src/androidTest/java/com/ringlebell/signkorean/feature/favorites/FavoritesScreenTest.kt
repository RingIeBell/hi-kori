package com.ringlebell.signkorean.feature.favorites

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.ringlebell.signkorean.data.catalog.CatalogManifestJsonParser
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import com.ringlebell.signkorean.domain.Favorite
import com.ringlebell.signkorean.domain.SignCardId
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FavoritesScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun emptyFavoritesExplainsHowToSaveWords() {
        composeRule.setContent {
            SignKoreanTheme {
                FavoritesScreen(FavoritesUiState.Empty, onBack = {}, onOpen = {}, onRemove = {})
            }
        }
        composeRule.onNodeWithText("Favorites").assertIsDisplayed()
        composeRule.onNodeWithText("No favorite words yet").assertIsDisplayed()
    }

    @Test
    fun listShowsSavedWordAndSupportsOpenAndRemove() {
        val card = sampleCard()
        val favorite = Favorite(card.id, 100L)
        var opened: SignCardId? = null
        var removed: SignCardId? = null
        composeRule.setContent {
            SignKoreanTheme {
                FavoritesScreen(
                    FavoritesUiState.Ready(listOf(FavoriteListItem(favorite, card))),
                    onBack = {}, onOpen = { opened = it }, onRemove = { removed = it },
                )
            }
        }
        composeRule.onNodeWithText("1 saved words").assertIsDisplayed()
        composeRule.onNodeWithText(card.koreanText).assertIsDisplayed()
        composeRule.onNodeWithTag("favorite-${card.id.value}").assertHasClickAction().performClick()
        assertEquals(card.id, opened)
        composeRule.onNodeWithContentDescription("Remove ${card.koreanText} from favorites").performClick()
        assertEquals(card.id, removed)
    }

    private fun sampleCard() = InstrumentationRegistry.getInstrumentation().targetContext.assets
        .open("catalog/manifest.v1.json").bufferedReader().use { CatalogManifestJsonParser.parse(it.readText()).cards.first() }
}
