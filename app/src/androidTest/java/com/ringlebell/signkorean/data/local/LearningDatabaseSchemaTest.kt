package com.ringlebell.signkorean.data.local

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LearningDatabaseSchemaTest {
    private lateinit var database: SignKoreanDatabase

    @Before
    fun createInMemoryDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, SignKoreanDatabase::class.java).build()
    }

    @After
    fun closeDatabase() {
        if (::database.isInitialized) database.close()
    }

    @Test
    fun schemaCreatesAllLearningTablesAndIndexes() = runBlocking {
        val sqlite = database.openHelper.readableDatabase
        val expectedTables = setOf("favorites", "learning_sessions", "session_cards", "card_responses", "installed_packs")
        val actualTables = sqlite.query("SELECT name FROM sqlite_master WHERE type='table'").use { cursor ->
            buildSet { while (cursor.moveToNext()) add(cursor.getString(0)) }
        }
        assertEquals(true, actualTables.containsAll(expectedTables))
        val indexes = sqlite.query("SELECT name FROM sqlite_master WHERE type='index'").use { cursor ->
            buildSet { while (cursor.moveToNext()) add(cursor.getString(0)) }
        }
        assertEquals(true, indexes.contains("index_favorites_addedAtEpochMillis"))
        assertEquals(true, indexes.contains("index_session_cards_sessionId_position"))
        assertEquals(true, indexes.contains("index_installed_packs_installedAtEpochMillis"))
    }

    @Test
    fun favoriteAndSessionCardPrimaryKeysRejectDuplicates() = runBlocking {
        val dao = database.learningStorageDao()
        dao.insertFavorite(FavoriteEntity(cardId = "vocab-01", addedAtEpochMillis = 100))
        val duplicateFavorite = runCatching { dao.insertFavorite(FavoriteEntity(cardId = "vocab-01", addedAtEpochMillis = 200)) }.exceptionOrNull()
        assertNotNull(duplicateFavorite)
        assertEquals(true, duplicateFavorite is SQLiteConstraintException)

        dao.insertSession(LearningSessionEntity(sessionId = "session-1", currentIndex = 0, isCompleted = false, startedAtEpochMillis = 100))
        dao.insertSessionCard(SessionCardEntity(sessionId = "session-1", cardId = "vocab-01", position = 0))
        val duplicateCard = runCatching { dao.insertSessionCard(SessionCardEntity(sessionId = "session-1", cardId = "vocab-01", position = 1)) }.exceptionOrNull()
        assertNotNull(duplicateCard)
        assertEquals(true, duplicateCard is SQLiteConstraintException)
    }
}
