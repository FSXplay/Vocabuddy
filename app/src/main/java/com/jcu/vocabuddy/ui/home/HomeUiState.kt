package com.jcu.vocabuddy.ui.home

import com.jcu.vocabuddy.data.local.entity.WordEntity

data class HomeUiState(
    val queue: List<WordEntity> = emptyList(),
    val learnedCount: Int = 0,
    val totalCount: Int = 0,
    val isLoading: Boolean = true,
    val isQueueEmpty: Boolean = false
) {
    val currentWord: WordEntity? get() = queue.firstOrNull()
}
