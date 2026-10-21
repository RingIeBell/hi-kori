package com.ringlebell.signkorean.feature.learning

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.platform.app.InstrumentationRegistry
import com.ringlebell.signkorean.data.catalog.CatalogManifestJsonParser
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import com.ringlebell.signkorean.domain.SessionId
import org.junit.Rule
import org.junit.Test

class LearningScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun questionShowsCurrentSignAndBlankStackCardsButHidesMeaning() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val manifest = appContext.assets.open("catalog/manifest.v1.json").bufferedReader().use {
            CatalogManifestJsonParser.parse(it.readText())
        }
        val first = manifest.cards.first()
        val state = LearningUiState.Question(
            sessionId = SessionId.from("test-session"),
            card = first,
            currentIndex = 0,
            totalCount = manifest.cards.size,
            nextCardId = manifest.cards.getOrNull(1)?.id,
        )

        composeRule.setContent {
            SignKoreanTheme {
                LearningScreen(uiState = state, onBack = {})
            }
        }

        composeRule.onNodeWithText("1 / 80").assertIsDisplayed()
        composeRule.onNodeWithTag("current-word").assertTextEquals("호떡")
        composeRule.onNodeWithTag("current-card-image").assertIsDisplayed()
        composeRule.onNodeWithTag("stack-back-1").assertIsDisplayed()
        composeRule.onNodeWithTag("stack-back-2").assertIsDisplayed()
        composeRule.onAllNodesWithText(
            first.meanings.getValue(com.ringlebell.signkorean.domain.LocaleTag.from("en")).label,
        ).assertCountEquals(0)
    }
}
