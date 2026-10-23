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
            dao.discardActiveSessions()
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
                guideDismissed = session.guideDismissed,
            ) == 1,
        ) { "Cannot update progress for a session that has not been started." }
    }

    override suspend fun getSession(sessionId: SessionId): LearningSession? {
        val entity = dao.getSession(sessionId.value) ?: return null
        val cardIds = dao.getSessionCards(sessionId.value).map { SignCardId.from(it.cardId) }
        return entity.toDomain(cardIds)
    }

    override suspend fun getLatestActiveSession(): LearningSession? {
        val entity = dao.getLatestActiveSession() ?: return null
        val cardIds = dao.getSessionCards(entity.sessionId).map { SignCardId.from(it.cardId) }
        return entity.toDomain(cardIds)
    }

    override suspend fun saveTransition(
        session: LearningSession,
        response: LearningResponse,
        updatedAtEpochMillis: Long,
    ) {
        require(updatedAtEpochMillis >= 0) { "Session update time must not be negative." }
        require(response.cardId in session.cardIds) { "Response card must belong to the session." }
        database.withTransaction {
            check(
                dao.updateSessionProgress(
                    sessionId = session.id.value,
                    currentIndex = session.currentIndex,
                    isCompleted = session.isCompleted,
                    updatedAtEpochMillis = updatedAtEpochMillis,
                    guideDismissed = session.guideDismissed,
                ) == 1,
            ) { "Cannot update progress for a session that has not been started." }
            dao.upsertResponse(
                CardResponseEntity(
                    sessionId = session.id.value,
                    cardId = response.cardId.value,
                    response = response.choice.name,
                    answeredAtEpochMillis = response.answeredAtEpochMillis,
                ),
            )
        }
    }

    private fun LearningSessionEntity.toDomain(cardIds: List<SignCardId>) = LearningSession(
        id = SessionId.from(sessionId),
        cardIds = cardIds,
        currentIndex = currentIndex,
        isCompleted = isCompleted,
        guideDismissed = guideDismissed,
    )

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
        guideDismissed = guideDismissed,
    )
}
