package com.example.gardencalendar.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gardencalendar.data.local.PlantEntity
import com.example.gardencalendar.ui.viewmodel.GardenViewModel
import com.example.gardencalendar.ui.viewmodel.WeatherUiState

private val growthStages = listOf("Посев", "Всходы", "Рост", "Урожай")

private data class PlantPreset(
    val name: String,
    val season: String,
    val wateringDays: Int,
    val drawableName: String,
    val icon: ImageVector,
    val accentColor: Color,
    val defaultStageIndex: Int,
    val stageNotes: List<String>
)

private val plantPresets = listOf(
    PlantPreset(
        name = "Томаты",
        season = "Апр–Май",
        wateringDays = 3,
        drawableName = "plant_tomato",
        icon = Icons.Default.LocalFlorist,
        accentColor = Color(0xFFD84315),
        defaultStageIndex = 1,
        stageNotes = listOf(
            "Рассада в тепле, ровный свет",
            "Первые листья — время закалки",
            "Подвязка и пасынкование каждые 5 дней",
            "Сбор покрасневших кистей"
        )
    ),
    PlantPreset(
        name = "Огурцы",
        season = "Май–Июнь",
        wateringDays = 2,
        drawableName = "plant_cucumber",
        icon = Icons.Default.Eco,
        accentColor = Color(0xFF2E7D32),
        defaultStageIndex = 2,
        stageNotes = listOf(
            "Тёплая грядка и влажный грунт",
            "Семядоли — защита от сквозняков",
            "Плети тянутся — тёплый полив раз в 2 дня",
            "Сбор каждые 1–2 дня, чтобы не горчили"
        )
    ),
    PlantPreset(
        name = "Клубника",
        season = "Апр–Май",
        wateringDays = 3,
        drawableName = "plant_strawberry",
        icon = Icons.Default.LocalFlorist,
        accentColor = Color(0xFFC62828),
        defaultStageIndex = 2,
        stageNotes = listOf(
            "Посадка розеток без заглубления сердечка",
            "Пробуждение кустов и чистка старых листьев",
            "Цветоносы и мульча под ягоды",
            "Утренний сбор и удаление усов"
        )
    ),
    PlantPreset(
        name = "Мята",
        season = "Апр–Сен",
        wateringDays = 2,
        drawableName = "plant_mint",
        icon = Icons.Default.Grass,
        accentColor = Color(0xFF00796B),
        defaultStageIndex = 2,
        stageNotes = listOf(
            "Черенок или деление куста",
            "Свежие побеги в полутени",
            "Густой ароматный куст — прищипка верхушек",
            "Срезка на чай до цветения"
        )
    ),
    PlantPreset(
        name = "Морковь",
        season = "Апр–Май",
        wateringDays = 4,
        drawableName = "plant_carrot",
        icon = Icons.Default.Eco,
        accentColor = Color(0xFFEF6C00),
        defaultStageIndex = 1,
        stageNotes = listOf(
            "Рыхлый грунт без свежей органики",
            "Прореживание всходов на 4–5 см",
            "Утолщение корнеплода — ровный полив",
            "Аккуратный выкоп в сухую погоду"
        )
    )
)

@Composable
private fun rememberDrawableResId(resName: String): Int {
    val context = LocalContext.current
    return remember(resName) {
        context.resources.getIdentifier(resName, "drawable", context.packageName)
    }
}

