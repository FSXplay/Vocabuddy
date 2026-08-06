package com.jcu.vocabuddy.di

import com.jcu.vocabuddy.data.preferences.PreferencesRepository
import com.jcu.vocabuddy.data.preferences.PreferencesRepositoryImpl
import com.jcu.vocabuddy.data.repository.StatsRepository
import com.jcu.vocabuddy.data.repository.StatsRepositoryImpl
import com.jcu.vocabuddy.data.repository.TopicRepository
import com.jcu.vocabuddy.data.repository.TopicRepositoryImpl
import com.jcu.vocabuddy.data.repository.WordRepository
import com.jcu.vocabuddy.data.repository.WordRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindWordRepository(impl: WordRepositoryImpl): WordRepository

    @Binds
    abstract fun bindTopicRepository(impl: TopicRepositoryImpl): TopicRepository

    @Binds
    abstract fun bindStatsRepository(impl: StatsRepositoryImpl): StatsRepository

    @Binds
    abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
