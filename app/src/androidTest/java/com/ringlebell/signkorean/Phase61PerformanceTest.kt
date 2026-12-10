package com.ringlebell.signkorean

import android.os.StrictMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executor
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class Phase61PerformanceTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun startingAndAnsweringLearningDoesNotDoDiskOrNetworkIoOnMainThread() {
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Learn all signs").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("onboarding-continue").fetchSemanticsNodes().isNotEmpty()
        }
        if (composeRule.onAllNodesWithTag("onboarding-continue").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("onboarding-language-en").performClick()
            composeRule.onNodeWithTag("onboarding-continue").performClick()
            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithText("Learn all signs").fetchSemanticsNodes().isNotEmpty()
            }
        }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("home-start").fetchSemanticsNodes().firstOrNull()
                ?.config?.contains(SemanticsProperties.Disabled) == false
        }
        val violations = CopyOnWriteArrayList<String>()
        lateinit var previousPolicy: StrictMode.ThreadPolicy
        composeRule.runOnUiThread {
            previousPolicy = StrictMode.getThreadPolicy()
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .detectDiskReads()
                    .detectDiskWrites()
                    .detectNetwork()
                    .penaltyListener(Executor { command -> command.run() }) { violation ->
                        violations += violation.toString()
                    }
                    .build(),
            )
        }

        try {
            composeRule.onNodeWithTag("home-start").performScrollTo().performClick()
            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithText("1 / 101").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("answer-known").performClick()
            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithText("2 / 101").fetchSemanticsNodes().isNotEmpty()
            }
        } finally {
            composeRule.runOnUiThread { StrictMode.setThreadPolicy(previousPolicy) }
        }

        assertTrue("Main thread performed disk/network I/O: $violations", violations.isEmpty())
    }
}
