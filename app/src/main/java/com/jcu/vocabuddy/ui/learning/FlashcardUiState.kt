package com.jcu.vocabuddy.ui.learning

import com.jcu.vocabuddy.data.local.entity.WordDefinitionCacheEntity
import com.jcu.vocabuddy.data.local.entity.WordEntity

data class FlashcardUiState(
    val topicName: String = "",
    val cards: List<WordEntity> = emptyList(),
    val currentIndex: Int = 0,
    val currentDefinition: WordDefinitionCacheEntity? = null,
    val isLoadingDefinition: Boolean = false,
    val offlineMessage: String? = null,
    val isPrefetching: Boolean = true,
    val isSessionComplete: Boolean = false,
    val cardsCorrect: Int = 0
) {
    val currentWord: WordEntity? get() = cards.getOrNull(currentIndex)
    val progressText: String get() = if (cards.isEmpty()) "" else "${currentIndex + 1} / ${cards.size}"
}
