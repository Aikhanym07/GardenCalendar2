package com.example.gardencalendar.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.gardencalendar.ui.viewmodel.GardenViewModel

private data class CareGuideItem(
    val name: String,
    val category: String, // Овощи, Ягоды, Фрукты, Зелень
    val season: String,
    val wateringDays: Int,
    val accent: Color,
    val shortTip: String,
    val howToGrow: List<String>,
    val commonMistake: String
)

private val careGuides = listOf(
    CareGuideItem(
        name = "Морковь",
        category = "Овощи",
        season = "Апр–Май",
        wateringDays = 4,
        accent = Color(0xFFEF6C00),
        shortTip = "Рыхлый грунт и прореживание — залог ровного корнеплода.",
        howToGrow = listOf(
            "Глубоко взрыхли грядку без камней и свежего навоза.",
            "Сей в бороздки на 1.5–2 см, присыпь песком или торфом.",
            "Прореди всходы на 4–5 см, поливай ровно раз в 4 дня."
        ),
        commonMistake = "Свежий навоз даёт «рогатую» и ветвистую морковь."
    ),
    CareGuideItem(
        name = "Томаты",
        category = "Овощи",
        season = "Апр–Май",
        wateringDays = 3,
        accent = Color(0xFFD84315),
        shortTip = "Полив строго под корень, без мокрых листьев на солнце.",
        howToGrow = listOf(
            "Закаляй рассаду 7–10 дней перед высадкой.",
            "Сразу ставь опору и удаляй нижние листья у земли.",
            "Пасынкуй раз в неделю и поливай тёплой водой."
        ),
        commonMistake = "Частый поверхностный полив мешает корням уходить вглубь."
    ),
    CareGuideItem(
        name = "Огурцы",
        category = "Овощи",
        season = "Май–Июнь",
        wateringDays = 2,
        accent = Color(0xFF2E7D32),
        shortTip = "Любят тепло, влагу и сбор плодов каждые 1–2 дня.",
        howToGrow = listOf(
            "Прогрей грядку и добавь перегной.",
            "Пусти плети по шпалере для лучшего проветривания.",
            "Поливай только тёплой водой под вечер."
        ),
        commonMistake = "Холодная вода вызывает стресс и горечь."
    ),
    CareGuideItem(
        name = "Перец сладкий",
        category = "Овощи",
        season = "Май",
        wateringDays = 3,
        accent = Color(0xFFE53935),
        shortTip = "Не любит пересадок с оголёнными корнями и сквозняков.",
        howToGrow = listOf(
            "Сажай кусты плотнее, чтобы они притеняли друг друга.",
            "Подвяжи тяжёлые ветки с плодами.",
            "Держи влажность стабильной во время цветения."
        ),
        commonMistake = "Пересушка почвы приводит к осыпанию завязей."
    ),
    CareGuideItem(
        name = "Кабачки",
        category = "Овощи",
        season = "Май–Июнь",
        wateringDays = 3,
        accent = Color(0xFF689F38),
        shortTip = "Снимай молодыми — так куст плодоносит до осени.",
        howToGrow = listOf(
            "Оставь каждому кусту минимум 1 м пространства.",
            "Мульчируй приствольный круг соломой.",
            "Лей воду в канавку вокруг куста, не на центр."
        ),
        commonMistake = "Переросшие плоды забирают силы у новых завязей."
    ),
    CareGuideItem(
        name = "Клубника",
        category = "Ягоды",
        season = "Апр–Май",
        wateringDays = 3,
        accent = Color(0xFFC62828),
        shortTip = "Сердечко розетки должно быть на уровне земли.",
        howToGrow = listOf(
            "Подложи агроволокно или солому под ягоды.",
            "Убирай лишние усы, если не размножаешь куст.",
            "Подкорми калием перед наливом ягод."
        ),
        commonMistake = "Заглубление точки роста вызывает гниение куста."
    ),
    CareGuideItem(
        name = "Малина",
        category = "Ягоды",
        season = "Апр / Окт",
        wateringDays = 4,
        accent = Color(0xFFAD1457),
        shortTip = "Своевременная вырезка отплодоносивших побегов спасает от болезней.",
        howToGrow = listOf(
            "Ограничь ряды бордюром, чтобы не расползалась.",
            "Подвяжи побеги на шпалеру.",
            "Мульчируй компостом весной."
        ),
        commonMistake = "Загущённый малинник плохо продувается и ловит грибок."
    ),
    CareGuideItem(
        name = "Голубика",
        category = "Ягоды",
        season = "Апр–Май",
        wateringDays = 3,
        accent = Color(0xFF3949AB),
        shortTip = "Ей нужен кислый субстрат (верховой торф), а не обычный чернозём.",
        howToGrow = listOf(
            "Сделай посадочную яму с кислым торфом и корой.",
            "Выбери самое солнечное место без застоя воды.",
            "Поливай мягкой водой."
        ),
        commonMistake = "Зола и известь губят голубику."
    ),
    CareGuideItem(
        name = "Яблоня",
        category = "Фрукты",
        season = "Апр / Окт",
        wateringDays = 7,
        accent = Color(0xFF558B2F),
        shortTip = "Приствольный круг поливай по проекции кроны, а не у ствола.",
        howToGrow = listOf(
            "Не заглубляй корневую шейку при посадке.",
            "Делай санитарную обрезку ранней весной.",
            "Бели штамб от солнечных ожогов."
        ),
        commonMistake = "Слишком ранняя осенняя обрезка ослабляет дерево."
    ),
    CareGuideItem(
        name = "Груша",
        category = "Фрукты",
        season = "Апр / Окт",
        wateringDays = 7,
        accent = Color(0xFF8BC34A),
        shortTip = "Чаще всего нужен сорт-опылитель рядом.",
        howToGrow = listOf(
            "Выбирай защищённый от холодного ветра склон.",
            "Формируй разреженную крону.",
            "Умеренно поливай в июле при закладке почек."
        ),
        commonMistake = "Избыток азота во второй половине лета."
    ),
    CareGuideItem(
        name = "Вишня",
        category = "Фрукты",
        season = "Апр",
        wateringDays = 6,
        accent = Color(0xFF8E24AA),
        shortTip = "Любит лёгкие дренированные почвы и максимум солнца.",
        howToGrow = listOf(
            "Удаляй корневую поросль, чтобы не забирала питание.",
            "Защищай ягоды сеткой во время созревания.",
            "Проводи летнюю прищипку после сбора."
        ),
        commonMistake = "Посадка в низине с холодной талой водой."
    ),
    CareGuideItem(
        name = "Мята",
        category = "Зелень",
        season = "Апр–Сен",
        wateringDays = 2,
        accent = Color(0xFF00796B),
        shortTip = "Лучше сажать в ограничитель — иначе захватит весь участок.",
        howToGrow = listOf(
            "Выбери полутень или утреннее солнце.",
            "Срезай верхушки до цветения для яркого аромата.",
            "Обновляй куст раз в 3–4 года."
        ),
        commonMistake = "Полная сушь делает лист жёстким и горьким."
    )
)

