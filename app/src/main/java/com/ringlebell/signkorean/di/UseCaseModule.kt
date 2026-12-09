package com.ringlebell.signkorean.di

import com.ringlebell.signkorean.domain.port.FavoriteStore
import com.ringlebell.signkorean.domain.port.CollectedSignStore
import com.ringlebell.signkorean.domain.port.LearningProgressStore
import com.ringlebell.signkorean.domain.port.PackStore
import com.ringlebell.signkorean.domain.port.WordCatalog
import com.ringlebell.signkorean.domain.port.IssueReportStore
import com.ringlebell.signkorean.domain.IssueReportId
import com.ringlebell.signkorean.domain.usecase.IssueReportIdFactory
import com.ringlebell.signkorean.domain.usecase.LearningDeckShuffler
import com.ringlebell.signkorean.domain.usecase.RandomLearningDeckShuffler
import com.ringlebell.signkorean.domain.usecase.SubmitIssueReport
import com.ringlebell.signkorean.domain.usecase.ApplyLearningAction
import com.ringlebell.signkorean.domain.usecase.AddFavorite
import com.ringlebell.signkorean.domain.usecase.EpochClock
import com.ringlebell.signkorean.domain.usecase.ListFavorites
import com.ringlebell.signkorean.domain.usecase.LoadLearningCard
import com.ringlebell.signkorean.domain.usecase.LoadLearningSummary
import com.ringlebell.signkorean.domain.usecase.LoadCatalog
import com.ringlebell.signkorean.domain.usecase.RemoveFavorite
import com.ringlebell.signkorean.domain.usecase.ListCollectedSigns
import com.ringlebell.signkorean.domain.usecase.SaveCollectedSign
import com.ringlebell.signkorean.domain.usecase.RemoveCollectedSign
import com.ringlebell.signkorean.domain.usecase.ResumeLearningSession
import com.ringlebell.signkorean.domain.usecase.SessionIdFactory
import com.ringlebell.signkorean.domain.usecase.StartLearningSession
import com.ringlebell.signkorean.domain.SessionId
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import java.util.UUID

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    @Provides @Singleton
    fun provideLoadCatalog(catalog: WordCatalog): LoadCatalog = LoadCatalog(catalog)

    @Provides @Singleton
    fun provideListFavorites(store: FavoriteStore): ListFavorites = ListFavorites(store)

    @Provides @Singleton
    fun provideAddFavorite(store: FavoriteStore): AddFavorite = AddFavorite(store)

    @Provides @Singleton
    fun provideRemoveFavorite(store: FavoriteStore): RemoveFavorite = RemoveFavorite(store)

    @Provides fun provideListCollectedSigns(store: CollectedSignStore): ListCollectedSigns = ListCollectedSigns(store)
    @Provides fun provideSaveCollectedSign(store: CollectedSignStore): SaveCollectedSign = SaveCollectedSign(store)
    @Provides fun provideRemoveCollectedSign(store: CollectedSignStore): RemoveCollectedSign = RemoveCollectedSign(store)

    @Provides @Singleton
    fun provideEpochClock(): EpochClock = EpochClock(System::currentTimeMillis)

    @Provides @Singleton
    fun provideIssueReportIdFactory(): IssueReportIdFactory = IssueReportIdFactory {
        IssueReportId.from(UUID.randomUUID().toString())
    }

    @Provides @Singleton
    fun provideSubmitIssueReport(store: IssueReportStore, idFactory: IssueReportIdFactory, clock: EpochClock): SubmitIssueReport =
        SubmitIssueReport(store, idFactory, clock)

    @Provides @Singleton
    fun provideSessionIdFactory(): SessionIdFactory = SessionIdFactory { SessionId.from(UUID.randomUUID().toString()) }

    @Provides @Singleton
    fun provideLearningDeckShuffler(): LearningDeckShuffler = RandomLearningDeckShuffler

    @Provides @Singleton
    fun provideStartLearningSession(
        catalog: WordCatalog,
        packStore: PackStore,
        progressStore: LearningProgressStore,
        sessionIdFactory: SessionIdFactory,
        clock: EpochClock,
        deckShuffler: LearningDeckShuffler,
    ): StartLearningSession = StartLearningSession(catalog, packStore, progressStore, sessionIdFactory, clock, deckShuffler)

    @Provides @Singleton
    fun provideResumeLearningSession(progressStore: LearningProgressStore): ResumeLearningSession =
        ResumeLearningSession(progressStore)

    @Provides @Singleton
    fun provideApplyLearningAction(progressStore: LearningProgressStore, clock: EpochClock): ApplyLearningAction =
        ApplyLearningAction(progressStore, clock)

    @Provides @Singleton
    fun provideLoadLearningCard(catalog: WordCatalog, progressStore: LearningProgressStore): LoadLearningCard =
        LoadLearningCard(catalog, progressStore)

    @Provides @Singleton
    fun provideLoadLearningSummary(progressStore: LearningProgressStore): LoadLearningSummary =
        LoadLearningSummary(progressStore)
}
