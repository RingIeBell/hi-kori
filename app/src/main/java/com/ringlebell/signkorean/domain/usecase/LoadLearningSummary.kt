package com.ringlebell.signkorean.domain.usecase

import com.ringlebell.signkorean.domain.LearningChoice
import com.ringlebell.signkorean.domain.SessionId
import com.ringlebell.signkorean.domain.port.LearningProgressStore

data class LearningSummary(
    val totalCount: Int,
    val knownCount: Int,
    val notSureCount: Int,
) {
    val answeredCount: Int get() = knownCount + notSureCount
    val unansweredCount: Int get() = totalCount - answeredCount

    init {
        require(totalCount >= 0)
        require(knownCount >= 0 && notSureCount >= 0)
        require(answeredCount <= totalCount)
    }
}

class LoadLearningSummary(private val progressStore: LearningProgressStore) {
    suspend operator fun invoke(sessionId: SessionId): LearningSummary? {
        val session = progressStore.getSession(sessionId) ?: return null
        if (!session.isCompleted) return null

        val sessionCardIds = session.cardIds.toSet()
        val latestByCard = progressStore.getResponses(sessionId)
            .asSequence()
            .filter { it.cardId in sessionCardIds }
            .associateBy { it.cardId }
        val known = latestByCard.values.count { it.choice == LearningChoice.KNOWN }
        val notSure = latestByCard.values.count { it.choice == LearningChoice.NOT_SURE }
        return LearningSummary(session.cardIds.size, known, notSure)
    }
}
