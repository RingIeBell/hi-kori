package com.ringlebell.signkorean.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteEntity::class,
        LearningSessionEntity::class,
        SessionCardEntity::class,
        CardResponseEntity::class,
        InstalledPackEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class SignKoreanDatabase : RoomDatabase() {
    abstract fun learningStorageDao(): LearningStorageDao
}
