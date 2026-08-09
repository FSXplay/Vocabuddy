package com.jcu.vocabuddy.ui.search

import com.jcu.vocabuddy.data.local.entity.TopicEntity
import com.jcu.vocabuddy.data.remote.dto.DictionaryEntryDto

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val searchResults: List<DictionaryEntryDto>? = null,
    val errorMessage: String? = null,
    val topics: List<TopicEntity> = emptyList(),
    val suggestedTopicId: Long? = null,
    val isAddingWord: Boolean = false,
    val successMessage: String? = null
)
