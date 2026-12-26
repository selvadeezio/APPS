package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MealLogEntity
import com.example.data.model.DietPersona
import com.example.data.model.MacroTargets
import com.example.data.model.MealCategory
import com.example.ui.theme.AmberCarbs
import com.example.ui.theme.BerryFat
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import kotlin.math.roundToInt

/**
 * Rich Daily Calorie Tracking & Macro Breakdown Dashboard built with Jetpack Compose Canvas charts:
 * 1) Calorie Balance Donut Ring (Eaten vs. Remaining/Over + Workout Burn bonus)
 * 2) Macro Calorie Split Donut Chart (Protein / Carbs / Fat actual kcal share vs. persona targets)
 * 3) Meal Category Calorie Bar Chart (Breakfast / Lunch / Snack / Dinner distribution)
 */
@Composable
fun CalorieMacroDashboardCard(
    persona: DietPersona,
    targets: MacroTargets,
    caloriesIn: Int,
    proteinIn: Int,
    carbsIn: Int,
    fatIn: Int,
    todayMealLogs: List<MealLogEntity>,
    modifier: Modifier = Modifier
) {
    val goal = targets.calories.coerceAtLeast(1)
    val remaining = goal - caloriesIn
    val rawProgress = (caloriesIn.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "cal_ring"
    )

    val proteinKcal = proteinIn * 4
    val carbsKcal = carbsIn * 4
    val fatKcal = fatIn * 9
    val macroTotalKcal = (proteinKcal + carbsKcal + fatKcal).coerceAtLeast(0)

    val proteinShare = if (macroTotalKcal > 0) proteinKcal.toFloat() / macroTotalKcal else persona.proteinPct / 100f
    val carbsShare = if (macroTotalKcal > 0) carbsKcal.toFloat() / macroTotalKcal else persona.carbsPct / 100f
    val fatShare = if (macroTotalKcal > 0) fatKcal.toFloat() / macroTotalKcal else persona.fatPct / 100f

    val categoryCalories = MealCategory.entries.associateWith { cat ->
        todayMealLogs.filter { it.category.equals(cat.name, ignoreCase = true) }.sumOf { it.calories }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header + Dynamic Workout Burn Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Calorie & Macro Dashboard",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Base ${targets.baseCalories} + ${targets.workoutBurnBonus} burn = $goal kcal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (targets.workoutBurnBonus > 0) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = CoralBurn.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = CoralBurn,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "+${targets.workoutBurnBonus}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CoralBurn
                            )
                        }
                    }
                }
            }

            // Two-Chart Hero Row: Calorie Balance Ring + Macro Split Donut
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Calorie Balance Donut Ring
                Box(
                    modifier = Modifier.size(124.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    val activeColor = if (remaining >= 0) MaterialTheme.colorScheme.tertiary else CoralBurn
                    Canvas(modifier = Modifier.size(124.dp)) {
                        val stroke = Stroke(width = 13.dp.toPx(), cap = StrokeCap.Round)
                        val inset = 8.dp.toPx()
                        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = stroke
                        )
                        drawArc(
                            color = activeColor,
                            startAngle = -90f,
                            sweepAngle = animatedProgress * 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = stroke
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${kotlin.math.abs(remaining)}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (remaining >= 0) MaterialTheme.colorScheme.onSurface else CoralBurn
                        )
                        Text(
                            text = if (remaining >= 0) "KCAL LEFT" else "KCAL OVER",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$caloriesIn eaten",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }

                // Right: Macro Calorie Split Donut & Legend
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val hasLogged = macroTotalKcal > 0
                        Box(
                            modifier = Modifier.size(56.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(56.dp)) {
                                val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Butt)
                                val inset = 5.dp.toPx()
                                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                                val pSweep = proteinShare * 360f
                                val cSweep = carbsShare * 360f
                                val fSweep = (360f - pSweep - cSweep).coerceAtLeast(0f)
                                val alpha = if (hasLogged) 1f else 0.40f

                                drawArc(
                                    color = EmeraldAction.copy(alpha = alpha),
                                    startAngle = -90f,
                                    sweepAngle = pSweep,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = stroke
                                )
                                drawArc(
                                    color = AmberCarbs.copy(alpha = alpha),
                                    startAngle = -90f + pSweep,
                                    sweepAngle = cSweep,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = stroke
                                )
                                drawArc(
                                    color = BerryFat.copy(alpha = alpha),
                                    startAngle = -90f + pSweep + cSweep,
                                    sweepAngle = fSweep,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = stroke
                                )
                            }
                            Text(
                                text = if (hasLogged) "LIVE" else "PLAN",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Macro Split",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (hasLogged) "Actual kcal share today" else "Showing ${persona.title} target",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    MacroLegendRow("Protein", proteinIn, targets.proteinGrams, (proteinShare * 100f).roundToInt(), EmeraldAction)
                    MacroLegendRow("Carbs", carbsIn, targets.carbsGrams, (carbsShare * 100f).roundToInt(), AmberCarbs)
                    MacroLegendRow("Fat", fatIn, targets.fatGrams, (fatShare * 100f).roundToInt(), BerryFat)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Macro Target Progress Bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MacroTargetBar("Protein", proteinIn, targets.proteinGrams, EmeraldAction, Modifier.weight(1f))
                MacroTargetBar("Carbs", carbsIn, targets.carbsGrams, AmberCarbs, Modifier.weight(1f))
                MacroTargetBar("Fat", fatIn, targets.fatGrams, BerryFat, Modifier.weight(1f))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Meal Category Calorie Bar Chart (Breakfast / Lunch / Snack / Dinner)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Calories by Meal",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${todayMealLogs.size} logged today",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                MealCategoryBarChart(
                    categoryCalories = categoryCalories,
                    targetPerMealRef = (goal * 0.35f).toInt().coerceAtLeast(300)
                )
            }
        }
    }
}

