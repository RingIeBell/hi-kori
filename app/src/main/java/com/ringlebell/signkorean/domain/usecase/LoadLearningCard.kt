package com.ringlebell.signkorean.domain.usecase

import com.ringlebell.signkorean.domain.LearningSession
import com.ringlebell.signkorean.domain.SessionId
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.catalog.CatalogCard
import com.ringlebell.signkorean.domain.port.LearningProgressStore
import com.ringlebell.signkorean.domain.port.WordCatalog

data class LearningCardContent(
    val session: LearningSession,
    val card: CatalogCard,
    val nextCardId: SignCardId?,
)

class LoadLearningCard(
    private val catalog: WordCatalog,
    private val progressStore: LearningProgressStore,
) {
    suspend operator fun invoke(sessionId: SessionId): LearningCardContent? {
        val session = progressStore.getSession(sessionId) ?: return null
        if (session.isCompleted) return null
        val currentId = session.cardIds[session.currentIndex]
        val card = catalog.load().cards.firstOrNull { it.id == currentId }
            ?: error("The learning session references a card missing from the catalog: ${currentId.value}")
        return LearningCardContent(
            session = session,
            card = card,
            nextCardId = session.cardIds.getOrNull(session.currentIndex + 1),
        )
    }
}
