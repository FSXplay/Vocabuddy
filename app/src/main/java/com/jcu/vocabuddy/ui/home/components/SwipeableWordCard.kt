package com.jcu.vocabuddy.ui.home.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.jcu.vocabuddy.data.local.entity.WordEntity
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * A card the user can drag horizontally to mark a word as still-learning (right) or
 * learned (left). Purely decorative/gestural: the same outcome is always reachable via
 * the labeled buttons in HomeScreen for users who can't perform the drag gesture.
 */
@Composable
fun SwipeableWordCard(
    word: WordEntity?,
    onSwipeRight: () -> Unit,
    onSwipeLeft: () -> Unit,
    modifier: Modifier = Modifier
) {
    val offsetX = remember(word?.id) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 120.dp.toPx() }
    val flingDistancePx = with(density) { 1000.dp.toPx() }

    Card(
        modifier = modifier
            .offset { IntOffset(offsetX.value.roundToInt(), 0) }
            .graphicsLayer { rotationZ = (offsetX.value / 40f).coerceIn(-15f, 15f) }
            .pointerInput(word?.id) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            when {
                                offsetX.value > swipeThresholdPx -> {
                                    offsetX.animateTo(flingDistancePx, tween(200))
                                    onSwipeRight()
                                }
                                offsetX.value < -swipeThresholdPx -> {
                                    offsetX.animateTo(-flingDistancePx, tween(200))
                                    onSwipeLeft()
                                }
                                else -> offsetX.animateTo(0f, spring())
                            }
                        }
                    }
                ) { change, dragAmount ->
                    change.consume()
                    scope.launch { offsetX.snapTo(offsetX.value + dragAmount) }
                }
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = word?.term.orEmpty(),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}
