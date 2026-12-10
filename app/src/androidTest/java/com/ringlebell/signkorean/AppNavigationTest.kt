package com.ringlebell.signkorean

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.Role
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launch_opensHomeDestination() {
        completeOnboardingIfNeeded()
        composeRule.onNodeWithText("Korea, one", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("home-start").assertIsDisplayed()
    }

    @Test
    fun offlineLaunchShowsBundledDeckAndLocalSignImages() {
        completeOnboardingIfNeeded()
        composeRule.onNodeWithText("Your learning deck is ready offline.").performScrollTo().assertIsDisplayed()
        startLearning()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("current-card-image").fetchSemanticsNodes().isNotEmpty()
        }
        assertImageLoaded("current-card-image")
        composeRule.onNodeWithTag("current-word").assertIsDisplayed()

        composeRule.onNodeWithTag("answer-not-sure").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("guide-korean-word").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("guide-korean-word").assertIsDisplayed()
        composeRule.onNodeWithTag("guide-meaning").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun selectingBusanStartsBusanCardsAndKeepsSharedCardsInDeck() {
        completeOnboardingIfNeeded()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("home-region-busan").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("home-region-busan").performScrollTo().performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("answer-known").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("1 / 19").assertIsDisplayed()
        composeRule.onNodeWithTag("current-word").assertIsDisplayed()
    }

    @Test
    fun replacementSignPhotosRenderOnTheirLearningCards() {
        val replacementWords = setOf("호떡", "홍대입구역", "시장", "핫도그", "환전", "택시", "카페", "삼겹살", "치킨", "한복")
        completeOnboardingIfNeeded()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Learn all signs").fetchSemanticsNodes().isNotEmpty()
        }
        startLearning()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("current-card-image").fetchSemanticsNodes().isNotEmpty()
        }

        val checkedWords = mutableSetOf<String>()
        for (index in 1..101) {
            val word = currentWord()
            if (word in replacementWords) {
                assertImageLoaded("current-card-image")
                checkedWords += word
            }
            composeRule.onNodeWithTag("answer-known").performClick()
            if (index < 101) {
                val nextProgress = "${index + 1} / 101"
                composeRule.waitUntil(10_000) {
                    composeRule.onAllNodesWithText(nextProgress).fetchSemanticsNodes().isNotEmpty()
                }
            }
        }
        assertEquals(replacementWords, checkedWords)
    }

    @Test
    fun homeActionsNavigateToFavoritesSettingsAndLearningDestinations() {
        completeOnboardingIfNeeded()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Learn all signs").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithContentDescription("Favorites", substring = true).performClick()
        composeRule.onNodeWithText("Favorites").assertIsDisplayed()
        composeRule.onNodeWithText("Back").performClick()

        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithTag("settings-offline-content").performScrollTo().performClick()
        composeRule.onNodeWithText("Offline content").assertIsDisplayed()
        composeRule.onNodeWithText("Back").performClick()
        composeRule.onNodeWithText("Settings").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Back").performClick()
        composeRule.waitUntil(10_000) { composeRule.onAllNodesWithTag("home-start").fetchSemanticsNodes().isNotEmpty() }
        startLearning()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("current-word").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("1 / 101").assertIsDisplayed()
        composeRule.onNodeWithTag("current-word").assertIsDisplayed()
    }

    @Test
    fun settingsOpensOfflineContentManagement() {
        completeOnboardingIfNeeded()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithTag("settings-offline-content").performScrollTo().performClick()
        composeRule.onNodeWithText("Offline content").assertIsDisplayed()
    }

    @Test
    fun appearanceSelectionChangesAppThemeAndIsRestoredWhenSettingsReopens() {
        completeOnboardingIfNeeded()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithTag("setting-theme-dark").performScrollTo().performClick()
        composeRule.onNodeWithTag("setting-theme-dark").assertIsSelected()
        composeRule.waitUntil(5_000) {
            val window = composeRule.activity.window
            val bars = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
            !bars.isAppearanceLightStatusBars && !bars.isAppearanceLightNavigationBars
        }
        composeRule.onNodeWithTag("setting-theme-dark").assertIsSelected()

        composeRule.onNodeWithText("Back").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Learn all signs").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithTag("setting-theme-dark").performScrollTo().assertIsSelected()

        composeRule.onNodeWithTag("setting-theme-light").performScrollTo().performClick()
        composeRule.waitUntil(5_000) {
            val window = composeRule.activity.window
            val bars = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
            bars.isAppearanceLightStatusBars && bars.isAppearanceLightNavigationBars
        }
    }

    @Test
    fun notSureImmediatelyOpensWordGuideAndCanSaveFavoriteAndContinue() {
        completeOnboardingIfNeeded()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Learn all signs").fetchSemanticsNodes().isNotEmpty()
        }
        startLearning()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("answer-not-sure").fetchSemanticsNodes().isNotEmpty()
        }
        val word = currentWord()
        composeRule.onNodeWithTag("answer-not-sure").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("guide-meaning").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("guide-meaning").assertIsDisplayed()
        if (composeRule.onAllNodesWithContentDescription("Add $word to favorites").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("guide-favorite").performClick()
        }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithContentDescription("Remove $word from favorites").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Next word").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("2 / 101").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("2 / 101").assertIsDisplayed()
        composeRule.onNodeWithTag("current-word").assertIsDisplayed()
    }

    @Test
    fun closeButtonAndSystemBackReturnFromGuideToTheSameQuestion() {
        completeOnboardingIfNeeded()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Learn all signs").fetchSemanticsNodes().isNotEmpty()
        }
        startLearning()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("answer-not-sure").fetchSemanticsNodes().isNotEmpty()
        }
        val word = currentWord()
        composeRule.onNodeWithTag("answer-not-sure").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("close-word-guide").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("close-word-guide").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("close-word-guide").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithTag("answer-not-sure").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("answer-not-sure").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("close-word-guide").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("close-word-guide").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithTag("answer-not-sure").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("1 / 101").assertIsDisplayed()
        composeRule.onNodeWithTag("current-word").assertTextEquals(word)
    }

    @Test
    fun fullRoundHasOneHundredOneDistinctCardsPersistsFavoriteAndCompletesAfterActivityRestart() {
        completeOnboardingIfNeeded()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Learn all signs").fetchSemanticsNodes().isNotEmpty()
        }
        startLearning()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("answer-not-sure").fetchSemanticsNodes().isNotEmpty()
        }

        val seenWords = linkedSetOf<String>()
        val word = currentWord()
        seenWords += word
        composeRule.onNodeWithTag("answer-not-sure").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("guide-favorite").fetchSemanticsNodes().isNotEmpty()
        }
        if (composeRule.onAllNodesWithContentDescription("Add $word to favorites").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("guide-favorite").performClick()
        }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithContentDescription("Remove $word from favorites").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("guide-next-word").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("2 / 101").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.activityRule.scenario.recreate()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("2 / 101").fetchSemanticsNodes().isNotEmpty()
        }

        for (index in 2..101) {
            val word = currentWord()
        seenWords += word
            composeRule.onNodeWithTag("answer-known").performClick()
            if (index < 101) {
                val nextProgress = "${index + 1} / 101"
                composeRule.waitUntil(10_000) {
                    composeRule.onAllNodesWithText(nextProgress).fetchSemanticsNodes().isNotEmpty()
                }
            }
        }

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Round complete").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Known: 100").assertIsDisplayed()
        org.junit.Assert.assertEquals("All 101 cards should be distinct", 101, seenWords.size)

        composeRule.onNodeWithText("Return home").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Learn all signs").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithContentDescription("Favorites", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithContentDescription("Favorites", substring = true).performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText(word).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(word).performScrollTo().performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("favorite-detail-korean").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("favorite-detail-korean").assertIsDisplayed()
        assertImageLoaded("favorite-detail-image")
        composeRule.onNodeWithTag("favorite-detail-meaning").assertIsDisplayed()
    }

    private fun completeOnboardingIfNeeded() {
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("onboarding-continue").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithText("Learn all signs").fetchSemanticsNodes().isNotEmpty()
        }
        if (composeRule.onAllNodesWithTag("onboarding-continue").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("onboarding-language-en").performClick()
            composeRule.onNodeWithTag("onboarding-continue").performClick()
            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithText("Learn all signs").fetchSemanticsNodes().isNotEmpty()
            }
        }
    }

    private fun startLearning() {
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("home-start").fetchSemanticsNodes().firstOrNull()
                ?.config?.contains(SemanticsProperties.Disabled) == false
        }
        composeRule.onNodeWithTag("home-start").performScrollTo().performClick()
    }

    private fun currentWord(): String = composeRule.onNodeWithTag("current-word")
        .fetchSemanticsNode().config[SemanticsProperties.Text].first().text

    private fun assertImageLoaded(tag: String) {
        val node = composeRule.onNodeWithTag(tag)
        composeRule.waitUntil(10_000) {
            runCatching {
                node.fetchSemanticsNode().config[SemanticsProperties.Role] == Role.Image
            }.getOrDefault(false)
        }
        node.assertIsDisplayed()
        assertEquals(
            "Expected $tag to contain a decoded image, not the placeholder surface",
            Role.Image,
            node.fetchSemanticsNode().config[SemanticsProperties.Role],
        )
    }
}
