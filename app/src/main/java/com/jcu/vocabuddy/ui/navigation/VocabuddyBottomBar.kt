package com.jcu.vocabuddy.ui.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun VocabuddyBottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    NavigationBar {
        topLevelDestinations.forEach { item ->
            val selected = currentDestination?.hierarchy?.any {
                when (item.destination) {
                    is Destination.Home -> it.hasRoute<Destination.Home>()
                    is Destination.LearningTopics -> it.hasRoute<Destination.LearningTopics>()
                    is Destination.Search -> it.hasRoute<Destination.Search>()
                    is Destination.Statistics -> it.hasRoute<Destination.Statistics>()
                    is Destination.Settings -> it.hasRoute<Destination.Settings>()
                    is Destination.LearningSession -> false
                }
            } == true

            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.destination) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}
