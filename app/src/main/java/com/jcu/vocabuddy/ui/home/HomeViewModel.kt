package com.jcu.vocabuddy.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
            val words = wordRepository.getRandomUnlearnedWords(QUEUE_REFILL_SIZE)
            _uiState.update {
                it.copy(queue = words, isLoading = false, isQueueEmpty = words.isEmpty())
            }
        }
    }

    /** Swipe right / "Still learning": word stays in the unlearned pool. */
    fun onStillLearning() = advance(markAsLearned = false)

    /** Swipe left / "Got it": word is marked learned and removed from the pool. */
    fun onGotIt() = advance(markAsLearned = true)

    private fun advance(markAsLearned: Boolean) {
        val word = _uiState.value.currentWord ?: return
        viewModelScope.launch {
            if (markAsLearned) {
                wordRepository.markWordLearned(word.id)
            } else {
                wordRepository.markWordStillLearning(word.id)
            }
            val remaining = _uiState.value.queue.drop(1)
            if (remaining.isEmpty()) {
                refillQueue()
            } else {
                _uiState.update { it.copy(queue = remaining, isQueueEmpty = false) }
            }
        }
    }
}
