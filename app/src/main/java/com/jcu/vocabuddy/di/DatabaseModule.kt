package com.jcu.vocabuddy.di

import android.content.Context
import androidx.room.Room
import com.jcu.vocabuddy.data.local.VocabuddyDatabase
import com.jcu.vocabuddy.data.local.dao.DailyStatDao
import com.jcu.vocabuddy.data.local.dao.StudySessionDao
import com.jcu.vocabuddy.data.local.dao.TopicDao
import com.jcu.vocabuddy.data.local.dao.WordDao
import com.jcu.vocabuddy.data.local.dao.WordDefinitionCacheDao
import com.jcu.vocabuddy.data.local.dao.WordProgressDao
import com.jcu.vocabuddy.data.local.seed.DatabaseCallback
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        databaseProvider: Provider<VocabuddyDatabase>,
        applicationScope: CoroutineScope
    ): VocabuddyDatabase =
        Room.databaseBuilder(context, VocabuddyDatabase::class.java, VocabuddyDatabase.DATABASE_NAME)
            .addCallback(DatabaseCallback(applicationScope, databaseProvider))
            // TODO: replace with a real Migration before release; safe pre-release since
            // there's no user data yet and progress is already user-resettable.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideTopicDao(database: VocabuddyDatabase): TopicDao = database.topicDao()

    @Provides
    fun provideWordDao(database: VocabuddyDatabase): WordDao = database.wordDao()

    @Provides
    fun provideWordProgressDao(database: VocabuddyDatabase): WordProgressDao = database.wordProgressDao()

    @Provides
    fun provideWordDefinitionCacheDao(database: VocabuddyDatabase): WordDefinitionCacheDao =
        database.wordDefinitionCacheDao()

    @Provides
    fun provideStudySessionDao(database: VocabuddyDatabase): StudySessionDao = database.studySessionDao()

    @Provides
    fun provideDailyStatDao(database: VocabuddyDatabase): DailyStatDao = database.dailyStatDao()
}
