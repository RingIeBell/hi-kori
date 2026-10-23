package com.ringlebell.signkorean.domain

data class LearningSession(
    val id: SessionId,
    val cardIds: List<SignCardId>,
    val currentIndex: Int = 0,
    val isCompleted: Boolean = false,
    val guideDismissed: Boolean = false,
) {
    init {
        require(cardIds.isNotEmpty()) { "A learning session must contain at least one card." }
        require(cardIds.distinct().size == cardIds.size) { "A learning session must not repeat cards." }
        require(currentIndex >= 0) { "Session position must not be negative." }
        if (isCompleted) {
            require(currentIndex == cardIds.size) { "A completed session must point past the last card." }
        } else {
            require(currentIndex < cardIds.size) { "An active session must point to an available card." }
        }
    }
}
