package com.jcu.vocabuddy.ui.learning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jcu.vocabuddy.ui.components.EmptyState
import com.jcu.vocabuddy.ui.components.LoadingIndicator
import com.jcu.vocabuddy.ui.components.OfflineBanner
import com.jcu.vocabuddy.ui.learning.components.FlashcardView
import com.jcu.vocabuddy.util.AudioPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardSessionScreen(
    topicId: Long,
    topicName: String,
    onSessionComplete: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FlashcardSessionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val audioPlayer = remember { AudioPlayer() }
    DisposableEffect(Unit) { onDispose { audioPlayer.release() } }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(topicName) }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            when {
                uiState.isPrefetching -> LoadingIndicator(modifier = Modifier.weight(1f))

                uiState.cards.isEmpty() -> EmptyState(
                    title = "Nothing to learn here yet",
                    subtitle = "You've already learned every word in this topic.",
                    modifier = Modifier.weight(1f)
                )

                uiState.isSessionComplete -> SessionCompleteContent(
                    cardsCorrect = uiState.cardsCorrect,
                    cardsShown = uiState.cards.size,
                    onDone = onSessionComplete,
                    modifier = Modifier.weight(1f)
                )

                else -> {
                    Text(text = uiState.progressText, style = MaterialTheme.typography.labelLarge)

                    uiState.offlineMessage?.let { message ->
                        OfflineBanner(message = message, modifier = Modifier.padding(top = 8.dp))
                    }

                    val word = uiState.currentWord
                    if (word != null) {
                        FlashcardView(
                            word = word,
                            definition = uiState.currentDefinition,
                            isLoadingDefinition = uiState.isLoadingDefinition,
                            onPlayAudio = { url -> audioPlayer.play(url) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(onClick = viewModel::onStillLearning) {
                            Icon(Icons.Default.Close, contentDescription = null)
                            Text(text = "  Still learning")
                        }
                        Button(onClick = viewModel::onGotIt) {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Text(text = "  Got it")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionCompleteContent(
    cardsCorrect: Int,
    cardsShown: Int,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = "Session complete!", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "You marked $cardsCorrect of $cardsShown words as learned.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 8.dp)
            )
            Button(onClick = onDone, modifier = Modifier.padding(top = 16.dp)) {
                Text("Done")
            }
        }
    }
}
