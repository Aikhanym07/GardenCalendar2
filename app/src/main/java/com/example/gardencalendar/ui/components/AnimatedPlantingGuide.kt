package com.example.gardencalendar.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class PlantingStep(
    val title: String,
    val tip: String
)

@Composable
fun AnimatedPlantingGuide(
    cropName: String,
    steps: List<PlantingStep>,
    modifier: Modifier = Modifier
) {
    val safeSteps = remember(steps) {
        steps.ifEmpty {
            listOf(
                PlantingStep("Подготовка", "Разрыхли почву и убери сорняки."),
                PlantingStep("Посев", "Соблюдай глубину посадки и полив.")
            )
        }
    }
    var currentStepIndex by remember(cropName) { mutableIntStateOf(0) }
    val safeIndex = currentStepIndex.coerceIn(0, safeSteps.lastIndex)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Гид по посадке: $cropName",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Normal
                    )
                }
                Text(
                    text = "Шаг ${safeIndex + 1} из ${safeSteps.size}",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    softWrap = false,
                    fontStyle = FontStyle.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                safeSteps.forEachIndexed { index, _ ->
                    val isSelected = index == safeIndex
                    val isCompleted = index < safeIndex
                    val color = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        isCompleted -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(color)
                            .clickable { currentStepIndex = index }
                    )
                }
            }

            val step = safeSteps[safeIndex]
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(250)) + slideInHorizontally(animationSpec = tween(250)) { it / 4 })
                        .togetherWith(fadeOut(animationSpec = tween(250)) + slideOutHorizontally(animationSpec = tween(250)) { -it / 4 })
                },
                label = "stepAnimation"
            ) { currentStep ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${safeIndex + 1}. ${currentStep.title}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        fontStyle = FontStyle.Normal,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = currentStep.tip,
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Normal
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (safeIndex > 0) {
                    TextButton(onClick = { currentStepIndex = safeIndex - 1 }) {
                        Text("Назад", fontStyle = FontStyle.Normal)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        currentStepIndex = if (safeIndex < safeSteps.size - 1) safeIndex + 1 else 0
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (safeIndex < safeSteps.size - 1) "Далее" else "Сначала",
                        fontStyle = FontStyle.Normal
                    )
                }
            }
        }
    }
}