package com.ringlebell.signkorean.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface LearningStorageDao {
    @Query("SELECT * FROM collected_signs ORDER BY collectedAtEpochMillis DESC, id DESC")
    suspend fun getCollectedSigns(): List<CollectedSignEntity>

    @Upsert
    suspend fun upsertCollectedSign(sign: CollectedSignEntity)

    @Query("DELETE FROM collected_signs WHERE id = :id")
    suspend fun removeCollectedSign(id: String)
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Upsert
    suspend fun upsertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE cardId = :cardId")
    suspend fun removeFavorite(cardId: String)

    @Query("SELECT * FROM favorites ORDER BY addedAtEpochMillis DESC, cardId ASC")
    suspend fun getFavorites(): List<FavoriteEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSession(session: LearningSessionEntity)

    @Query("SELECT * FROM learning_sessions WHERE sessionId = :sessionId")
    suspend fun getSession(sessionId: String): LearningSessionEntity?

    @Query("SELECT * FROM learning_sessions WHERE isCompleted = 0 ORDER BY updatedAtEpochMillis DESC, sessionId DESC LIMIT 1")
    suspend fun getLatestActiveSession(): LearningSessionEntity?

    @Query("DELETE FROM learning_sessions WHERE isCompleted = 0")
    suspend fun discardActiveSessions()

    @Query(
        "UPDATE learning_sessions SET currentIndex = :currentIndex, isCompleted = :isCompleted, " +
            "updatedAtEpochMillis = :updatedAtEpochMillis, guideDismissed = :guideDismissed WHERE sessionId = :sessionId",
    )
    suspend fun updateSessionProgress(
        sessionId: String,
        currentIndex: Int,
        isCompleted: Boolean,
        updatedAtEpochMillis: Long,
        guideDismissed: Boolean,
    ): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSessionCard(card: SessionCardEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSessionCards(cards: List<SessionCardEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertResponse(response: CardResponseEntity)

    @Upsert
    suspend fun upsertResponse(response: CardResponseEntity)

    @Query("SELECT * FROM card_responses WHERE sessionId = :sessionId ORDER BY answeredAtEpochMillis, cardId")
    suspend fun getResponses(sessionId: String): List<CardResponseEntity>

    @Upsert
    suspend fun installPack(pack: InstalledPackEntity)

    @Query("SELECT * FROM installed_packs ORDER BY installedAtEpochMillis, packId")
    suspend fun getInstalledPacks(): List<InstalledPackEntity>

    @Query("DELETE FROM installed_packs WHERE packId = :packId")
    suspend fun removeInstalledPack(packId: String)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertIssueReport(report: IssueReportEntity)

    @Query("SELECT * FROM issue_reports WHERE status = 'PENDING' ORDER BY createdAtEpochMillis, reportId")
    suspend fun getPendingIssueReports(): List<IssueReportEntity>

    @Query("SELECT * FROM session_cards WHERE sessionId = :sessionId ORDER BY position")
    suspend fun getSessionCards(sessionId: String): List<SessionCardEntity>
}
