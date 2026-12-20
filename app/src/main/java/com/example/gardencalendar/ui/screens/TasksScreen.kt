package com.example.gardencalendar.ui.screens

import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.ContextThemeWrapper
import android.widget.CalendarView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.gardencalendar.data.local.GardenTaskEntity
import com.example.gardencalendar.ui.viewmodel.GardenViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val taskTemplates = listOf("Полив", "Подкормка", "Прополка", "Обрезка")

@Composable
fun TasksScreen(viewModel: GardenViewModel) {
    val context = LocalContext.current
    val tasks by viewModel.activeTasks.collectAsState()
    val plants by viewModel.plants.collectAsState()
    val settings by viewModel.settings.collectAsState()

    val todayDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var selectedDate by remember { mutableStateOf(todayDate) }
    var filterBySelectedDate by remember { mutableStateOf(true) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<GardenTaskEntity?>(null) }

    val playCompleteSound = remember {
        {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 65)
                tone.startTone(ToneGenerator.TONE_PROP_ACK, 120)
            } catch (_: Exception) {
            }
        }
    }

    val visibleTasks = remember(tasks, selectedDate, filterBySelectedDate) {
        if (filterBySelectedDate) tasks.filter { it.dueDate == selectedDate } else tasks
    }

    val datesWithTasks = remember(tasks) {
        tasks.groupingBy { it.dueDate }.eachCount().toList().sortedBy { it.first }
    }

    val sharePlan = {
        val label = if (filterBySelectedDate) selectedDate else "все активные"
        val text = if (visibleTasks.isEmpty()) {
            "GardenCalendar ($label): задач нет."
        } else {
            buildString {
                appendLine("GardenCalendar — план работ ($label):")
                visibleTasks.forEachIndexed { idx, t ->
                    appendLine("${idx + 1}. ${t.title} — ${t.plantName} (${t.dueDate})")
                }
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Поделиться планом"))
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = "Добавить задачу") },
                text = { Text("Задача") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                            Column {
                                Text(
                                    text = "Календарь садовых работ",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Дата: $selectedDate • Задач на дату: ${tasks.count { it.dueDate == selectedDate }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE8F5E9)
                                )
                            }
                        }
                        IconButton(onClick = sharePlan) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Поделиться планом",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    factory = { ctx ->
                        val themedContext = if (settings.darkTheme) {
                            ContextThemeWrapper(ctx, android.R.style.Theme_DeviceDefault)
                        } else {
                            ContextThemeWrapper(ctx, android.R.style.Theme_DeviceDefault_Light)
                        }
                        CalendarView(themedContext).apply {
                            setOnDateChangeListener { _, year, month, dayOfMonth ->
                                val formattedMonth = (month + 1).toString().padStart(2, '0')
                                val formattedDay = dayOfMonth.toString().padStart(2, '0')
                                selectedDate = "$year-$formattedMonth-$formattedDay"
                                filterBySelectedDate = true
                            }
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterBySelectedDate,
                        onClick = { filterBySelectedDate = true },
                        label = { Text("На $selectedDate") }
                    )
                }
                item {
                    FilterChip(
                        selected = !filterBySelectedDate,
                        onClick = { filterBySelectedDate = false },
                        label = { Text("Все задачи (${tasks.size})") }
                    )
                }
                if (selectedDate != todayDate) {
                    item {
                        AssistChip(
                            onClick = { selectedDate = todayDate },
                            label = { Text("Сегодня") }
                        )
                    }
                }
            }

            if (datesWithTasks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Дни с планами:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(datesWithTasks, key = { it.first }) { (dateStr, count) ->
                        val dayLabel = dateStr.takeLast(2).trimStart('0').ifEmpty { dateStr }
                        val isSelected = selectedDate == dateStr
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedDate = dateStr
                                filterBySelectedDate = true
                            },
                            label = {
                                Text(
                                    text = "$dayLabel • $count",
                                    maxLines = 1,
                                    softWrap = false,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(0xFF2E7D32).copy(alpha = 0.16f),
                                labelColor = Color(0xFF1B5E20),
                                selectedContainerColor = Color(0xFF2E7D32),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (visibleTasks.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = if (filterBySelectedDate) {
                            "На дату $selectedDate задач нет. Выберите другую дату или нажмите «+ Задача»."
                        } else {
                            "Активных задач пока нет."
                        },
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(visibleTasks, key = { it.id }) { task ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize()
                                .animateItem(
                                    placementSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    )
                                ),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(14.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Культура: ${task.plantName} • Срок: ${task.dueDate}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            viewModel.completeTask(task)
                                            playCompleteSound()
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = "Выполнить",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = { editingTask = task }) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Редактировать",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteTask(task) }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Удалить",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    AnimatedVisibility(
        visible = showAddDialog || editingTask != null,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        if (showAddDialog || editingTask != null) {
            val current = editingTask
            var title by remember(current) { mutableStateOf(current?.title ?: "") }
            var plantName by remember(current) {
                mutableStateOf(current?.plantName ?: plants.firstOrNull()?.name ?: "")
            }
            var dueDate by remember(current, selectedDate) {
                mutableStateOf(current?.dueDate ?: selectedDate)
            }

            AlertDialog(
                onDismissRequest = {
                    showAddDialog = false
                    editingTask = null
                },
                title = { Text(if (current == null) "Задача на $dueDate" else "Редактировать задачу") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Тип работы:", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(taskTemplates) { tpl ->
                                FilterChip(
                                    selected = title == tpl,
                                    onClick = { title = tpl },
                                    label = { Text(tpl) }
                                )
                            }
                        }
                        if (plants.isNotEmpty()) {
                            Text("Культура из списка:", style = MaterialTheme.typography.labelMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(plants, key = { it.id }) { plant ->
                                    FilterChip(
                                        selected = plantName == plant.name,
                                        onClick = { plantName = plant.name },
                                        label = { Text(plant.name) }
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Работа (напр. Полив)") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = plantName,
                            onValueChange = { plantName = it },
                            label = { Text("Культура") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = dueDate,
                            onValueChange = { dueDate = it },
                            label = { Text("Дата (YYYY-MM-DD)") },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (current == null) {
                            viewModel.addTask(title, plantName.ifBlank { "Общее" }, dueDate)
                        } else {
                            viewModel.updateTask(current, title, plantName.ifBlank { "Общее" }, dueDate)
                        }
                        showAddDialog = false
                        editingTask = null
                    }) { Text("Сохранить") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showAddDialog = false
                        editingTask = null
                    }) { Text("Отмена") }
                }
            )
        }
    }
}