@Composable
fun GuideScreen(
    viewModel: GardenViewModel,
    onPlaySound: () -> Unit = {}
) {
    val categories = listOf("Все", "Овощи", "Ягоды", "Фрукты", "Зелень")
    var selectedCategory by remember { mutableStateOf("Все") }
    var expandedName by remember { mutableStateOf<String?>(careGuides.first().name) }
    var addedToast by remember { mutableStateOf<String?>(null) }

    val filtered = remember(selectedCategory) {
        if (selectedCategory == "Все") careGuides
        else careGuides.filter { it.category == selectedCategory }
    }

    val bookBounce by rememberInfiniteTransition(label = "book_pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "book_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1B5E20), Color(0xFF2E7D32), Color(0xFF00796B))
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .scale(bookBounce)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoStories, contentDescription = null, tint = Color(0xFFFFE082))
                    }
                    Column {
                        Text(
                            text = "Книга ухода за садом",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "12 культур: как сажать, поливать и не запороть урожай",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE8F5E9)
                        )
                    }
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category, maxLines = 1, softWrap = false) }
                )
            }
        }

        AnimatedVisibility(visible = addedToast != null) {
            addedToast?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = msg,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(9.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(filtered, key = { it.name }) { item ->
                val isExpanded = expandedName == item.name
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
                        .animateItem(spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                        .clickable { expandedName = if (isExpanded) null else item.name },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isExpanded) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(item.accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Spa, contentDescription = null, tint = item.accent)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = item.accent.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = item.category,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = item.accent,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = item.season,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.WaterDrop,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "${item.wateringDays} дн.",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = {
                                    viewModel.addPlant(item.name, item.season, item.wateringDays)
                                    onPlaySound()
                                    addedToast = "Добавлено в «Растения»: ${item.name}"
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Добавить в посадки")
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null
                            )
                        }

                        Text(
                            text = item.shortTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                HorizontalDivider()
                                item.howToGrow.forEachIndexed { idx, step ->
                                    Text(
                                        text = "${idx + 1}. $step",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "Частая ошибка: ${item.commonMistake}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = item.accent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}