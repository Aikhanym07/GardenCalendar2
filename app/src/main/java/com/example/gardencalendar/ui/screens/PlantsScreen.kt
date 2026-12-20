package com.example.gardencalendar.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.gardencalendar.data.local.PlantEntity
import com.example.gardencalendar.ui.components.cropPresets
import com.example.gardencalendar.ui.components.plantDrawableRes
import com.example.gardencalendar.ui.viewmodel.GardenViewModel
import com.example.gardencalendar.ui.viewmodel.WeatherUiState

private val growthStages = listOf("Посев", "Всходы", "Рост", "Урожай")

@Composable
fun PlantsScreen(viewModel: GardenViewModel) {
    val plants by viewModel.plants.collectAsState()
    val weatherState by viewModel.weatherState.collectAsState()
    val settings by viewModel.settings.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingPlant by remember { mutableStateOf<PlantEntity?>(null) }
    var expandedIds by remember { mutableStateOf(setOf<Int>()) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = "Добавить культуру") },
                text = { Text("Добавить", maxLines = 1, softWrap = false, fontStyle = FontStyle.Normal) }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 96.dp)
        ) {
            item {
                WeatherBannerCard(
                    weatherState = weatherState,
                    region = settings.region,
                    onRefresh = { viewModel.loadWeather() }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Грядки и этапы",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Normal,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${plants.size} культур",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false,
                            fontStyle = FontStyle.Normal,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            items(plants, key = { it.id }) { plant ->
                val isExpanded = plant.id in expandedIds
                val iconRes = plantDrawableRes(plant.name)
                val currentStage = plant.growthStage.ifBlank { "Посев" }
                val stageIndex = growthStages.indexOfFirst { it.equals(currentStage, true) }.coerceAtLeast(0)
                val targetProgress = (stageIndex + 1) / growthStages.size.toFloat()
                val animatedProgress by animateFloatAsState(
                    targetValue = targetProgress,
                    animationSpec = tween(durationMillis = 380),
                    label = "stage_progress_${plant.id}"
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                if (iconRes != null) {
                                    Image(
                                        painter = painterResource(id = iconRes),
                                        contentDescription = plant.name,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(4.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Eco,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = plant.name,
                                        modifier = Modifier.weight(1f, fill = false),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontStyle = FontStyle.Normal,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        AnimatedContent(targetState = currentStage, label = "stage_badge") { stage ->
                                            Text(
                                                text = stage,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                softWrap = false,
                                                fontStyle = FontStyle.Normal,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = plant.plantingSeason,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        softWrap = false,
                                        fontStyle = FontStyle.Normal,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = Icons.Default.WaterDrop,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${plant.wateringIntervalDays} дн.",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        softWrap = false,
                                        fontStyle = FontStyle.Normal,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    modifier = Modifier.size(36.dp),
                                    onClick = {
                                        expandedIds = if (isExpanded) expandedIds - plant.id else expandedIds + plant.id
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = "Этапы"
                                    )
                                }
                                IconButton(
                                    modifier = Modifier.size(36.dp),
                                    onClick = { editingPlant = plant }
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                                }
                                IconButton(
                                    modifier = Modifier.size(36.dp),
                                    onClick = { viewModel.deletePlant(plant) }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить")
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )

                        if (isExpanded) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(growthStages) { stage ->
                                    FilterChip(
                                        selected = currentStage.equals(stage, true),
                                        onClick = { viewModel.updatePlantStage(plant, stage) },
                                        label = {
                                            Text(
                                                text = stage,
                                                maxLines = 1,
                                                softWrap = false,
                                                fontStyle = FontStyle.Normal
                                            )
                                        }
                                    )
                                }
                            }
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
        var wateringDaysText by remember(current) {
            mutableStateOf((current?.wateringIntervalDays ?: 3).toString())
        }

        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
                editingPlant = null
            },
            title = {
                Text(
                    text = if (current == null) "Новая культура" else "Редактировать культуру",
                    fontStyle = FontStyle.Normal
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Быстрый выбор из книги:",
                        style = MaterialTheme.typography.labelMedium,
                        fontStyle = FontStyle.Normal
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(cropPresets, key = { it.name }) { preset ->
                            FilterChip(
                                selected = name.equals(preset.name, true),
                                onClick = {
                                    name = preset.name
                                    season = preset.season
                                    wateringDaysText = preset.wateringDays.toString()
                                },
                                leadingIcon = {
                                    Image(
                                        painter = painterResource(id = preset.imageRes),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = preset.name,
                                        maxLines = 1,
                                        softWrap = false,
                                        fontStyle = FontStyle.Normal
                                    )
                                }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Название", fontStyle = FontStyle.Normal) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = season,
                        onValueChange = { season = it },
                        label = { Text("Сезон", fontStyle = FontStyle.Normal) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = wateringDaysText,
                        onValueChange = { wateringDaysText = it.filter(Char::isDigit) },
                        label = { Text("Полив (дней)", fontStyle = FontStyle.Normal) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val days = wateringDaysText.toIntOrNull()?.coerceAtLeast(1) ?: 3
                        if (current == null) {
                            viewModel.addPlant(name, season, days)
                        } else {
                            viewModel.updatePlant(current, name, season, days)
                        }
                        showAddDialog = false
                        editingPlant = null
                    }
                ) {
                    Text("Сохранить", fontStyle = FontStyle.Normal)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddDialog = false
                        editingPlant = null
                    }
                ) {
                    Text("Отмена", fontStyle = FontStyle.Normal)
                }
            }
        )
    }
}

@Composable
private fun WeatherBannerCard(
    weatherState: WeatherUiState,
    region: String,
    onRefresh: () -> Unit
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
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF1B5E20), Color(0xFF43A047))
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val subtitle = when (weatherState) {
                        is WeatherUiState.Loading -> "Загрузка погоды..."
                        is WeatherUiState.Success -> {
                            val w = weatherState.weather
                            "${w.temperature} • Ветер ${w.windSpeed}\nОбновлено ${w.updatedAt}"
                        }
                        is WeatherUiState.OfflineCached -> {
                            val w = weatherState.weather
                            "${w.temperature} • Ветер ${w.windSpeed}\n${weatherState.message}"
                        }
                        is WeatherUiState.Error -> weatherState.message
                    }
                    Text(
                        text = "$region • Погода",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Normal,
                        color = Color.White
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Normal,
                        color = Color(0xFFE8F5E9)
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Обновить погоду",
                        tint = Color.White
                    )
                }
            }
        }
    }
}