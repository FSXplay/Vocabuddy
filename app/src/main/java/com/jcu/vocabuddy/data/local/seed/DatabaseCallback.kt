package com.jcu.vocabuddy.data.local.seed

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.jcu.vocabuddy.data.local.VocabuddyDatabase
import com.jcu.vocabuddy.data.local.entity.TopicEntity
import com.jcu.vocabuddy.data.local.entity.WordEntity
import com.jcu.vocabuddy.data.local.entity.WordProgressEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Provider

class DatabaseCallback(
    private val scope: CoroutineScope,
    private val databaseProvider: Provider<VocabuddyDatabase>
) : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        scope.launch { seed(databaseProvider.get()) }
    }

    private suspend fun seed(database: VocabuddyDatabase) {
        val topicDao = database.topicDao()
        val wordDao = database.wordDao()
        val progressDao = database.wordProgressDao()

        SeedData.topics.forEach { seedTopic ->
            val topicId = topicDao.insertAll(
                listOf(
                    TopicEntity(
                        slug = seedTopic.slug,
                        name = seedTopic.name,
                        description = seedTopic.description,
                        iconKey = seedTopic.iconKey
                    )
                )
            ).first()

            val wordIds = wordDao.insertAll(
                seedTopic.words.map { seedWord ->
                    WordEntity(
                        topicId = topicId,
                        term = seedWord.term,
                        fallbackExample = seedWord.fallbackExample,
                        tag = seedTopic.slug
                    )
                }
            )
            progressDao.insertAll(wordIds.map { wordId -> WordProgressEntity(wordId = wordId) })
        }

        val unassignedIds = wordDao.insertAll(
            SeedData.unassignedWords.map { seedWord ->
                WordEntity(
                    topicId = null,
                    term = seedWord.term,
                    fallbackExample = seedWord.fallbackExample,
                    tag = seedWord.tag
                )
            }
        )
        progressDao.insertAll(unassignedIds.map { wordId -> WordProgressEntity(wordId = wordId) })
    }
}
