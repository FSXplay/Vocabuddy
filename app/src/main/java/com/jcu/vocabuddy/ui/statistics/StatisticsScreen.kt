package com.jcu.vocabuddy.ui.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jcu.vocabuddy.data.local.entity.StudySessionEntity
import com.jcu.vocabuddy.data.repository.TopicProgress
import com.jcu.vocabuddy.ui.components.EmptyState
import com.jcu.vocabuddy.ui.components.LoadingIndicator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    modifier: Modifier = Modifier,
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Statistics") }) }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingIndicator(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            item { OverallProgressCard(uiState) }
            item { StreakCard(currentStreak = uiState.currentStreak, longestStreak = uiState.longestStreak) }

            if (uiState.topicProgress.isNotEmpty()) {
                item {
                    Text(
                        text = "By topic",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
                    )
                }
                items(uiState.topicProgress, key = { it.topicId }) { topic ->
                    TopicProgressRow(topic)
                }
            }

            item {
                Text(
                    text = "Recent sessions",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
                )
            }
            if (uiState.recentSessions.isEmpty()) {
                item {
                    EmptyState(
                        title = "No sessions yet",
                        subtitle = "Complete a Learning session to see your history here."
                    )
                }
            } else {
                items(uiState.recentSessions, key = { it.id }) { session ->
                    SessionRow(session)
                }
            }
        }
    }
}

@Composable
private fun OverallProgressCard(uiState: StatisticsUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Overall progress", style = MaterialTheme.typography.titleMedium)
            val progress = if (uiState.totalCount > 0) {
                uiState.learnedCount / uiState.totalCount.toFloat()
            } else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
            )
            Text(
                text = "${uiState.learnedCount} / ${uiState.totalCount} words learned",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun StreakCard(currentStreak: Int, longestStreak: Int) {
    Card(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StreakStat(label = "Current streak", value = "$currentStreak day${if (currentStreak == 1) "" else "s"}")
            StreakStat(label = "Longest streak", value = "$longestStreak day${if (longestStreak == 1) "" else "s"}")
        }
    }
}

@Composable
private fun StreakStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(text = label, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}

@Composable
private fun TopicProgressRow(topic: TopicProgress) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(text = topic.name, style = MaterialTheme.typography.bodyMedium)
        val progress = if (topic.totalCount > 0) topic.learnedCount / topic.totalCount.toFloat() else 0f
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
        Text(
            text = "${topic.learnedCount} / ${topic.totalCount}",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
}

@Composable
private fun SessionRow(session: StudySessionEntity) {
    val dateFormatter = remember(session.id) { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(text = session.topicName, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = dateFormatter.format(Date(session.startedAt)),
                style = MaterialTheme.typography.labelSmall
            )
        }
        Text(
            text = "${session.cardsCorrect} / ${session.cardsShown} learned",
            style = MaterialTheme.typography.bodyMedium
        )
    }
    HorizontalDivider()
}
