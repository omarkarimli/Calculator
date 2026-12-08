package com.omarkarimli.calculator.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.omarkarimli.calculator.data.local.HistoryDao
import com.omarkarimli.calculator.data.local.HistoryDatabase
import com.omarkarimli.calculator.data.preferences.AppCompatLocaleApplier
import com.omarkarimli.calculator.data.preferences.MemoryRepositoryImpl
import com.omarkarimli.calculator.data.preferences.PreferencesRepositoryImpl
import com.omarkarimli.calculator.data.repository.HistoryRepositoryImpl
import com.omarkarimli.calculator.domain.repository.HistoryRepository
import com.omarkarimli.calculator.domain.repository.LocaleApplier
import com.omarkarimli.calculator.domain.repository.MemoryRepository
import com.omarkarimli.calculator.domain.repository.PreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): HistoryDatabase =
        Room.databaseBuilder(context, HistoryDatabase::class.java, HistoryDatabase.NAME).build()

    @Provides
    fun provideHistoryDao(database: HistoryDatabase): HistoryDao = database.historyDao()

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("settings") }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun bindHistoryRepository(impl: HistoryRepositoryImpl): HistoryRepository
    @Binds abstract fun bindMemoryRepository(impl: MemoryRepositoryImpl): MemoryRepository
    @Binds abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
    @Binds abstract fun bindLocaleApplier(impl: AppCompatLocaleApplier): LocaleApplier
}
