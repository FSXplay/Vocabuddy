package com.jcu.vocabuddy.ui.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jcu.vocabuddy.data.repository.TopicRepository
import com.jcu.vocabuddy.data.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TopicSelectViewModel @Inject constructor(
    topicRepository: TopicRepository,
    wordRepository: WordRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TopicSelectUiState())
    val uiState: StateFlow<TopicSelectUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            topicRepository.observeTopics()
                .flatMapLatest(wordRepository::observeProgressForTopics)
                .map { topics -> topics.filter { it.savedCount > 0 } }
                .collect { topics -> _uiState.update { it.copy(topics = topics, isLoading = false) } }
        }
    }
}
