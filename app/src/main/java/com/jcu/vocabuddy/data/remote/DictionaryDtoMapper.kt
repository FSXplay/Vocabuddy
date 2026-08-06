package com.jcu.vocabuddy.data.remote

import com.jcu.vocabuddy.data.local.entity.WordDefinitionCacheEntity
import com.jcu.vocabuddy.data.remote.dto.DictionaryEntryDto

object DictionaryDtoMapper {
    fun toCacheEntity(
        wordId: Long,
        entries: List<DictionaryEntryDto>,
        fetchedAt: Long
    ): WordDefinitionCacheEntity? {
        val entry = entries.firstOrNull() ?: return null
        val phonetic = entry.phonetic?.takeIf { it.isNotBlank() }
            ?: entry.phonetics.firstOrNull { !it.text.isNullOrBlank() }?.text
        val audioUrl = entry.phonetics.firstOrNull { !it.audio.isNullOrBlank() }?.audio
        val meaning = entry.meanings.firstOrNull()
        val definition = meaning?.definitions?.firstOrNull()

        return WordDefinitionCacheEntity(
            wordId = wordId,
            phonetic = phonetic,
            audioUrl = audioUrl,
            partOfSpeech = meaning?.partOfSpeech,
            definition = definition?.definition,
            example = definition?.example,
            fetchedAt = fetchedAt
        )
    }
}
