package com.ringlebell.signkorean.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SignKoreanDatabaseMigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        SignKoreanDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory(),
    )

    @Test
    fun upgradesVersionOneToThreeAndAddsGuideDismissalDefault() {
        helper.createDatabase(DATABASE_NAME, 1).apply {
            execSQL("INSERT INTO learning_sessions (sessionId, currentIndex, isCompleted, startedAtEpochMillis, updatedAtEpochMillis) VALUES ('session-v1', 2, 0, 100, 120)")
            execSQL("INSERT INTO installed_packs (packId, version, installedAtEpochMillis) VALUES ('museum', '1.0', 110)")
            close()
        }

        val migrated = helper.runMigrationsAndValidate(
            DATABASE_NAME,
            3,
            true,
            SignKoreanDatabase.MIGRATION_1_2,
            SignKoreanDatabase.MIGRATION_2_3,
        )
        migrated.query("SELECT sessionId, currentIndex, guideDismissed FROM learning_sessions").use { cursor ->
            assertEquals(1, cursor.count)
            assertEquals(true, cursor.moveToFirst())
            assertEquals("session-v1", cursor.getString(0))
            assertEquals(2, cursor.getInt(1))
            assertEquals(0, cursor.getInt(2))
        }
        migrated.query("SELECT packId, version FROM installed_packs").use { cursor ->
            assertEquals(1, cursor.count)
            assertEquals(true, cursor.moveToFirst())
            assertEquals("museum", cursor.getString(0))
            assertEquals("1.0", cursor.getString(1))
        }
        migrated.close()
    }

    private companion object {
        const val DATABASE_NAME = "sign-korean-migration-test"
    }
}
