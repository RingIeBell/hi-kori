package com.ringlebell.signkorean.feature.learning

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import androidx.test.platform.app.InstrumentationRegistry
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import com.ringlebell.signkorean.data.catalog.CatalogManifestJsonParser
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import com.ringlebell.signkorean.domain.SessionId
import com.ringlebell.signkorean.domain.LearningChoice
import com.ringlebell.signkorean.domain.LearningSession
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.usecase.LearningSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class LearningScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun questionShowsCurrentSignAndBlankStackCardsButHidesMeaning() {
        val state = sampleQuestion()
        val first = state.card

        composeRule.setContent {
            SignKoreanTheme {
                LearningScreen(uiState = state, onBack = {})
            }
        }

        composeRule.onNodeWithText("1 / 80").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Sign 1 of 80").assertIsDisplayed()
        composeRule.onNodeWithTag("current-word").assertTextEquals("호떡")
        composeRule.onNodeWithTag("current-card-image").assertIsDisplayed()
        composeRule.onNodeWithTag("stack-back-1").assertIsDisplayed()
        composeRule.onNodeWithTag("stack-back-2").assertIsDisplayed()
        composeRule.onAllNodesWithText(
            first.meanings.getValue(com.ringlebell.signkorean.domain.LocaleTag.from("en")).label,
        ).assertCountEquals(0)
    }

    @Test
    fun questionCardPlaysPronunciationFromItsBottomRightButton() {
        var played = false
        composeRule.setContent {
            SignKoreanTheme {
                LearningScreen(uiState = sampleQuestion(), onBack = {}, onPlayPronunciation = { played = true })
            }
        }

        composeRule.onNodeWithTag("question-play-pronunciation").assertIsDisplayed().performClick()
        assertEquals(true, played)
    }

    @Test
    fun questionScreenBackgroundFollowsLightAndDarkTheme() {
        val darkMode = mutableStateOf(false)
        composeRule.setContent {
            SignKoreanTheme(darkTheme = darkMode.value) {
                LearningScreen(uiState = sampleQuestion(), onBack = {})
            }
        }

        val questionScreen = composeRule.onNodeWithTag("learning-question-screen")
        assertEquals(Color(0xFFF7F2E8), questionScreen.captureToImage().toPixelMap()[0, 0])
        composeRule.runOnIdle { darkMode.value = true }
        assertEquals(Color(0xFF15161A), questionScreen.captureToImage().toPixelMap()[0, 0])
    }

    @Test
    fun answerButtonsProvideAccessibleAlternatives() {
        var choice: LearningChoice? = null
        composeRule.setContent {
            SignKoreanTheme {
                LearningScreen(uiState = sampleQuestion(), onBack = {}, onAnswer = { choice = it })
            }
        }
        composeRule.onNodeWithTag("answer-not-sure").performClick()
        assertEquals(LearningChoice.NOT_SURE, choice)
        composeRule.onNodeWithTag("answer-known").performClick()
        assertEquals(LearningChoice.KNOWN, choice)
    }

    @Test
    fun knownAnswerCelebratesWhenReduceMotionIsDisabled() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SignKoreanTheme {
                LearningScreen(uiState = sampleQuestion(), onBack = {})
            }
        }
        composeRule.onNodeWithTag("answer-known").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("answer-confetti").assertIsDisplayed()
    }

    @Test
    fun knownAnswerSkipsCelebrationWhenReduceMotionIsEnabled() {
        composeRule.setContent {
            SignKoreanTheme {
                LearningScreen(uiState = sampleQuestion().copy(reduceMotion = true), onBack = {})
            }
        }
        composeRule.onNodeWithTag("answer-known").performClick()
        composeRule.onAllNodesWithTag("answer-confetti").assertCountEquals(0)
    }

    @Test
    fun verticalSwipeIsIgnoredAndHorizontalDirectionsResolveCorrectly() {
        var choice: LearningChoice? = null
        composeRule.setContent {
            SignKoreanTheme {
                LearningScreen(uiState = sampleQuestion(), onBack = {}, onAnswer = { choice = it })
            }
        }
        composeRule.onNodeWithTag("current-card-vocab-01").performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        assertNull(choice)
        composeRule.onNodeWithTag("current-card-vocab-01").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        assertEquals(LearningChoice.NOT_SURE, choice)
        choice = null
        composeRule.onNodeWithTag("current-card-vocab-01").performTouchInput { swipeRight() }
        composeRule.waitForIdle()
        assertEquals(LearningChoice.KNOWN, choice)
    }

    @Test
    fun completionShowsTheHtmlKnownCountSummary() {
        composeRule.setContent {
            SignKoreanTheme {
                LearningScreen(
                    uiState = LearningUiState.Complete(LearningSummary(80, 73, 7)),
                    onBack = {},
                )
            }
        }
        composeRule.onNodeWithText("Round complete").assertIsDisplayed()
        composeRule.onNodeWithText("Known: 73").assertIsDisplayed()
    }

    @Test
    fun wordGuideShowsTheSameCardsImagePronunciationMeaningAndContext() {
        val question = sampleQuestion()
        val meaning = question.card.meanings.getValue(com.ringlebell.signkorean.domain.LocaleTag.from("en"))
        composeRule.setContent {
            SignKoreanTheme {
                LearningScreen(
                    uiState = LearningUiState.WordGuide(question.session, question.card, isFavorite = false),
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("WORD GUIDE").assertIsDisplayed()
        composeRule.onNodeWithTag("guide-korean-word").assertTextEquals(question.card.koreanText)
        composeRule.onNodeWithTag("guide-pronunciation").assertTextEquals(question.card.romanizedPronunciation)
        composeRule.onNodeWithTag("guide-meaning").assertTextEquals(meaning.label)
        composeRule.onNodeWithTag("guide-context").assertTextEquals(meaning.context)
        composeRule.onNodeWithContentDescription("Add 호떡 to favorites").assertIsDisplayed()
        composeRule.onNodeWithTag("guide-play-pronunciation").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("guide-korean-word").assertIsDisplayed()
    }

    private fun sampleQuestion(): LearningUiState.Question {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val first = appContext.assets.open("catalog/manifest.v1.json").bufferedReader().use {
            CatalogManifestJsonParser.parse(it.readText()).cards.first()
        }
        val sessionId = SessionId.from("test-session")
        val cardIds = listOf(first.id) + (2..80).map { SignCardId.from("card-$it") }
        return LearningUiState.Question(
            sessionId = sessionId,
            card = first,
            currentIndex = 0,
            totalCount = 80,
            nextCardId = cardIds.getOrNull(1),
            session = LearningSession(sessionId, cardIds),
        )
    }
}
