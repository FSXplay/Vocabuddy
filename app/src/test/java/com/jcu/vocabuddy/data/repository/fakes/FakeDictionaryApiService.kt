package com.jcu.vocabuddy.data.repository.fakes

import com.jcu.vocabuddy.data.remote.DictionaryApiService
import com.jcu.vocabuddy.data.remote.dto.DictionaryEntryDto
import java.io.IOException

class FakeDictionaryApiService : DictionaryApiService {
    val responses: MutableMap<String, List<DictionaryEntryDto>> = mutableMapOf()
    val failures: MutableSet<String> = mutableSetOf()
    var callCount: Int = 0
        private set

    override suspend fun getDefinition(word: String): List<DictionaryEntryDto> {
        callCount++
        if (word in failures) throw IOException("No internet connection")
        return responses[word] ?: emptyList()
    }
}
