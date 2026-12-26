package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DailyCaloriePoint
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.SkyHydrate
import kotlin.math.PI
import kotlin.math.sin

/**
 * Interactive daily hydration tracker widget with an animated liquid-wave vessel gauge,
 * tappable 250 ml glass indicators, quick-add bottle presets, and workout replenishment note.
 */
@Composable
fun HydrationTrackerWidget(
    currentMl: Int,
    targetMl: Int,
    workoutBurnBonusKcal: Int,
    onAdjustWater: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showQuickPresets: Boolean = true,
    testTagPrefix: String = "hydration"
) {
    val haptic = LocalHapticFeedback.current
    val safeTarget = targetMl.coerceAtLeast(500)
    val rawFraction = (currentMl.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = rawFraction,
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.78f),
        label = "water_fill"
    )
    val goalReached = currentMl >= safeTarget
    val accentColor = if (goalReached) EmeraldAction else SkyHydrate
    val remainingMl = (safeTarget - currentMl).coerceAtLeast(0)
    val workoutExtraMl = (workoutBurnBonusKcal * 1.1f).toInt()
    val totalGlasses = (safeTarget / 250).coerceIn(6, 12)
    val filledGlasses = (currentMl / 250).coerceIn(0, totalGlasses)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_widget"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (goalReached) EmeraldAction.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Animated Liquid-Wave Vessel Gauge
                HydrationWaveVessel(
                    fillFraction = animatedFraction,
                    percentText = "${((currentMl.toFloat() / safeTarget) * 100).toInt().coerceAtMost(999)}%",
                    accentColor = accentColor,
                    modifier = Modifier.size(84.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "DAILY HYDRATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor
                        )
                        if (goalReached) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Hydration goal reached",
                                tint = EmeraldAction,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = String.format("%.2f L", currentMl / 1000f),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "/ ${String.format("%.1f L", safeTarget / 1000f)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }

                    Text(
                        text = if (goalReached) {
                            "Daily hydration goal complete!"
                        } else {
                            "$remainingMl ml remaining • $filledGlasses/$totalGlasses glasses"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (goalReached) EmeraldAction else MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (workoutExtraMl > 0) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SkyHydrate.copy(alpha = 0.12f),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = "Includes +$workoutExtraMl ml workout recovery",
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyHydrate,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Interactive 250 ml Glass Progress Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (index in 1..totalGlasses) {
                    val isFilled = index <= filledGlasses
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val targetForGlass = index * 250
                                val delta = if (isFilled && index == filledGlasses) {
                                    -250
                                } else {
                                    targetForGlass - currentMl
                                }
                                onAdjustWater(delta)
                            }
                            .testTag("${testTagPrefix}_glass_$index"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalDrink,
                            contentDescription = "Glass $index (${index * 250} ml)",
                            tint = if (isFilled) accentColor else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Quick-Add Preset Action Row
            if (showQuickPresets) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAdjustWater(-250)
                            },
                            enabled = currentMl > 0,
                            modifier = Modifier.testTag("${testTagPrefix}_minus_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Remove 250 ml",
                                tint = if (currentMl > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    QuickWaterButton(
                        label = "+250 ml",
                        accentColor = accentColor,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAdjustWater(250)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${testTagPrefix}_plus_250")
                    )
                    QuickWaterButton(
                        label = "+500 ml",
                        accentColor = accentColor,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAdjustWater(500)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${testTagPrefix}_plus_500")
                    )
                    QuickWaterButton(
                        label = "+750 ml",
                        accentColor = accentColor,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAdjustWater(750)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${testTagPrefix}_plus_750")
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickWaterButton(
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = accentColor.copy(alpha = 0.14f),
            contentColor = accentColor
        ),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
        modifier = modifier.height(48.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1
        )
    }
}

@Composable
private fun HydrationWaveVessel(
    fillFraction: Float,
    percentText: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave_shift")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val trackBg = MaterialTheme.colorScheme.surfaceVariant
    val onTextColor = if (fillFraction > 0.52f) Color.White else MaterialTheme.colorScheme.onSurface

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val corner = 22.dp.toPx()

            val vesselPath = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = 0f, top = 0f, right = w, bottom = h,
                        radiusX = corner, radiusY = corner
                    )
                )
            }

            // Background vessel
            drawPath(path = vesselPath, color = trackBg)

            // Animated water waves clipped cleanly inside rounded vessel
            clipPath(vesselPath) {
                val baseWaterY = h * (1f - fillFraction.coerceIn(0f, 1f))
                val amp = if (fillFraction <= 0.02f || fillFraction >= 0.99f) 0f else 5.dp.toPx()

                // Secondary subtle rear wave
                val backWave = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, baseWaterY)
                    val steps = 24
                    for (i in 0..steps) {
                        val x = w * (i / steps.toFloat())
                        val y = baseWaterY + sin(wavePhase + 1.4f + (i / steps.toFloat()) * 2f * PI.toFloat()) * (amp * 0.8f)
                        lineTo(x, y)
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(path = backWave, color = accentColor.copy(alpha = 0.45f))

                // Primary front wave
                val frontWave = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, baseWaterY)
                    val steps = 24
                    for (i in 0..steps) {
                        val x = w * (i / steps.toFloat())
                        val y = baseWaterY + sin(wavePhase + (i / steps.toFloat()) * 2f * PI.toFloat()) * amp
                        lineTo(x, y)
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(
                    path = frontWave,
                    brush = Brush.verticalGradient(
                        colors = listOf(accentColor.copy(alpha = 0.95f), accentColor),
                        startY = baseWaterY,
                        endY = h
                    )
                )
            }

            // Crisp border outline
            drawRoundRect(
                color = accentColor.copy(alpha = 0.55f),
                topLeft = Offset(1f, 1f),
                size = Size(w - 2f, h - 2f),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.WaterDrop,
                contentDescription = null,
                tint = onTextColor.copy(alpha = 0.9f),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = percentText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = onTextColor
            )
        }
    }
}

