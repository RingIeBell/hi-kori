package com.ringlebell.signkorean.feature

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.ringlebell.signkorean.data.catalog.CatalogManifestJsonParser
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import com.ringlebell.signkorean.domain.LearningSession
import com.ringlebell.signkorean.domain.SessionId
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.feature.home.HomeScreen
import com.ringlebell.signkorean.feature.home.HomeUiState
import com.ringlebell.signkorean.feature.learning.LearningScreen
import com.ringlebell.signkorean.feature.learning.LearningUiState
import java.util.Locale
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class JapaneseLocalizationScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun japaneseHomeShowsLocalizedActionsAndFavoritesAccessibilityLabel() {
        var started = false
        setJapaneseContent {
            SignKoreanTheme {
                HomeScreen(
                    uiState = HomeUiState.Ready(cardCount = 80, favoriteCount = 2, canResume = false),
                    onStartLearning = { started = true },
                    onContinueLearning = {}, onOpenFavorites = {}, onOpenSettings = {}, onManageOffline = {}, onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("看板ひとつから、韓国を知る。").assertIsDisplayed()
        composeRule.onNodeWithText("すべての看板を学ぶ").assertIsDisplayed().performClick()
        composeRule.onNodeWithContentDescription("お気に入り、2件").assertIsDisplayed()
        composeRule.runOnIdle { assertTrue(started) }
    }

    @Test
    fun japaneseLearningQuestionShowsLocalizedProgressAndAnswerControl() {
        val card = sampleCard()
        val sessionId = SessionId.from("ja-screen-test")
        val session = LearningSession(sessionId, listOf(card.id, SignCardId.from("next-word")))
        setJapaneseContent {
            SignKoreanTheme {
                LearningScreen(
                    uiState = LearningUiState.Question(
                        sessionId = session.id,
                        card = card,
                        currentIndex = 0,
                        totalCount = 80,
                        nextCardId = SignCardId.from("next-word"),
                        session = session,
                    ),
                    onBack = {},
                )
            }
        }
        composeRule.onNodeWithContentDescription("全80問中1問目").assertIsDisplayed()
        composeRule.onNodeWithTag("answer-not-sure").assertIsDisplayed()
    }

    @Test
    fun japaneseWordGuideShowsLocalizedMeaningAndControls() {
        val card = sampleCard()
        val session = LearningSession(SessionId.from("ja-guide-test"), listOf(card.id, SignCardId.from("next-word")))
        setJapaneseContent {
            SignKoreanTheme {
                LearningScreen(
                    uiState = LearningUiState.WordGuide(session, card, isFavorite = false),
                    onBack = {},
                )
            }
        }
        val japaneseMeaning = card.meanings.entries.single { it.key.value == "ja" }.value
        composeRule.onNodeWithText("単語ガイド").assertIsDisplayed()
        composeRule.onNodeWithTag("guide-meaning").assertIsDisplayed()
        composeRule.onNodeWithText(japaneseMeaning.label).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("호떡をお気に入りに追加").assertIsDisplayed()
        composeRule.onNodeWithText("次の単語").assertIsDisplayed()
    }

    private fun sampleCard() = InstrumentationRegistry.getInstrumentation().targetContext.assets.open("catalog/manifest.v1.json")
        .bufferedReader().use { CatalogManifestJsonParser.parse(it.readText()).cards.first() }

    private fun setJapaneseContent(content: @Composable () -> Unit) {
        val baseContext = ApplicationProvider.getApplicationContext<Context>()
        val configuration = Configuration(baseContext.resources.configuration).apply {
            setLocale(Locale.JAPAN)
        }
        val japaneseContext = baseContext.createConfigurationContext(configuration)
        composeRule.setContent {
            CompositionLocalProvider(
                LocalContext provides japaneseContext,
                LocalConfiguration provides configuration,
                content = content,
            )
        }
    }
}
