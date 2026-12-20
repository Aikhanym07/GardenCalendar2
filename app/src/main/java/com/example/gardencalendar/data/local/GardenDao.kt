package com.example.gardencalendar.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class TaskTypeCount(
    val taskType: String,
    val totalTasks: Int,
    val completedTasks: Int
)

data class PlantHistoryRow(
    val plantName: String,
    val taskType: String,
    val completedDate: Long
)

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

    // --- ANALYTICS & SQL CHECKS ---
    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 1")
    fun observeCompletedTasksCount(): Flow<Int>

    @Query("""
        SELECT taskType,
               COUNT(*) AS totalTasks,
               SUM(CASE WHEN isCompleted = 1 THEN 1 ELSE 0 END) AS completedTasks
        FROM tasks
        GROUP BY taskType
        ORDER BY totalTasks DESC
    """)
    fun observeTaskStatsByType(): Flow<List<TaskTypeCount>>

    @Query("""
        SELECT COALESCE(
            ROUND(
                CAST(SUM(CASE WHEN isCompleted = 1 AND completedDate <= dueDate THEN 1 ELSE 0 END) AS REAL)
                * 100.0 / NULLIF(SUM(CASE WHEN isCompleted = 1 THEN 1 ELSE 0 END), 0),
                1
            ),
            0.0
        )
        FROM tasks
    """)
    fun observeOnTimePercent(): Flow<Double>

    @Query("""
    SELECT p.name AS plantName,
           t.taskType AS taskType,
           t.completedDate AS completedDate
    FROM tasks t
    LEFT JOIN plants p ON p.name = t.plantName
    WHERE t.isCompleted = 1
    ORDER BY t.completedDate DESC
""")
    fun observeCompletedHistoryWithPlants(): Flow<List<PlantHistoryRow>>
}