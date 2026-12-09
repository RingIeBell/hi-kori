package com.ringlebell.signkorean.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class LearningReducerTest {
    private val first = SignCardId.from("first")
    private val second = SignCardId.from("second")
    private val session = LearningSession(SessionId.from("session-1"), listOf(first, second))

    @Test
    fun knownAnswerAdvancesWithoutOpeningGuide() {
        val reduction = LearningReducer.reduce(
            LearningScreenState.Question(session, first),
            LearningAction.Known(answeredAtEpochMillis = 10),
        )

        assertEquals(LearningScreenState.Question(session.copy(currentIndex = 1), second), reduction.state)
        assertEquals(LearningResponse(first, LearningChoice.KNOWN, 10), reduction.response)
    }

    @Test
    fun notSureRevealsGuideForSameCardAndDoesNotAdvanceUntilNext() {
        val question = LearningScreenState.Question(session, first)
        val guide = LearningReducer.reduce(question, LearningAction.NotSure(answeredAtEpochMillis = 11))

        assertEquals(LearningScreenState.WordGuide(session, first), guide.state)
        assertEquals(LearningResponse(first, LearningChoice.NOT_SURE, 11), guide.response)
        val next = LearningReducer.reduce(guide.state, LearningAction.Next)
        assertEquals(LearningScreenState.Question(session.copy(currentIndex = 1), second), next.state)
        assertEquals(null, next.response)
    }

    @Test
    fun duplicateAnswerWhileGuideIsOpenIsIgnored() {
        val guide = LearningScreenState.WordGuide(session, first)
        assertEquals(LearningReduction(guide), LearningReducer.reduce(guide, LearningAction.NotSure(12)))
        assertEquals(LearningReduction(guide), LearningReducer.reduce(guide, LearningAction.Known(12)))
    }

    @Test
    fun lastCardMovesToCompleteAndFurtherActionsAreIgnored() {
        val lastSession = session.copy(currentIndex = 1)
        val question = LearningScreenState.Question(lastSession, second)
        val complete = LearningReducer.reduce(question, LearningAction.Known(13))

        assertEquals(
            LearningScreenState.Complete(lastSession.copy(currentIndex = 2, isCompleted = true)),
            complete.state,
        )
        assertEquals(LearningReduction(complete.state), LearningReducer.reduce(complete.state, LearningAction.Known(14)))
    }

    @Test
    fun closingGuideReturnsToSameQuestionWithoutSecondResponse() {
        val guide = LearningScreenState.WordGuide(session, first)
        val closed = LearningReducer.reduce(guide, LearningAction.CloseGuide)

        assertEquals(LearningScreenState.Question(session.copy(guideDismissed = true), first), closed.state)
        assertEquals(null, closed.response)
    }
}
