package com.jcu.vocabuddy.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.jcu.vocabuddy.ui.home.HomeScreen
import com.jcu.vocabuddy.ui.learning.FlashcardSessionScreen
import com.jcu.vocabuddy.ui.learning.TopicSelectScreen
import com.jcu.vocabuddy.ui.settings.SettingsScreen
import com.jcu.vocabuddy.ui.statistics.StatisticsScreen

@Composable
fun VocabuddyNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Destination.Home,
        modifier = modifier
    ) {
        composable<Destination.Home> {
            HomeScreen(
                onNavigateToLearning = { navController.navigate(Destination.LearningTopics) },
                onNavigateToStatistics = { navController.navigate(Destination.Statistics) }
            )
        }
        composable<Destination.LearningTopics> {
            TopicSelectScreen(
                onTopicSelected = { topicId, topicName ->
                    navController.navigate(Destination.LearningSession(topicId, topicName))
                }
            )
        }
        composable<Destination.LearningSession> { backStackEntry ->
            val args = backStackEntry.toRoute<Destination.LearningSession>()
            FlashcardSessionScreen(
                topicId = args.topicId,
                topicName = args.topicName,
                onSessionComplete = { navController.popBackStack() }
            )
        }
        composable<Destination.Statistics> {
            StatisticsScreen()
        }
        composable<Destination.Settings> {
            SettingsScreen()
        }
    }
}
