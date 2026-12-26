package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.EquipmentMode
import com.example.data.model.Exercise
import com.example.data.model.WorkoutCatalog
import com.example.data.model.WorkoutPlan
import com.example.ui.FormPulseUiState
import com.example.ui.components.ActiveGenderAgePlanBanner
import com.example.ui.components.CoachAvatar
import com.example.ui.components.DailyGoalAchievementCard
import com.example.ui.components.DynamicCalorieBudgetCard
import com.example.ui.components.EquipmentTierToggle
import com.example.ui.components.ExerciseAnimationCanvas
import com.example.ui.components.HydrationTrackerWidget
import com.example.ui.components.LocalCoilImage
import com.example.ui.components.SmartCoachInsightCard
import com.example.ui.components.SquatPushUpFormGuideCard
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.SkyHydrate
import com.example.ui.theme.VoltLime

@Composable
fun TodayScreen(
    state: FormPulseUiState,
    onSelectDay: (Int) -> Unit,
    onSelectEquipmentMode: (EquipmentMode) -> Unit,
    onStartWorkout: (WorkoutPlan) -> Unit,
    onOpenWorkoutDetail: (WorkoutPlan) -> Unit,
    onPreviewExercise: (Exercise) -> Unit,
    onToggleVoiceMute: () -> Unit,
    onAdjustWater: (Int) -> Unit,
    onOpenDiet: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenAiGenerator: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenWorkouts: () -> Unit,
    onOpenFormGuide: () -> Unit,
    onOpenAiDietGenerator: () -> Unit,
    onOpenCalorieDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dailyWorkout = state.todayDailyWorkout
    val heroImageRes = when (state.equipmentMode) {
        EquipmentMode.NO_EQUIPMENT -> R.drawable.img_no_equipment_1798186823163
        EquipmentMode.HOME_WEIGHTS -> R.drawable.img_with_equipment_1798186823414
        EquipmentMode.FULL_GYM -> R.drawable.img_hero_workout_1798186823768
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with greeting, streak, voice mute toggle & coach avatar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    CoachAvatar(
                        size = 46.dp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenProfile)
                    )
                    Column {
                        Text(
                            text = "COACH DAILY • ${WorkoutCatalog.dayFullNames[state.selectedDayIndex].uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Hi, ${state.profile.name}",
                            style = MaterialTheme.typography.headlineMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Streak chip
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = CoralBurn.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = CoralBurn,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${state.streakDays}d",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = CoralBurn
                            )
                        }
                    }

                    // Theme & Background quick button (48dp hit area)
                    IconButton(
                        onClick = onOpenAppearance,
                        modifier = Modifier.testTag("open_appearance_quick_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = "Theme and background settings",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    // Voice guide quick toggle (48dp accessible hit area)
                    IconButton(
                        onClick = onToggleVoiceMute,
                        modifier = Modifier.testTag("today_voice_toggle")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (state.profile.voiceEnabled) ObsidianInk else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.profile.voiceEnabled) Icons.Rounded.RecordVoiceOver else Icons.Rounded.VolumeOff,
                                    contentDescription = if (state.profile.voiceEnabled) "Mute voice guide" else "Enable voice guide",
                                    tint = if (state.profile.voiceEnabled) VoltLime else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7-day daily schedule strip
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(WorkoutCatalog.dayNames) { idx, label ->
                    val isSelected = idx == state.selectedDayIndex
                    Surface(
                        modifier = Modifier
                            .size(width = 48.dp, height = 56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectDay(idx) }
                            .testTag("day_pill_$idx"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else Color.Transparent)
                            )
                        }
                    }
                }
            }
        }

        // Active Men/Women Age-Based Plan Quick Banner + Daily Streak Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ActiveGenderAgePlanBanner(
                    plan = state.activeDemographicPlan,
                    onExplorePlans = onOpenWorkouts
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickNavPill(
                        icon = Icons.Rounded.FitnessCenter,
                        label = "Plans",
                        onClick = onOpenWorkouts,
                        testTag = "today_nav_plans",
                        modifier = Modifier.weight(1f)
                    )
                    QuickNavPill(
                        icon = Icons.Rounded.AccessibilityNew,
                        label = "Form",
                        onClick = onOpenFormGuide,
                        testTag = "today_nav_form",
                        modifier = Modifier.weight(1f)
                    )
                    QuickNavPill(
                        icon = Icons.Rounded.Timer,
                        label = "Timer",
                        onClick = onOpenTimer,
                        testTag = "today_nav_timer",
                        modifier = Modifier.weight(1f)
                    )
                    QuickNavPill(
                        icon = Icons.Rounded.Restaurant,
                        label = "Diet",
                        onClick = onOpenDiet,
                        testTag = "today_nav_diet",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3-Tier Equipment Toggle (Bodyweight Only | Home Weights | Full Gym)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Equipment Available",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = state.equipmentMode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                EquipmentTierToggle(
                    selectedMode = state.equipmentMode,
                    onSelect = onSelectEquipmentMode
                )
            }
        }

        // Featured Daily Workout Hero Card (dynamically updates with day & equipment!)
        item {
            AnimatedContent(
                targetState = dailyWorkout,
                label = "daily_workout_swap"
            ) { workout ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .clickable { onOpenWorkoutDetail(workout) }
                        .testTag("today_hero_workout_card"),
                    shape = RoundedCornerShape(26.dp),
                    color = ObsidianInk
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 11f)
                    ) {
                        LocalCoilImage(
                            drawableRes = heroImageRes,
                            contentDescription = workout.title,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.25f),
                                            Color.Black.copy(alpha = 0.60f),
                                            Color.Black.copy(alpha = 0.90f)
                                        )
                                    )
                                )
                        )

                        // Top badges
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = VoltLime
                            ) {
                                Text(
                                    text = workout.equipmentMode.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ObsidianInk,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.Black.copy(alpha = 0.55f)
                            ) {
                                Text(
                                    text = workout.difficulty.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Bottom content & CTA
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = workout.title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = workout.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    HeroMetaChip(Icons.Rounded.Schedule, "${workout.estimatedMinutes} min")
                                    HeroMetaChip(Icons.Rounded.LocalFireDepartment, "${workout.estimatedCalories} kcal")
                                }
                                Button(
                                    onClick = { onStartWorkout(workout) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VoltLime,
                                        contentColor = ObsidianInk
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("start_today_workout_button")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Start", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Adaptive daily coach insight reacting to real workout, protein & hydration progress
        item {
            val waterLow = state.todayWaterMl < state.macroTargets.waterMl / 2 && state.todayWorkoutLogs.isNotEmpty()
            SmartCoachInsightCard(
                title = state.smartInsightTitle,
                body = state.smartInsightBody,
                onActionClick = if (state.todayWorkoutLogs.isEmpty()) {
                    { onStartWorkout(dailyWorkout) }
                } else if (waterLow) {
                    { onAdjustWater(250) }
                } else null,
                actionLabel = if (state.todayWorkoutLogs.isEmpty()) "Train" else if (waterLow) "+250ml" else null
            )
        }

        // AI Trainer Quick-Access Cards (AI Workout Trainer + AI Diet Plan Coach)
        item {
            val aiStatusLabel = when {
                !state.profile.aiEnabled -> "AI Off"
                state.profile.isProMember -> "Pro Unlimited"
                state.profile.ownsLegacyAi -> "Owned AI"
                !state.aiModelMode.usesCloud -> "Offline Free"
                else -> "${state.remainingFreeAiCredits + state.profile.aiBonusCredits} credits left"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AiQuickAccessCard(
                    badge = state.aiModelMode.shortLabel.uppercase(),
                    title = "AI Workout Trainer",
                    subtitle = "$aiStatusLabel • ${state.activeDemographicPlan.ageGroup.label} yrs",
                    icon = Icons.Rounded.AutoAwesome,
                    containerColor = EmeraldAction.copy(alpha = 0.12f),
                    borderColor = EmeraldAction.copy(alpha = 0.35f),
                    accentColor = EmeraldAction,
                    onClick = onOpenAiGenerator,
                    testTag = "today_open_ai_generator_button",
                    modifier = Modifier.weight(1f)
                )
                AiQuickAccessCard(
                    badge = "MEAL AI",
                    title = "AI Diet Coach",
                    subtitle = "${state.macroTargets.calories} kcal • ${state.dietPersona.title}",
                    icon = Icons.Rounded.Restaurant,
                    containerColor = SkyHydrate.copy(alpha = 0.12f),
                    borderColor = SkyHydrate.copy(alpha = 0.35f),
                    accentColor = SkyHydrate,
                    onClick = onOpenAiDietGenerator,
                    testTag = "today_open_ai_diet_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Animated Compose Canvas Squat & Push-Up Form & Path Guide
        item {
            SquatPushUpFormGuideCard(
                onOpenFullLibrary = onOpenFormGuide
            )
        }

        // Quick Set Timer & Stopwatch Launcher
        item {
            val t = state.timerState
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenTimer)
                    .testTag("today_open_timer_button"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ObsidianInk,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = VoltLime,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Set Timer & Stopwatch",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = when {
                                t.isRunning -> "Running • ${t.phase.label} ${t.remainingSeconds}s (Set ${t.currentRound}/${t.totalRounds})"
                                t.isStopwatchRunning -> "Stopwatch active • ${com.example.ui.components.formatStopwatchMillis(t.stopwatchMillis)}"
                                else -> "${t.workSeconds}s work • ${t.restSeconds}s rest • ${t.totalRounds} sets"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (t.isRunning || t.isStopwatchRunning) EmeraldAction else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = VoltLime.copy(alpha = 0.25f)
                    ) {
                        Text(
                            text = "Open",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Daily Goal Achievement Rings (Workout, Hydration, Fuel & Weekly Target)
        item {
            DailyGoalAchievementCard(
                workoutDoneToday = state.todayWorkoutLogs.isNotEmpty(),
                todayWorkoutCount = state.todayWorkoutLogs.size,
                todayWaterMl = state.todayWaterMl,
                targetWaterMl = state.macroTargets.waterMl,
                todayProteinGrams = state.todayProteinGrams,
                targetProteinGrams = state.macroTargets.proteinGrams,
                todayCaloriesIn = state.todayCaloriesIn,
                targetCalories = state.macroTargets.calories,
                workoutsThisWeek = state.workoutsThisWeek,
                weeklyWorkoutGoal = state.weeklyWorkoutGoal,
                streakDays = state.streakDays,
                onWorkoutClick = { onStartWorkout(dailyWorkout) }
            )
        }

        // Dynamic Daily Calorie Budget (updates instantly with completed workouts!)
        item {
            DynamicCalorieBudgetCard(
                targets = state.macroTargets,
                caloriesIn = state.todayCaloriesIn,
                proteinIn = state.todayProteinGrams,
                carbsIn = state.todayCarbsGrams,
                fatIn = state.todayFatGrams,
                onActionClick = onOpenCalorieDashboard,
                actionLabel = "Open Calorie & Macro Dashboard"
            )
        }

        // Daily Water Intake Tracker Widget
        item {
            HydrationTrackerWidget(
                currentMl = state.todayWaterMl,
                targetMl = state.macroTargets.waterMl,
                workoutBurnBonusKcal = state.macroTargets.workoutBurnBonus,
                onAdjustWater = onAdjustWater,
                testTagPrefix = "today_hydration"
            )
        }

        // Completed Today Banner (if user logged a workout)
        if (state.todayWorkoutLogs.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = EmeraldAction.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldAction)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${state.todayWorkoutLogs.size} workout${if (state.todayWorkoutLogs.size > 1) "s" else ""} completed today",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldAction
                            )
                            Text(
                                text = "+${state.todayCaloriesBurned} kcal added to your daily nutrition allowance",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Today's Exercise Lineup header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Today's Form Lineup",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Tap any move for animated model & voice cues",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${dailyWorkout.exercises.size} moves",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Exercise cards with live looping mini model previews
        items(dailyWorkout.exercises, key = { "${dailyWorkout.id}_${it.id}" }) { exercise ->
            ExerciseLineupRow(
                exercise = exercise,
                onClick = { onPreviewExercise(exercise) }
            )
        }

        // Post-workout meal recommendation snippet
        if (state.recommendedNextMeals.isNotEmpty()) {
            item {
                val topMeal = state.recommendedNextMeals.first()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenDiet),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SMART POST-WORKOUT PICK",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldAction
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(text = topMeal.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${topMeal.calories} kcal • ${topMeal.proteinGrams}g protein • ${state.dietPersona.title}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open diet plan",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun HeroMetaChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = VoltLime, modifier = Modifier.size(16.dp))
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = Color.White)
    }
}

@Composable
private fun QuickNavPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AiQuickAccessCard(
    badge: String,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    borderColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = ObsidianInk,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = VoltLime,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accentColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accentColor,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ExerciseLineupRow(
    exercise: Exercise,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("exercise_row_${exercise.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExerciseAnimationCanvas(
                animationType = exercise.animationType,
                equipment = exercise.equipment,
                compact = true,
                modifier = Modifier.size(72.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${exercise.sets} sets × ${exercise.repsOrSeconds} • ${exercise.equipment.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = exercise.primaryMuscles.first().label,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "~${exercise.caloriesPerSet * exercise.sets} kcal",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoralBurn,
                        modifier = Modifier.padding(vertical = 3.dp)
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.RecordVoiceOver,
                contentDescription = "Preview animated form and voice guide",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(20.dp)
            )
        }
    }
}
