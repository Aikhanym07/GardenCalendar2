package com.example.gardencalendar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class PlantEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val plantingSeason: String,      // Сроки посадки (например: "Апрель - Май")
    val wateringIntervalDays: Int,   // Полив каждые N дней
    val growthStage: String = "Посев"// Этап роста
)

@Entity(tableName = "tasks")
data class GardenTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,               // Например: "Полить томаты"
    val plantName: String,
    val dueDate: String,             // Формат: "YYYY-MM-DD"
    val isCompleted: Boolean = false,
    val completedDate: String? = null,
    val taskType: String = "Полив",  // Для фильтрации и SQL GROUP BY
    val notes: String = ""           // Заметки к задаче
)