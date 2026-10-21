package com.ringlebell.signkorean.di

import com.ringlebell.signkorean.domain.port.FavoriteStore
import com.ringlebell.signkorean.domain.port.WordCatalog
import com.ringlebell.signkorean.domain.usecase.AddFavorite
import com.ringlebell.signkorean.domain.usecase.ListFavorites
import com.ringlebell.signkorean.domain.usecase.LoadCatalog
import com.ringlebell.signkorean.domain.usecase.RemoveFavorite
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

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
}
