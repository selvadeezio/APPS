package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiModelMode
import com.example.ai.AiWorkoutRequest
import com.example.ai.AiWorkoutUiState
import com.example.ai.EnergyLevel
import com.example.ai.SorenessArea
import com.example.data.model.BiologicalSex
import com.example.data.model.EquipmentMode
import com.example.data.model.WorkoutFocus
import com.example.data.model.WorkoutPlan
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.SkyHydrate
import com.example.ui.theme.VoltLime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiWorkoutGeneratorSheet(
    defaultEquipmentMode: EquipmentMode,
    fitnessGoalLabel: String,
    userSex: BiologicalSex = BiologicalSex.MALE,
    userAge: Int = 29,
    aiEnabled: Boolean,
    modelMode: AiModelMode,
    isProMember: Boolean,
    ownsLegacyAi: Boolean,
    remainingFreeCredits: Int,
    bonusCredits: Int,
    uiState: AiWorkoutUiState,
    onSelectModelMode: (AiModelMode) -> Unit,
    onOpenPaywall: () -> Unit,
    onWatchRewardedAd: () -> Unit,
    onGenerate: (AiWorkoutRequest) -> Unit,
    onStartWorkout: (WorkoutPlan) -> Unit,
    onInspectWorkout: (WorkoutPlan) -> Unit,
    onResetGenerator: () -> Unit,
    onDismiss: () -> Unit
) {
    var energyLevel by remember { mutableStateOf(EnergyLevel.MODERATE) }
    var sorenessAreas by remember { mutableStateOf(setOf<SorenessArea>()) }
    var equipmentMode by remember { mutableStateOf(defaultEquipmentMode) }
    var durationMinutes by remember { mutableIntStateOf(25) }
    var focus by remember { mutableStateOf(WorkoutFocus.ALL) }
    var extraNotes by remember { mutableStateOf("") }

    fun buildRequest() = AiWorkoutRequest(
        energyLevel = energyLevel,
        sorenessAreas = sorenessAreas,
        equipmentMode = equipmentMode,
        durationMinutes = durationMinutes,
        focus = focus,
        extraNotes = extraNotes,
        fitnessGoalLabel = fitnessGoalLabel,
        userSex = userSex,
        userAge = userAge
    )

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ObsidianInk,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = VoltLime,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    Column {
                        Text("AI Workout Builder", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "Adaptive routines powered by Gemini",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close AI workout builder")
                }
            }

            AiModelCreditsBar(
                aiEnabled = aiEnabled,
                modelMode = modelMode,
                isProMember = isProMember,
                ownsLegacyAi = ownsLegacyAi,
                remainingFreeCredits = remainingFreeCredits,
                bonusCredits = bonusCredits,
                onSelectModelMode = onSelectModelMode,
                onOpenPaywall = onOpenPaywall,
                onWatchRewardedAd = onWatchRewardedAd
            )

            AnimatedContent(targetState = uiState, label = "ai_generator_state") { state ->
                when (state) {
                    is AiWorkoutUiState.Loading -> {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = ObsidianInk,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_loading_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 34.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                CircularProgressIndicator(color = VoltLime, strokeWidth = 3.dp)
                                Text(
                                    text = state.statusMessage,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Matching animated form demos, tempo cues & rest intervals to your energy and recovery.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                            }
                        }
                    }

                    is AiWorkoutUiState.Error -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = CoralBurn.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, CoralBurn.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_error_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CoralBurn)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Could not generate routine",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CoralBurn
                                        )
                                        Text(
                                            text = state.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = onResetGenerator,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                ) {
                                    Text("Edit Inputs")
                                }
                                Button(
                                    onClick = { onGenerate(buildRequest()) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("ai_retry_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Try Again")
                                }
                            }
                        }
                    }

                    is AiWorkoutUiState.Success -> {
                        val workout = state.result.workout
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.testTag("ai_result_card")
                        ) {
                            // Adaptation summary banner
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = ObsidianInk,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(shape = RoundedCornerShape(999.dp), color = VoltLime) {
                                            Text(
                                                text = "TAILORED FOR YOU",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ObsidianInk,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(
                                            text = workout.difficulty.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.72f)
                                        )
                                    }
                                    Text(
                                        text = workout.title,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = state.result.adaptationSummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = VoltLime, modifier = Modifier.size(15.dp))
                                            Text("${workout.estimatedMinutes} min", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = CoralBurn, modifier = Modifier.size(15.dp))
                                            Text("~${workout.estimatedCalories} kcal", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Generated Moves (${workout.exercises.size})",
                                style = MaterialTheme.typography.titleMedium
                            )

                            workout.exercises.forEach { ex ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        ExerciseAnimationCanvas(
                                            animationType = ex.animationType,
                                            equipment = ex.equipment,
                                            compact = true,
                                            modifier = Modifier.size(62.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = ex.name,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${ex.sets} × ${ex.repsOrSeconds} • ${ex.equipment.label}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = ex.breathingCue,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldAction,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = { onStartWorkout(workout) },
                                colors = ButtonDefaults.buttonColors(containerColor = ObsidianInk, contentColor = VoltLime),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(vertical = 14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("ai_start_workout_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Start Guided Workout", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { onInspectWorkout(workout) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text("View Details")
                                }
                                OutlinedButton(
                                    onClick = onResetGenerator,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("ai_new_variation_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Adjust")
                                }
                            }
                        }
                    }

                    AiWorkoutUiState.Idle -> {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            // 1. Energy Level
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("How is your energy today?", style = MaterialTheme.typography.titleSmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    EnergyLevel.entries.forEach { level ->
                                        val selected = energyLevel == level
                                        val icon = when (level) {
                                            EnergyLevel.LOW -> Icons.Rounded.BatterySaver
                                            EnergyLevel.MODERATE -> Icons.Rounded.BatteryStd
                                            EnergyLevel.HIGH -> Icons.Rounded.BatteryChargingFull
                                        }
                                        val accent = when (level) {
                                            EnergyLevel.LOW -> SkyHydrate
                                            EnergyLevel.MODERATE -> EmeraldAction
                                            EnergyLevel.HIGH -> CoralBurn
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (selected) ObsidianInk else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                            border = BorderStroke(1.dp, if (selected) VoltLime else MaterialTheme.colorScheme.outline),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { energyLevel = level }
                                                .testTag("ai_energy_${level.name.lowercase()}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = null,
                                                    tint = if (selected) VoltLime else accent,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Text(
                                                    text = level.label,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = energyLevel.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // 2. Soreness Areas
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (sorenessAreas.isEmpty()) "Any sore or sensitive areas?" else "Avoiding: ${sorenessAreas.joinToString { it.label }}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    FilterChip(
                                        selected = sorenessAreas.isEmpty(),
                                        onClick = { sorenessAreas = emptySet() },
                                        label = { Text("None") }
                                    )
                                    SorenessArea.entries.forEach { area ->
                                        val selected = area in sorenessAreas
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                sorenessAreas = if (selected) sorenessAreas - area else sorenessAreas + area
                                            },
                                            label = { Text(area.label) },
                                            modifier = Modifier.testTag("ai_sore_${area.name.lowercase()}")
                                        )
                                    }
                                }
                            }

                            // 3. Equipment
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Available Equipment", style = MaterialTheme.typography.titleSmall)
                                EquipmentTierToggle(
                                    selectedMode = equipmentMode,
                                    onSelect = { equipmentMode = it }
                                )
                            }

                            // 4. Duration
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Session Duration", style = MaterialTheme.typography.titleSmall)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf(15, 20, 25, 30, 45)) { mins ->
                                        FilterChip(
                                            selected = durationMinutes == mins,
                                            onClick = { durationMinutes = mins },
                                            label = { Text("$mins min") }
                                        )
                                    }
                                }
                            }

                            // 5. Focus Bias
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Workout Focus", style = MaterialTheme.typography.titleSmall)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(WorkoutFocus.entries) { item ->
                                        FilterChip(
                                            selected = focus == item,
                                            onClick = { focus = item },
                                            label = { Text(if (item == WorkoutFocus.ALL) "Auto-Adapt" else item.label) }
                                        )
                                    }
                                }
                            }

                            // 6. Optional Preferences
                            OutlinedTextField(
                                value = extraNotes,
                                onValueChange = { extraNotes = it },
                                label = { Text("Extra preference (optional)") },
                                placeholder = { Text("e.g., no jumping, quiet apartment, extra core") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(2.dp))
                            Button(
                                onClick = { onGenerate(buildRequest()) },
                                colors = ButtonDefaults.buttonColors(containerColor = ObsidianInk, contentColor = VoltLime),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("ai_generate_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Generate Custom Routine",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
