package com.example.gardencalendar.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gardencalendar.R
import com.example.gardencalendar.ui.components.AnimatedPlantingGuide
import com.example.gardencalendar.ui.components.PlantingStep
import com.example.gardencalendar.ui.viewmodel.GardenViewModel

data class GuideCropItem(
    val title: String,
    val category: String,
    val season: String,
    val wateringDays: Int,
    val summary: String,
    val steps: List<PlantingStep>,
    @DrawableRes val imageRes: Int?
)

private val guideCategories = listOf("Все", "Овощи", "Ягоды", "Фрукты", "Зелень")

private val guideCatalog = listOf(
    GuideCropItem(
        title = "Морковь",
        category = "Овощи",
        season = "Апр–Май",
        wateringDays = 4,
        summary = "Рыхлый грунт без камней и свежего навоза, прореживание всходов.",
        steps = listOf(
            PlantingStep("Грядка", "Перекопай на штык лопаты и убери комья."),
            PlantingStep("Посев", "Сей в бороздки 1.5–2 см, присыпь песком."),
            PlantingStep("Уход", "Прореди на 4–5 см и поливай раз в 4 дня.")
        ),
        imageRes = R.drawable.plant_carrot
    ),
    GuideCropItem(
        title = "Томаты",
        category = "Овощи",
        season = "Апр–Май",
        wateringDays = 3,
        summary = "Полив строго под корень, тепло и пасынкование.",
        steps = listOf(
            PlantingStep("Лунки", "Добавь перегной, не заливай холодной водой."),
            PlantingStep("Посадка", "Углуби стебель до первых листьев."),
            PlantingStep("Уход", "Мульчируй и убирай пасынки.")
        ),
        imageRes = R.drawable.plant_tomato
    ),
    GuideCropItem(
        title = "Огурцы",
        category = "Овощи",
        season = "Май–Июнь",
        wateringDays = 2,
        summary = "Любят тепло, влагу и регулярный сбор завязей.",
        steps = listOf(
            PlantingStep("Прогрев", "Сажай, когда почва прогреется от +16°C."),
            PlantingStep("Посев", "Глубина 2–3 см, без сквозняков."),
            PlantingStep("Уход", "Тёплая вода раз в 2 дня.")
        ),
        imageRes = R.drawable.plant_cucumber
    ),
    GuideCropItem(
        title = "Перец сладкий",
        category = "Овощи",
        season = "Май",
        wateringDays = 3,
        summary = "Не любит пересадок с оголёнными корнями и сквозняков.",
        steps = listOf(
            PlantingStep("Подготовка", "Выбери солнечное безветренное место."),
            PlantingStep("Посадка", "Переваливай комом земли аккуратно."),
            PlantingStep("Уход", "Ставь опору и подкармливай по графику.")
        ),
        imageRes = R.drawable.plant_pepper
    ),
    GuideCropItem(
        title = "Кабачки",
        category = "Овощи",
        season = "Май–Июнь",
        wateringDays = 3,
        summary = "Быстро набирают массу, важно не загущать посадки.",
        steps = listOf(
            PlantingStep("Грядка", "Оставь 70–90 см между кустами."),
            PlantingStep("Посев", "2–3 семечка в лунку, оставь сильнейший."),
            PlantingStep("Уход", "Снимай плоды молодыми.")
        ),
        imageRes = R.drawable.plant_zucchini
    ),
    GuideCropItem(
        title = "Картофель",
        category = "Овощи",
        season = "Апр–Май",
        wateringDays = 5,
        summary = "Нужен рыхлый грунт и окучивание после всходов.",
        steps = listOf(
            PlantingStep("Клубни", "Прорасти на свету перед посадкой."),
            PlantingStep("Посадка", "Глубина 6–8 см рядками."),
            PlantingStep("Окучивание", "Подсыпь землю при высоте ботвы 15–20 см.")
        ),
        imageRes = R.drawable.plant_potato
    ),
    GuideCropItem(
        title = "Клубника",
        category = "Ягоды",
        season = "Апр–Май",
        wateringDays = 3,
        summary = "Следи, чтобы ягоды не лежали на мокрой земле.",
        steps = listOf(
            PlantingStep("Место", "Солнечный участок с дренажом."),
            PlantingStep("Посадка", "Сердечко розетки строго на уровне грунта."),
            PlantingStep("Уход", "Укладывай солому или агроволокно.")
        ),
        imageRes = R.drawable.plant_strawberry
    ),
    GuideCropItem(
        title = "Малина",
        category = "Ягоды",
        season = "Апр–Май",
        wateringDays = 4,
        summary = "Нужна подвязка побегов и вырезка старых веток.",
        steps = listOf(
            PlantingStep("Ряд", "Подготовь траншею с компостом."),
            PlantingStep("Посадка", "Не заглубляй корневую шейку."),
            PlantingStep("Уход", "Обрезай отплодоносившие побеги.")
        ),
        imageRes = R.drawable.plant_raspberry
    ),
    GuideCropItem(
        title = "Яблоня",
        category = "Фрукты",
        season = "Апр–Май",
        wateringDays = 7,
        summary = "Глубокий редкий полив в приствольный круг и весенняя обрезка.",
        steps = listOf(
            PlantingStep("Яма", "Сделай дренаж и холмик в центре."),
            PlantingStep("Посадка", "Прививка должна быть выше уровня земли."),
            PlantingStep("Уход", "Побелка штамба и защита от вредителей.")
        ),
        imageRes = R.drawable.plant_apple
    ),
    GuideCropItem(
        title = "Лук",
        category = "Зелень",
        season = "Апр",
        wateringDays = 4,
        summary = "Не заливай перед уборкой, чтобы перо и головки не гнили.",
        steps = listOf(
            PlantingStep("Севок", "Отсортируй по размеру."),
            PlantingStep("Посадка", "Слегка вдавливай в рыхлую землю."),
            PlantingStep("Уход", "Рыхли междурядья после полива.")
        ),
        imageRes = R.drawable.plant_onion
    ),
    GuideCropItem(
        title = "Мята",
        category = "Зелень",
        season = "Апр–Сен",
        wateringDays = 2,
        summary = "Лучше ограничивать корни бордюром, иначе разрастётся по всему участку.",
        steps = listOf(
            PlantingStep("Ограничение", "Вкопай кольцо или контейнер."),
            PlantingStep("Посадка", "Делёнки на глубину 4–5 см."),
            PlantingStep("Уход", "Прищипывай верхушки для кустистости.")
        ),
        imageRes = R.drawable.plant_mint
    ),
    GuideCropItem(
        title = "Зелень",
        category = "Зелень",
        season = "Апр–Авг",
        wateringDays = 2,
        summary = "Микс листовых культур для быстрой срезки.",
        steps = listOf(
            PlantingStep("Посев", "Неглубокие бороздки с интервалом 15 см."),
            PlantingStep("Всходы", "Поддерживай лёгкую влажность."),
            PlantingStep("Сбор", "Срезай внешние листья.")
        ),
        imageRes = R.drawable.plant_herbs
    ),
    GuideCropItem(
        title = "Укроп",
        category = "Зелень",
        season = "Апр–Июль",
        wateringDays = 3,
        summary = "Подсеивай каждые 2–3 недели для непрерывной зелени.",
        steps = listOf(
            PlantingStep("Замачивание", "Удали эфирные масла тёплой водой."),
            PlantingStep("Посев", "Глубина до 1.5 см."),
            PlantingStep("Уход", "Регулярное рыхление.")
        ),
        imageRes = R.drawable.plant_herbs
    )
)

