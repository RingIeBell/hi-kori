package com.ringlebell.signkorean

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class AppNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launch_opensHomeDestination() {
        composeRule.onNodeWithText("Learn Korean signs").assertIsDisplayed()
    }

    @Test
    fun homeActionsNavigateToFavoritesSettingsAndLearningDestinations() {
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Start all signs").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithContentDescription("Favorites, 0 saved").performClick()
        composeRule.onNodeWithText("Favorites will be available soon").assertIsDisplayed()
        composeRule.onNodeWithText("Back to home").performClick()

        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Settings will be available soon").assertIsDisplayed()
        composeRule.onNodeWithText("Back to home").performClick()

        composeRule.onNodeWithText("Start all signs").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Your learning cards are coming next.").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Your learning cards are coming next.").assertIsDisplayed()
    }
}
