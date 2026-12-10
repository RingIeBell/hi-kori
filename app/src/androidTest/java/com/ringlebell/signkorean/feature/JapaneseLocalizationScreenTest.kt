package com.ringlebell.signkorean.feature

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.ringlebell.signkorean.data.catalog.CatalogManifestJsonParser
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import com.ringlebell.signkorean.domain.AppSettings
import com.ringlebell.signkorean.domain.CollectedSign
import com.ringlebell.signkorean.domain.LearningSession
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.SessionId
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.feature.collection.CollectionScreen
import com.ringlebell.signkorean.feature.home.HomeScreen
import com.ringlebell.signkorean.feature.home.HomeUiState
import com.ringlebell.signkorean.feature.learning.LearningScreen
import com.ringlebell.signkorean.feature.learning.LearningUiState
import com.ringlebell.signkorean.feature.offline.OfflineContentScreen
import com.ringlebell.signkorean.feature.offline.OfflineContentUiState
import com.ringlebell.signkorean.feature.settings.SettingsScreen
import com.ringlebell.signkorean.feature.settings.SettingsUiState
import java.io.File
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
    fun japaneseHomeLocalizesItsSectionEyebrow() {
        setJapaneseContent {
            SignKoreanTheme {
                HomeScreen(
                    uiState = HomeUiState.Ready(cardCount = 80, favoriteCount = 0, canResume = false),
                    onStartLearning = {}, onContinueLearning = {}, onOpenFavorites = {}, onOpenSettings = {}, onManageOffline = {}, onRetry = {},
                )
            }
        }
        composeRule.onNodeWithText("あなたの韓国語フィールドガイド").assertIsDisplayed()
    }

    @Test
    fun japaneseHomeLocalizesTheLearningCardMetaLabels() {
        setJapaneseContent {
            SignKoreanTheme {
                HomeScreen(
                    uiState = HomeUiState.Ready(cardCount = 101, favoriteCount = 0, canResume = false),
                    onStartLearning = {}, onContinueLearning = {}, onOpenFavorites = {}, onOpenSettings = {}, onManageOffline = {}, onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("すべての看板").assertIsDisplayed()
        composeRule.onNodeWithText("看板 101 枚").assertIsDisplayed()
    }

    @Test
    fun japaneseSettingsLocalizesItsSectionEyebrow() {
        setJapaneseContent {
            SignKoreanTheme {
                SettingsScreen(
                    uiState = SettingsUiState.Ready(AppSettings(language = LocaleTag.from("ja"))),
                    onBack = {}, onAutoPlayChanged = {}, onSoundEffectsChanged = {}, onReduceMotionChanged = {}, onLanguageChanged = {},
                )
            }
        }
        composeRule.onNodeWithText("この端末").assertIsDisplayed()
    }

    @Test
    fun japaneseOfflineScreenLocalizesItsSectionEyebrow() {
        setJapaneseContent {
            SignKoreanTheme {
                OfflineContentScreen(OfflineContentUiState.Empty, onBack = {}, onRemove = {}, onRetry = {})
            }
        }
        composeRule.onNodeWithText("無料ダウンロード").assertIsDisplayed()
    }

    @Test
    fun japaneseCollectionDialogsKeepTheSelectedLanguage() {
        val imageFile = File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir, "japanese-collection-test.jpg")
        InstrumentationRegistry.getInstrumentation().targetContext.assets.open("catalog/images/phase68-busan-suyeong.jpg").use { input ->
            imageFile.outputStream().use(input::copyTo)
        }
        val sign = CollectedSign("ja-sign", imageFile.toURI().toString(), "역", "", 0L)
        setJapaneseContent {
            SignKoreanTheme {
                CollectionScreen(
                    capturedPhoto = null,
                    items = listOf(sign),
                    gridColumns = 2,
                    onGridColumnsChange = {},
                    isCaptureMode = false,
                    onCapture = {},
                    onSave = {},
                    onUpdateNote = { _, _ -> },
                    onRemove = {},
                    onBack = {},
                )
            }
        }

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithContentDescription("撮影した看板の写真").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithContentDescription("撮影した看板の写真").performClick()
        composeRule.onNodeWithText("この看板の\nメモ").assertIsDisplayed()
        composeRule.onNodeWithText("メモを保存").assertIsDisplayed()
        composeRule.onNodeWithText("キャンセル").performClick()
        composeRule.onNodeWithText("−").performClick()
        composeRule.onNodeWithText("この看板を削除しますか？").assertIsDisplayed()
        composeRule.onNodeWithText("この看板は端末から削除されます。").assertIsDisplayed()
        composeRule.onNodeWithText("削除").assertIsDisplayed()
    }

    @Test
    fun japaneseCollectionInstructionsDescribeTheAvailableCaptureFlow() {
        setJapaneseContent {
            SignKoreanTheme {
                CollectionScreen(
                    capturedPhoto = null,
                    items = emptyList(),
                    gridColumns = 2,
                    onGridColumnsChange = {},
                    isCaptureMode = false,
                    onCapture = {},
                    onSave = {},
                    onUpdateNote = { _, _ -> },
                    onRemove = {},
                    onBack = {},
                )
            }
        }
        composeRule.onNodeWithText("ホーム画面から看板を撮影すると、ここに保存できます。").assertIsDisplayed()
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
