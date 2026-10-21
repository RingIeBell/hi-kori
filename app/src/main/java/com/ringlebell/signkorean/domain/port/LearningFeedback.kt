package com.ringlebell.signkorean.domain.port

import com.ringlebell.signkorean.domain.LearningChoice

interface AnswerFeedbackPlayer {
    fun play(choice: LearningChoice, soundEffectsEnabled: Boolean)
}

fun interface SystemMotionPreference {
    fun isReducedMotionEnabled(): Boolean
}
