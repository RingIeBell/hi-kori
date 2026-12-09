package com.ringlebell.signkorean.feature.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithTag
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeShowsFullDeckAndConnectsStartResumeFavoritesAndSettings() {
        val actions = mutableListOf<String>()
        composeRule.setContent {
            SignKoreanTheme {
                HomeScreen(
                    uiState = HomeUiState.Ready(cardCount = 80, favoriteCount = 3, canResume = true),
                    onStartLearning = { actions += "start" },
                    onContinueLearning = { actions += "continue" },
                    onOpenFavorites = { actions += "favorites" },
                    onOpenSettings = { actions += "settings" },
                    onManageOffline = { actions += "offline" },
                    onRetry = { actions += "retry" },
                )
            }
        }

        composeRule.onNodeWithText("Korea, one", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("80 signs in your deck").assertIsDisplayed()
        composeRule.onNodeWithText("Learn all signs").performClick()
        composeRule.onNodeWithText("Continue learning").performClick()
        composeRule.onNodeWithContentDescription("Favorites, 3 saved").performClick()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Manage offline packs").performClick()

        assertEquals(listOf("start", "continue", "favorites", "settings", "offline"), actions)
    }

    @Test
    fun recoveryFailureOffersRetryAndSafeFreshSession() {
        val actions = mutableListOf<String>()
        composeRule.setContent {
            SignKoreanTheme {
                HomeScreen(
                    uiState = HomeUiState.Failed,
                    onStartLearning = { actions += "fresh" },
                    onContinueLearning = {},
                    onOpenFavorites = {},
                    onOpenSettings = {},
                    onManageOffline = {},
                    onRetry = { actions += "retry" },
                )
            }
        }
        composeRule.onNodeWithTag("home-start-fresh").assertIsDisplayed().performClick()
        assertEquals(listOf("fresh"), actions)
    }
}
