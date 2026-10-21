package com.ringlebell.signkorean.data.local

import androidx.room.withTransaction
import com.ringlebell.signkorean.domain.LearningChoice
import com.ringlebell.signkorean.domain.LearningResponse
import com.ringlebell.signkorean.domain.LearningSession
import com.ringlebell.signkorean.domain.SessionId
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.port.LearningProgressStore
import javax.inject.Inject

class RoomLearningProgressStore @Inject constructor(
    private val database: SignKoreanDatabase,
) : LearningProgressStore {
    private val dao get() = database.learningStorageDao()

    override suspend fun startSession(session: LearningSession, startedAtEpochMillis: Long) {
        require(startedAtEpochMillis >= 0) { "Session start time must not be negative." }
        database.withTransaction {
            dao.insertSession(session.toEntity(startedAtEpochMillis))
            dao.insertSessionCards(session.cardIds.mapIndexed { index, cardId ->
                SessionCardEntity(session.id.value, cardId.value, index)
            })
        }
    }

    override suspend fun saveProgress(session: LearningSession, updatedAtEpochMillis: Long) {
        require(updatedAtEpochMillis >= 0) { "Session update time must not be negative." }
        check(
            dao.updateSessionProgress(
                sessionId = session.id.value,
                currentIndex = session.currentIndex,
                isCompleted = session.isCompleted,
                updatedAtEpochMillis = updatedAtEpochMillis,
            ) == 1,
        ) { "Cannot update progress for a session that has not been started." }
    }

    override suspend fun getSession(sessionId: SessionId): LearningSession? {
        val entity = dao.getSession(sessionId.value) ?: return null
        val cardIds = dao.getSessionCards(sessionId.value).map { SignCardId.from(it.cardId) }
        return LearningSession(
            id = SessionId.from(entity.sessionId),
            cardIds = cardIds,
            currentIndex = entity.currentIndex,
            isCompleted = entity.isCompleted,
        )
    }

    override suspend fun recordResponse(sessionId: SessionId, response: LearningResponse) {
        dao.upsertResponse(
            CardResponseEntity(
                sessionId = sessionId.value,
                cardId = response.cardId.value,
                response = response.choice.name,
                answeredAtEpochMillis = response.answeredAtEpochMillis,
            ),
        )
    }

    override suspend fun getResponses(sessionId: SessionId): List<LearningResponse> =
        dao.getResponses(sessionId.value).map {
            LearningResponse(SignCardId.from(it.cardId), LearningChoice.valueOf(it.response), it.answeredAtEpochMillis)
        }

    private fun LearningSession.toEntity(timestamp: Long) = LearningSessionEntity(
        sessionId = id.value,
        currentIndex = currentIndex,
        isCompleted = isCompleted,
        startedAtEpochMillis = timestamp,
        updatedAtEpochMillis = timestamp,
    )
}
