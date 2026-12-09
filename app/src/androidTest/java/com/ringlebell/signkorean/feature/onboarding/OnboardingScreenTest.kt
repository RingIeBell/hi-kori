package com.ringlebell.signkorean.feature.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.runtime.mutableStateOf
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import com.ringlebell.signkorean.domain.LocaleTag
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class OnboardingScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun offersEnglishAndJapaneseThenContinuesWithTheSelectedLanguage() {
        val selected = mutableStateOf(LocaleTag.from("en"))
        var continued = false
        composeRule.setContent {
            SignKoreanTheme {
                OnboardingScreen(
                    selectedLanguage = selected.value,
                    onLanguageSelected = { selected.value = it },
                    onContinue = { continued = true },
                )
            }
        }
        composeRule.onNodeWithText("Learn Korean", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("YOUR KOREAN FIELD GUIDE").assertIsDisplayed()
        composeRule.onNodeWithText("DISPLAY LANGUAGE").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding-language-en").assertIsSelected()
        composeRule.onNodeWithTag("onboarding-language-ja").performClick()
        assertEquals(LocaleTag.from("ja"), selected.value)
        composeRule.onNodeWithTag("onboarding-language-ja").assertIsSelected()
        composeRule.onNodeWithTag("onboarding-continue").performClick()
        assertEquals(true, continued)
    }
}
