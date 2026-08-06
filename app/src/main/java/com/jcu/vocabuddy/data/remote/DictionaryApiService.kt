package com.jcu.vocabuddy.data.remote

import com.jcu.vocabuddy.data.remote.dto.DictionaryEntryDto
import retrofit2.http.GET
import retrofit2.http.Path

interface DictionaryApiService {
    @GET("api/v2/entries/en/{word}")
    suspend fun getDefinition(@Path("word") word: String): List<DictionaryEntryDto>
}
