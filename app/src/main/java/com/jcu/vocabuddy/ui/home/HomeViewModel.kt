package com.jcu.vocabuddy.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jcu.vocabuddy.data.local.entity.WordEntity
import com.jcu.vocabuddy.data.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val QUEUE_REFILL_SIZE = 20

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val wordRepository: WordRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    /** Words skipped this session; cleared on each fresh refill so they may reappear later. */
    private val skippedIds = mutableSetOf<Long>()

    init {
        refillQueue()
        observeCounts()
    }

    private fun observeCounts() {
        viewModelScope.launch {
            combine(
                wordRepository.observeLearnedCount(),
                wordRepository.observeTotalCount()
            ) { learned, total -> learned to total }
                .collect { (learned, total) ->
                    _uiState.update { it.copy(learnedCount = learned, totalCount = total) }
                }
        }
    }

    private fun refillQueue() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            var words = wordRepository.getRandomUnlearnedWords(QUEUE_REFILL_SIZE)
                .filterNot { it.id in skippedIds }
            if (words.isEmpty()) {
                words = wordRepository.getRandomWords(QUEUE_REFILL_SIZE)
            }
            skippedIds.clear()
            _uiState.update { it.copy(queue = words, isLoading = false) }
        }
    }

    /** Swipe right / "Learn later": word joins the flashcard review sets and leaves the home feed. */
    fun onSaveToLearn() = advance { wordRepository.saveWordToLearn(it) }

    /** Swipe left / "Skip": the word is ignored without affecting progress and may reappear later. */
    fun onSkip() = advance { skippedIds.add(it.id) }

    private fun advance(persist: suspend (WordEntity) -> Unit) {
        val word = _uiState.value.currentWord ?: return
        viewModelScope.launch {
            persist(word)
            val remaining = _uiState.value.queue.drop(1)
            if (remaining.isEmpty()) {
                refillQueue()
            } else {
                _uiState.update { it.copy(queue = remaining) }
            }
        }
    }
}
