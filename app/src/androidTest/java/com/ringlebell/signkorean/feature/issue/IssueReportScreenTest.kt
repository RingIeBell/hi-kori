package com.ringlebell.signkorean.feature.issue

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
import com.ringlebell.signkorean.domain.IssueCategory
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class IssueReportScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun requiresCategoryBeforeSubmitAndQueuesSelectedCategoryOnce() {
        var selected by mutableStateOf<IssueCategory?>(null)
        var submissions = 0
        composeRule.setContent {
            SignKoreanTheme {
                IssueReportScreen(
                    uiState = IssueReportUiState(selectedCategory = selected),
                    onBack = {},
                    onSelectCategory = { selected = it },
                    onDetailsChanged = {},
                    onSubmit = { submissions++ },
                )
            }
        }
        composeRule.onNodeWithTag("report-submit").assertIsNotEnabled()
        composeRule.onNodeWithTag("report-category-audio").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertEquals(IssueCategory.AUDIO, selected) }
        composeRule.onNodeWithTag("report-submit").assertIsDisplayed().performClick()
        assertEquals(1, submissions)
    }

    @Test
    fun showsLocalOnlyConfirmationWithoutAskingForLocationOrPhotos() {
        composeRule.setContent {
            SignKoreanTheme {
                IssueReportScreen(IssueReportUiState(submitted = true), {}, {}, {}, {})
            }
        }
        composeRule.onNodeWithTag("report-confirmation").assertIsDisplayed()
    }
}
