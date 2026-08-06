package com.jcu.vocabuddy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jcu.vocabuddy.data.preferences.ThemeMode
import com.jcu.vocabuddy.ui.MainViewModel
import com.jcu.vocabuddy.ui.navigation.Destination
import com.jcu.vocabuddy.ui.navigation.VocabuddyBottomBar
import com.jcu.vocabuddy.ui.navigation.VocabuddyNavGraph
import com.jcu.vocabuddy.ui.theme.VocabuddyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = hiltViewModel()
            val themeMode by mainViewModel.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            VocabuddyTheme(darkTheme = darkTheme) {
                VocabuddyApp()
            }
        }
    }
}

@Composable
private fun VocabuddyApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    // Hide the bottom bar during an active flashcard session so it stays a focused, single-purpose screen.
    val showBottomBar = backStackEntry?.destination?.hasRoute<Destination.LearningSession>() != true

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = { if (showBottomBar) VocabuddyBottomBar(navController) }
    ) { innerPadding ->
        VocabuddyNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
