package com.ringlebell.signkorean

import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import com.ringlebell.signkorean.designsystem.component.ResponsiveScreen
import com.ringlebell.signkorean.designsystem.component.SignKoreanButton
import org.junit.Rule
import org.junit.Test

class ResponsiveScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun primaryAction_remainsReachableOnCompactLandscapeWithLargeText() {
        composeRule.setContent {
            val systemDensity = LocalDensity.current
            val actionClicked = remember { mutableStateOf(false) }
            androidx.compose.runtime.CompositionLocalProvider(
                LocalDensity provides Density(systemDensity.density, fontScale = 2f),
            ) {
                SignKoreanTheme {
                androidx.compose.foundation.layout.Box(Modifier.requiredSize(480.dp, 320.dp)) {
                        ResponsiveScreen {
                            Text("Learn all signs")
                            repeat(12) { Text("Long translated learning description that wraps across lines") }
                            SignKoreanButton(
                                label = "Continue",
                                onClick = { actionClicked.value = true },
                                modifier = Modifier.testTag("primary-action"),
                            )
                            if (actionClicked.value) Text("Action reached", modifier = Modifier.testTag("action-reached"))
                        }
                    }
                }
            }
        }

        composeRule.onNodeWithTag("primary-action").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("action-reached").performScrollTo().assertIsDisplayed()
    }
}
