package com.ringlebell.signkorean.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ringlebell.signkorean.domain.ContentPack
import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.Favorite
import com.ringlebell.signkorean.domain.LearningChoice
import com.ringlebell.signkorean.domain.LearningResponse
import com.ringlebell.signkorean.domain.LearningSession
import com.ringlebell.signkorean.domain.SessionId
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.IssueCategory
import com.ringlebell.signkorean.domain.IssueReport
import com.ringlebell.signkorean.domain.IssueReportId
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomRepositoryAdapterTest {
    private lateinit var database: SignKoreanDatabase
    private lateinit var favoriteStore: RoomFavoriteStore
    private lateinit var progressStore: RoomLearningProgressStore
    private lateinit var packStore: RoomPackStore

    @Before
    fun createAdapters() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, SignKoreanDatabase::class.java).build()
        favoriteStore = RoomFavoriteStore(database.learningStorageDao())
        progressStore = RoomLearningProgressStore(database)
        packStore = RoomPackStore(database.learningStorageDao())
    }

    @After
    fun closeDatabase() = database.close()

    @Test
    fun favoriteStoreRoundTripsDomainValues() = runBlocking {
        val favorite = Favorite(SignCardId.from("vocab-01"), addedAtEpochMillis = 100)
        favoriteStore.setFavorite(favorite)
        assertEquals(listOf(favorite), favoriteStore.getFavorites())
        favoriteStore.removeFavorite(favorite.cardId)
        assertEquals(emptyList<Favorite>(), favoriteStore.getFavorites())
    }

    @Test
    fun progressStorePersistsSessionOrderAndResponse() = runBlocking {
        val sessionId = SessionId.from("session-1")
        val cardId = SignCardId.from("vocab-01")
        val secondCardId = SignCardId.from("vocab-02")
        val session = LearningSession(sessionId, listOf(cardId, secondCardId))
        progressStore.startSession(session, startedAtEpochMillis = 100)
        assertEquals(session, progressStore.getSession(sessionId))

        val updatedSession = session.copy(currentIndex = 1)
        progressStore.saveProgress(updatedSession, updatedAtEpochMillis = 120)
        assertEquals(updatedSession, progressStore.getSession(sessionId))
        val savedSession = database.learningStorageDao().getSession(sessionId.value)
        assertEquals(100L, savedSession?.startedAtEpochMillis)
        assertEquals(120L, savedSession?.updatedAtEpochMillis)

        val response = LearningResponse(cardId, LearningChoice.NOT_SURE, answeredAtEpochMillis = 110)
        progressStore.recordResponse(sessionId, response)
        assertEquals(listOf(response), progressStore.getResponses(sessionId))
    }

    @Test
    fun startingFreshSessionReplacesThePreviousActiveSession() = runBlocking {
        val firstId = SessionId.from("session-old")
        val secondId = SessionId.from("session-new")
        progressStore.startSession(LearningSession(firstId, listOf(SignCardId.from("word-old"))), 100)
        progressStore.startSession(LearningSession(secondId, listOf(SignCardId.from("word-new"))), 101)

        assertNull(progressStore.getSession(firstId))
        assertEquals(secondId, progressStore.getLatestActiveSession()?.id)
    }

    @Test
    fun progressStorePersistsDismissedGuideAcrossRestoration() = runBlocking {
        val cardId = SignCardId.from("guide-word")
        val sessionId = SessionId.from("guide-session")
        progressStore.startSession(LearningSession(sessionId, listOf(cardId, SignCardId.from("next-word"))), 100)
        val dismissed = LearningSession(sessionId, listOf(cardId, SignCardId.from("next-word")), guideDismissed = true)
        progressStore.saveProgress(dismissed, 120)

        assertEquals(dismissed, progressStore.getSession(sessionId))
    }

    @Test
    fun progressStoreAtomicallySavesResponseAndFindsOnlyActiveSessions() = runBlocking {
        val sessionId = SessionId.from("session-active")
        val firstCardId = SignCardId.from("vocab-01")
        val secondCardId = SignCardId.from("vocab-02")
        val session = LearningSession(sessionId, listOf(firstCardId, secondCardId))
        progressStore.startSession(session, startedAtEpochMillis = 100)
        val response = LearningResponse(firstCardId, LearningChoice.KNOWN, answeredAtEpochMillis = 110)
        val advanced = session.copy(currentIndex = 1)

        progressStore.saveTransition(advanced, response, updatedAtEpochMillis = 120)

        assertEquals(advanced, progressStore.getLatestActiveSession())
        assertEquals(listOf(response), progressStore.getResponses(sessionId))

        val completed = advanced.copy(currentIndex = 2, isCompleted = true)
        progressStore.saveProgress(completed, updatedAtEpochMillis = 130)
        assertNull(progressStore.getLatestActiveSession())
    }

    @Test
    fun packStorePersistsInstalledVersionAndRemoval() = runBlocking {
        val packId = ContentPackId.from("core")
        packStore.install(ContentPack(packId, "1", listOf(SignCardId.from("vocab-01"))), installedAtEpochMillis = 100)
        packStore.install(ContentPack(packId, "2", listOf(SignCardId.from("vocab-01"))), installedAtEpochMillis = 200)
        assertEquals(mapOf(packId to "2"), packStore.installedPackVersions())
        assertEquals(1, database.learningStorageDao().getInstalledPacks().size)
        packStore.remove(packId)
        assertEquals(emptyMap<ContentPackId, String>(), packStore.installedPackVersions())
    }

    @Test
    fun issueReportQueuePersistsPendingReportWithoutAnyAttachmentOrLocationPayload() = runBlocking {
        val reportStore = RoomIssueReportStore(database.learningStorageDao())
        val report = IssueReport(
            id = IssueReportId.from("report-one"),
            category = IssueCategory.IMAGE_OR_SOURCE,
            cardId = SignCardId.from("vocab-01"),
            details = "The sign is hard to read.",
            createdAtEpochMillis = 200,
        )
        reportStore.enqueue(report)
        assertEquals(listOf(report), reportStore.getPending())
        assertEquals(1, database.learningStorageDao().getPendingIssueReports().size)
    }
}
