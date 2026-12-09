package com.ringlebell.signkorean.domain.usecase

import com.ringlebell.signkorean.domain.ContentPack
import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.LearningAction
import com.ringlebell.signkorean.domain.LearningChoice
import com.ringlebell.signkorean.domain.LearningResponse
import com.ringlebell.signkorean.domain.LearningScreenState
import com.ringlebell.signkorean.domain.LearningSession
import com.ringlebell.signkorean.domain.LearningRegion
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.LocalizedMeaning
import com.ringlebell.signkorean.domain.SessionId
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.catalog.CatalogCard
import com.ringlebell.signkorean.domain.catalog.CatalogImage
import com.ringlebell.signkorean.domain.catalog.CatalogManifest
import com.ringlebell.signkorean.domain.catalog.CatalogPack
import com.ringlebell.signkorean.domain.catalog.SourceAttribution
import com.ringlebell.signkorean.domain.port.LearningProgressStore
import com.ringlebell.signkorean.domain.port.PackStore
import com.ringlebell.signkorean.domain.port.WordCatalog
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningSessionUseCasesTest {
    @Test
    fun startsTheEntireEditorialDeckInOrderAndPersistsIt() = runBlocking {
        val fixture = Fixture()

        val started = fixture.start()

        assertEquals(80, started.session.cardIds.size)
        assertEquals(fixture.ids, started.session.cardIds)
        assertEquals(0, started.session.currentIndex)
        assertEquals(started.session, fixture.progress.latest)
        assertEquals(1_000L, fixture.progress.startedAt)
    }

    @Test
    fun startsEachSessionUsingTheInjectedDeckShuffler() = runBlocking {
        val fixture = Fixture(LearningDeckShuffler { it.reversed() })

        val started = fixture.start()

        assertEquals(fixture.ids.reversed(), started.session.cardIds)
        assertEquals(fixture.ids.reversed().first(), started.cardId)
    }

    @Test
    fun regionalDeckIncludesItsCardsAndSharedCardsOnly() = runBlocking {
        val fixture = Fixture()

        val started = fixture.start(LearningRegion.BUSAN)

        assertEquals(listOf(fixture.ids[1], fixture.ids[2]), started.session.cardIds)
        assertEquals(started.session, fixture.progress.latest)
    }

    @Test
    fun loadsOnlyCurrentCardAndReturnsTheIdentityOfTheNextCard() = runBlocking {
        val fixture = Fixture()
        val question = fixture.start()
        val loader = LoadLearningCard(
            catalog = object : WordCatalog {
                override fun load() = fixture.manifest
            },
            progressStore = fixture.progress,
        )

        val content = loader(question.session.id)

        assertEquals(question.cardId, content?.card?.id)
        assertEquals("단어1", content?.card?.koreanText)
        assertEquals(fixture.ids[1], content?.nextCardId)
        assertEquals(80, content?.session?.cardIds?.size)
    }

    @Test
    fun notSureIsRestoredAsGuideAfterAppRestartThenNextCardResumes() = runBlocking {
        val fixture = Fixture()
        val question = fixture.start()

        val guide = fixture.apply(question, LearningAction.NotSure(1_001))
        val resumedGuide = fixture.resume()
        val resumedBySessionId = fixture.resume(question.session.id)
        assertTrue(guide.state is LearningScreenState.WordGuide)
        assertEquals(guide.state, resumedGuide)
        assertEquals(guide.state, resumedBySessionId)
        assertEquals(LearningChoice.NOT_SURE, fixture.progress.responses.single().choice)

        val next = fixture.apply(guide.state, LearningAction.Next)
        assertTrue(next.state is LearningScreenState.Question)
        assertEquals(1, next.state.session.currentIndex)
        assertEquals(next.state, fixture.resume())
    }

    @Test
    fun dismissedGuideRestoresAsTheQuestionInsteadOfOpeningAgain() = runBlocking {
        val fixture = Fixture()
        val question = fixture.start()
        val guide = fixture.apply(question, LearningAction.NotSure(1_001)).state
        val dismissed = fixture.apply(guide, LearningAction.CloseGuide)

        assertTrue(dismissed.state is LearningScreenState.Question)
        assertEquals(dismissed.state, fixture.resume())
    }

    @Test
    fun knownAdvancesWithoutOpeningGuideAndRepeatedStaleResponseIsIgnored() = runBlocking {
        val fixture = Fixture()
        val question = fixture.start()

        val first = fixture.apply(question, LearningAction.Known(1_001))
        val repeated = fixture.apply(question, LearningAction.Known(1_002))

        assertTrue(first.state is LearningScreenState.Question)
        assertEquals(1, first.state.session.currentIndex)
        assertEquals(first.state, repeated.state)
        assertEquals(1, fixture.progress.responses.size)
        assertEquals(LearningChoice.KNOWN, fixture.progress.responses.single().choice)
    }

    @Test
    fun repeatedNextActionFromTheSameGuideCannotSkipAQuestion() = runBlocking {
        val fixture = Fixture()
        val question = fixture.start()
        val guide = fixture.apply(question, LearningAction.NotSure(1_001)).state

        val firstNext = fixture.apply(guide, LearningAction.Next)
        val repeatedNext = fixture.apply(guide, LearningAction.Next)

        assertTrue(firstNext.state is LearningScreenState.Question)
        assertEquals(1, firstNext.state.session.currentIndex)
        assertEquals(firstNext.state, repeatedNext.state)
        assertEquals(LearningChoice.NOT_SURE, fixture.progress.responses.single().choice)
        assertEquals(1, fixture.progress.responses.size)
    }

    @Test
    fun fullEightyCardRoundCompletesExactlyOnceAndHasNoActiveResume() = runBlocking {
        val fixture = Fixture()
        var state: LearningScreenState = fixture.start()
        var timestamp = 2_000L

        while (state is LearningScreenState.Question) {
            val guide = fixture.apply(state, LearningAction.NotSure(timestamp++))
            state = fixture.apply(guide.state, LearningAction.Next).state
        }

        assertTrue(state is LearningScreenState.Complete)
        assertEquals(80, fixture.progress.responses.size)
        assertEquals(80, fixture.progress.responses.map { it.cardId }.distinct().size)
        assertNull(fixture.resume())
    }

    @Test
    fun completedSessionSummaryCountsKnownAndNotSureAnswers() = runBlocking {
        val fixture = Fixture()
        val started = fixture.start()
        assertNull(fixture.summary(started.session.id))
        var state: LearningScreenState = started
        var timestamp = 2_000L
        var first = true
        while (state is LearningScreenState.Question) {
            val action = if (first) LearningAction.NotSure(timestamp++) else LearningAction.Known(timestamp++)
            val response = fixture.apply(state, action)
            first = false
            state = if (response.state is LearningScreenState.WordGuide) {
                fixture.apply(response.state, LearningAction.Next).state
            } else response.state
        }

        val summary = requireNotNull(fixture.summary((state as LearningScreenState.Complete).session.id))

        assertEquals(80, summary.totalCount)
        assertEquals(79, summary.knownCount)
        assertEquals(1, summary.notSureCount)
    }

    private class Fixture(
        deckShuffler: LearningDeckShuffler = LearningDeckShuffler { it },
    ) {
        val ids = (1..80).map { SignCardId.from("word-${it.toString().padStart(3, '0')}") }
        val manifest = CatalogManifest(
            schemaVersion = 1,
            defaultLocale = LocaleTag.from("en"),
            cards = ids.mapIndexed { index, id ->
                CatalogCard(
                    id = id,
                    order = index,
                    koreanText = "단어${index + 1}",
                    romanizedPronunciation = "daneo-${index + 1}",
                    meanings = mapOf(
                        LocaleTag.from("en") to LocalizedMeaning(LocaleTag.from("en"), "Word ${index + 1}", "A sample word."),
                        LocaleTag.from("ja") to LocalizedMeaning(LocaleTag.from("ja"), "単語${index + 1}", "単語の説明です。"),
                    ),
                    image = CatalogImage("images/word-${index + 1}.jpg", "Korean word sign"),
                    source = SourceAttribution("Author", "https://example.org/image", "CC0"),
                    regions = if (index == 0) setOf("seoul") else if (index == 2) setOf("busan") else emptySet(),
                    isShared = index == 1,
                )
            },
            packs = listOf(CatalogPack(ContentPackId.from("core"), "1", ids)),
        )
        val progress = FakeProgressStore()
        private val startSession = StartLearningSession(
            catalog = object : WordCatalog {
                override fun load() = manifest
            },
            packStore = FakePackStore(),
            progressStore = progress,
            sessionIdFactory = SessionIdFactory { SessionId.from("session-1") },
            clock = EpochClock { 1_000L },
            deckShuffler = deckShuffler,
        )
        private val resumeSession = ResumeLearningSession(progress)
        private val applyAction = ApplyLearningAction(progress, EpochClock { 1_500L })

        suspend fun start(region: LearningRegion? = null) = startSession(region)
        suspend fun resume(sessionId: SessionId? = null) = resumeSession(sessionId)
        suspend fun apply(state: LearningScreenState, action: LearningAction) = applyAction(state, action)
        suspend fun summary(id: SessionId) = LoadLearningSummary(progress)(id)
    }

    private class FakePackStore : PackStore {
        override suspend fun install(pack: ContentPack, installedAtEpochMillis: Long) = Unit
        override suspend fun remove(packId: ContentPackId) = Unit
        override suspend fun installedPackVersions(): Map<ContentPackId, String> = emptyMap()
    }

    private class FakeProgressStore : LearningProgressStore {
        var latest: LearningSession? = null
        var startedAt: Long? = null
        val responses = mutableListOf<LearningResponse>()

        override suspend fun startSession(session: LearningSession, startedAtEpochMillis: Long) {
            latest = session
            startedAt = startedAtEpochMillis
            responses.clear()
        }

        override suspend fun saveProgress(session: LearningSession, updatedAtEpochMillis: Long) {
            latest = session
        }

        override suspend fun getSession(sessionId: SessionId): LearningSession? = latest?.takeIf { it.id == sessionId }

        override suspend fun getLatestActiveSession(): LearningSession? = latest?.takeUnless { it.isCompleted }

        override suspend fun recordResponse(sessionId: SessionId, response: LearningResponse) {
            responses.removeAll { it.cardId == response.cardId }
            responses += response
        }

        override suspend fun saveTransition(session: LearningSession, response: LearningResponse, updatedAtEpochMillis: Long) {
            latest = session
            recordResponse(session.id, response)
        }

        override suspend fun getResponses(sessionId: SessionId): List<LearningResponse> = responses.toList()
    }
}
