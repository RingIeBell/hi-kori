package com.ringlebell.signkorean.domain

sealed interface LearningScreenState {
    val session: LearningSession

    data class Question(
        override val session: LearningSession,
        val cardId: SignCardId,
    ) : LearningScreenState {
        init {
            require(!session.isCompleted && session.cardIds.getOrNull(session.currentIndex) == cardId)
        }
    }

    data class WordGuide(
        override val session: LearningSession,
        val cardId: SignCardId,
    ) : LearningScreenState {
        init {
            require(!session.isCompleted && session.cardIds.getOrNull(session.currentIndex) == cardId)
        }
    }

    data class Complete(override val session: LearningSession) : LearningScreenState {
        init { require(session.isCompleted) }
    }
}

sealed interface LearningAction {
    data class Known(val answeredAtEpochMillis: Long) : LearningAction
    data class NotSure(val answeredAtEpochMillis: Long) : LearningAction
    data object Next : LearningAction
    data object CloseGuide : LearningAction
}

data class LearningReduction(
    val state: LearningScreenState,
    val response: LearningResponse? = null,
)

/** Pure learning-flow reducer. UI and persistence adapters translate events around this boundary. */
object LearningReducer {
    fun reduce(state: LearningScreenState, action: LearningAction): LearningReduction = when (state) {
        is LearningScreenState.Question -> reduceQuestion(state, action)
        is LearningScreenState.WordGuide -> reduceGuide(state, action)
        is LearningScreenState.Complete -> LearningReduction(state)
    }

    private fun reduceQuestion(
        state: LearningScreenState.Question,
        action: LearningAction,
    ): LearningReduction = when (action) {
        is LearningAction.Known -> LearningReduction(
            advance(state.session),
            LearningResponse(state.cardId, LearningChoice.KNOWN, action.answeredAtEpochMillis),
        )
        is LearningAction.NotSure -> LearningReduction(
            LearningScreenState.WordGuide(state.session.copy(guideDismissed = false), state.cardId),
            LearningResponse(state.cardId, LearningChoice.NOT_SURE, action.answeredAtEpochMillis),
        )
        LearningAction.Next, LearningAction.CloseGuide -> LearningReduction(state)
    }

    private fun reduceGuide(
        state: LearningScreenState.WordGuide,
        action: LearningAction,
    ): LearningReduction = when (action) {
        LearningAction.Next -> LearningReduction(advance(state.session))
        LearningAction.CloseGuide -> LearningReduction(
            LearningScreenState.Question(state.session.copy(guideDismissed = true), state.cardId),
        )
        is LearningAction.Known, is LearningAction.NotSure -> LearningReduction(state)
    }

    private fun advance(session: LearningSession): LearningScreenState {
        val nextIndex = session.currentIndex + 1
        if (nextIndex == session.cardIds.size) {
            return LearningScreenState.Complete(
                session.copy(currentIndex = nextIndex, isCompleted = true, guideDismissed = false),
            )
        }
        val nextSession = session.copy(currentIndex = nextIndex, guideDismissed = false)
        return LearningScreenState.Question(nextSession, nextSession.cardIds[nextIndex])
    }
}
