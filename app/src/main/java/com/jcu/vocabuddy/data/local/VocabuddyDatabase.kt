package com.jcu.vocabuddy.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.jcu.vocabuddy.data.local.dao.DailyStatDao
import com.jcu.vocabuddy.data.local.dao.StudySessionDao
import com.jcu.vocabuddy.data.local.dao.TopicDao
import com.jcu.vocabuddy.data.local.dao.WordDao
import com.jcu.vocabuddy.data.local.dao.WordDefinitionCacheDao
import com.jcu.vocabuddy.data.local.dao.WordProgressDao
import com.jcu.vocabuddy.data.local.entity.DailyStatEntity
import com.jcu.vocabuddy.data.local.entity.StudySessionEntity
import com.jcu.vocabuddy.data.local.entity.TopicEntity
import com.jcu.vocabuddy.data.local.entity.WordDefinitionCacheEntity
import com.jcu.vocabuddy.data.local.entity.WordEntity
import com.jcu.vocabuddy.data.local.entity.WordProgressEntity

@Database(
    entities = [
        TopicEntity::class,
        WordEntity::class,
        WordProgressEntity::class,
        WordDefinitionCacheEntity::class,
        StudySessionEntity::class,
        DailyStatEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class VocabuddyDatabase : RoomDatabase() {
    abstract fun topicDao(): TopicDao
    abstract fun wordDao(): WordDao
    abstract fun wordProgressDao(): WordProgressDao
    abstract fun wordDefinitionCacheDao(): WordDefinitionCacheDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun dailyStatDao(): DailyStatDao

    companion object {
        const val DATABASE_NAME = "vocabuddy.db"
    }
}
