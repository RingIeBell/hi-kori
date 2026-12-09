package com.ringlebell.signkorean.feature.learning

import com.ringlebell.signkorean.domain.LearningChoice
import kotlin.math.abs

/** Maps a completed drag to a learning answer; vertical scrolling and short drags are ignored. */
internal fun resolveLearningSwipe(
    horizontalDistancePx: Float,
    verticalDistancePx: Float,
    thresholdPx: Float,
): LearningChoice? {
    require(thresholdPx > 0f) { "Swipe threshold must be positive." }
    if (abs(horizontalDistancePx) <= thresholdPx || abs(horizontalDistancePx) <= abs(verticalDistancePx)) return null
    return if (horizontalDistancePx < 0f) LearningChoice.NOT_SURE else LearningChoice.KNOWN
}

internal fun shouldShowKnownConfetti(choice: LearningChoice, reduceMotion: Boolean): Boolean =
    choice == LearningChoice.KNOWN && !reduceMotion

internal fun shouldReduceMotion(appPreference: Boolean, systemPreference: Boolean): Boolean =
    appPreference || systemPreference
