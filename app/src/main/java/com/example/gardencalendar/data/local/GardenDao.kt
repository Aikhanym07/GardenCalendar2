package com.example.gardencalendar.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GardenDao {
    // --- PLANTS CRUD ---
    @Query("SELECT * FROM plants ORDER BY id DESC")
    fun getAllPlants(): Flow<List<PlantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlant(plant: PlantEntity)

    @Update
    suspend fun updatePlant(plant: PlantEntity)

    @Delete
    suspend fun deletePlant(plant: PlantEntity)

    // --- TASKS & HISTORY CRUD ---
    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY dueDate ASC")
    fun getActiveTasks(): Flow<List<GardenTaskEntity>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 1 ORDER BY completedDate DESC")
    fun getCompletedHistory(): Flow<List<GardenTaskEntity>>

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 0")
    suspend fun getPendingTasksCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: GardenTaskEntity)

    @Update
    suspend fun updateTask(task: GardenTaskEntity)

    @Delete
    suspend fun deleteTask(task: GardenTaskEntity)

    @Query("DELETE FROM tasks WHERE isCompleted = 1")
    suspend fun clearHistory()
}