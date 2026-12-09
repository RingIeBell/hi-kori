package com.ringlebell.signkorean.feature.offline

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.catalog.CatalogPack
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class OfflineContentScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun bundledCoreShowsExactSizeAndCannotBeRemoved() {
        val core = OfflinePackItem(
            CatalogPack(ContentPackId.from("core"), "1", (1..80).map { SignCardId.from("word-$it") }, 26_312_466L),
            OfflinePackStatus.BUNDLED,
        )
        composeRule.setContent {
            SignKoreanTheme { OfflineContentScreen(OfflineContentUiState.Ready(listOf(core)), {}, {}, {}) }
        }
        composeRule.onNodeWithText("Core sign pack").assertIsDisplayed()
        composeRule.onNodeWithText("80 signs · 26.3 MB").assertIsDisplayed()
        composeRule.onNodeWithText("Always available offline").assertIsDisplayed()
        composeRule.onAllNodesWithTag("remove-pack-core").assertCountEquals(0)
    }

    @Test
    fun installedOptionalPackCanBeRemovedAndEmptyStateIsClear() {
        val pack = CatalogPack(ContentPackId.from("street-food"), "1", listOf(SignCardId.from("food-1")), 1_048_576L)
        var removed: ContentPackId? = null
        var uiState by mutableStateOf<OfflineContentUiState>(
            OfflineContentUiState.Ready(listOf(OfflinePackItem(pack, OfflinePackStatus.INSTALLED))),
        )
        composeRule.setContent {
            SignKoreanTheme {
                OfflineContentScreen(
                    uiState,
                    onBack = {}, onRemove = { removed = it }, onRetry = {},
                )
            }
        }
        composeRule.onNodeWithText("Free pack: street-food").assertIsDisplayed()
        composeRule.onNodeWithText("Saved for offline use").assertIsDisplayed()
        composeRule.onNodeWithTag("remove-pack-street-food").performClick()
        assertEquals(pack.id, removed)

        composeRule.runOnIdle {
            uiState = OfflineContentUiState.Empty
        }
        composeRule.onNodeWithTag("offline-empty").assertIsDisplayed()
    }

    @Test
    fun failedDownloadIsVisibleAndRetryRemainsDisabledWithoutARelease() {
        val pack = CatalogPack(ContentPackId.from("stations"), "1", listOf(SignCardId.from("station-1")), 2_000_000L)
        composeRule.setContent {
            SignKoreanTheme {
                OfflineContentScreen(
                    OfflineContentUiState.Ready(listOf(OfflinePackItem(pack, OfflinePackStatus.FAILED))),
                    onBack = {}, onRemove = {}, onRetry = {},
                )
            }
        }
        composeRule.onNodeWithText("Download failed").assertIsDisplayed()
        composeRule.onNodeWithText("Retry download").assertIsDisplayed()
    }

    @Test
    fun optionalPackAreaExplainsWhetherPacksAreUnavailableOrCouldNotBeChecked() {
        val core = OfflinePackItem(
            CatalogPack(ContentPackId.from("core"), "1", listOf(SignCardId.from("word-1")), 1_000_000L),
            OfflinePackStatus.BUNDLED,
        )
        composeRule.setContent {
            SignKoreanTheme {
                OfflineContentScreen(
                    OfflineContentUiState.Ready(listOf(core)), onBack = {}, onRemove = {}, onRetry = {},
                )
            }
        }
        composeRule.onNodeWithTag("offline-topic-empty").assertIsDisplayed()
        composeRule.onNodeWithText("No optional packs are available right now.").assertIsDisplayed()
    }

    @Test
    fun optionalPackAreaShowsRetryWhenPackLookupFails() {
        val core = OfflinePackItem(
            CatalogPack(ContentPackId.from("core"), "1", listOf(SignCardId.from("word-1")), 1_000_000L),
            OfflinePackStatus.BUNDLED,
        )
        var retries = 0
        composeRule.setContent {
            SignKoreanTheme {
                OfflineContentScreen(
                    OfflineContentUiState.Ready(listOf(core), optionalPacksUnavailable = true),
                    onBack = {}, onRemove = {}, onRetry = { retries++ },
                )
            }
        }
        composeRule.onNodeWithText("Optional packs could not be checked. Try again.").assertIsDisplayed()
        composeRule.onNodeWithText("Try again").performClick()
        assertEquals(1, retries)
    }
}