@Composable
private fun MacroLegendRow(
    label: String,
    currentGrams: Int,
    targetGrams: Int,
    sharePct: Int,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "${currentGrams}/${targetGrams}g ($sharePct%)",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun MacroTargetBar(
    label: String,
    current: Int,
    target: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val safeTarget = target.coerceAtLeast(1)
    val progress by animateFloatAsState(
        targetValue = (current.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550),
        label = "macro_$label"
    )
    val left = (target - current).coerceAtLeast(0)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${left}g left",
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.16f),
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun MealCategoryBarChart(
    categoryCalories: Map<MealCategory, Int>,
    targetPerMealRef: Int
) {
    val maxVal = maxOf(
        targetPerMealRef,
        categoryCalories.values.maxOrNull() ?: 0
    ).coerceAtLeast(1)

    val categories = MealCategory.entries
    val colors = mapOf(
        MealCategory.BREAKFAST to AmberCarbs,
        MealCategory.LUNCH to EmeraldAction,
        MealCategory.SNACK to BerryFat,
        MealCategory.DINNER to CoralBurn
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            categories.forEach { cat ->
                val kcal = categoryCalories[cat] ?: 0
                val ratio = (kcal.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val barColor = colors[cat] ?: EmeraldAction
                val animatedRatio by animateFloatAsState(
                    targetValue = ratio,
                    animationSpec = tween(durationMillis = 550),
                    label = "cat_bar_${cat.name}"
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (kcal > 0) "$kcal" else "–",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (kcal > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                    ) {
                        val barWidth = size.width * 0.56f
                        val startX = (size.width - barWidth) / 2f
                        val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(startX, 0f),
                            size = Size(barWidth, size.height),
                            cornerRadius = corner
                        )
                        if (animatedRatio > 0f) {
                            val barH = (size.height * animatedRatio).coerceAtLeast(8.dp.toPx())
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(startX, size.height - barH),
                                size = Size(barWidth, barH),
                                cornerRadius = corner
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(barColor)
                        )
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
    }
}
