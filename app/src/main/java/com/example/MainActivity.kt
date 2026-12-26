package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.local.FormPulseRepository
import com.example.data.model.BiologicalSex
import com.example.ui.AppTab
import com.example.ui.FormPulseViewModel
import com.example.ui.components.AddMealSheet
import com.example.ui.components.AiWorkoutGeneratorSheet
import com.example.ui.components.AppBackgroundLayer
import com.example.ui.components.AppearanceSettingsSheet
import com.example.ui.components.ExerciseDetailSheet
import com.example.ui.components.FormGuideLibrarySheet
import com.example.ui.components.GroceryPrepSheet
import com.example.ui.components.LogBodyMeasurementSheet
import com.example.ui.components.LogWeightSheet
import com.example.ui.components.MealRecipeSheet
import com.example.ui.components.ProMembershipSheet
import com.example.ui.components.RewardedAdPreviewDialog
import com.example.ui.components.WelcomeOnboardingOverlay
import com.example.ui.components.WorkoutTimerSheet
import com.example.ui.screens.ActiveWorkoutScreen
import com.example.ui.screens.AiDietGeneratorScreen
import com.example.ui.screens.CalorieMacroDashboardScreen
import com.example.ui.screens.DietScreen
import com.example.ui.screens.ProfileEditorSheet
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WorkoutDetailScreen
import com.example.ui.screens.WorkoutsScreen
import com.example.ui.theme.BackgroundPreset
import com.example.ui.theme.FormPulseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before any UI, ViewModel, or AI calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            FormPulseApp()
        }
    }
}

private data class NavItemSpec(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavItemSpec(AppTab.TODAY, Icons.Rounded.Home, Icons.Outlined.Home),
    NavItemSpec(AppTab.WORKOUTS, Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter),
    NavItemSpec(AppTab.DIET, Icons.Rounded.Restaurant, Icons.Outlined.Restaurant),
    NavItemSpec(AppTab.PROGRESS, Icons.Rounded.BarChart, Icons.Outlined.BarChart)
)

