package com.ringlebell.signkorean.di

import android.content.Context
import androidx.room.Room
import com.ringlebell.signkorean.data.catalog.AndroidCatalogTextReader
import com.ringlebell.signkorean.data.catalog.AssetWordCatalog
import com.ringlebell.signkorean.data.audio.AndroidPronunciationPlayer
import com.ringlebell.signkorean.data.feedback.AndroidAnswerFeedbackPlayer
import com.ringlebell.signkorean.data.feedback.AndroidSystemMotionPreference
import com.ringlebell.signkorean.data.catalog.CatalogTextReader
import com.ringlebell.signkorean.data.local.LearningStorageDao
import com.ringlebell.signkorean.data.local.RoomFavoriteStore
import com.ringlebell.signkorean.data.local.RoomLearningProgressStore
import com.ringlebell.signkorean.data.local.RoomPackStore
import com.ringlebell.signkorean.data.local.RoomIssueReportStore
import com.ringlebell.signkorean.data.local.RoomCollectedSignStore
import com.ringlebell.signkorean.data.local.SignKoreanDatabase
import com.ringlebell.signkorean.data.settings.DataStoreSettingsStore
import com.ringlebell.signkorean.domain.port.FavoriteStore
import com.ringlebell.signkorean.domain.port.LearningProgressStore
import com.ringlebell.signkorean.domain.port.PackStore
import com.ringlebell.signkorean.domain.port.IssueReportStore
import com.ringlebell.signkorean.domain.port.PronunciationPlayer
import com.ringlebell.signkorean.domain.port.AnswerFeedbackPlayer
import com.ringlebell.signkorean.domain.port.SystemMotionPreference
import com.ringlebell.signkorean.domain.port.SettingsStore
import com.ringlebell.signkorean.domain.port.WordCatalog
import com.ringlebell.signkorean.domain.port.CollectedSignStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class StoreBindingsModule {
    @Binds @Singleton abstract fun bindFavoriteStore(implementation: RoomFavoriteStore): FavoriteStore
    @Binds @Singleton abstract fun bindLearningProgressStore(implementation: RoomLearningProgressStore): LearningProgressStore
    @Binds @Singleton abstract fun bindPackStore(implementation: RoomPackStore): PackStore
    @Binds @Singleton abstract fun bindIssueReportStore(implementation: RoomIssueReportStore): IssueReportStore
    @Binds @Singleton abstract fun bindCollectedSignStore(implementation: RoomCollectedSignStore): CollectedSignStore
    @Binds @Singleton abstract fun bindSettingsStore(implementation: DataStoreSettingsStore): SettingsStore
    @Binds @Singleton abstract fun bindPronunciationPlayer(implementation: AndroidPronunciationPlayer): PronunciationPlayer
    @Binds @Singleton abstract fun bindAnswerFeedbackPlayer(implementation: AndroidAnswerFeedbackPlayer): AnswerFeedbackPlayer
    @Binds @Singleton abstract fun bindSystemMotionPreference(implementation: AndroidSystemMotionPreference): SystemMotionPreference
    @Binds @Singleton abstract fun bindWordCatalog(implementation: AssetWordCatalog): WordCatalog
    @Binds @Singleton abstract fun bindCatalogTextReader(implementation: AndroidCatalogTextReader): CatalogTextReader
}

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SignKoreanDatabase =
        Room.databaseBuilder(context, SignKoreanDatabase::class.java, "sign-korean.db")
            .addMigrations(SignKoreanDatabase.MIGRATION_1_2, SignKoreanDatabase.MIGRATION_2_3)
            .addMigrations(SignKoreanDatabase.MIGRATION_3_4)
            .build()

    @Provides
    @Singleton
    fun provideLearningStorageDao(database: SignKoreanDatabase): LearningStorageDao = database.learningStorageDao()
}
