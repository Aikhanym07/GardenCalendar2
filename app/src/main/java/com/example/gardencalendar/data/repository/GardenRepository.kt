package com.example.gardencalendar.data.repository

import com.example.gardencalendar.data.local.GardenDao
import com.example.gardencalendar.data.local.GardenTaskEntity
import com.example.gardencalendar.data.local.PlantEntity
import com.example.gardencalendar.data.preferences.CachedWeather
import com.example.gardencalendar.data.preferences.SettingsDataStore
import com.example.gardencalendar.data.preferences.UserSettings
import com.example.gardencalendar.data.remote.WeatherApi
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GardenRepository(
    private val dao: GardenDao,
    private val api: WeatherApi,
    private val settingsDataStore: SettingsDataStore
) {
    val plants: Flow<List<PlantEntity>> = dao.getAllPlants()
    val activeTasks: Flow<List<GardenTaskEntity>> = dao.getActiveTasks()
    val completedHistory: Flow<List<GardenTaskEntity>> = dao.getCompletedHistory()
    val userSettings: Flow<UserSettings> = settingsDataStore.settingsFlow

    suspend fun addPlant(plant: PlantEntity) = dao.insertPlant(plant)
    suspend fun updatePlant(plant: PlantEntity) = dao.updatePlant(plant)
    suspend fun deletePlant(plant: PlantEntity) = dao.deletePlant(plant)

    suspend fun addTask(task: GardenTaskEntity) = dao.insertTask(task)
    suspend fun updateTask(task: GardenTaskEntity) = dao.updateTask(task)
    suspend fun deleteTask(task: GardenTaskEntity) = dao.deleteTask(task)
    suspend fun clearHistory() = dao.clearHistory()

    suspend fun saveRegion(region: String) = settingsDataStore.saveRegion(region)
    suspend fun saveTempUnit(unit: String) = settingsDataStore.saveTempUnit(unit)
    suspend fun saveDarkTheme(enabled: Boolean) = settingsDataStore.saveDarkTheme(enabled)
    suspend fun saveFontScale(scale: Float) = settingsDataStore.saveFontScale(scale)

    suspend fun fetchWeather(region: String, unit: String): Result<CachedWeather> {
        return try {
            val (lat, lon) = when (region) {
                "Алматы" -> 43.2389 to 76.8897
                "Шымкент" -> 42.3417 to 69.5901
                "Караганда" -> 49.8047 to 73.1094
                else -> 51.1694 to 71.4491
            }
            val response = api.getCurrentWeather(lat = lat, lon = lon, tempUnit = unit)
            val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val cached = CachedWeather(
                temperature = response.current_weather.temperature,
                windspeed = response.current_weather.windspeed,
                weathercode = response.current_weather.weathercode,
                region = region,
                tempUnit = unit,
                updatedAt = now
            )
            settingsDataStore.saveCachedWeather(cached)
            Result.success(cached)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}