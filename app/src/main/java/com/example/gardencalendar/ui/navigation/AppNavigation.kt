package com.example.gardencalendar.ui.navigation

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.gardencalendar.ui.screens.*
import com.example.gardencalendar.ui.viewmodel.GardenViewModel

@Composable
fun AppNavigation(viewModel: GardenViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val items = listOf(
        Triple("plants", "Растения", Icons.Default.Eco),
        Triple("tasks", "Задачи", Icons.Default.DateRange),
        Triple("history", "История", Icons.Default.History),
        Triple("guide", "Книга", Icons.Default.AutoStories),
        Triple("settings", "Настройки", Icons.Default.Settings)
    )

    val playSoftChime: () -> Unit = remember {
        fun() {
            try {
                val tone = ToneGenerator(
                    AudioManager.STREAM_NOTIFICATION,
                    65
                )
                tone.startTone(ToneGenerator.TONE_PROP_ACK, 120)
            } catch (_: Exception) {
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                items.forEach { (route, label, icon) ->
                    NavigationBarItem(
                        selected = currentRoute == route,
                        onClick = {
                            navController.navigate(route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, maxLines = 1, softWrap = false) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "plants",
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(220)) },
            exitTransition = { fadeOut(animationSpec = tween(180)) }
        ) {
            composable("plants") { PlantsScreen(viewModel) }
            composable("tasks") { TasksScreen(viewModel) }
            composable("history") { HistoryScreen(viewModel) }
            composable("guide") { GuideScreen(viewModel = viewModel, onPlaySound = playSoftChime) }
            composable("settings") { SettingsScreen(viewModel) }
        }
    }
}