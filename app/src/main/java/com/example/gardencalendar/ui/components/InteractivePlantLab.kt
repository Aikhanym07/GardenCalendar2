package com.example.gardencalendar.ui.components

import androidx.annotation.DrawableRes
import com.example.gardencalendar.R

data class CropPreset(
    val name: String,
    val season: String,
    val wateringDays: Int,
    @DrawableRes val imageRes: Int
)

val cropPresets: List<CropPreset> = listOf(
    CropPreset("Морковь", "Апр–Май", 4, R.drawable.plant_carrot),
    CropPreset("Томаты", "Апр–Май", 3, R.drawable.plant_tomato),
    CropPreset("Огурцы", "Май–Июнь", 2, R.drawable.plant_cucumber),
    CropPreset("Перец сладкий", "Май", 3, R.drawable.plant_pepper),
    CropPreset("Кабачки", "Май–Июнь", 3, R.drawable.plant_zucchini),
    CropPreset("Картофель", "Апр–Май", 5, R.drawable.plant_potato),
    CropPreset("Клубника", "Апр–Май", 3, R.drawable.plant_strawberry),
    CropPreset("Малина", "Апр–Май", 4, R.drawable.plant_raspberry),
    CropPreset("Яблоня", "Апр–Май", 7, R.drawable.plant_apple),
    CropPreset("Лук", "Апр", 4, R.drawable.plant_onion),
    CropPreset("Мята", "Апр–Сен", 2, R.drawable.plant_mint),
    CropPreset("Зелень", "Апр–Авг", 2, R.drawable.plant_herbs),
    CropPreset("Укроп", "Апр–Июль", 3, R.drawable.plant_herbs)
)

@DrawableRes
fun plantDrawableRes(name: String): Int? = when (name.trim().lowercase()) {
    "морковь" -> R.drawable.plant_carrot
    "томаты", "томат" -> R.drawable.plant_tomato
    "огурцы", "огурец" -> R.drawable.plant_cucumber
    "перец сладкий", "перец" -> R.drawable.plant_pepper
    "кабачки", "кабачок" -> R.drawable.plant_zucchini
    "картофель", "картошка" -> R.drawable.plant_potato
    "клубника" -> R.drawable.plant_strawberry
    "малина" -> R.drawable.plant_raspberry
    "яблоня", "яблоко" -> R.drawable.plant_apple
    "лук" -> R.drawable.plant_onion
    "мята" -> R.drawable.plant_mint
    "зелень", "укроп", "петрушка" -> R.drawable.plant_herbs
    else -> null
}