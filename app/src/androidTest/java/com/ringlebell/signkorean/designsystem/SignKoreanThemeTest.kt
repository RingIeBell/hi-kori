package com.ringlebell.signkorean.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SignKoreanThemeTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun switchingThemeReplacesBackgroundAndTextPalette() {
        val darkMode = mutableStateOf(false)
        var background = Color.Transparent
        var ink = Color.Transparent
        var knownAction = Color.Transparent
        composeRule.setContent {
            SignKoreanTheme(darkTheme = darkMode.value) {
                background = MaterialTheme.colorScheme.background
                ink = SignKoreanColors.Ink
                knownAction = SignKoreanColors.Known
            }
        }

        composeRule.runOnIdle {
            assertEquals(Color(0xFFF7F2E8), background)
            assertEquals(Color(0xFF456B1F), knownAction)
            darkMode.value = true
        }
        composeRule.runOnIdle {
            assertEquals(Color(0xFF15161A), background)
            assertEquals(Color(0xFFF3EFE7), ink)
            assertEquals(Color(0xFFD9F36B), knownAction)
            darkMode.value = false
        }
        composeRule.runOnIdle {
            assertEquals(Color(0xFFF7F2E8), background)
            assertEquals(Color(0xFF17181C), ink)
        }
    }
}
