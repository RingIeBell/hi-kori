package com.ringlebell.signkorean.domain

enum class LearningChoice { KNOWN, NOT_SURE }

data class LearningResponse(
    val cardId: SignCardId,
    val choice: LearningChoice,
    val answeredAtEpochMillis: Long,
) {
    init {
        require(answeredAtEpochMillis >= 0) { "Response timestamp must not be negative." }
    }
}
