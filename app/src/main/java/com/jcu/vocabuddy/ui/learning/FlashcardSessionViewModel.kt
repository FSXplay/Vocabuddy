package com.jcu.vocabuddy.ui.learning

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.jcu.vocabuddy.data.local.entity.StudySessionEntity
import com.jcu.vocabuddy.data.preferences.PreferencesRepository
import com.jcu.vocabuddy.data.remote.NetworkResult
import com.jcu.vocabuddy.data.repository.StatsRepository
import com.jcu.vocabuddy.data.repository.WordRepository
import com.jcu.vocabuddy.ui.navigation.Destination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FlashcardSessionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val wordRepository: WordRepository,
    private val statsRepository: StatsRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val args = savedStateHandle.toRoute<Destination.LearningSession>()
    private val startedAt = System.currentTimeMillis()

    private val _uiState = MutableStateFlow(FlashcardUiState(topicName = args.topicName))
    val uiState: StateFlow<FlashcardUiState> = _uiState.asStateFlow()

    init {
        startSession()
    }

    private fun startSession() {
        viewModelScope.launch {
            val sessionSize = preferencesRepository.userPreferences.first().sessionSize
            val words = wordRepository.getUnlearnedWordsForTopic(args.topicId, sessionSize)
            _uiState.update { it.copy(cards = words, isPrefetching = words.isNotEmpty()) }

            if (words.isNotEmpty()) {
                wordRepository.prefetchDefinitions(words)
                loadCurrentDefinition()
            }
            _uiState.update { it.copy(isPrefetching = false) }
        }
    }

    private fun loadCurrentDefinition() {
        val word = _uiState.value.currentWord ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDefinition = true, offlineMessage = null) }
            when (val result = wordRepository.getDefinition(word)) {
                is NetworkResult.Success -> _uiState.update {
                    it.copy(currentDefinition = result.data, isLoadingDefinition = false)
                }
                is NetworkResult.Error -> _uiState.update {
                    it.copy(
                        currentDefinition = null,
                        isLoadingDefinition = false,
                        offlineMessage = "Offline — showing \"${word.term}\" only"
                    )
                }
            }
        }
    }

    /** "Still learning": word stays in the unlearned pool. */
    fun onStillLearning() = advance(correct = false)

    /** "Got it": word is marked learned and removed from the pool. */
    fun onGotIt() = advance(correct = true)

    private fun advance(correct: Boolean) {
        val word = _uiState.value.currentWord ?: return
        viewModelScope.launch {
            if (correct) {
                wordRepository.markWordLearned(word.id)
            } else {
                wordRepository.markWordStillLearning(word.id)
            }

            val nextIndex = _uiState.value.currentIndex + 1
            val correctCount = _uiState.value.cardsCorrect + if (correct) 1 else 0

            if (nextIndex >= _uiState.value.cards.size) {
                completeSession(correctCount)
            } else {
                _uiState.update { it.copy(currentIndex = nextIndex, cardsCorrect = correctCount) }
                loadCurrentDefinition()
            }
        }
    }

    private suspend fun completeSession(correctCount: Int) {
        statsRepository.recordSession(
            StudySessionEntity(
                topicId = args.topicId,
                topicName = args.topicName,
                startedAt = startedAt,
                endedAt = System.currentTimeMillis(),
                cardsShown = _uiState.value.cards.size,
                cardsCorrect = correctCount
            )
        )
        _uiState.update { it.copy(isSessionComplete = true, cardsCorrect = correctCount) }
    }
}