@Composable
fun PlantsScreen(viewModel: GardenViewModel) {
    val plants by viewModel.plants.collectAsState()
    val weatherState by viewModel.weatherState.collectAsState()
    val settings by viewModel.settings.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingPlant by remember { mutableStateOf<PlantEntity?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = "Добавить") },
                text = { Text("Добавить", maxLines = 1, softWrap = false) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            WeatherBannerCard(
                region = settings.region,
                tempUnit = settings.tempUnit,
                weatherState = weatherState,
                onRefresh = { viewModel.loadWeather() }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Грядки и этапы",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${plants.size} культур",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedContent(
                targetState = plants.isEmpty(),
                label = "plants_empty_or_list"
            ) { isEmpty ->
                if (isEmpty) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Выберите культуру для старта:",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(plantPresets) { preset ->
                                    AssistChip(
                                        onClick = {
                                            viewModel.addPlant(preset.name, preset.season, preset.wateringDays)
                                        },
                                        label = { Text("+ ${preset.name}", maxLines = 1, softWrap = false) }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                        contentPadding = PaddingValues(bottom = 84.dp)
                    ) {
                        items(plants, key = { it.id }) { plant ->
                            CompactPlantCard(
                                plant = plant,
                                modifier = Modifier.animateItem(
                                    placementSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    )
                                ),
                                onEdit = { editingPlant = plant },
                                onDelete = { viewModel.deletePlant(plant) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog || editingPlant != null) {
        val current = editingPlant
        var name by remember(current) { mutableStateOf(current?.name ?: "") }
        var season by remember(current) { mutableStateOf(current?.plantingSeason ?: "Апр–Май") }
        var days by remember(current) { mutableStateOf((current?.wateringIntervalDays ?: 3).toString()) }

        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
                editingPlant = null
            },
            title = { Text(if (current == null) "Новая культура" else "Изменить культуру") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(plantPresets) { preset ->
                            FilterChip(
                                selected = name.equals(preset.name, ignoreCase = true),
                                onClick = {
                                    name = preset.name
                                    season = preset.season
                                    days = preset.wateringDays.toString()
                                },
                                label = { Text(preset.name, maxLines = 1, softWrap = false) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Название") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = season,
                        onValueChange = { season = it },
                        label = { Text("Сезон") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = days,
                        onValueChange = { days = it },
                        label = { Text("Полив (дней)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsedDays = days.toIntOrNull() ?: 3
                    if (current == null) {
                        viewModel.addPlant(name, season, parsedDays)
                    } else {
                        viewModel.updatePlant(current, name, season, parsedDays)
                    }
                    showAddDialog = false
                    editingPlant = null
                }) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddDialog = false
                    editingPlant = null
                }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun WeatherBannerCard(
    region: String,
    tempUnit: String,
    weatherState: WeatherUiState,
    onRefresh: () -> Unit
) {
    val heroBgId = rememberDrawableResId("bg_garden_hero")
    val pulse = rememberInfiniteTransition(label = "weather_pulse")
    val iconScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "refresh_pulse"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF1B5E20), Color(0xFF2E7D32), Color(0xFF00695C))
                    )
                )
        ) {
            if (heroBgId != 0) {
                Image(
                    painter = painterResource(id = heroBgId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.24f,
                    modifier = Modifier.matchParentSize()
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "$region • Погода",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    when (weatherState) {
                        is WeatherUiState.Loading -> Text("Загрузка...", color = Color.White, style = MaterialTheme.typography.bodySmall)
                        is WeatherUiState.Success -> {
                            val unitSymbol = if (tempUnit == "celsius") "°C" else "°F"
                            Text(
                                text = "${weatherState.weather.temperature}$unitSymbol • Ветер ${weatherState.weather.windspeed} км/ч",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Обновлено ${weatherState.weather.updatedAt}",
                                color = Color(0xFFE8F5E9),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        is WeatherUiState.OfflineCached -> {
                            val unitSymbol = if (tempUnit == "celsius") "°C" else "°F"
                            Text(
                                text = "${weatherState.weather.temperature}$unitSymbol • Кэш ${weatherState.weather.updatedAt}",
                                color = Color(0xFFFFE082),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        is WeatherUiState.Error -> Text(
                            text = weatherState.message,
                            color = Color(0xFFFFCDD2),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                FilledTonalIconButton(
                    onClick = onRefresh,
                    modifier = Modifier.scale(iconScale),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color.White.copy(alpha = 0.22f),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                }
            }
        }
    }
}

@Composable
private fun CompactPlantCard(
    plant: PlantEntity,
    modifier: Modifier = Modifier,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val matchedPreset = plantPresets.find { it.name.equals(plant.name.trim(), ignoreCase = true) }
    var stageIndex by remember(plant.id) { mutableIntStateOf(matchedPreset?.defaultStageIndex ?: 1) }

    val accentColor = matchedPreset?.accentColor ?: MaterialTheme.colorScheme.primary
    val isCarrot = plant.name.trim().contains("морков", ignoreCase = true)
    val cardBg by animateColorAsState(
        targetValue = if (expanded) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        label = "plant_card_bg"
    )
    val drawableName = matchedPreset?.drawableName ?: "plant_${plant.name.trim().lowercase()}"
    val drawableResId = rememberDrawableResId(drawableName)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, accentColor.copy(alpha = if (expanded) 0.65f else 0.22f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (drawableResId != 0) {
                    Image(
                        painter = painterResource(id = drawableResId),
                        contentDescription = plant.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = matchedPreset?.icon ?: Icons.Default.Eco,
                            contentDescription = plant.name,
                            tint = accentColor
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = plant.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = if (isCarrot) FontFamily.Serif else FontFamily.SansSerif,
                                letterSpacing = 0.1.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            color = if (isCarrot) accentColor else MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = CircleShape,
                            color = accentColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = growthStages[stageIndex],
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = plant.plantingSeason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${plant.wateringIntervalDays} дн.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Этапы"
                    )
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "Редактировать", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Удалить", modifier = Modifier.size(18.dp))
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Этап развития (нажми, чтобы переключить):",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        growthStages.forEachIndexed { idx, label ->
                            val active = idx == stageIndex
                            FilterChip(
                                selected = active,
                                onClick = { stageIndex = idx },
                                label = { Text(label, maxLines = 1, softWrap = false) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    val note = matchedPreset?.stageNotes?.getOrNull(stageIndex)
                        ?: "Полив каждые ${plant.wateringIntervalDays} дн., контроль влажности почвы."
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}