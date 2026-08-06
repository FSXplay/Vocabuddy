package com.jcu.vocabuddy.data.remote

import com.jcu.vocabuddy.data.remote.dto.DefinitionDto
import com.jcu.vocabuddy.data.remote.dto.DictionaryEntryDto
import com.jcu.vocabuddy.data.remote.dto.MeaningDto
import com.jcu.vocabuddy.data.remote.dto.PhoneticDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DictionaryDtoMapperTest {

    private val fetchedAt = 1_000L

    @Test
    fun `maps a complete entry to a cache entity`() {
        val entries = listOf(
            DictionaryEntryDto(
                word = "hello",
                phonetic = "/həˈloʊ/",
                phonetics = listOf(PhoneticDto(text = "/həˈloʊ/", audio = "https://audio/hello.mp3")),
                meanings = listOf(
                    MeaningDto(
                        partOfSpeech = "exclamation",
                        definitions = listOf(DefinitionDto(definition = "A greeting.", example = "Hello there!"))
                    )
                )
            )
        )

        val result = DictionaryDtoMapper.toCacheEntity(wordId = 1L, entries = entries, fetchedAt = fetchedAt)

        requireNotNull(result)
        assertEquals(1L, result.wordId)
        assertEquals("/həˈloʊ/", result.phonetic)
        assertEquals("https://audio/hello.mp3", result.audioUrl)
        assertEquals("exclamation", result.partOfSpeech)
        assertEquals("A greeting.", result.definition)
        assertEquals("Hello there!", result.example)
        assertEquals(fetchedAt, result.fetchedAt)
    }

    @Test
    fun `falls back to phonetics list text when top-level phonetic is blank`() {
        val entries = listOf(
            DictionaryEntryDto(
                word = "hello",
                phonetic = "",
                phonetics = listOf(
                    PhoneticDto(text = null, audio = null),
                    PhoneticDto(text = "/həˈloʊ/", audio = null)
                )
            )
        )

        val result = DictionaryDtoMapper.toCacheEntity(wordId = 1L, entries = entries, fetchedAt = fetchedAt)

        requireNotNull(result)
        assertEquals("/həˈloʊ/", result.phonetic)
        assertNull(result.audioUrl)
    }

    @Test
    fun `picks the first phonetics entry that actually has audio`() {
        val entries = listOf(
            DictionaryEntryDto(
                word = "hello",
                phonetics = listOf(
                    PhoneticDto(text = "/h1/", audio = null),
                    PhoneticDto(text = "/h2/", audio = "https://audio/h2.mp3")
                )
            )
        )

        val result = DictionaryDtoMapper.toCacheEntity(wordId = 1L, entries = entries, fetchedAt = fetchedAt)

        requireNotNull(result)
        assertEquals("https://audio/h2.mp3", result.audioUrl)
    }

    @Test
    fun `uses the first meaning and first definition when several are present`() {
        val entries = listOf(
            DictionaryEntryDto(
                word = "run",
                meanings = listOf(
                    MeaningDto(
                        partOfSpeech = "verb",
                        definitions = listOf(
                            DefinitionDto(definition = "To move fast on foot.", example = "She ran home."),
                            DefinitionDto(definition = "To operate.", example = "Run the program.")
                        )
                    ),
                    MeaningDto(partOfSpeech = "noun", definitions = listOf(DefinitionDto(definition = "A jog.")))
                )
            )
        )

        val result = DictionaryDtoMapper.toCacheEntity(wordId = 2L, entries = entries, fetchedAt = fetchedAt)

        requireNotNull(result)
        assertEquals("verb", result.partOfSpeech)
        assertEquals("To move fast on foot.", result.definition)
        assertEquals("She ran home.", result.example)
    }

    @Test
    fun `missing definitions leaves definition fields null without crashing`() {
        val entries = listOf(DictionaryEntryDto(word = "xyzzy", meanings = emptyList()))

        val result = DictionaryDtoMapper.toCacheEntity(wordId = 3L, entries = entries, fetchedAt = fetchedAt)

        requireNotNull(result)
        assertNull(result.partOfSpeech)
        assertNull(result.definition)
        assertNull(result.example)
    }

    @Test
    fun `empty entry list returns null`() {
        val result = DictionaryDtoMapper.toCacheEntity(wordId = 4L, entries = emptyList(), fetchedAt = fetchedAt)

        assertNull(result)
    }
}
