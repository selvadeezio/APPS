package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DemographicPlan
import com.example.data.model.EquipmentMode
import com.example.data.model.WorkoutCatalog
import com.example.data.model.WorkoutFocus
import com.example.data.model.WorkoutPlan
import com.example.ui.FormPulseUiState
import com.example.ui.components.ExerciseAnimationCanvas
import com.example.ui.components.GenderAgePlansCard
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.VoltLime

@Composable
fun WorkoutsScreen(
    state: FormPulseUiState,
    onSelectEquipmentFilter: (EquipmentMode?) -> Unit,
    onSelectFocusFilter: (WorkoutFocus) -> Unit,
    onOpenWorkoutDetail: (WorkoutPlan) -> Unit,
    onStartWorkout: (WorkoutPlan) -> Unit,
    onOpenTimer: () -> Unit,
    onOpenAiGenerator: () -> Unit,
    onOpenFormGuide: () -> Unit,
    onApplyDemographicPlan: (DemographicPlan) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFilterMode = state.workoutLibraryFilterMode
    val filtered = remember(activeFilterMode, state.selectedFocusFilter) {
        WorkoutCatalog.allWorkouts.filter { workout ->
            val modeOk = activeFilterMode == null || workout.equipmentMode == activeFilterMode
            val focusOk = state.selectedFocusFilter == WorkoutFocus.ALL || workout.focus == state.selectedFocusFilter
            modeOk && focusOk
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Workout Library", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Browse bodyweight, home-weight & full-gym guided sessions",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Separate Men's & Women's Plans tailored by Age Group
        item {
            GenderAgePlansCard(
                currentSex = state.biologicalSex,
                currentAge = state.profile.age,
                onApplyPlan = onApplyDemographicPlan,
                onOpenWorkoutDetail = onOpenWorkoutDetail,
                onStartWorkout = onStartWorkout
            )
        }

        // Gemini AI Custom Routine Generator Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenAiGenerator)
                    .testTag("workouts_open_ai_generator_button"),
                shape = RoundedCornerShape(20.dp),
                color = EmeraldAction.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ObsidianInk,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = VoltLime, modifier = Modifier.size(22.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "AI Workout Generator",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            "Custom routines for your energy, soreness & gear",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = EmeraldAction) {
                        Text(
                            "Create",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Quick Set Timer & Stopwatch Utility Banner
        item {
            val t = state.timerState
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenTimer)
                    .testTag("workouts_open_timer_button"),
                shape = RoundedCornerShape(20.dp),
                color = ObsidianInk
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VoltLime.copy(alpha = 0.16f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = VoltLime, modifier = Modifier.size(22.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Interval Timer & Stopwatch",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = androidx.compose.ui.graphics.Color.White
                        )
                        Text(
                            "${t.workSeconds}s work • ${t.restSeconds}s rest • ${t.totalRounds} sets • Completion chimes",
                            style = MaterialTheme.typography.bodySmall,
                            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = VoltLime) {
                        Text(
                            "Launch",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Animated Exercise Form Guide Demonstrations Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenFormGuide)
                    .testTag("workouts_open_form_guide_button"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.AccessibilityNew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Animated Form Guides",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            "Slow-mo posture demos, phase cues & Do/Avoid tips",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        "Explore",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }

        // Equipment tier filter chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = activeFilterMode == null,
                        onClick = { onSelectEquipmentFilter(null) },
                        label = { Text("All Gear") }
                    )
                }
                items(EquipmentMode.entries) { mode ->
                    FilterChip(
                        selected = activeFilterMode == mode,
                        onClick = { onSelectEquipmentFilter(mode) },
                        label = { Text(mode.label) }
                    )
                }
            }
        }

        // Focus filter chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WorkoutFocus.entries) { focus ->
                    FilterChip(
                        selected = state.selectedFocusFilter == focus,
                        onClick = { onSelectFocusFilter(focus) },
                        label = { Text(focus.label) }
                    )
                }
            }
        }

        item {
            Text(
                text = "${filtered.size} guided workout${if (filtered.size == 1) "" else "s"}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(filtered, key = { it.id }) { workout ->
            WorkoutLibraryCard(
                workout = workout,
                onClick = { onOpenWorkoutDetail(workout) },
                onStart = { onStartWorkout(workout) }
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun WorkoutLibraryCard(
    workout: WorkoutPlan,
    onClick: () -> Unit,
    onStart: () -> Unit
) {
    val leadExercise = workout.exercises.first()
    val badgeColor = when (workout.equipmentMode) {
        EquipmentMode.NO_EQUIPMENT -> EmeraldAction
        EquipmentMode.HOME_WEIGHTS -> CoralBurn
        EquipmentMode.FULL_GYM -> ObsidianInk
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("library_workout_${workout.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExerciseAnimationCanvas(
                animationType = leadExercise.animationType,
                equipment = leadExercise.equipment,
                compact = true,
                modifier = Modifier.size(86.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = badgeColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = workout.equipmentMode.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (workout.equipmentMode == EquipmentMode.FULL_GYM) MaterialTheme.colorScheme.onSurface else badgeColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (workout.dayIndex != null) {
                        Text(
                            text = WorkoutCatalog.dayNames[workout.dayIndex],
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "EXPRESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAction
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = workout.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = workout.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${workout.estimatedMinutes}m", style = MaterialTheme.typography.labelSmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(14.dp), tint = CoralBurn)
                        Text("${workout.estimatedCalories} kcal", style = MaterialTheme.typography.labelSmall, color = CoralBurn)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onStart)
                    .testTag("library_start_${workout.id}"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianInk,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Start ${workout.title}",
                            tint = VoltLime,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
