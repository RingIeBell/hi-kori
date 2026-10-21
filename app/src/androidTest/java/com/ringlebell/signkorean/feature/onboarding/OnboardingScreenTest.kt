package com.ringlebell.signkorean.feature.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import com.ringlebell.signkorean.domain.LocaleTag
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class OnboardingScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun offersEnglishAndJapaneseThenContinuesWithTheSelectedLanguage() {
        var selected = LocaleTag.from("en")
        var continued = false
        composeRule.setContent {
            SignKoreanTheme {
                OnboardingScreen(
                    selectedLanguage = selected,
                    onLanguageSelected = { selected = it },
                    onContinue = { continued = true },
                )
            }
        }
        composeRule.onNodeWithText("Learn Korean from signs").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding-language-ja").performClick()
        assertEquals(LocaleTag.from("ja"), selected)
        composeRule.onNodeWithTag("onboarding-continue").performClick()
        assertEquals(true, continued)
    }
}
