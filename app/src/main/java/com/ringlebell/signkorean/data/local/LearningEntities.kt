package com.ringlebell.signkorean.data.local

import androidx.room.Entity
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "favorites",
    indices = [Index(value = ["addedAtEpochMillis"])],
)
data class FavoriteEntity(
    @PrimaryKey val cardId: String,
    val addedAtEpochMillis: Long,
)

@Entity(tableName = "learning_sessions")
data class LearningSessionEntity(
    @PrimaryKey val sessionId: String,
    val currentIndex: Int,
    val isCompleted: Boolean,
    val startedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long = startedAtEpochMillis,
    @ColumnInfo(defaultValue = "0") val guideDismissed: Boolean = false,
)

@Entity(
    tableName = "session_cards",
    primaryKeys = ["sessionId", "cardId"],
    indices = [Index(value = ["sessionId", "position"], unique = true)],
    foreignKeys = [
        ForeignKey(
            entity = LearningSessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class SessionCardEntity(
    val sessionId: String,
    val cardId: String,
    val position: Int,
)

@Entity(
    tableName = "card_responses",
    primaryKeys = ["sessionId", "cardId"],
    foreignKeys = [
        ForeignKey(
            entity = SessionCardEntity::class,
            parentColumns = ["sessionId", "cardId"],
            childColumns = ["sessionId", "cardId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class CardResponseEntity(
    val sessionId: String,
    val cardId: String,
    val response: String,
    val answeredAtEpochMillis: Long,
)

@Entity(
    tableName = "installed_packs",
    indices = [Index(value = ["installedAtEpochMillis"])],
)
data class InstalledPackEntity(
    @PrimaryKey val packId: String,
    val version: String,
    val installedAtEpochMillis: Long,
)

@Entity(tableName = "issue_reports", indices = [Index(value = ["createdAtEpochMillis"])])
data class IssueReportEntity(
    @PrimaryKey val reportId: String,
    val category: String,
    val cardId: String?,
    val details: String,
    val createdAtEpochMillis: Long,
    val status: String,
)

@Entity(tableName = "collected_signs", indices = [Index(value = ["collectedAtEpochMillis"])])
data class CollectedSignEntity(
    @PrimaryKey val id: String,
    val imagePath: String,
    val koreanText: String,
    val note: String,
    val collectedAtEpochMillis: Long,
)
