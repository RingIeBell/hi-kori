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
        helper.createDatabase(DATABASE_NAME, 1).close()

        val migrated = helper.runMigrationsAndValidate(
            DATABASE_NAME,
            3,
            true,
            SignKoreanDatabase.MIGRATION_1_2,
            SignKoreanDatabase.MIGRATION_2_3,
        )
        migrated.query("SELECT guideDismissed FROM learning_sessions LIMIT 1").use { cursor ->
            assertEquals(0, cursor.count)
        }
        migrated.close()
    }

    private companion object {
        const val DATABASE_NAME = "sign-korean-migration-test"
    }
}
