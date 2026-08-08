package com.jcu.vocabuddy.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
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
                .padding(horizontal = 20.dp)
        ) {
            HomeHeader(learnedCount = uiState.learnedCount, totalCount = uiState.totalCount)

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds(),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isLoading) {
                    LoadingIndicator()
                } else {
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxSize().padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val cardWidth = minOf(maxWidth, maxHeight * 1.15f)
                        SwipeableWordCard(
                            word = uiState.currentWord,
                            onSwipeRight = viewModel::onSaveToLearn,
                            onSwipeLeft = viewModel::onSkip,
                            modifier = Modifier.size(width = cardWidth, height = maxHeight)
                        )
                    }
                }
            }

            if (uiState.currentWord != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = viewModel::onSkip,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { contentDescription = "Skip this word" },
                        shape = MaterialTheme.shapes.large
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Skip")
                    }
                    Button(
                        onClick = viewModel::onSaveToLearn,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { contentDescription = "Add to my flashcard sets" },
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Learn later")
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(learnedCount: Int, totalCount: Int) {
    val progress = if (totalCount > 0) learnedCount / totalCount.toFloat() else 0f

    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .semantics { contentDescription = "Vocabuddy" },
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer,
                    strokeWidth = 4.dp
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(text = "Vocabuddy", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
