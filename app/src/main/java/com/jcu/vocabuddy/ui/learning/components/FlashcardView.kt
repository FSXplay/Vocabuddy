package com.jcu.vocabuddy.ui.learning.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jcu.vocabuddy.data.local.entity.WordDefinitionCacheEntity
import com.jcu.vocabuddy.data.local.entity.WordEntity

@Composable
fun FlashcardView(
    word: WordEntity,
    definition: WordDefinitionCacheEntity?,
    isLoadingDefinition: Boolean,
    onPlayAudio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = word.term, style = MaterialTheme.typography.headlineMedium)
                val audioUrl = definition?.audioUrl
                if (audioUrl != null) {
                    IconButton(
                        onClick = { onPlayAudio(audioUrl) },
                        modifier = Modifier.semantics { contentDescription = "Play pronunciation" }
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null)
                    }
                }
            }

            definition?.phonetic?.let { phonetic ->
                Text(
                    text = phonetic,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            when {
                isLoadingDefinition -> CircularProgressIndicator(modifier = Modifier.padding(top = 8.dp))
                definition?.definition != null -> {
                    definition.partOfSpeech?.let {
                        Text(text = it, style = MaterialTheme.typography.labelLarge)
                    }
                    Text(
                        text = definition.definition,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    definition.example?.let { example ->
                        Text(
                            text = "\"$example\"",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
                else -> {
                    Text(
                        text = word.fallbackExample ?: "No definition available offline.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}
