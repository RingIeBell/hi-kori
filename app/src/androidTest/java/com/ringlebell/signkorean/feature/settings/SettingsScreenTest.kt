package com.ringlebell.signkorean.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import com.ringlebell.signkorean.domain.AppSettings
import com.ringlebell.signkorean.domain.LocaleTag
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun showsPersistedOptionsAndSendsEachToggleValue() {
        var autoPlay = false
        var sounds = false
        var reduceMotion = false
        var selectedLanguage = LocaleTag.from("en")
        composeRule.setContent {
            SignKoreanTheme {
                SettingsScreen(
                    SettingsUiState.Ready(AppSettings()), onBack = {},
                    onAutoPlayChanged = { autoPlay = it },
                    onSoundEffectsChanged = { sounds = it },
                    onReduceMotionChanged = { reduceMotion = it },
                    onLanguageChanged = { selectedLanguage = it },
                )
            }
        }
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithText("Privacy").assertIsDisplayed()
        composeRule.onNodeWithText("Sign Korean is free to use.").assertIsDisplayed()
        composeRule.onNodeWithTag("setting-autoplay").performClick()
        composeRule.onNodeWithTag("setting-sound").performClick()
        composeRule.onNodeWithTag("setting-reduce-motion").performClick()
        composeRule.onNodeWithTag("setting-language-ja").performClick()
        assertEquals(true, autoPlay)
        assertEquals(false, sounds)
        assertEquals(true, reduceMotion)
        assertEquals(LocaleTag.from("ja"), selectedLanguage)
    }
}
