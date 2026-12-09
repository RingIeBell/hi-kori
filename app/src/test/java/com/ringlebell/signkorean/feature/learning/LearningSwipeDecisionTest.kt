package com.ringlebell.signkorean.feature.learning

import com.ringlebell.signkorean.domain.LearningChoice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LearningSwipeDecisionTest {
    @Test
    fun leftAndRightBeyondThresholdResolveToNotSureAndKnown() {
        assertEquals(LearningChoice.NOT_SURE, resolveLearningSwipe(-121f, 0f, 120f))
        assertEquals(LearningChoice.KNOWN, resolveLearningSwipe(121f, 0f, 120f))
    }

    @Test
    fun thresholdBoundaryAndShortDragDoNotResolve() {
        assertNull(resolveLearningSwipe(-120f, 0f, 120f))
        assertNull(resolveLearningSwipe(119f, 0f, 120f))
    }

    @Test
    fun verticalDominantAndCancelledDragsDoNotResolve() {
        assertNull(resolveLearningSwipe(-180f, 190f, 120f))
        assertNull(resolveLearningSwipe(0f, 0f, 120f))
    }

    @Test
    fun knownAnswerCelebrationIsSuppressedByAppOrSystemReduceMotion() {
        assertEquals(true, shouldShowKnownConfetti(LearningChoice.KNOWN, false))
        assertEquals(false, shouldShowKnownConfetti(LearningChoice.NOT_SURE, false))
        assertEquals(false, shouldShowKnownConfetti(LearningChoice.KNOWN, true))
        assertEquals(true, shouldReduceMotion(appPreference = false, systemPreference = true))
        assertEquals(true, shouldReduceMotion(appPreference = true, systemPreference = false))
        assertEquals(false, shouldReduceMotion(appPreference = false, systemPreference = false))
    }
}
