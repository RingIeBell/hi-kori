package com.ringlebell.signkorean

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class AppNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launch_opensHomeDestination() {
        composeRule.onNodeWithText("Learn Korean signs").assertIsDisplayed()
    }
}
