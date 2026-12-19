package com.example.gardencalendar.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val GardenDarkColorScheme = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF0A3812),
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = Color(0xFF80CBC4),
    background = Color(0xFF111612),
    surface = Color(0xFF19211A),
    surfaceVariant = Color(0xFF232E24),
    onBackground = Color(0xFFE6EFE7),
    onSurface = Color(0xFFE6EFE7),
    onSurfaceVariant = Color(0xFFB7C7B9)
)

private val GardenLightColorScheme = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0D3B14),
    secondary = Color(0xFF00796B),
    background = Color(0xFFF6F9F5),
    surface = Color.White,
    surfaceVariant = Color(0xFFE8F1E8),
    onBackground = Color(0xFF182219),
    onSurface = Color(0xFF182219),
    onSurfaceVariant = Color(0xFF4C5E4E)
)

@Composable
fun GardenCalendarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> GardenDarkColorScheme
        else -> GardenLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GardenTypography,
        content = content
    )
}