/**
 * Compact 7-day hydration bar chart showing daily water logs vs. target line.
 */
@Composable
fun WeeklyHydrationChart(
    points: List<DailyCaloriePoint>,
    dailyTargetMl: Int,
    modifier: Modifier = Modifier
) {
    val safeTarget = dailyTargetMl.coerceAtLeast(1000)
    val maxVal = maxOf(safeTarget, points.maxOfOrNull { it.waterMl } ?: 0).toFloat()
    val goalLineColor = MaterialTheme.colorScheme.outline
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(SkyHydrate))
                Text("Daily Water", style = MaterialTheme.typography.bodySmall, color = labelColor)
            }
            Text(
                text = "Goal: ${String.format("%.1f L", safeTarget / 1000f)}",
                style = MaterialTheme.typography.labelSmall,
                color = labelColor
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            val w = size.width
            val h = size.height
            val slotW = w / points.size.coerceAtLeast(1)

            val goalY = h - (safeTarget / maxVal).coerceIn(0f, 1f) * (h - 10f)
            drawLine(
                color = goalLineColor,
                start = Offset(0f, goalY),
                end = Offset(w, goalY),
                strokeWidth = 2f
            )

            points.forEachIndexed { idx, pt ->
                val centerX = idx * slotW + slotW * 0.5f
                val barW = (slotW * 0.44f).coerceAtMost(32f)
                val barH = (pt.waterMl / maxVal).coerceIn(0f, 1f) * (h - 10f)
                val barColor = if (pt.waterMl >= safeTarget) EmeraldAction else SkyHydrate

                drawRoundRect(
                    color = barColor.copy(alpha = if (pt.waterMl > 0) 1f else 0.25f),
                    topLeft = Offset(centerX - barW / 2f, h - barH.coerceAtLeast(6f)),
                    size = Size(barW, barH.coerceAtLeast(6f)),
                    cornerRadius = CornerRadius(8f, 8f)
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
