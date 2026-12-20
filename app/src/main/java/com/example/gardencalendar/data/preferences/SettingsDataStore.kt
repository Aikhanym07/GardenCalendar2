package com.example.gardencalendar.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "garden_settings")

data class CachedWeather(
    val temperature: Double,
    val windspeed: Double,
    val weathercode: Int,
    val region: String,
    val tempUnit: String,
    val updatedAt: String
) {
    val windSpeed: Double get() = windspeed
}

data class UserSettings(
    val region: String = "Астана",
    val tempUnit: String = "celsius",
    val darkTheme: Boolean = false,
    val fontScale: Float = 1.0f,
    val cachedWeather: CachedWeather? = null
)

class SettingsDataStore(private val context: Context) {
    companion object {
        val REGION_KEY = stringPreferencesKey("region_key")
        val TEMP_UNIT_KEY = stringPreferencesKey("temp_unit_key")
        val DARK_THEME_KEY = booleanPreferencesKey("dark_theme_key")
        val FONT_SCALE_KEY = floatPreferencesKey("font_scale_key")

        private val CACHED_TEMP_KEY = doublePreferencesKey("cached_temp_key")
        private val CACHED_WIND_KEY = doublePreferencesKey("cached_wind_key")
        private val CACHED_CODE_KEY = intPreferencesKey("cached_code_key")
        private val CACHED_REGION_KEY = stringPreferencesKey("cached_region_key")
        private val CACHED_UNIT_KEY = stringPreferencesKey("cached_unit_key")
        private val CACHED_TIME_KEY = stringPreferencesKey("cached_time_key")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val cachedTemp = prefs[CACHED_TEMP_KEY]
        val cachedWind = prefs[CACHED_WIND_KEY]
        val cachedCode = prefs[CACHED_CODE_KEY]
        val cachedRegion = prefs[CACHED_REGION_KEY]
        val cachedUnit = prefs[CACHED_UNIT_KEY]
        val cachedTime = prefs[CACHED_TIME_KEY]

        val cachedWeather = if (
            cachedTemp != null &&
            cachedWind != null &&
            cachedCode != null &&
            cachedRegion != null &&
            cachedUnit != null &&
            cachedTime != null
        ) {
            CachedWeather(
                temperature = cachedTemp,
                windspeed = cachedWind,
                weathercode = cachedCode,
                region = cachedRegion,
                tempUnit = cachedUnit,
                updatedAt = cachedTime
            )
        } else {
            null
        }

        UserSettings(
            region = prefs[REGION_KEY] ?: "Астана",
            tempUnit = prefs[TEMP_UNIT_KEY] ?: "celsius",
            darkTheme = prefs[DARK_THEME_KEY] ?: false,
            fontScale = prefs[FONT_SCALE_KEY] ?: 1.0f,
            cachedWeather = cachedWeather
        )
    }

    suspend fun saveRegion(region: String) {
        context.dataStore.edit { it[REGION_KEY] = region }
    }

    suspend fun saveTempUnit(unit: String) {
        context.dataStore.edit { it[TEMP_UNIT_KEY] = unit }
    }

    suspend fun saveDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[DARK_THEME_KEY] = enabled }
    }

    suspend fun saveFontScale(scale: Float) {
        context.dataStore.edit { it[FONT_SCALE_KEY] = scale }
    }

    suspend fun saveCachedWeather(cached: CachedWeather) {
        context.dataStore.edit { prefs ->
            prefs[CACHED_TEMP_KEY] = cached.temperature
            prefs[CACHED_WIND_KEY] = cached.windspeed
            prefs[CACHED_CODE_KEY] = cached.weathercode
            prefs[CACHED_REGION_KEY] = cached.region
            prefs[CACHED_UNIT_KEY] = cached.tempUnit
            prefs[CACHED_TIME_KEY] = cached.updatedAt
        }
    }
}