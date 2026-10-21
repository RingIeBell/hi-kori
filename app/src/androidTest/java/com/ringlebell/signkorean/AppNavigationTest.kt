package com.ringlebell.signkorean

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class AppNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launch_opensHomeDestination() {
        completeOnboardingIfNeeded()
        composeRule.onNodeWithText("Learn Korean signs").assertIsDisplayed()
    }

    @Test
    fun homeActionsNavigateToFavoritesSettingsAndLearningDestinations() {
        completeOnboardingIfNeeded()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Start all signs").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithContentDescription("Favorites", substring = true).performClick()
        composeRule.onNodeWithText("Favorites").assertIsDisplayed()
        composeRule.onNodeWithText("Back to home").performClick()

        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithText("Back to home").performClick()

        composeRule.onNodeWithText("Manage offline packs").performClick()
        composeRule.onNodeWithText("Offline content").assertIsDisplayed()
        composeRule.onNodeWithText("Back").performClick()

        composeRule.onNodeWithText("Start all signs").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("호떡").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("1 / 80").assertIsDisplayed()
        composeRule.onNodeWithText("호떡").assertIsDisplayed()
    }

    @Test
    fun notSureImmediatelyOpensWordGuideAndCanSaveFavoriteAndContinue() {
        completeOnboardingIfNeeded()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Start all signs").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Start all signs").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Not sure").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("answer-not-sure").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Sweet Korean pancake").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Sweet Korean pancake").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Add to favorites").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithContentDescription("Remove from favorites").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Next word").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("2 / 80").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("2 / 80").assertIsDisplayed()
        composeRule.onNodeWithText("화장실").assertIsDisplayed()
    }

    @Test
    fun closeButtonAndSystemBackReturnFromGuideToTheSameQuestion() {
        completeOnboardingIfNeeded()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Start all signs").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Start all signs").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("answer-not-sure").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("answer-not-sure").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("close-word-guide").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("close-word-guide").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("1 / 80").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("answer-not-sure").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("close-word-guide").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("answer-not-sure").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("1 / 80").assertIsDisplayed()
        composeRule.onNodeWithText("호떡").assertIsDisplayed()
    }

    private fun completeOnboardingIfNeeded() {
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("onboarding-continue").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithText("Start all signs").fetchSemanticsNodes().isNotEmpty()
        }
        if (composeRule.onAllNodesWithTag("onboarding-continue").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("onboarding-language-en").performClick()
            composeRule.onNodeWithTag("onboarding-continue").performClick()
            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithText("Start all signs").fetchSemanticsNodes().isNotEmpty()
            }
        }
    }
}