@Composable
fun GuideScreen(viewModel: GardenViewModel) {
    var selectedCategory by remember { mutableStateOf("Все") }
    var activeGuideCrop by remember { mutableStateOf<GuideCropItem?>(guideCatalog.first()) }
    var addedMessage by remember { mutableStateOf<String?>(null) }

    val filteredCrops = remember(selectedCategory) {
        if (selectedCategory == "Все") guideCatalog
        else guideCatalog.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null)
                    Column {
                        Text(
                            text = "Книга ухода за садом",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Normal
                        )
                        Text(
                            text = "${guideCatalog.size} культур: нажми «+», чтобы добавить в грядки, или карточку для гайда.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Normal
                        )
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(guideCategories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = category,
                                maxLines = 1,
                                softWrap = false,
                                fontStyle = FontStyle.Normal
                            )
                        }
                    )
                }
            }
        }

        addedMessage?.let { msg ->
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = msg,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Normal
                    )
                }
            }
        }

        activeGuideCrop?.let { crop ->
            item(key = "guide_${crop.title}") {
                AnimatedPlantingGuide(
                    cropName = crop.title,
                    steps = crop.steps
                )
            }
        }

        items(filteredCrops, key = { it.title }) { item ->
            Card(
                onClick = { activeGuideCrop = item },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item.imageRes?.let { resId ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            color = Color.White
                        ) {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = item.title,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Normal
                            )
                            Text(
                                text = "${item.category} • ${item.season} • полив раз в ${item.wateringDays} дн.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontStyle = FontStyle.Normal
                            )
                        }
                        FilledTonalIconButton(
                            onClick = {
                                viewModel.addPlant(
                                    name = item.title,
                                    season = item.season,
                                    wateringDays = item.wateringDays
                                )
                                addedMessage = "${item.title} добавлены в «Растения»"
                            }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Добавить ${item.title}")
                        }
                    }
                    Text(
                        text = item.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Normal
                    )
                }
            }
        }
    }
}