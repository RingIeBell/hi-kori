package com.ringlebell.signkorean.domain.port

import com.ringlebell.signkorean.domain.LearningResponse
import com.ringlebell.signkorean.domain.LearningSession
import com.ringlebell.signkorean.domain.SessionId

interface LearningProgressStore {
    suspend fun startSession(session: LearningSession, startedAtEpochMillis: Long)
    suspend fun saveProgress(session: LearningSession, updatedAtEpochMillis: Long)
    suspend fun getSession(sessionId: SessionId): LearningSession?
    suspend fun getLatestActiveSession(): LearningSession?
    suspend fun recordResponse(sessionId: SessionId, response: LearningResponse)
    suspend fun saveTransition(session: LearningSession, response: LearningResponse, updatedAtEpochMillis: Long)
    suspend fun getResponses(sessionId: SessionId): List<LearningResponse>
}
