package com.jcu.vocabuddy.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

sealed interface Destination {
    @Serializable
    data object Home : Destination

    @Serializable
    data object LearningTopics : Destination

    @Serializable
    data class LearningSession(val topicId: Long, val topicName: String) : Destination

    @Serializable
    data object Search : Destination

    @Serializable
    data object Statistics : Destination

    @Serializable
    data object Settings : Destination
}

data class TopLevelDestination(
    val destination: Destination,
    val label: String,
    val icon: ImageVector
)

val topLevelDestinations = listOf(
    TopLevelDestination(Destination.Home, "Home", Icons.Default.Home),
    TopLevelDestination(Destination.LearningTopics, "Learning", Icons.AutoMirrored.Filled.MenuBook),
    TopLevelDestination(Destination.Search, "Search", Icons.Default.Search),
    TopLevelDestination(Destination.Statistics, "Statistics", Icons.Default.BarChart),
    TopLevelDestination(Destination.Settings, "Settings", Icons.Default.Settings)
)