@Composable
fun FormPulseApp(viewModel: FormPulseViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val aiWorkoutState by viewModel.aiWorkoutState.collectAsStateWithLifecycle()
    val aiDietState by viewModel.aiDietState.collectAsStateWithLifecycle()
    val billingState by viewModel.billingState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val isVoiceSpeaking by viewModel.isVoiceSpeaking.collectAsStateWithLifecycle()
    val lastVoiceCue by viewModel.lastVoiceCue.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar()
    }

    FormPulseTheme(
        themeMode = state.themeMode,
        accentTheme = state.accentTheme
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // User-defined background layer (solid, gradient, studio photo, or custom gallery photo)
            AppBackgroundLayer(
                preset = state.backgroundPreset,
                customImagePath = state.profile.customBackgroundPath,
                dimAlpha = state.profile.backgroundDimAlpha
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = if (state.backgroundPreset == BackgroundPreset.NONE) {
                        MaterialTheme.colorScheme.background
                    } else {
                        Color.Transparent
                    },
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail && state.activeDetailWorkout == null) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            navItems.forEach { item ->
                                val selected = state.selectedTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.tab.label
                                        )
                                    },
                                    label = { Text(item.tab.label) },
                                    modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && state.activeDetailWorkout == null) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            navItems.forEach { item ->
                                val selected = state.selectedTab == item.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.tab.label
                                        )
                                    },
                                    label = { Text(item.tab.label) }
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)

                        val detailWorkout = state.activeDetailWorkout
                        if (detailWorkout != null) {
                            WorkoutDetailScreen(
                                workout = detailWorkout,
                                onBack = viewModel::closeWorkoutDetail,
                                onStartWorkout = viewModel::startWorkout,
                                onPreviewExercise = viewModel::openExercisePreview,
                                modifier = contentModifier
                            )
                        } else {
                            Crossfade(targetState = state.selectedTab, label = "tab_crossfade") { tab ->
                                when (tab) {
                                    AppTab.TODAY -> TodayScreen(
                                        state = state,
                                        onSelectDay = viewModel::selectDay,
                                        onSelectEquipmentMode = viewModel::setEquipmentMode,
                                        onStartWorkout = viewModel::startWorkout,
                                        onOpenWorkoutDetail = viewModel::openWorkoutDetail,
                                        onPreviewExercise = viewModel::openExercisePreview,
                                        onToggleVoiceMute = viewModel::toggleVoiceMute,
                                        onAdjustWater = viewModel::adjustWater,
                                        onOpenDiet = { viewModel.selectTab(AppTab.DIET) },
                                        onOpenProfile = { viewModel.setShowProfileEditor(true) },
                                        onOpenTimer = { viewModel.setShowTimerSheet(true) },
                                        onOpenAiGenerator = { viewModel.setShowAiGeneratorSheet(true) },
                                        onOpenAppearance = { viewModel.setShowAppearanceSheet(true) },
                                        onOpenWorkouts = { viewModel.selectTab(AppTab.WORKOUTS) },
                                        onOpenFormGuide = { viewModel.setShowFormGuideSheet(true) },
                                        onOpenAiDietGenerator = { viewModel.setShowAiDietGeneratorScreen(true) },
                                        onOpenCalorieDashboard = { viewModel.setShowCalorieDashboardScreen(true) },
                                        modifier = contentModifier
                                    )

                                    AppTab.WORKOUTS -> WorkoutsScreen(
                                        state = state,
                                        onSelectEquipmentFilter = viewModel::selectLibraryEquipmentFilter,
                                        onSelectFocusFilter = viewModel::selectFocusFilter,
                                        onOpenWorkoutDetail = viewModel::openWorkoutDetail,
                                        onStartWorkout = viewModel::startWorkout,
                                        onOpenTimer = { viewModel.setShowTimerSheet(true) },
                                        onOpenAiGenerator = { viewModel.setShowAiGeneratorSheet(true) },
                                        onOpenFormGuide = { viewModel.setShowFormGuideSheet(true) },
                                        onApplyDemographicPlan = viewModel::applyDemographicPlan,
                                        modifier = contentModifier
                                    )

                                    AppTab.DIET -> DietScreen(
                                        state = state,
                                        onSelectPersona = viewModel::setDietPersona,
                                        onToggleLogPlanMeal = viewModel::togglePlanMealLogged,
                                        onPreviewMeal = viewModel::openMealPreview,
                                        onAddCustomMealClick = { viewModel.setShowAddMealSheet(true) },
                                        onOpenGroceryList = { viewModel.setShowGrocerySheet(true) },
                                        onOpenAiDietGenerator = { viewModel.setShowAiDietGeneratorScreen(true) },
                                        onDeleteMealLog = viewModel::deleteMealLog,
                                        onAdjustWater = viewModel::adjustWater,
                                        onOpenGenderAgePlans = { viewModel.selectTab(AppTab.WORKOUTS) },
                                        onOpenCalorieDashboard = { viewModel.setShowCalorieDashboardScreen(true) },
                                        modifier = contentModifier
                                    )

                                    AppTab.PROGRESS -> ProgressScreen(
                                        state = state,
                                        onEditProfile = { viewModel.setShowProfileEditor(true) },
                                        onLogWeightClick = { viewModel.setShowLogWeightSheet(true) },
                                        onLogBodyMeasurementClick = { viewModel.setShowBodyMeasurementSheet(true) },
                                        onDeleteBodyMeasurement = viewModel::deleteBodyMeasurement,
                                        onSelectEquipmentMode = viewModel::setEquipmentMode,
                                        onUpdateVoiceSettings = viewModel::updateVoiceSettings,
                                        onOpenAppearanceSettings = { viewModel.setShowAppearanceSheet(true) },
                                        onToggleAiEnabled = viewModel::setAiEnabled,
                                        onToggleOwnsLegacyAi = { owns -> viewModel.setOwnsLegacyAi(owns) },
                                        onSelectAiModelMode = viewModel::setAiModelMode,
                                        onOpenProPaywall = { viewModel.setShowProPaywallSheet(true) },
                                        onWatchRewardedAd = { viewModel.setShowRewardedAdDialog(true) },
                                        onDeleteWorkoutLog = viewModel::deleteWorkoutLog,
                                        onResetProgress = viewModel::resetAllProgress,
                                        modifier = contentModifier
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Full-Screen Guided Workout Player Overlay
        AnimatedVisibility(
            visible = state.playerState != null,
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it / 2 } + fadeOut()
        ) {
            state.playerState?.let { player ->
                ActiveWorkoutScreen(
                    playerState = player,
                    voiceEnabled = state.profile.voiceEnabled,
                    isSpeaking = isVoiceSpeaking,
                    lastVoiceCue = lastVoiceCue,
                    hapticsEnabled = state.profile.hapticEnabled,
                    onToggleVoiceMute = viewModel::toggleVoiceMute,
                    onReplayVoiceCue = viewModel::replayCurrentVoiceCue,
                    onTogglePause = viewModel::togglePlayerPause,
                    onToggleAnimationPause = viewModel::toggleAnimationPause,
                    onCycleAnimationSpeed = viewModel::cycleAnimationSpeed,
                    onCompleteSet = viewModel::completeCurrentSet,
                    onAddRestSeconds = viewModel::addRestSeconds,
                    onPreviousExercise = viewModel::previousExercise,
                    onJumpToExercise = viewModel::jumpToExercise,
                    onOpenTimer = { viewModel.setShowTimerSheet(true) },
                    onExit = viewModel::exitWorkoutPlayer
                )
            }
        }

        // Exercise Animated Model Preview Sheet
        state.previewExercise?.let { ex ->
            ExerciseDetailSheet(
                exercise = ex,
                onDismiss = viewModel::closeExercisePreview,
                onSpeakCue = { viewModel.speakExerciseCue(ex) }
            )
        }

        // Meal Recipe Preview Sheet
        state.previewMeal?.let { meal ->
            MealRecipeSheet(
                meal = meal,
                isLogged = meal.id in state.loggedPlanMealIds,
                onDismiss = viewModel::closeMealPreview,
                onToggleLog = { viewModel.togglePlanMealLogged(meal) }
            )
        }

        // Custom Meal Entry Sheet
        if (state.showAddMealSheet) {
            AddMealSheet(
                onDismiss = { viewModel.setShowAddMealSheet(false) },
                onAddMeal = viewModel::addCustomMeal
            )
        }

        // Grocery Prep Checklist Sheet
        if (state.showGrocerySheet) {
            GroceryPrepSheet(
                personaTitle = state.dietPersona.title,
                personaKey = state.dietPersona.name,
                ingredients = state.personaIngredients,
                checkedKeys = state.groceryCheckedKeys,
                onToggleItem = viewModel::toggleGroceryItem,
                onResetList = viewModel::clearPersonaGroceryChecks,
                onDismiss = { viewModel.setShowGrocerySheet(false) }
            )
        }

        // Log Body Weight Sheet
        if (state.showLogWeightSheet) {
            LogWeightSheet(
                currentWeightKg = state.latestWeightKg,
                onDismiss = { viewModel.setShowLogWeightSheet(false) },
                onSaveWeight = viewModel::logBodyWeight
            )
        }

        // Log Full Body Measurements Sheet
        if (state.showBodyMeasurementSheet) {
            LogBodyMeasurementSheet(
                latest = state.allBodyMeasurements.lastOrNull(),
                fallbackWeightKg = state.latestWeightKg,
                heightCm = state.profile.heightCm,
                sex = FormPulseRepository.enumValueOrDefault(state.profile.sex, BiologicalSex.MALE),
                onDismiss = { viewModel.setShowBodyMeasurementSheet(false) },
                onSave = viewModel::saveBodyMeasurement
            )
        }

        // Interactive Set Timer & Stopwatch Sheet
        if (state.showTimerSheet) {
            WorkoutTimerSheet(
                state = state.timerState,
                onDismiss = { viewModel.setShowTimerSheet(false) },
                onSelectMode = viewModel::selectTimerMode,
                onUpdateWorkSeconds = viewModel::updateTimerWorkSeconds,
                onUpdateRestSeconds = viewModel::updateTimerRestSeconds,
                onUpdateRounds = viewModel::updateTimerRounds,
                onStartPauseCountdown = viewModel::toggleCountdownStartPause,
                onResetCountdown = viewModel::resetCountdown,
                onSkipPhase = viewModel::skipCountdownPhase,
                onStartPauseStopwatch = viewModel::toggleStopwatchStartPause,
                onResetStopwatch = viewModel::resetStopwatch,
                onRecordLap = viewModel::recordStopwatchLap,
                onToggleSound = viewModel::toggleTimerSound,
                onToggleHaptics = viewModel::toggleTimerHaptics
            )
        }

        // Gemini AI Workout Generator Sheet
        if (state.showAiGeneratorSheet) {
            AiWorkoutGeneratorSheet(
                defaultEquipmentMode = state.equipmentMode,
                fitnessGoalLabel = state.fitnessGoal.label,
                userSex = state.biologicalSex,
                userAge = state.profile.age,
                aiEnabled = state.profile.aiEnabled,
                modelMode = state.aiModelMode,
                isProMember = state.profile.isProMember,
                ownsLegacyAi = state.profile.ownsLegacyAi,
                remainingFreeCredits = state.remainingFreeAiCredits,
                bonusCredits = state.profile.aiBonusCredits,
                uiState = aiWorkoutState,
                onSelectModelMode = viewModel::setAiModelMode,
                onOpenPaywall = { viewModel.setShowProPaywallSheet(true) },
                onWatchRewardedAd = { viewModel.setShowRewardedAdDialog(true) },
                onGenerate = viewModel::generateAiWorkout,
                onStartWorkout = viewModel::startAiWorkout,
                onInspectWorkout = viewModel::inspectAiWorkout,
                onResetGenerator = viewModel::resetAiGenerator,
                onDismiss = { viewModel.setShowAiGeneratorSheet(false) }
            )
        }

        // Profile Editor Sheet
        if (state.showProfileEditor) {
            ProfileEditorSheet(
                profile = state.profile,
                title = "Edit Personal Plan",
                showSkip = false,
                onDismiss = { viewModel.setShowProfileEditor(false) },
                onSave = { name, age, height, weight, sex, activity, goal, persona, equipment ->
                    viewModel.saveFullProfile(name, age, height, weight, sex, activity, goal, persona, equipment)
                }
            )
        }

        // Full-Screen Tailored Diet Plan Generator Screen
        AnimatedVisibility(
            visible = state.showAiDietGeneratorScreen,
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it / 2 } + fadeOut()
        ) {
            AiDietGeneratorScreen(
                fitnessGoal = state.fitnessGoal,
                dietPersona = state.dietPersona,
                targets = state.macroTargets,
                caloriesRemaining = state.caloriesRemaining,
                userSex = state.biologicalSex,
                userAge = state.profile.age,
                loggedPlanMealIds = state.loggedPlanMealIds,
                aiEnabled = state.profile.aiEnabled,
                modelMode = state.aiModelMode,
                isProMember = state.profile.isProMember,
                ownsLegacyAi = state.profile.ownsLegacyAi,
                remainingFreeCredits = state.remainingFreeAiCredits,
                bonusCredits = state.profile.aiBonusCredits,
                uiState = aiDietState,
                onSelectModelMode = viewModel::setAiModelMode,
                onOpenPaywall = { viewModel.setShowProPaywallSheet(true) },
                onWatchRewardedAd = { viewModel.setShowRewardedAdDialog(true) },
                onGenerate = viewModel::generateAiDietPlan,
                onLogMeal = viewModel::toggleLogAiGeneratedMeal,
                onLogAllMeals = viewModel::logAllAiGeneratedMeals,
                onResetGenerator = viewModel::resetAiDietGenerator,
                onClose = { viewModel.setShowAiDietGeneratorScreen(false) }
            )
        }

        // Full-Screen Daily Calorie Tracking & Macro Breakdown Dashboard Screen
        AnimatedVisibility(
            visible = state.showCalorieDashboardScreen,
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it / 2 } + fadeOut()
        ) {
            CalorieMacroDashboardScreen(
                state = state,
                onClose = { viewModel.setShowCalorieDashboardScreen(false) },
                onAddMealClick = { viewModel.setShowAddMealSheet(true) },
                onOpenAiDietGenerator = {
                    viewModel.setShowCalorieDashboardScreen(false)
                    viewModel.setShowAiDietGeneratorScreen(true)
                },
                onDeleteMealLog = viewModel::deleteMealLog,
                onAdjustWater = viewModel::adjustWater
            )
        }

        // Animated Exercise Form Guide Library Sheet
        if (state.showFormGuideSheet) {
            FormGuideLibrarySheet(
                onDismiss = { viewModel.setShowFormGuideSheet(false) }
            )
        }

        // Hybrid Freemium Pro Membership Sheet (Google Play Billing 9.x + Preview)
        if (state.showProPaywallSheet) {
            ProMembershipSheet(
                isProMember = state.profile.isProMember,
                ownsLegacyAi = state.profile.ownsLegacyAi,
                currentPlan = state.subscriptionPlan,
                billingState = billingState,
                remainingFreeCredits = state.remainingFreeAiCredits,
                bonusCredits = state.profile.aiBonusCredits,
                onPurchaseWithPlay = { plan ->
                    val host = activity
                    if (host != null) {
                        viewModel.subscribeWithPlayBilling(host, plan)
                    } else {
                        viewModel.setSubscriptionPlan(plan)
                    }
                },
                onRestorePlayPurchases = viewModel::restorePlayPurchases,
                onSelectPreviewPlan = viewModel::setSubscriptionPlan,
                onRestoreLegacyAiPreview = { viewModel.setOwnsLegacyAi(true, "Restored from Pro sheet") },
                onWatchRewardedAd = { viewModel.setShowRewardedAdDialog(true) },
                onDismiss = { viewModel.setShowProPaywallSheet(false) }
            )
        }

        // Rewarded Ad Preview Dialog (+1 Bonus AI Credit)
        if (state.showRewardedAdDialog) {
            RewardedAdPreviewDialog(
                onRewardEarned = viewModel::grantRewardedAdCredit,
                onDismiss = { viewModel.setShowRewardedAdDialog(false) }
            )
        }

        // Theme & Background Settings Modal Sheet
        if (state.showAppearanceSheet) {
            AppearanceSettingsSheet(
                themeMode = state.themeMode,
                accentTheme = state.accentTheme,
                backgroundPreset = state.backgroundPreset,
                customBackgroundPath = state.profile.customBackgroundPath,
                backgroundDimAlpha = state.profile.backgroundDimAlpha,
                onUpdateAppearance = viewModel::updateAppearance,
                onDismiss = { viewModel.setShowAppearanceSheet(false) }
            )
        }

        // First-launch interactive welcome setup overlay
        if (!state.profile.onboardingCompleted) {
            WelcomeOnboardingOverlay(
                profile = state.profile,
                onSkip = viewModel::completeOnboardingSkip,
                onComplete = { name, age, height, weight, sex, activity, goal, persona, equipment ->
                    viewModel.saveFullProfile(name, age, height, weight, sex, activity, goal, persona, equipment, markOnboardingDone = true)
                }
            )
        }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
