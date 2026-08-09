package com.jcu.vocabuddy.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jcu.vocabuddy.data.local.entity.TopicEntity
import com.jcu.vocabuddy.data.remote.NetworkResult
import com.jcu.vocabuddy.data.remote.dto.DictionaryEntryDto
import com.jcu.vocabuddy.data.repository.TopicRepository
import com.jcu.vocabuddy.data.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val topicRepository: TopicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        loadTopics()
    }

    private fun loadTopics() {
        viewModelScope.launch {
            topicRepository.observeTopics().collect { topics ->
                _uiState.update { it.copy(topics = topics) }
            }
        }
    }

    fun onQueryChanged(query: String) {
        _uiState.update { it.copy(query = query, errorMessage = null, successMessage = null) }
    }

    fun searchWord() {
        val query = _uiState.value.query.trim()
        if (query.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter a word to search") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, searchResults = null, suggestedTopicId = null) }
            
            when (val result = wordRepository.searchOnline(query)) {
                is NetworkResult.Success -> {
                    val entries = result.data
                    if (entries.isEmpty()) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "No definition found for \"$query\""
                            )
                        }
                    } else {
                        val suggestedId = calculateSuggestedTopic(query, entries, _uiState.value.topics)
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                searchResults = entries,
                                suggestedTopicId = suggestedId
                            )
                        }
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message ?: "Failed to retrieve word details"
                        )
                    }
                }
            }
        }
    }

    fun addWordToTopic(topicId: Long) {
        val term = _uiState.value.query.trim()
        val entries = _uiState.value.searchResults
        if (term.isBlank() || entries.isNullOrEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isAddingWord = true) }
            try {
                wordRepository.addCustomWordWithDefinition(term, topicId, entries, saveToLearn = true)
                val topicName = _uiState.value.topics.find { it.id == topicId }?.name ?: "Selected Topic"
                _uiState.update {
                    it.copy(
                        isAddingWord = false,
                        successMessage = "\"$term\" successfully added to set: $topicName!"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isAddingWord = false,
                        errorMessage = e.message ?: "Failed to add word"
                    )
                }
            }
        }
    }

    fun createTopicAndAddWord(name: String, description: String) {
        val term = _uiState.value.query.trim()
        val entries = _uiState.value.searchResults
        if (term.isBlank() || entries.isNullOrEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isAddingWord = true) }
            try {
                val newTopicId = topicRepository.createTopic(name, description)
                wordRepository.addCustomWordWithDefinition(term, newTopicId, entries, saveToLearn = true)
                _uiState.update {
                    it.copy(
                        isAddingWord = false,
                        successMessage = "\"$term\" successfully added to new set: $name!"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isAddingWord = false,
                        errorMessage = e.message ?: "Failed to create set and add word"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun calculateSuggestedTopic(word: String, entries: List<DictionaryEntryDto>, topics: List<TopicEntity>): Long? {
        val entry = entries.firstOrNull() ?: return null
        val meaning = entry.meanings.firstOrNull()
        val definition = meaning?.definitions?.firstOrNull()?.definition ?: ""
        val example = meaning?.definitions?.firstOrNull()?.example ?: ""
        val textToMatch = "${word} ${definition} ${example}".lowercase()

        val travelKeywords = listOf("travel", "trip", "journey", "flight", "tour", "hotel", "luggage", "vacation", "explore", "route", "destination", "country", "passport", "map", "ticket", "layover", "landmark")
        val foodKeywords = listOf("food", "cook", "kitchen", "bake", "cuisine", "taste", "eat", "flavor", "meal", "recipe", "dish", "restaurant", "ingredient", "beverage", "sauce", "delicious")
        val businessKeywords = listOf("business", "work", "job", "money", "office", "finance", "contract", "salary", "revenue", "invoice", "market", "meeting", "career", "corporate", "productivity", "management")
        val scienceKeywords = listOf("science", "technology", "computer", "lab", "math", "space", "physics", "chemistry", "biology", "research", "algorithm", "data", "encryption", "circuit", "experiment", "molecule", "evolution")

        var bestTopicId: Long? = null
        var maxMatches = 0

        for (topic in topics) {
            val keywords = when (topic.slug) {
                "travel" -> travelKeywords
                "food" -> foodKeywords
                "business" -> businessKeywords
                "science" -> scienceKeywords
                else -> emptyList()
            }
            val matches = keywords.count { textToMatch.contains(it) }
            if (matches > maxMatches) {
                maxMatches = matches
                bestTopicId = topic.id
            }
        }

        return bestTopicId ?: topics.firstOrNull { it.slug == "everyday" }?.id ?: topics.firstOrNull()?.id
    }
}
