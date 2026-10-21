package com.ringlebell.signkorean.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LearningStorageDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("SELECT * FROM favorites ORDER BY addedAtEpochMillis DESC, cardId ASC")
    suspend fun getFavorites(): List<FavoriteEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSession(session: LearningSessionEntity)

    @Query("SELECT * FROM learning_sessions WHERE sessionId = :sessionId")
    suspend fun getSession(sessionId: String): LearningSessionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSessionCard(card: SessionCardEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertResponse(response: CardResponseEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun installPack(pack: InstalledPackEntity)

    @Query("SELECT * FROM installed_packs ORDER BY installedAtEpochMillis, packId")
    suspend fun getInstalledPacks(): List<InstalledPackEntity>
}
