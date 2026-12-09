package com.ringlebell.signkorean

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import com.ringlebell.signkorean.designsystem.component.FavoriteIconButton
import org.junit.Rule
import org.junit.Test

class DesignSystemTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun favoriteAction_hasAccessibleTouchTarget() {
        composeRule.setContent {
            SignKoreanTheme {
                FavoriteIconButton(isFavorite = false, onClick = {}, modifier = Modifier.testTag("favorite"))
            }
        }

        composeRule.onNodeWithContentDescription("Add to favorites").assertIsDisplayed()
        composeRule.onNodeWithTag("favorite").assertWidthIsAtLeast(48.dp)
    }
}
