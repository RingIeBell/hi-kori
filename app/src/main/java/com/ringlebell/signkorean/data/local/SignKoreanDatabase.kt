package com.ringlebell.signkorean.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FavoriteEntity::class,
        LearningSessionEntity::class,
        SessionCardEntity::class,
        CardResponseEntity::class,
        InstalledPackEntity::class,
        IssueReportEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
abstract class SignKoreanDatabase : RoomDatabase() {
    abstract fun learningStorageDao(): LearningStorageDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `issue_reports` (" +
                        "`reportId` TEXT NOT NULL, `category` TEXT NOT NULL, `cardId` TEXT, `details` TEXT NOT NULL, " +
                        "`createdAtEpochMillis` INTEGER NOT NULL, `status` TEXT NOT NULL, PRIMARY KEY(`reportId`))",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_issue_reports_createdAtEpochMillis` ON `issue_reports` (`createdAtEpochMillis`)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `learning_sessions` ADD COLUMN `guideDismissed` INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}
