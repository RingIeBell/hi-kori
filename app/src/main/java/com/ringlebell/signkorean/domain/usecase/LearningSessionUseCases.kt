package com.ringlebell.signkorean.domain.usecase

import com.ringlebell.signkorean.domain.LearningAction
import com.ringlebell.signkorean.domain.LearningDeckBuilder
import com.ringlebell.signkorean.domain.LearningReducer
import com.ringlebell.signkorean.domain.LearningReduction
import com.ringlebell.signkorean.domain.LearningScreenState
import com.ringlebell.signkorean.domain.LearningSession
import com.ringlebell.signkorean.domain.SessionId
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.LearningChoice
import com.ringlebell.signkorean.domain.LearningResponse
import com.ringlebell.signkorean.domain.LearningRegion
import com.ringlebell.signkorean.domain.port.LearningProgressStore
import com.ringlebell.signkorean.domain.port.PackStore
import com.ringlebell.signkorean.domain.port.WordCatalog

fun interface SessionIdFactory {
    fun create(): SessionId
}

fun interface EpochClock {
    fun now(): Long
}

fun interface LearningDeckShuffler {
    fun shuffle(cardIds: List<SignCardId>): List<SignCardId>
}

object RandomLearningDeckShuffler : LearningDeckShuffler {
    override fun shuffle(cardIds: List<SignCardId>): List<SignCardId> = cardIds.shuffled()
}

class StartLearningSession(
    private val catalog: WordCatalog,
    private val packStore: PackStore,
    private val progressStore: LearningProgressStore,
    private val sessionIdFactory: SessionIdFactory,
    private val clock: EpochClock,
    private val deckShuffler: LearningDeckShuffler = RandomLearningDeckShuffler,
) {
    suspend operator fun invoke(region: LearningRegion? = null): LearningScreenState.Question {
        val manifest = catalog.load()
        val installedVersions = packStore.installedPackVersions()
        val bundledCore = manifest.packs.firstOrNull { it.id.value == CORE_PACK_ID }
            ?: error("The bundled core pack is missing from the catalog.")
        val activePacks = manifest.packs.filter { pack ->
            pack.id == bundledCore.id || installedVersions[pack.id] == pack.version
        }
        val installedCardIds = LearningDeckBuilder.combine(
            installedPackCardIds = activePacks.map { it.cardIds },
            editorialOrder = manifest.cards.sortedBy { it.order }.map { it.id },
        )
        val cardMetadata = manifest.cards.associateBy { it.id }
        val cardIds = if (region == null) installedCardIds else installedCardIds.filter { id ->
            val card = cardMetadata.getValue(id)
            card.isShared || region.catalogId in card.regions
        }
        require(cardIds.isNotEmpty()) { "The selected region has no available learning cards." }
        val session = LearningSession(sessionIdFactory.create(), deckShuffler.shuffle(cardIds))
        progressStore.startSession(session, clock.now())
        return LearningScreenState.Question(session, session.cardIds.first())
    }

    private companion object {
        const val CORE_PACK_ID = "core"
    }
}

class ResumeLearningSession(
    private val progressStore: LearningProgressStore,
) {
    suspend operator fun invoke(sessionId: SessionId? = null): LearningScreenState? {
        val session = (if (sessionId == null) progressStore.getLatestActiveSession() else progressStore.getSession(sessionId))
            ?: return null
        if (session.isCompleted) return LearningScreenState.Complete(session)
        return session.toScreenState(progressStore.getResponses(session.id))
    }
}

class ApplyLearningAction(
    private val progressStore: LearningProgressStore,
    private val clock: EpochClock,
) {
    suspend operator fun invoke(
        currentState: LearningScreenState,
        action: LearningAction,
    ): LearningReduction {
        val stored = progressStore.getSession(currentState.session.id)
            ?: error("The learning session no longer exists.")

        if (stored != currentState.session) {
            return LearningReduction(stored.toScreenState(progressStore.getResponses(stored.id)))
        }

        val reduction = LearningReducer.reduce(currentState, action)
        val response = reduction.response
        when {
            response != null -> progressStore.saveTransition(reduction.state.session, response, clock.now())
            reduction.state.session != currentState.session -> progressStore.saveProgress(reduction.state.session, clock.now())
        }
        return reduction
    }
}

private fun LearningSession.toScreenState(responses: List<LearningResponse>): LearningScreenState {
    if (isCompleted) return LearningScreenState.Complete(this)
    val currentCardId: SignCardId = cardIds[currentIndex]
    val currentResponse = responses.lastOrNull { it.cardId == currentCardId }
    return if (currentResponse?.choice == LearningChoice.NOT_SURE && !guideDismissed) {
        LearningScreenState.WordGuide(this, currentCardId)
    } else {
        LearningScreenState.Question(this, currentCardId)
    }
}
