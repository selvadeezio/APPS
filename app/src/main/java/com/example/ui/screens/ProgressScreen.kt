package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import com.example.BuildConfig
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.FormPulseRepository
import com.example.data.local.UserProfileEntity
import com.example.data.model.ActivityLevel
import com.example.data.model.BiologicalSex
import com.example.data.model.DietPersona
import com.example.data.model.EquipmentMode
import com.example.data.model.FitnessGoal
import com.example.ui.FormPulseUiState
import com.example.ai.AiModelMode
import com.example.ui.components.AchievementBadgesCard
import com.example.ui.components.AiPreferencesCard
import com.example.ui.components.BodyMeasurementTrackerCard
import com.example.ui.components.CoachAvatar
import com.example.ui.components.EquipmentTierToggle
import com.example.ui.components.WeeklyCalorieChart
import com.example.ui.components.WeeklyHydrationChart
import com.example.ui.components.WeightTrendChart
import com.example.ui.components.WorkoutStreakCalendarCard
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.SkyHydrate

@Composable
fun ProgressScreen(
    state: FormPulseUiState,
    onEditProfile: () -> Unit,
    onLogWeightClick: () -> Unit,
    onLogBodyMeasurementClick: () -> Unit,
    onDeleteBodyMeasurement: (String) -> Unit,
    onSelectEquipmentMode: (EquipmentMode) -> Unit,
    onUpdateVoiceSettings: (enabled: Boolean, rate: Float, autoCues: Boolean, haptics: Boolean) -> Unit,
    onOpenAppearanceSettings: () -> Unit,
    onToggleAiEnabled: (Boolean) -> Unit,
    onToggleOwnsLegacyAi: (Boolean) -> Unit,
    onSelectAiModelMode: (AiModelMode) -> Unit,
    onOpenProPaywall: () -> Unit,
    onWatchRewardedAd: () -> Unit,
    onDeleteWorkoutLog: (Int) -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetConfirm by remember { mutableStateOf(false) }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset all local progress?") },
            text = { Text("This clears your workout history, meal logs, water records, weight logs, and body measurements stored on this device.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralBurn)
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CoachAvatar(size = 58.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.profile.name, style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "${state.fitnessGoal.label} • ${state.dietPersona.title}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldAction
                        )
                        Text(
                            text = "${state.profile.heightCm} cm • ${state.profile.weightKg.toInt()} kg • ${state.macroTargets.baseCalories} kcal base",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onEditProfile, modifier = Modifier.testTag("edit_profile_button")) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit profile")
                    }
                }
            }
        }

        // Default Equipment Setting
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Default Workout Equipment", style = MaterialTheme.typography.titleMedium)
                EquipmentTierToggle(
                    selectedMode = state.equipmentMode,
                    onSelect = onSelectEquipmentMode
                )
            }
        }

        // 4 KPI Summary Grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(Icons.Rounded.EmojiEvents, "${state.streakDays}d", "Current Streak", CoralBurn, Modifier.weight(1f))
                StatCard(Icons.Rounded.FitnessCenter, "${state.totalWorkoutsCompleted}", "Workouts Done", EmeraldAction, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(Icons.Rounded.LocalFireDepartment, "${state.totalCaloriesBurnedAllTime}", "Total kcal Burn", CoralBurn, Modifier.weight(1f))
                StatCard(Icons.Rounded.Schedule, "${state.totalMinutesTrainedAllTime}m", "Minutes Trained", SkyHydrate, Modifier.weight(1f))
            }
        }

        // Interactive Monthly Workout Streak Calendar
        item {
            WorkoutStreakCalendarCard(
                activityByDate = state.activityByDate,
                currentStreakDays = state.streakDays,
                longestStreakDays = state.longestStreakDays,
                totalActiveDays = state.totalActiveDays
            )
        }

        // Milestone Achievement Badges
        item {
            AchievementBadgesCard(badges = state.achievementBadges)
        }

        // Weekly Calorie Intake vs Burn Chart
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("7-Day Calorie Balance", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Compares food logged vs. workout calories burned",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    WeeklyCalorieChart(
                        points = state.weeklySeries,
                        dailyGoal = state.macroTargets.calories
                    )
                }
            }
        }

        // 7-Day Hydration Consistency Chart
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("7-Day Hydration", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Daily water intake compared against your adjusted goal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    WeeklyHydrationChart(
                        points = state.weeklySeries,
                        dailyTargetMl = state.macroTargets.waterMl
                    )
                }
            }
        }

        // Body Weight Trend Chart & Quick Weigh-In
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Body Weight Trend", style = MaterialTheme.typography.titleLarge)
                            val delta = state.smartWeightDeltaKg
                            Text(
                                text = if (delta != null) {
                                    val sign = if (delta > 0f) "+" else ""
                                    "${String.format("%.1f", state.latestWeightKg)} kg ($sign${String.format("%.1f", delta)} kg change)"
                                } else {
                                    "${String.format("%.1f", state.latestWeightKg)} kg current"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (delta != null && delta <= 0f) EmeraldAction else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onLogWeightClick,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_log_weight_button")
                        ) {
                            Text("Log Weight", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    WeightTrendChart(
                        logs = state.allWeightLogs,
                        fallbackWeightKg = state.latestWeightKg
                    )
                }
            }
        }

        // Body Measurements & Composition Tracker (weight, body fat %, muscle circumferences)
        item {
            BodyMeasurementTrackerCard(
                measurements = state.allBodyMeasurements,
                fallbackWeightKg = state.latestWeightKg,
                onLogMeasurementClick = onLogBodyMeasurementClick,
                onDeleteMeasurement = onDeleteBodyMeasurement
            )
        }

        // Voice Coach Settings
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = EmeraldAction)
                        Text("Voice Coach & Guidance", style = MaterialTheme.typography.titleLarge)
                    }

                    ToggleSettingRow(
                        title = "Voice Guidance Enabled",
                        subtitle = "Speak exercise cues, breathing & countdowns",
                        checked = state.profile.voiceEnabled,
                        onCheckedChange = {
                            onUpdateVoiceSettings(it, state.profile.voiceRate, state.profile.voiceAutoCues, state.profile.hapticEnabled)
                        }
                    )
                    ToggleSettingRow(
                        title = "Auto Halfway & Rest Cues",
                        subtitle = "Announce transitions automatically",
                        checked = state.profile.voiceAutoCues,
                        onCheckedChange = {
                            onUpdateVoiceSettings(state.profile.voiceEnabled, state.profile.voiceRate, it, state.profile.hapticEnabled)
                        }
                    )
                    ToggleSettingRow(
                        title = "Haptic Set Feedback",
                        subtitle = "Subtle vibration when completing sets",
                        checked = state.profile.hapticEnabled,
                        onCheckedChange = {
                            onUpdateVoiceSettings(state.profile.voiceEnabled, state.profile.voiceRate, state.profile.voiceAutoCues, it)
                        }
                    )

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Voice Speed", style = MaterialTheme.typography.titleSmall)
                            Text(
                                String.format("%.2fx", state.profile.voiceRate),
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldAction
                            )
                        }
                        Slider(
                            value = state.profile.voiceRate,
                            onValueChange = {
                                onUpdateVoiceSettings(state.profile.voiceEnabled, it, state.profile.voiceAutoCues, state.profile.hapticEnabled)
                            },
                            valueRange = 0.8f..1.35f,
                            modifier = Modifier.testTag("voice_rate_slider")
                        )
                    }
                }
            }
        }

        // Theme & Background Customization Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Theme & Background", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${state.themeMode.label} • ${state.accentTheme.label} • ${state.backgroundPreset.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenAppearanceSettings,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("open_appearance_settings_button")
                    ) {
                        Text("Customize")
                    }
                }
            }
        }

        // AI Engine, Mobile Models & Hybrid Freemium Settings Card
        item {
            AiPreferencesCard(
                aiEnabled = state.profile.aiEnabled,
                modelMode = state.aiModelMode,
                isProMember = state.profile.isProMember,
                ownsLegacyAi = state.profile.ownsLegacyAi,
                billingPlan = state.subscriptionPlan,
                remainingFreeCredits = state.remainingFreeAiCredits,
                bonusCredits = state.profile.aiBonusCredits,
                onToggleAiEnabled = onToggleAiEnabled,
                onToggleOwnsLegacyAi = onToggleOwnsLegacyAi,
                onSelectModelMode = onSelectAiModelMode,
                onOpenPaywall = onOpenProPaywall,
                onWatchRewardedAd = onWatchRewardedAd
            )
        }

        // Completed Workout History
        item {
            Text(
                text = "Completed Sessions (${state.allWorkoutLogs.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (state.allWorkoutLogs.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Finish your first guided workout to see your history and streak climb here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(state.allWorkoutLogs.take(20), key = { "wlog_${it.id}" }) { log ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.workoutTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${log.dateKey} • ${log.durationSeconds / 60}m • ${log.caloriesBurned} kcal burned",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteWorkoutLog(log.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete workout log", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // App Version, Data Privacy & Health Disclaimer (Publish Readiness)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("about_privacy_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = EmeraldAction,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "About FormPulse • v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        text = "Privacy: Your profile, workout logs, meals, water intake, weight, and body measurements are stored locally on your device. Cloud AI features send only the preferences you choose when generating a plan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Health Disclaimer: FormPulse provides general fitness and nutrition guidance for educational purposes only and is not medical advice. Consult a qualified professional before starting any new exercise or diet program.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { showResetConfirm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_progress_button")
            ) {
                Text("Reset Local History", color = CoralBurn)
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun StatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileEditorSheet(
    profile: UserProfileEntity,
    title: String = "Personalize Your Plan",
    showSkip: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        age: Int,
        heightCm: Int,
        weightKg: Float,
        sex: BiologicalSex,
        activityLevel: ActivityLevel,
        goal: FitnessGoal,
        persona: DietPersona,
        equipmentMode: EquipmentMode
    ) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var ageText by remember { mutableStateOf(profile.age.toString()) }
    var heightText by remember { mutableStateOf(profile.heightCm.toString()) }
    var weightText by remember { mutableStateOf(profile.weightKg.toInt().toString()) }
    var sex by remember { mutableStateOf(FormPulseRepository.enumValueOrDefault(profile.sex, BiologicalSex.MALE)) }
    var activity by remember { mutableStateOf(FormPulseRepository.enumValueOrDefault(profile.activityLevel, ActivityLevel.MODERATE)) }
    var goal by remember { mutableStateOf(FormPulseRepository.enumValueOrDefault(profile.fitnessGoal, FitnessGoal.WEIGHT_LOSS)) }
    var persona by remember { mutableStateOf(FormPulseRepository.enumValueOrDefault(profile.dietPersona, DietPersona.WEIGHT_LOSS)) }
    var equipment by remember { mutableStateOf(FormPulseRepository.enumValueOrDefault(profile.equipmentMode, EquipmentMode.NO_EQUIPMENT)) }

    val previewTargets = FormPulseRepository.computeTargets(
        profile.copy(
            age = ageText.toIntOrNull() ?: profile.age,
            heightCm = heightText.toIntOrNull() ?: profile.heightCm,
            weightKg = weightText.toFloatOrNull() ?: profile.weightKg,
            sex = sex.name,
            activityLevel = activity.name,
            fitnessGoal = goal.name,
            dietPersona = persona.name,
            customCalorieTarget = null
        )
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineMedium)

            // Live target preview
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EmeraldAction.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("ESTIMATED DAILY BASE TARGET", style = MaterialTheme.typography.labelSmall, color = EmeraldAction)
                    Text(
                        "${previewTargets.baseCalories} kcal / day",
                        style = MaterialTheme.typography.headlineMedium,
                        color = EmeraldAction
                    )
                    Text(
                        "P: ${previewTargets.proteinGrams}g • C: ${previewTargets.carbsGrams}g • F: ${previewTargets.fatGrams}g (plus workout burn!)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("First name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter(Char::isDigit) },
                    label = { Text("Age") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = heightText,
                    onValueChange = { heightText = it.filter(Char::isDigit) },
                    label = { Text("Height (cm)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it.filter(Char::isDigit) },
                    label = { Text("Weight (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Equipment Access", style = MaterialTheme.typography.titleSmall)
            EquipmentTierToggle(selectedMode = equipment, onSelect = { equipment = it })

            Text("Primary Goal", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FitnessGoal.entries.forEach { g ->
                    FilterChip(selected = goal == g, onClick = { goal = g }, label = { Text(g.label) })
                }
            }

            Text("Dietary Type", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DietPersona.entries.forEach { p ->
                    FilterChip(selected = persona == p, onClick = { persona = p }, label = { Text(p.title) })
                }
            }

            Text("Activity Level", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActivityLevel.entries.forEach { lvl ->
                    FilterChip(selected = activity == lvl, onClick = { activity = lvl }, label = { Text(lvl.label) })
                }
            }

            Text("Biological Frame (for BMR)", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BiologicalSex.entries.forEach { s ->
                    FilterChip(selected = sex == s, onClick = { sex = s }, label = { Text(s.label) })
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    onSave(
                        name,
                        ageText.toIntOrNull() ?: profile.age,
                        heightText.toIntOrNull() ?: profile.heightCm,
                        weightText.toFloatOrNull() ?: profile.weightKg,
                        sex,
                        activity,
                        goal,
                        persona,
                        equipment
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_profile_button")
            ) {
                Text("Save My Daily Plan", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }

            if (showSkip) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Skip for now")
                }
            }
        }
    }
}
