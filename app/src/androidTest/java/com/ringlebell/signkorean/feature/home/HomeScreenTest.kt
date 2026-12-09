package com.ringlebell.signkorean.feature.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import com.ringlebell.signkorean.domain.LearningRegion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
                    uiState = HomeUiState.Ready(cardCount = 96, favoriteCount = 3, collectedSignCount = 6, canResume = true),
                    onStartLearning = { actions += "start" },
                    onContinueLearning = { actions += "continue" },
                    onOpenFavorites = { actions += "favorites" },
                    onCaptureCollection = { actions += "capture" },
                    onOpenCollection = { actions += "collection" },
                    onOpenSettings = { actions += "settings" },
                    onManageOffline = { actions += "offline" },
                    onRetry = { actions += "retry" },
                )
            }
        }

        composeRule.onNodeWithText("Korea, one", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Study every available word").assertIsDisplayed()
        composeRule.onNodeWithText("6 saved").assertIsDisplayed()
        composeRule.onNodeWithText("Pick up where you left off").assertIsDisplayed()
        composeRule.onNodeWithText("Current deck · 1 of 96").assertIsDisplayed()
        composeRule.onNodeWithText("Learn all signs").performClick()
        composeRule.onNodeWithText("Pick up where you left off").performClick()
        composeRule.onNodeWithContentDescription("Favorites, 3 saved").performClick()
        composeRule.onNodeWithTag("home-capture").performClick()
        composeRule.onNodeWithTag("home-collection").performClick()
        composeRule.onNodeWithContentDescription("Settings").performClick()

        assertEquals(listOf("start", "continue", "favorites", "capture", "collection", "settings"), actions)
    }

    @Test
    fun homeTitleIsVisible() {
        composeRule.setContent {
            SignKoreanTheme {
                HomeScreen(
                    uiState = HomeUiState.Ready(
                        cardCount = 96,
                        favoriteCount = 0,
                        canResume = false,
                        regionCardCounts = mapOf(LearningRegion.BUSAN to 19),
                    ),
                    onStartLearning = {}, onContinueLearning = {}, onOpenFavorites = {},
                    onOpenSettings = {}, onManageOffline = {}, onRetry = {},
                )
            }
        }

        composeRule.onNodeWithTag("home-title").assertIsDisplayed()
    }

    @Test
    fun homeFeatureImageMatchesThePrototypeHeight() {
        composeRule.setContent {
            SignKoreanTheme {
                HomeScreen(
                    uiState = HomeUiState.Ready(cardCount = 96, favoriteCount = 0, canResume = false),
                    onStartLearning = {}, onContinueLearning = {}, onOpenFavorites = {},
                    onOpenSettings = {}, onManageOffline = {}, onRetry = {},
                )
            }
        }

        composeRule.onNodeWithTag("home-hero-image", useUnmergedTree = true).assertHeightIsEqualTo(228.dp)
    }

    @Test
    fun homeShowsRegionalDecksAndStartsTheSelectedRegion() {
        var selectedRegion: LearningRegion? = null
        composeRule.setContent {
            SignKoreanTheme {
              Column(Modifier.verticalScroll(rememberScrollState())) {
                HomeScreen(
                    uiState = HomeUiState.Ready(
                        cardCount = 96,
                        favoriteCount = 0,
                        canResume = false,
                        regionCardCounts = mapOf(LearningRegion.BUSAN to 19),
                    ),
                    onStartLearning = {}, onContinueLearning = {}, onOpenFavorites = {},
                    onOpenSettings = {}, onManageOffline = {}, onRetry = {},
                    onStartRegion = { selectedRegion = it },
                )
              }
            }
        }

        listOf("Seoul", "Busan", "Jeju", "Jeonju", "Daejeon").forEach {
            assertTrue(composeRule.onAllNodesWithText(it).fetchSemanticsNodes().isNotEmpty())
        }
        assertTrue(composeRule.onAllNodesWithText("19 signs").fetchSemanticsNodes().isNotEmpty())
        assertTrue(
            composeRule.onAllNodesWithTag("home-region-image-busan", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty(),
        )
        composeRule.onNodeWithTag("home-region-busan").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(LearningRegion.BUSAN, selectedRegion)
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
