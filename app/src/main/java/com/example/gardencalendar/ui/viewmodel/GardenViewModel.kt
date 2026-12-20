package com.example.gardencalendar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gardencalendar.data.local.GardenTaskEntity
import com.example.gardencalendar.data.local.PlantEntity
import com.example.gardencalendar.data.local.PlantHistoryRow
import com.example.gardencalendar.data.local.TaskTypeCount
import com.example.gardencalendar.data.preferences.CachedWeather
import com.example.gardencalendar.data.preferences.UserSettings
import com.example.gardencalendar.data.repository.GardenRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val weather: CachedWeather) : WeatherUiState
    data class OfflineCached(val weather: CachedWeather, val message: String) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class GardenViewModel(private val repository: GardenRepository) : ViewModel() {

    val plants: StateFlow<List<PlantEntity>> = repository.plants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeTasks: StateFlow<List<GardenTaskEntity>> = repository.activeTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedHistory: StateFlow<List<GardenTaskEntity>> = repository.completedHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<UserSettings> = repository.userSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    // --- ANALYTICS (ROOM SQL) ---
    val completedTasksCount: StateFlow<Int> = repository.dao.observeCompletedTasksCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val taskStatsByType: StateFlow<List<TaskTypeCount>> = repository.dao.observeTaskStatsByType()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val onTimePercent: StateFlow<Double> = repository.dao.observeOnTimePercent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val completedHistoryWithPlants: StateFlow<List<PlantHistoryRow>> =
        repository.dao.observeCompletedHistoryWithPlants()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    init {
        viewModelScope.launch {
            settings
                .map { it.region to it.tempUnit }
                .distinctUntilChanged()
                .collect { (region, unit) ->
                    loadWeather(region, unit)
                }
        }
    }

    fun loadWeather(
        region: String = settings.value.region,
        unit: String = settings.value.tempUnit
    ) {
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            repository.fetchWeather(region, unit)
                .onSuccess { cached -> _weatherState.value = WeatherUiState.Success(cached) }
                .onFailure {
                    val cached = settings.value.cachedWeather
                    _weatherState.value = if (cached != null) {
                        WeatherUiState.OfflineCached(
                            weather = cached,
                            message = "Нет сети / авиарежим — показан кэш (${cached.updatedAt})"
                        )
                    } else {
                        WeatherUiState.Error("Не удалось загрузить погоду. Проверьте интернет.")
                    }
                }
        }
    }

    fun addPlant(name: String, season: String, wateringDays: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addPlant(
                PlantEntity(
                    name = name.trim(),
                    plantingSeason = season.trim().ifBlank { "Апрель - Май" },
                    wateringIntervalDays = wateringDays.coerceAtLeast(1)
                )
            )
        }
    }

    fun updatePlant(plant: PlantEntity, name: String, season: String, wateringDays: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.updatePlant(
                plant.copy(
                    name = name.trim(),
                    plantingSeason = season.trim().ifBlank { "Апрель - Май" },
                    wateringIntervalDays = wateringDays.coerceAtLeast(1)
                )
            )
        }
    }

    fun updatePlantStage(plant: PlantEntity, stage: String) {
        viewModelScope.launch {
            repository.updatePlant(plant.copy(growthStage = stage))
        }
    }

    fun deletePlant(plant: PlantEntity) {
        viewModelScope.launch { repository.deletePlant(plant) }
    }

    fun addTask(title: String, plantName: String, dueDate: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addTask(
                GardenTaskEntity(
                    title = title.trim(),
                    plantName = plantName.trim().ifBlank { "Общее" },
                    dueDate = dueDate
                )
            )
        }
    }

    fun updateTask(task: GardenTaskEntity, title: String, plantName: String, dueDate: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.updateTask(
                task.copy(
                    title = title.trim(),
                    plantName = plantName.trim().ifBlank { "Общее" },
                    dueDate = dueDate
                )
            )
        }
    }

    fun completeTask(task: GardenTaskEntity) {
        viewModelScope.launch {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            repository.updateTask(task.copy(isCompleted = true, completedDate = today))
        }
    }

    fun deleteTask(task: GardenTaskEntity) {
        viewModelScope.launch { repository.deleteTask(task) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    fun updateRegion(region: String) {
        viewModelScope.launch { repository.saveRegion(region) }
    }

    fun updateTempUnit(unit: String) {
        viewModelScope.launch { repository.saveTempUnit(unit) }
    }

    fun updateDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.saveDarkTheme(enabled) }
    }

    fun updateFontScale(scale: Float) {
        viewModelScope.launch { repository.saveFontScale(scale) }
    }
}

class GardenViewModelFactory(private val repository: GardenRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GardenViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GardenViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}