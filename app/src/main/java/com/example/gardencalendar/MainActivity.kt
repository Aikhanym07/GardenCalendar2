package com.example.gardencalendar

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.gardencalendar.data.local.GardenDatabase
import com.example.gardencalendar.data.preferences.SettingsDataStore
import com.example.gardencalendar.data.remote.WeatherApi
import com.example.gardencalendar.data.repository.GardenRepository
import com.example.gardencalendar.ui.navigation.AppNavigation
import com.example.gardencalendar.ui.theme.GardenTypography
import com.example.gardencalendar.ui.viewmodel.GardenViewModel
import com.example.gardencalendar.ui.viewmodel.GardenViewModelFactory
import com.example.gardencalendar.worker.TaskReminderWorker
import java.util.concurrent.TimeUnit

private val LightGardenColors = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEEDC),
    onPrimaryContainer = Color(0xFF1B3320),
    background = Color(0xFFF4F8F4),
    onBackground = Color(0xFF1B3320),
    surface = Color.White,
    onSurface = Color(0xFF1B3320),
    surfaceVariant = Color(0xFFE8F5E9),
    onSurfaceVariant = Color(0xFF37474F)
)

private val DarkGardenColors = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF0B2810),
    primaryContainer = Color(0xFF1E4620),
    onPrimaryContainer = Color(0xFFDCEEDC),
    background = Color(0xFF101712),
    onBackground = Color(0xFFE6EFE7),
    surface = Color(0xFF18221A),
    onSurface = Color(0xFFE6EFE7),
    surfaceVariant = Color(0xFF223025),
    onSurfaceVariant = Color(0xFFC5D4C7)
)

class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val periodicWork = PeriodicWorkRequestBuilder<TaskReminderWorker>(12, TimeUnit.HOURS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "GardenDailyCheck",
            ExistingPeriodicWorkPolicy.KEEP,
            periodicWork
        )

        val database = GardenDatabase.getDatabase(applicationContext)
        val weatherApi = WeatherApi.create()
        val settingsDataStore = SettingsDataStore(applicationContext)
        val repository = GardenRepository(database.gardenDao(), weatherApi, settingsDataStore)
        val viewModelFactory = GardenViewModelFactory(repository)
        val viewModel: GardenViewModel by viewModels { viewModelFactory }

        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsState()
            val currentDensity = LocalDensity.current
            val colorScheme = if (settings.darkTheme) DarkGardenColors else LightGardenColors
            val scaledDensity = Density(
                density = currentDensity.density,
                fontScale = settings.fontScale
            )

            CompositionLocalProvider(LocalDensity provides scaledDensity) {
                MaterialTheme(
                    colorScheme = colorScheme,
                    typography = GardenTypography
                ) {
                    AppNavigation(viewModel = viewModel)
                }
            }
        }
    }
}