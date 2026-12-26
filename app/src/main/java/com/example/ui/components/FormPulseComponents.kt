package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DailyCaloriePoint
import com.example.data.model.EquipmentMode
import com.example.data.model.Exercise
import com.example.data.model.MacroTargets
import com.example.data.model.MealCategory
import com.example.data.model.MealPlanItem
import com.example.ui.theme.AmberCarbs
import com.example.ui.theme.BerryFat
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.SkyHydrate
import com.example.ui.theme.VoltLime

@Composable
fun LocalCoilImage(
    drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun CoachAvatar(size: Dp = 44.dp, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        border = BorderStroke(2.dp, VoltLime)
    ) {
        LocalCoilImage(
            drawableRes = R.drawable.img_coach_avatar_1798186825689,
            contentDescription = "Personal trainer avatar",
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * 3-tier dynamic equipment mode switcher:
 * Bodyweight Only | Home Weights | Full Gym
 */
@Composable
fun EquipmentTierToggle(
    selectedMode: EquipmentMode,
    onSelect: (EquipmentMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            EquipmentMode.entries.forEach { mode ->
                val isSelected = mode == selectedMode
                val icon: ImageVector = when (mode) {
                    EquipmentMode.NO_EQUIPMENT -> Icons.Rounded.AccessibilityNew
                    EquipmentMode.HOME_WEIGHTS -> Icons.Rounded.Home
                    EquipmentMode.FULL_GYM -> Icons.Rounded.FitnessCenter
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(mode) }
                        .testTag("equipment_mode_${mode.name.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = mode.label,
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = mode.shortLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dynamic Calorie Budget Card displaying live workout burn adjustment formula:
 * Base Target + Workout Burn = Daily Allowance − Eaten = Remaining
 */
@Composable
fun DynamicCalorieBudgetCard(
    targets: MacroTargets,
    caloriesIn: Int,
    proteinIn: Int,
    carbsIn: Int,
    fatIn: Int,
    modifier: Modifier = Modifier,
    onActionClick: (() -> Unit)? = null,
    actionLabel: String = "Open Diet Plan"
) {
    val remaining = targets.calories - caloriesIn
    val progress = (caloriesIn.toFloat() / targets.calories.coerceAtLeast(1).toFloat()).coerceIn(0f, 1.15f)
    val ringColor = if (remaining >= 0) EmeraldAction else CoralBurn
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DYNAMIC CALORIE BUDGET",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (remaining >= 0) "$remaining kcal left" else "${-remaining} kcal over",
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (remaining >= 0) MaterialTheme.colorScheme.onSurface else CoralBurn
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${targets.baseCalories} base + ${targets.workoutBurnBonus} workout = ${targets.calories} goal",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (targets.workoutBurnBonus > 0) EmeraldAction else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Calorie progress ring
                Box(modifier = Modifier.size(76.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 9.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 360f * progress.coerceAtMost(1f),
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(progress * 100).toInt().coerceAtMost(999)}%",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "eaten",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4-step breakdown pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BudgetMiniPill("Base", "${targets.baseCalories}", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                BudgetMiniPill("Burned", "+${targets.workoutBurnBonus}", CoralBurn, Modifier.weight(1f))
                BudgetMiniPill("Eaten", "$caloriesIn", SkyHydrate, Modifier.weight(1f))
                BudgetMiniPill("Goal", "${targets.calories}", EmeraldAction, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MacroProgressBar("Protein", proteinIn, targets.proteinGrams, EmeraldAction, Modifier.weight(1f))
                MacroProgressBar("Carbs", carbsIn, targets.carbsGrams, AmberCarbs, Modifier.weight(1f))
                MacroProgressBar("Fat", fatIn, targets.fatGrams, BerryFat, Modifier.weight(1f))
            }

            if (onActionClick != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onActionClick)
                        .testTag("calorie_card_action"),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetMiniPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = color, maxLines = 1)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    current: Int,
    target: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val pct = (current.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
            Text(text = "${current}/${target}g", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(5.dp))
        LinearProgressIndicator(
            progress = { pct },
            color = color,
            trackColor = color.copy(alpha = 0.16f),
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(99.dp))
        )
    }
}

@Composable
fun VoiceWaveIndicator(isSpeaking: Boolean, tint: Color = VoltLime, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "voice_wave")
    val bar1 by transition.animateFloat(
        0.3f, 1f,
        infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "b1"
    )
    val bar2 by transition.animateFloat(
        0.5f, 0.95f,
        infiniteRepeatable(tween(310), RepeatMode.Reverse),
        label = "b2"
    )
    val bar3 by transition.animateFloat(
        0.25f, 0.85f,
        infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "b3"
    )
    Row(
        modifier = modifier.height(18.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(bar1, bar2, bar3).forEach { factor ->
            val h = if (isSpeaking) (4 + 14 * factor).dp else 5.dp
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(h)
                    .clip(RoundedCornerShape(99.dp))
                    .background(if (isSpeaking) tint else tint.copy(alpha = 0.45f))
            )
        }
    }
}

@Composable
fun WeeklyCalorieChart(
    points: List<DailyCaloriePoint>,
    dailyGoal: Int,
    modifier: Modifier = Modifier
) {
    val maxVal = maxOf(
        dailyGoal,
        points.maxOfOrNull { maxOf(it.caloriesIn, it.caloriesBurned) } ?: 0,
        1000
    ).toFloat()

    val lineColor = MaterialTheme.colorScheme.outline
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot("Calories Eaten", SkyHydrate)
            LegendDot("Workout Burned", CoralBurn)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            val w = size.width
            val h = size.height
            val slotW = w / points.size.coerceAtLeast(1)

            // Dashed/subtle goal reference line
            val goalY = h - (dailyGoal / maxVal).coerceIn(0f, 1f) * (h - 14f)
            drawLine(
                color = lineColor,
                start = Offset(0f, goalY),
                end = Offset(w, goalY),
                strokeWidth = 2f
            )

            points.forEachIndexed { idx, pt ->
                val centerX = idx * slotW + slotW * 0.5f
                val barW = (slotW * 0.28f).coerceAtMost(24f)

                val inH = (pt.caloriesIn / maxVal).coerceIn(0f, 1f) * (h - 14f)
                val burnH = (pt.caloriesBurned / maxVal).coerceIn(0f, 1f) * (h - 14f)

                // Eaten bar
                drawRoundRect(
                    color = SkyHydrate,
                    topLeft = Offset(centerX - barW - 2f, h - inH.coerceAtLeast(6f)),
                    size = Size(barW, inH.coerceAtLeast(6f)),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Burned bar
                drawRoundRect(
                    color = CoralBurn,
                    topLeft = Offset(centerX + 2f, h - burnH.coerceAtLeast(6f)),
                    size = Size(barW, burnH.coerceAtLeast(6f)),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            points.forEach { pt ->
                Text(
                    text = pt.dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ---------------- MODAL SHEETS ----------------

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExerciseDetailSheet(
    exercise: Exercise,
    onDismiss: () -> Unit,
    onSpeakCue: () -> Unit
) {
    var animPlaying by remember { mutableStateOf(true) }
    var animSpeed by remember { mutableStateOf(1.0f) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = exercise.name, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "${exercise.sets} sets × ${exercise.repsOrSeconds} • ${exercise.equipment.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close exercise preview")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ExerciseAnimationCanvas(
                animationType = exercise.animationType,
                equipment = exercise.equipment,
                isPlaying = animPlaying,
                speed = animSpeed,
                tempoLabel = exercise.tempoLabel,
                onTogglePlay = { animPlaying = !animPlaying },
                onCycleSpeed = {
                    animSpeed = when (animSpeed) {
                        0.5f -> 1.0f
                        1.0f -> 1.5f
                        else -> 0.5f
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Voice Guide Cue Button
            Button(
                onClick = onSpeakCue,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ObsidianInk,
                    contentColor = VoltLime
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("preview_voice_cue_button")
            ) {
                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Play Voice Coaching Cue", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(14.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                exercise.primaryMuscles.forEach { muscle ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = muscle.label,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = CoralBurn.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = CoralBurn, modifier = Modifier.size(14.dp))
                        Text(
                            text = "~${exercise.caloriesPerSet * exercise.sets} kcal",
                            style = MaterialTheme.typography.labelMedium,
                            color = CoralBurn
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Air, contentDescription = null, tint = SkyHydrate)
                    Column {
                        Text("Breathing Cue", style = MaterialTheme.typography.labelLarge)
                        Text(exercise.breathingCue, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Key Form Cues", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            exercise.formCues.forEach { cue ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldAction, modifier = Modifier.size(18.dp))
                    Text(text = cue, style = MaterialTheme.typography.bodyLarge)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Modification: ${exercise.modification}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealRecipeSheet(
    meal: MealPlanItem,
    isLogged: Boolean,
    onDismiss: () -> Unit,
    onToggleLog: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(999.dp), color = EmeraldAction.copy(alpha = 0.14f)) {
                    Text(
                        text = "${meal.category.label} • ${meal.benefitTag}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldAction,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close meal details")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = meal.name, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = meal.description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BudgetMiniPill("Calories", "${meal.calories}", CoralBurn, Modifier.weight(1f))
                BudgetMiniPill("Protein", "${meal.proteinGrams}g", EmeraldAction, Modifier.weight(1f))
                BudgetMiniPill("Carbs", "${meal.carbsGrams}g", AmberCarbs, Modifier.weight(1f))
                BudgetMiniPill("Fat", "${meal.fatGrams}g", BerryFat, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${meal.prepMinutes} min prep • ${meal.fiberGrams}g fiber", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(14.dp))
            Text("Ingredients", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            meal.ingredients.forEach { ing ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(EmeraldAction))
                    Text(text = ing, style = MaterialTheme.typography.bodyLarge)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    onToggleLog()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLogged) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                    contentColor = if (isLogged) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("recipe_log_toggle_button")
            ) {
                Icon(if (isLogged) Icons.Rounded.CheckCircle else Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isLogged) "Logged Today — Tap to Remove" else "Log Meal (+${meal.calories} kcal)", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddMealSheet(
    onDismiss: () -> Unit,
    onAddMeal: (name: String, category: MealCategory, calories: Int, protein: Int, carbs: Int, fat: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(MealCategory.LUNCH) }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Log Custom Meal", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Track anything you eat — FormPulse automatically recalculates your remaining daily calories.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Meal or snack name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_meal_name_input")
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MealCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            OutlinedTextField(
                value = calories,
                onValueChange = { calories = it.filter(Char::isDigit) },
                label = { Text("Calories (kcal)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_meal_calories_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = protein,
                    onValueChange = { protein = it.filter(Char::isDigit) },
                    label = { Text("Protein (g)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = carbs,
                    onValueChange = { carbs = it.filter(Char::isDigit) },
                    label = { Text("Carbs (g)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = fat,
                    onValueChange = { fat = it.filter(Char::isDigit) },
                    label = { Text("Fat (g)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            val parsedCalories = calories.toIntOrNull() ?: 0
            Button(
                onClick = {
                    onAddMeal(
                        name,
                        category,
                        parsedCalories,
                        protein.toIntOrNull() ?: 0,
                        carbs.toIntOrNull() ?: 0,
                        fat.toIntOrNull() ?: 0
                    )
                },
                enabled = name.isNotBlank() && parsedCalories > 0,
                contentPadding = PaddingValues(vertical = 14.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_custom_meal_button")
            ) {
                Text("Save Meal to Today's Log", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
