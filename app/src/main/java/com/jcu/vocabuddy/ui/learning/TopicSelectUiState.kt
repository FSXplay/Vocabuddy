package com.jcu.vocabuddy.ui.learning

import com.jcu.vocabuddy.data.repository.TopicProgress

data class TopicSelectUiState(
    val topics: List<TopicProgress> = emptyList(),
    val isLoading: Boolean = true
)
