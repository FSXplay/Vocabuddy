package com.jcu.vocabuddy.ui.learning

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jcu.vocabuddy.data.repository.TopicProgress
import com.jcu.vocabuddy.ui.components.EmptyState
import com.jcu.vocabuddy.ui.components.LoadingIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicSelectScreen(
    onTopicSelected: (topicId: Long, topicName: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TopicSelectViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Choose a topic") }) }
    ) { padding ->
        when {
            uiState.isLoading -> LoadingIndicator(modifier = Modifier.padding(padding))
            uiState.topics.isEmpty() -> EmptyState(
                title = "No topics yet",
                subtitle = "Topics will appear here once the app finishes setting up.",
                modifier = Modifier.padding(padding)
            )
            else -> LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.topics, key = { it.topicId }) { topic ->
                    TopicCard(topic = topic, onClick = { onTopicSelected(topic.topicId, topic.name) })
                }
            }
        }
    }
}

@Composable
private fun TopicCard(topic: TopicProgress, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = topic.name, style = MaterialTheme.typography.titleMedium)
            Text(text = topic.description, style = MaterialTheme.typography.bodyMedium)
            val progress = if (topic.totalCount > 0) topic.learnedCount / topic.totalCount.toFloat() else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
            )
            Text(
                text = "${topic.learnedCount} / ${topic.totalCount} learned",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
