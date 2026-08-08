package com.jcu.vocabuddy.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jcu.vocabuddy.ui.components.LoadingIndicator
import com.jcu.vocabuddy.ui.home.components.SwipeableWordCard

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(modifier = modifier.fillMaxSize()) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(text = "Vocabuddy", style = MaterialTheme.typography.headlineSmall)

            val progress = if (uiState.totalCount > 0) {
                uiState.learnedCount / uiState.totalCount.toFloat()
            } else 0f
            Text(
                text = "${uiState.learnedCount} / ${uiState.totalCount} words learned",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 12.dp)
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isLoading) {
                    LoadingIndicator()
                } else {
                    SwipeableWordCard(
                        word = uiState.currentWord,
                        onSwipeRight = viewModel::onSaveToLearn,
                        onSwipeLeft = viewModel::onSkip,
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .aspectRatio(0.75f)
                    )
                }
            }

            if (uiState.currentWord != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = viewModel::onSkip,
                        modifier = Modifier.semantics { contentDescription = "Skip this word" }
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null)
                        Text(text = "  Skip")
                    }
                    Button(
                        onClick = viewModel::onSaveToLearn,
                        modifier = Modifier.semantics { contentDescription = "Add to my flashcard sets" }
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null)
                        Text(text = "  Learn later")
                    }
                }
            }
        }
    }
}
