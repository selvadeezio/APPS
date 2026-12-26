package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiDietGenerator
import com.example.ai.AiDietRequest
import com.example.ai.AiDietUiState
import com.example.ai.AiGeneratedMeal
import com.example.ai.AiModelMode
import com.example.ai.AiWorkoutGenerator
import com.example.ai.AiWorkoutRequest
import com.example.ai.AiWorkoutUiState
import com.example.ai.FREE_DAILY_AI_CREDITS
import com.example.ai.SubscriptionPlan
import com.example.billing.PlayBillingManager
import com.example.billing.PlayBillingState
import android.app.Activity
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.FormPulseDatabase
import com.example.data.local.FormPulseRepository
import com.example.data.local.MealLogEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WaterLogEntity
import com.example.data.local.WeightLogEntity
import com.example.data.local.WorkoutLogEntity
import com.example.data.model.ActivityLevel
import com.example.data.model.BiologicalSex
import com.example.data.model.DailyCaloriePoint
import com.example.data.model.DemographicPlan
import com.example.data.model.DietCatalog
import com.example.data.model.DietPersona
import com.example.data.model.EquipmentMode
import com.example.data.model.Exercise
import com.example.data.model.FitnessGoal
import com.example.data.model.GenderAgePlanCatalog
import com.example.data.model.MacroTargets
import com.example.data.model.MealCategory
import com.example.data.model.MealPlanItem
import com.example.data.model.WorkoutCatalog
import com.example.data.model.WorkoutFocus
import com.example.data.model.WorkoutPlan
import com.example.data.model.WorkoutPlayerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WaterDrop
import com.example.ui.components.AchievementBadge
import com.example.ui.components.DayActivitySummary
import com.example.ui.components.IntervalPhase
import com.example.ui.components.StopwatchLap
import com.example.ui.components.TimerToolMode
import com.example.ui.components.WorkoutTimerState
import com.example.ui.theme.AccentTheme
import com.example.ui.theme.AmberCarbs
import com.example.ui.theme.BackgroundPreset
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.SkyHydrate
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.VoltLimeDeep
import com.example.voice.VoiceCoach
import com.example.voice.WorkoutSoundPlayer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    TODAY("Today"),
    WORKOUTS("Workouts"),
    DIET("Diet"),
    PROGRESS("Progress")
}

data class FormPulseUiState(
    val profile: UserProfileEntity = UserProfileEntity(),
    val selectedDayIndex: Int = FormPulseRepository.currentDayOfWeekIndex(),
    val selectedTab: AppTab = AppTab.TODAY,
    val selectedFocusFilter: WorkoutFocus = WorkoutFocus.ALL,
    val workoutLibraryFilterMode: EquipmentMode? = null, // null = all
    val activeDetailWorkout: WorkoutPlan? = null,
    val previewExercise: Exercise? = null,
    val previewMeal: MealPlanItem? = null,
    val showAddMealSheet: Boolean = false,
    val showProfileEditor: Boolean = false,
    val showGrocerySheet: Boolean = false,
    val showLogWeightSheet: Boolean = false,
    val showBodyMeasurementSheet: Boolean = false,
    val showTimerSheet: Boolean = false,
    val showAiGeneratorSheet: Boolean = false,
    val showAiDietGeneratorScreen: Boolean = false,
    val showCalorieDashboardScreen: Boolean = false,
    val showAppearanceSheet: Boolean = false,
    val showFormGuideSheet: Boolean = false,
    val showProPaywallSheet: Boolean = false,
    val showRewardedAdDialog: Boolean = false,
    val playerState: WorkoutPlayerState? = null,
    val timerState: WorkoutTimerState = WorkoutTimerState(),
    val todayWorkoutLogs: List<WorkoutLogEntity> = emptyList(),
    val todayMealLogs: List<MealLogEntity> = emptyList(),
    val allWorkoutLogs: List<WorkoutLogEntity> = emptyList(),
    val allWeightLogs: List<WeightLogEntity> = emptyList(),
    val allBodyMeasurements: List<BodyMeasurementEntity> = emptyList(),
    val groceryCheckedKeys: Set<String> = emptySet(),
    val todayWaterMl: Int = 0,
    val weeklySeries: List<DailyCaloriePoint> = emptyList(),
    val streakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val totalActiveDays: Int = 0,
    val workoutsThisWeek: Int = 0,
    val weeklyWorkoutGoal: Int = 5,
    val activityByDate: Map<String, DayActivitySummary> = emptyMap(),
    val achievementBadges: List<AchievementBadge> = emptyList(),
    val snackbarMessage: String? = null
) {
    val equipmentMode: EquipmentMode
        get() = FormPulseRepository.enumValueOrDefault(profile.equipmentMode, EquipmentMode.NO_EQUIPMENT)

    val dietPersona: DietPersona
        get() = FormPulseRepository.enumValueOrDefault(profile.dietPersona, DietPersona.WEIGHT_LOSS)

    val fitnessGoal: FitnessGoal
        get() = FormPulseRepository.enumValueOrDefault(profile.fitnessGoal, FitnessGoal.WEIGHT_LOSS)

    val biologicalSex: BiologicalSex
        get() = FormPulseRepository.enumValueOrDefault(profile.sex, BiologicalSex.MALE)

    val activeDemographicPlan: DemographicPlan
        get() = GenderAgePlanCatalog.planForProfile(biologicalSex, profile.age)

    val themeMode: ThemeMode
        get() = FormPulseRepository.enumValueOrDefault(profile.themeMode, ThemeMode.SYSTEM)

    val accentTheme: AccentTheme
        get() = FormPulseRepository.enumValueOrDefault(profile.accentTheme, AccentTheme.VOLT)

    val backgroundPreset: BackgroundPreset
        get() = FormPulseRepository.enumValueOrDefault(profile.backgroundPreset, BackgroundPreset.NONE)

    val aiModelMode: AiModelMode
        get() = FormPulseRepository.enumValueOrDefault(profile.aiModelMode, AiModelMode.CLOUD_BALANCED)

    val subscriptionPlan: SubscriptionPlan
        get() = FormPulseRepository.enumValueOrDefault(profile.billingPlan, SubscriptionPlan.FREE)

    val remainingFreeAiCredits: Int
        get() {
            val today = FormPulseRepository.todayDateKey()
            val used = if (profile.aiCreditsDateKey == today) profile.aiCreditsUsedToday else 0
            return (FREE_DAILY_AI_CREDITS - used).coerceAtLeast(0)
        }

    val todayDailyWorkout: WorkoutPlan
        get() = WorkoutCatalog.dailyWorkoutFor(selectedDayIndex, equipmentMode)

    val todayCaloriesBurned: Int
        get() = todayWorkoutLogs.sumOf { it.caloriesBurned }

    val todayWorkoutMinutes: Int
        get() = (todayWorkoutLogs.sumOf { it.durationSeconds } / 60).coerceAtLeast(
            if (todayWorkoutLogs.isNotEmpty()) 1 else 0
        )

    val todayCaloriesIn: Int
        get() = todayMealLogs.sumOf { it.calories }

    val todayProteinGrams: Int
        get() = todayMealLogs.sumOf { it.proteinGrams }

    val todayCarbsGrams: Int
        get() = todayMealLogs.sumOf { it.carbsGrams }

    val todayFatGrams: Int
        get() = todayMealLogs.sumOf { it.fatGrams }

    val macroTargets: MacroTargets
        get() = FormPulseRepository.computeTargets(profile, todayCaloriesBurned)

    val caloriesRemaining: Int
        get() = macroTargets.calories - todayCaloriesIn

    val personaMeals: List<MealPlanItem>
        get() = DietCatalog.mealsForPersona(dietPersona)

    val loggedPlanMealIds: Set<String>
        get() = todayMealLogs.mapNotNull { it.planMealId }.toSet()

    val recommendedNextMeals: List<MealPlanItem>
        get() {
            val remaining = caloriesRemaining
            val unlogged = personaMeals.filter { it.id !in loggedPlanMealIds }
            if (unlogged.isEmpty()) return emptyList()
            // Prioritize meals whose calories best match remaining post-workout allowance
            return unlogged.sortedBy { kotlin.math.abs(it.calories - remaining.coerceAtLeast(180)) }
        }

    val totalWorkoutsCompleted: Int
        get() = allWorkoutLogs.size

    val totalCaloriesBurnedAllTime: Int
        get() = allWorkoutLogs.sumOf { it.caloriesBurned }

    val totalMinutesTrainedAllTime: Int
        get() = allWorkoutLogs.sumOf { it.durationSeconds } / 60

    val personaIngredients: List<String>
        get() = personaMeals
            .flatMap { it.ingredients }
            .distinct()

    val smartWeightDeltaKg: Float?
        get() = if (allWeightLogs.size >= 2) {
            allWeightLogs.last().weightKg - allWeightLogs.first().weightKg
        } else null

    val latestWeightKg: Float
        get() = allWeightLogs.lastOrNull()?.weightKg ?: profile.weightKg

    val smartInsightTitle: String
        get() {
            val waterPct = todayWaterMl.toFloat() / macroTargets.waterMl.coerceAtLeast(1)
            val proteinPct = todayProteinGrams.toFloat() / macroTargets.proteinGrams.coerceAtLeast(1)
            return when {
                todayWorkoutLogs.isNotEmpty() && waterPct >= 1f && proteinPct >= 0.85f ->
                    "All daily targets crushed!"
                todayWorkoutLogs.isEmpty() ->
                    "Ready for ${todayDailyWorkout.title}?"
                proteinPct < 0.5f ->
                    "Refuel with lean protein"
                waterPct < 0.5f ->
                    "Post-workout hydration check"
                else ->
                    "Momentum looks strong"
            }
        }

    val smartInsightBody: String
        get() {
            val waterPct = todayWaterMl.toFloat() / macroTargets.waterMl.coerceAtLeast(1)
            val proteinPct = todayProteinGrams.toFloat() / macroTargets.proteinGrams.coerceAtLeast(1)
            return when {
                todayWorkoutLogs.isNotEmpty() && waterPct >= 1f && proteinPct >= 0.85f ->
                    "Workout logged, hydration hit, and protein fueled. Great consistency!"
                todayWorkoutLogs.isEmpty() ->
                    "${todayDailyWorkout.estimatedMinutes} min ${equipmentMode.shortLabel.lowercase()} session burns ~${todayDailyWorkout.estimatedCalories} kcal and unlocks extra daily calories."
                proteinPct < 0.5f ->
                    "You're at ${todayProteinGrams}g / ${macroTargets.proteinGrams}g protein. Log a ${dietPersona.title} meal to boost recovery."
                waterPct < 0.5f ->
                    "You still need ${((macroTargets.waterMl - todayWaterMl).coerceAtLeast(0))} ml today — tap +250 ml after your session."
                else ->
                    "You have ${caloriesRemaining.coerceAtLeast(0)} kcal left today after your +${todayCaloriesBurned} kcal workout burn."
            }
        }
}

private data class LocalNavState(
    val selectedDayIndex: Int = FormPulseRepository.currentDayOfWeekIndex(),
    val selectedTab: AppTab = AppTab.TODAY,
    val selectedFocusFilter: WorkoutFocus = WorkoutFocus.ALL,
    val workoutLibraryFilterMode: EquipmentMode? = null,
    val activeDetailWorkout: WorkoutPlan? = null,
    val previewExercise: Exercise? = null,
    val previewMeal: MealPlanItem? = null,
    val showAddMealSheet: Boolean = false,
    val showProfileEditor: Boolean = false,
    val showGrocerySheet: Boolean = false,
    val showLogWeightSheet: Boolean = false,
    val showBodyMeasurementSheet: Boolean = false,
    val showTimerSheet: Boolean = false,
    val showAiGeneratorSheet: Boolean = false,
    val showAiDietGeneratorScreen: Boolean = false,
    val showCalorieDashboardScreen: Boolean = false,
    val showAppearanceSheet: Boolean = false,
    val showFormGuideSheet: Boolean = false,
    val showProPaywallSheet: Boolean = false,
    val showRewardedAdDialog: Boolean = false,
    val snackbarMessage: String? = null
)

class FormPulseViewModel(application: Application) : AndroidViewModel(application) {

    private val database = FormPulseDatabase.getInstance(application)
    private val repository = FormPulseRepository(database.formPulseDao())
    val voiceCoach = VoiceCoach(application)
    private val soundPlayer = WorkoutSoundPlayer()
    private val aiGenerator = AiWorkoutGenerator()
    private val aiDietGenerator = AiDietGenerator()

    val billingManager: PlayBillingManager = PlayBillingManager(
        context = application,
        onActiveEntitlements = { proPlan, ownsLegacyAi, statusMsg ->
            viewModelScope.launch {
                val current = uiState.value.profile
                val updated = current.copy(
                    isProMember = if (proPlan != null) true else current.isProMember,
                    billingPlan = proPlan?.name ?: current.billingPlan,
                    ownsLegacyAi = current.ownsLegacyAi || ownsLegacyAi,
                    legacyAiPurchaseNote = if (ownsLegacyAi) "Verified via Google Play" else current.legacyAiPurchaseNote
                )
                repository.saveProfile(updated)
                if (!statusMsg.isNullOrBlank()) {
                    localNav.update { it.copy(snackbarMessage = statusMsg) }
                }
            }
        },
        onBillingEventMessage = { msg ->
            localNav.update { it.copy(snackbarMessage = msg) }
        }
    )
    val billingState: StateFlow<PlayBillingState> = billingManager.billingState

    init {
        billingManager.startConnection()
    }

    private val localNav = MutableStateFlow(LocalNavState())
    private val playerFlow = MutableStateFlow<WorkoutPlayerState?>(null)
    private val timerStateFlow = MutableStateFlow(WorkoutTimerState())
    private val _aiWorkoutState = MutableStateFlow<AiWorkoutUiState>(AiWorkoutUiState.Idle)
    val aiWorkoutState: StateFlow<AiWorkoutUiState> = _aiWorkoutState.asStateFlow()
    private val _aiDietState = MutableStateFlow<AiDietUiState>(AiDietUiState.Idle)
    val aiDietState: StateFlow<AiDietUiState> = _aiDietState.asStateFlow()
    private var aiJob: Job? = null
    private var aiDietJob: Job? = null
    private var timerJob: Job? = null
    private var countdownToolJob: Job? = null
    private var stopwatchToolJob: Job? = null
    private var stopwatchBaseMillis: Long = 0L
    private var halfwayCueSpoken = false

    val isVoiceSpeaking: StateFlow<Boolean> = voiceCoach.isSpeaking
    val isVoiceAvailable: StateFlow<Boolean> = voiceCoach.isAvailable
    val lastVoiceCue: StateFlow<String> = voiceCoach.lastCue

    private val todayKey: String
        get() = FormPulseRepository.todayDateKey()

    private val dbCore = combine(
        repository.profile,
        repository.allWorkoutLogs,
        repository.allMealLogs,
        repository.allWaterLogs
    ) { profile, allWorkouts, allMeals, allWater ->
        DbCore(profile, allWorkouts, allMeals, allWater)
    }

    private val dbCombined = combine(
        dbCore,
        repository.allWeightLogs,
        repository.groceryChecks,
        repository.allBodyMeasurements
    ) { core, weights, checks, measurements ->
        DbSnapshot(
            profile = core.profile,
            allWorkouts = core.allWorkouts,
            allMeals = core.allMeals,
            allWater = core.allWater,
            allWeights = weights,
            allMeasurements = measurements,
            groceryCheckedKeys = checks.filter { it.isChecked }.map { it.itemKey }.toSet()
        )
    }

    val uiState: StateFlow<FormPulseUiState> = combine(
        dbCombined,
        localNav,
        playerFlow,
        timerStateFlow
    ) { db, nav, player, toolTimer ->
        voiceCoach.configure(db.profile.voiceEnabled, db.profile.voiceRate)
        soundPlayer.soundEnabled = toolTimer.soundEnabled

        val today = todayKey
        val todayWorkouts = db.allWorkouts.filter { it.dateKey == today }
        val todayMeals = db.allMeals.filter { it.dateKey == today }
        val todayWater = db.allWater.firstOrNull { it.dateKey == today }?.milliliters ?: 0

        val weekKeys = FormPulseRepository.lastSevenDateKeys()
        val workoutsByDate = db.allWorkouts.groupBy { it.dateKey }
        val mealsByDate = db.allMeals.groupBy { it.dateKey }
        val waterByDate = db.allWater.associateBy { it.dateKey }

        val weeklySeries = weekKeys.map { (key, label) ->
            val dayWorkouts = workoutsByDate[key].orEmpty()
            val dayMeals = mealsByDate[key].orEmpty()
            DailyCaloriePoint(
                dateKey = key,
                dayLabel = label,
                caloriesIn = dayMeals.sumOf { it.calories },
                caloriesBurned = dayWorkouts.sumOf { it.caloriesBurned },
                workoutMinutes = dayWorkouts.sumOf { it.durationSeconds } / 60,
                waterMl = waterByDate[key]?.milliliters ?: 0
            )
        }

        val streak = calculateStreak(workoutsByDate.keys)
        val longestStreak = calculateLongestStreak(workoutsByDate.keys)
        val workoutsThisWeek = countWorkoutsCurrentWeek(workoutsByDate.keys)

        val allDates = (workoutsByDate.keys + mealsByDate.keys + waterByDate.keys)
        val activityByDate = allDates.associateWith { dateKey ->
            val dayWorkouts = workoutsByDate[dateKey].orEmpty()
            val dayMeals = mealsByDate[dateKey].orEmpty()
            val dayWater = waterByDate[dateKey]?.milliliters ?: 0
            val burned = dayWorkouts.sumOf { it.caloriesBurned }
            val dayTargets = FormPulseRepository.computeTargets(db.profile, burned)
            val calsIn = dayMeals.sumOf { it.calories }
            val proteinIn = dayMeals.sumOf { it.proteinGrams }
            val workoutHit = dayWorkouts.isNotEmpty()
            val waterHit = dayWater >= dayTargets.waterMl
            val nutritionHit = proteinIn >= (dayTargets.proteinGrams * 0.85f).toInt() ||
                (calsIn in (dayTargets.calories * 0.7f).toInt()..(dayTargets.calories * 1.15f).toInt())
            DayActivitySummary(
                dateKey = dateKey,
                workoutCount = dayWorkouts.size,
                workoutMinutes = dayWorkouts.sumOf { it.durationSeconds } / 60,
                caloriesBurned = burned,
                caloriesIn = calsIn,
                proteinGrams = proteinIn,
                waterMl = dayWater,
                workoutGoalHit = workoutHit,
                hydrationGoalHit = waterHit,
                nutritionGoalHit = nutritionHit
            )
        }

        val todaySummary = activityByDate[today]
        val todayTargets = FormPulseRepository.computeTargets(db.profile, todayWorkouts.sumOf { it.caloriesBurned })
        val totalCaloriesBurnedAll = db.allWorkouts.sumOf { it.caloriesBurned }
        val badges = buildBadges(
            totalWorkouts = db.allWorkouts.size,
            longestStreak = maxOf(streak, longestStreak),
            totalCaloriesBurned = totalCaloriesBurnedAll,
            todayWaterHit = todaySummary?.hydrationGoalHit == true,
            todayProteinHit = todayMeals.sumOf { it.proteinGrams } >= (todayTargets.proteinGrams * 0.85f).toInt(),
            perfectDaysCount = activityByDate.values.count { it.isPerfectDay }
        )

        FormPulseUiState(
            profile = db.profile,
            selectedDayIndex = nav.selectedDayIndex,
            selectedTab = nav.selectedTab,
            selectedFocusFilter = nav.selectedFocusFilter,
            workoutLibraryFilterMode = nav.workoutLibraryFilterMode,
            activeDetailWorkout = nav.activeDetailWorkout,
            previewExercise = nav.previewExercise,
            previewMeal = nav.previewMeal,
            showAddMealSheet = nav.showAddMealSheet,
            showProfileEditor = nav.showProfileEditor,
            showGrocerySheet = nav.showGrocerySheet,
            showLogWeightSheet = nav.showLogWeightSheet,
            showBodyMeasurementSheet = nav.showBodyMeasurementSheet,
            showTimerSheet = nav.showTimerSheet,
            showAiGeneratorSheet = nav.showAiGeneratorSheet,
            showAiDietGeneratorScreen = nav.showAiDietGeneratorScreen,
            showCalorieDashboardScreen = nav.showCalorieDashboardScreen,
            showAppearanceSheet = nav.showAppearanceSheet,
            showFormGuideSheet = nav.showFormGuideSheet,
            showProPaywallSheet = nav.showProPaywallSheet,
            showRewardedAdDialog = nav.showRewardedAdDialog,
            playerState = player,
            timerState = toolTimer,
            todayWorkoutLogs = todayWorkouts,
            todayMealLogs = todayMeals,
            allWorkoutLogs = db.allWorkouts,
            allWeightLogs = db.allWeights,
            allBodyMeasurements = db.allMeasurements,
            groceryCheckedKeys = db.groceryCheckedKeys,
            todayWaterMl = todayWater,
            weeklySeries = weeklySeries,
            streakDays = streak,
            longestStreakDays = maxOf(streak, longestStreak),
            totalActiveDays = workoutsByDate.keys.size,
            workoutsThisWeek = workoutsThisWeek,
            weeklyWorkoutGoal = 5,
            activityByDate = activityByDate,
            achievementBadges = badges,
            snackbarMessage = nav.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FormPulseUiState()
    )

    private fun calculateStreak(activeDates: Set<String>): Int {
        if (activeDates.isEmpty()) return 0
        val cal = java.util.Calendar.getInstance()
        var streak = 0
        // Allow streak to continue if today isn't logged yet but yesterday was
        val today = FormPulseRepository.formatDateKey(cal.time)
        if (today !in activeDates) {
            cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        }
        while (FormPulseRepository.formatDateKey(cal.time) in activeDates) {
            streak++
            cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    private fun calculateLongestStreak(activeDates: Set<String>): Int {
        if (activeDates.isEmpty()) return 0
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val sortedDays = activeDates.mapNotNull { runCatching { fmt.parse(it)?.time }.getOrNull() }.sorted()
        if (sortedDays.isEmpty()) return 0
        var best = 1
        var current = 1
        val cal = java.util.Calendar.getInstance()
        for (i in 1 until sortedDays.size) {
            cal.timeInMillis = sortedDays[i - 1]
            cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
            val expectedKey = FormPulseRepository.formatDateKey(cal.time)
            cal.timeInMillis = sortedDays[i]
            val actualKey = FormPulseRepository.formatDateKey(cal.time)
            if (actualKey == expectedKey) {
                current++
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }

    private fun countWorkoutsCurrentWeek(activeDates: Set<String>): Int {
        val cal = java.util.Calendar.getInstance()
        val dowOffset = FormPulseRepository.currentDayOfWeekIndex()
        cal.add(java.util.Calendar.DAY_OF_YEAR, -dowOffset)
        var count = 0
        for (i in 0..6) {
            if (FormPulseRepository.formatDateKey(cal.time) in activeDates) count++
            cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }
        return count
    }

    private fun buildBadges(
        totalWorkouts: Int,
        longestStreak: Int,
        totalCaloriesBurned: Int,
        todayWaterHit: Boolean,
        todayProteinHit: Boolean,
        perfectDaysCount: Int
    ): List<AchievementBadge> {
        return listOf(
            AchievementBadge(
                id = "first_spark",
                title = "First Spark",
                subtitle = "Complete your 1st workout",
                progressLabel = "$totalWorkouts / 1",
                unlocked = totalWorkouts >= 1,
                accent = VoltLimeDeep,
                icon = Icons.Rounded.FitnessCenter
            ),
            AchievementBadge(
                id = "streak_3",
                title = "3-Day Flow",
                subtitle = "Train 3 consecutive days",
                progressLabel = "${longestStreak.coerceAtMost(3)} / 3 days",
                unlocked = longestStreak >= 3,
                accent = CoralBurn,
                icon = Icons.Rounded.LocalFireDepartment
            ),
            AchievementBadge(
                id = "streak_7",
                title = "Week Warrior",
                subtitle = "Hit a 7-day workout streak",
                progressLabel = "${longestStreak.coerceAtMost(7)} / 7 days",
                unlocked = longestStreak >= 7,
                accent = AmberCarbs,
                icon = Icons.Rounded.EmojiEvents
            ),
            AchievementBadge(
                id = "sessions_10",
                title = "10 Sessions",
                subtitle = "Finish 10 total workouts",
                progressLabel = "${totalWorkouts.coerceAtMost(10)} / 10",
                unlocked = totalWorkouts >= 10,
                accent = EmeraldAction,
                icon = Icons.Rounded.FitnessCenter
            ),
            AchievementBadge(
                id = "burn_2000",
                title = "2K Furnace",
                subtitle = "Burn 2,000+ kcal training",
                progressLabel = "${totalCaloriesBurned.coerceAtMost(2000)} / 2,000",
                unlocked = totalCaloriesBurned >= 2000,
                accent = CoralBurn,
                icon = Icons.Rounded.LocalFireDepartment
            ),
            AchievementBadge(
                id = "hydration_pro",
                title = "Hydration Pro",
                subtitle = "Reach today's water target",
                progressLabel = "In progress",
                unlocked = todayWaterHit,
                accent = SkyHydrate,
                icon = Icons.Rounded.WaterDrop
            ),
            AchievementBadge(
                id = "protein_driven",
                title = "Protein Driven",
                subtitle = "Hit 85%+ daily protein",
                progressLabel = "Log meals",
                unlocked = todayProteinHit,
                accent = EmeraldAction,
                icon = Icons.Rounded.Restaurant
            ),
            AchievementBadge(
                id = "perfect_day",
                title = "Perfect Day",
                subtitle = "Close all 3 daily goal rings",
                progressLabel = "$perfectDaysCount earned",
                unlocked = perfectDaysCount >= 1,
                accent = AmberCarbs,
                icon = Icons.Rounded.AutoAwesome
            )
        )
    }

    // ---------------- NAVIGATION & FILTERS ----------------

    fun selectTab(tab: AppTab) {
        localNav.update { it.copy(selectedTab = tab, activeDetailWorkout = null) }
    }

    fun selectDay(dayIndex: Int) {
        localNav.update { it.copy(selectedDayIndex = dayIndex.coerceIn(0, 6)) }
    }

    fun selectFocusFilter(focus: WorkoutFocus) {
        localNav.update { it.copy(selectedFocusFilter = focus) }
    }

    fun selectLibraryEquipmentFilter(mode: EquipmentMode?) {
        localNav.update { it.copy(workoutLibraryFilterMode = mode) }
    }

    fun openWorkoutDetail(workout: WorkoutPlan) {
        localNav.update { it.copy(activeDetailWorkout = workout) }
    }

    fun closeWorkoutDetail() {
        localNav.update { it.copy(activeDetailWorkout = null) }
    }

    fun openExercisePreview(exercise: Exercise) {
        localNav.update { it.copy(previewExercise = exercise) }
    }

    fun closeExercisePreview() {
        voiceCoach.stop()
        localNav.update { it.copy(previewExercise = null) }
    }

    fun speakExerciseCue(exercise: Exercise) {
        voiceCoach.speak("${exercise.name}. ${exercise.voiceIntro} Breathing cue: ${exercise.breathingCue}")
    }

    fun openMealPreview(meal: MealPlanItem) {
        localNav.update { it.copy(previewMeal = meal) }
    }

    fun closeMealPreview() {
        localNav.update { it.copy(previewMeal = null) }
    }

    fun setShowAddMealSheet(show: Boolean) {
        localNav.update { it.copy(showAddMealSheet = show) }
    }

    fun setShowProfileEditor(show: Boolean) {
        localNav.update { it.copy(showProfileEditor = show) }
    }

    fun consumeSnackbar() {
        localNav.update { it.copy(snackbarMessage = null) }
    }

    // ---------------- PROFILE & SETTINGS ----------------

    fun setEquipmentMode(mode: EquipmentMode) {
        val current = uiState.value.profile
        if (current.equipmentMode == mode.name) return
        viewModelScope.launch {
            repository.saveProfile(current.copy(equipmentMode = mode.name))
            localNav.update { it.copy(snackbarMessage = "Plan switched to ${mode.label}") }
        }
    }

    fun setDietPersona(persona: DietPersona) {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(current.copy(dietPersona = persona.name))
            localNav.update { it.copy(snackbarMessage = "Diet plan updated: ${persona.title}") }
        }
    }

    fun applyDemographicPlan(plan: DemographicPlan) {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(
                    sex = plan.track.toBiologicalSex().name,
                    age = plan.ageGroup.representativeAge,
                    fitnessGoal = plan.recommendedGoal.name,
                    dietPersona = plan.recommendedPersona.name,
                    equipmentMode = plan.recommendedEquipment.name,
                    customCalorieTarget = null
                )
            )
            localNav.update {
                it.copy(snackbarMessage = "Switched to ${plan.track.shortLabel} (${plan.ageGroup.label} yrs) plan")
            }
        }
    }

    fun updateVoiceSettings(enabled: Boolean, rate: Float, autoCues: Boolean, haptics: Boolean) {
        val current = uiState.value.profile
        voiceCoach.configure(enabled, rate)
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(
                    voiceEnabled = enabled,
                    voiceRate = rate,
                    voiceAutoCues = autoCues,
                    hapticEnabled = haptics
                )
            )
        }
    }

    fun toggleVoiceMute() {
        val current = uiState.value.profile
        val next = !current.voiceEnabled
        voiceCoach.configure(next, current.voiceRate)
        viewModelScope.launch {
            repository.saveProfile(current.copy(voiceEnabled = next))
        }
    }

    fun saveFullProfile(
        name: String,
        age: Int,
        heightCm: Int,
        weightKg: Float,
        sex: BiologicalSex,
        activityLevel: ActivityLevel,
        goal: FitnessGoal,
        persona: DietPersona,
        equipmentMode: EquipmentMode,
        markOnboardingDone: Boolean = true
    ) {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(
                    name = name.trim().ifBlank { "Athlete" },
                    age = age.coerceIn(14, 100),
                    heightCm = heightCm.coerceIn(120, 230),
                    weightKg = weightKg.coerceIn(30f, 250f),
                    sex = sex.name,
                    activityLevel = activityLevel.name,
                    fitnessGoal = goal.name,
                    dietPersona = persona.name,
                    equipmentMode = equipmentMode.name,
                    customCalorieTarget = null,
                    onboardingCompleted = if (markOnboardingDone) true else current.onboardingCompleted
                )
            )
            localNav.update {
                it.copy(
                    showProfileEditor = false,
                    snackbarMessage = "Personal plan updated"
                )
            }
        }
    }

    fun completeOnboardingSkip() {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(current.copy(onboardingCompleted = true))
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            localNav.update { it.copy(snackbarMessage = "Workout & calorie history cleared") }
        }
    }

    // ---------------- MEAL & WATER TRACKING ----------------

    fun togglePlanMealLogged(meal: MealPlanItem) {
        val today = todayKey
        val alreadyLogged = meal.id in uiState.value.loggedPlanMealIds
        viewModelScope.launch {
            if (alreadyLogged) {
                repository.removePlanMealForDate(meal.id, today)
                localNav.update { it.copy(snackbarMessage = "Removed ${meal.name}") }
            } else {
                repository.logMeal(
                    MealLogEntity(
                        planMealId = meal.id,
                        name = meal.name,
                        category = meal.category.name,
                        calories = meal.calories,
                        proteinGrams = meal.proteinGrams,
                        carbsGrams = meal.carbsGrams,
                        fatGrams = meal.fatGrams,
                        dateKey = today
                    )
                )
                localNav.update { it.copy(snackbarMessage = "Logged ${meal.name} (+${meal.calories} kcal)") }
            }
        }
    }

    fun addCustomMeal(
        name: String,
        category: MealCategory,
        calories: Int,
        protein: Int,
        carbs: Int,
        fat: Int
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || calories <= 0) return
        viewModelScope.launch {
            repository.logMeal(
                MealLogEntity(
                    name = trimmed,
                    category = category.name,
                    calories = calories.coerceIn(1, 4000),
                    proteinGrams = protein.coerceIn(0, 300),
                    carbsGrams = carbs.coerceIn(0, 500),
                    fatGrams = fat.coerceIn(0, 300),
                    dateKey = todayKey
                )
            )
            localNav.update {
                it.copy(
                    showAddMealSheet = false,
                    snackbarMessage = "Added $trimmed ($calories kcal)"
                )
            }
        }
    }

    fun deleteMealLog(id: Int) {
        viewModelScope.launch {
            repository.deleteMealLog(id)
        }
    }

    fun deleteWorkoutLog(id: Int) {
        viewModelScope.launch {
            repository.deleteWorkoutLog(id)
        }
    }

    fun adjustWater(deltaMl: Int) {
        val next = (uiState.value.todayWaterMl + deltaMl).coerceIn(0, 6000)
        viewModelScope.launch {
            repository.setWater(todayKey, next)
        }
    }

    fun setShowGrocerySheet(show: Boolean) {
        localNav.update { it.copy(showGrocerySheet = show) }
    }

    fun setShowLogWeightSheet(show: Boolean) {
        localNav.update { it.copy(showLogWeightSheet = show) }
    }

    fun toggleGroceryItem(ingredient: String) {
        val persona = uiState.value.dietPersona.name
        val key = "$persona::$ingredient"
        val currentlyChecked = key in uiState.value.groceryCheckedKeys
        viewModelScope.launch {
            repository.setGroceryItemChecked(key, !currentlyChecked)
        }
    }

    fun clearPersonaGroceryChecks() {
        val persona = uiState.value.dietPersona.name
        viewModelScope.launch {
            repository.clearGroceryForPersona(persona)
            localNav.update { it.copy(snackbarMessage = "Grocery list reset") }
        }
    }

    fun logBodyWeight(weightKg: Float) {
        val clamped = weightKg.coerceIn(30f, 250f)
        val currentProfile = uiState.value.profile
        viewModelScope.launch {
            repository.logWeight(todayKey, clamped)
            repository.saveProfile(currentProfile.copy(weightKg = clamped))
            localNav.update {
                it.copy(
                    showLogWeightSheet = false,
                    snackbarMessage = "Weight updated to ${String.format("%.1f", clamped)} kg"
                )
            }
        }
    }

    fun setShowBodyMeasurementSheet(show: Boolean) {
        localNav.update { it.copy(showBodyMeasurementSheet = show) }
    }

    fun saveBodyMeasurement(entry: BodyMeasurementEntity) {
        val currentProfile = uiState.value.profile
        viewModelScope.launch {
            repository.saveBodyMeasurement(entry)
            entry.weightKg?.let { w ->
                val clamped = w.coerceIn(30f, 250f)
                repository.logWeight(entry.dateKey, clamped)
                repository.saveProfile(currentProfile.copy(weightKg = clamped))
            }
            localNav.update {
                it.copy(
                    showBodyMeasurementSheet = false,
                    snackbarMessage = "Body measurements saved"
                )
            }
        }
    }

    fun deleteBodyMeasurement(dateKey: String) {
        viewModelScope.launch {
            repository.deleteBodyMeasurement(dateKey)
            localNav.update { it.copy(snackbarMessage = "Removed check-in for $dateKey") }
        }
    }

    // ---------------- SET TIMER & STOPWATCH ----------------

    fun setShowTimerSheet(show: Boolean) {
        localNav.update { it.copy(showTimerSheet = show) }
    }

    fun setShowAiGeneratorSheet(show: Boolean) {
        localNav.update { it.copy(showAiGeneratorSheet = show) }
    }

    fun resetAiGenerator() {
        aiJob?.cancel()
        _aiWorkoutState.value = AiWorkoutUiState.Idle
    }

    fun generateAiWorkout(request: AiWorkoutRequest) {
        val currentState = uiState.value
        val mode = currentState.aiModelMode
        if (!currentState.profile.aiEnabled) {
            _aiWorkoutState.value = AiWorkoutUiState.Error(
                "AI features are currently turned off in Preferences. Enable AI or switch to On-Device Rules."
            )
            return
        }
        if (mode.usesCloud && !canConsumeCloudCredit(currentState.profile)) {
            localNav.update { it.copy(showProPaywallSheet = true, snackbarMessage = "Daily free AI credits used — watch an ad or upgrade to Pro") }
            return
        }
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _aiWorkoutState.value = AiWorkoutUiState.Loading(
                if (mode == AiModelMode.MOBILE_OFFLINE) "Building routine on-device..." else "Connecting to ${mode.label}..."
            )
            try {
                val result = aiGenerator.generateWorkout(request, modelMode = mode) { status ->
                    _aiWorkoutState.value = AiWorkoutUiState.Loading(status)
                }
                if (mode.usesCloud) consumeCloudAiCredit()
                _aiWorkoutState.value = AiWorkoutUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e("FormPulseViewModel", "AI workout generation timed out", e)
                _aiWorkoutState.value = AiWorkoutUiState.Error(
                    "Generation timed out. Please check your connection and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("FormPulseViewModel", "AI workout generation failed", e)
                _aiWorkoutState.value = AiWorkoutUiState.Error(
                    e.localizedMessage ?: "Unable to generate a custom routine right now."
                )
            }
        }
    }

    fun startAiWorkout(workout: WorkoutPlan) {
        localNav.update { it.copy(showAiGeneratorSheet = false) }
        startWorkout(workout)
    }

    fun inspectAiWorkout(workout: WorkoutPlan) {
        localNav.update { it.copy(showAiGeneratorSheet = false, activeDetailWorkout = workout) }
    }

    // ---------------- APPEARANCE & THEME SETTINGS ----------------

    fun setShowAppearanceSheet(show: Boolean) {
        localNav.update { it.copy(showAppearanceSheet = show) }
    }

    fun updateAppearance(
        themeMode: ThemeMode,
        accentTheme: AccentTheme,
        backgroundPreset: BackgroundPreset,
        customBackgroundPath: String?,
        backgroundDimAlpha: Float
    ) {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(
                    themeMode = themeMode.name,
                    accentTheme = accentTheme.name,
                    backgroundPreset = backgroundPreset.name,
                    customBackgroundPath = customBackgroundPath,
                    backgroundDimAlpha = backgroundDimAlpha.coerceIn(0.50f, 0.95f)
                )
            )
        }
    }

    // ---------------- AI TAILORED DIET PLAN GENERATOR ----------------

    fun setShowAiDietGeneratorScreen(show: Boolean) {
        localNav.update { it.copy(showAiDietGeneratorScreen = show) }
    }

    fun setShowCalorieDashboardScreen(show: Boolean) {
        localNav.update { it.copy(showCalorieDashboardScreen = show) }
    }

    fun resetAiDietGenerator() {
        aiDietJob?.cancel()
        _aiDietState.value = AiDietUiState.Idle
    }

    // ---------------- FORM GUIDE, HYBRID FREEMIUM & AI PREFERENCES ----------------

    fun setShowFormGuideSheet(show: Boolean) {
        localNav.update { it.copy(showFormGuideSheet = show) }
    }

    fun setShowProPaywallSheet(show: Boolean) {
        localNav.update { it.copy(showProPaywallSheet = show) }
    }

    fun setShowRewardedAdDialog(show: Boolean) {
        localNav.update { it.copy(showRewardedAdDialog = show) }
    }

    fun subscribeWithPlayBilling(activity: Activity, plan: SubscriptionPlan) {
        billingManager.launchSubscriptionPurchase(activity, plan)
    }

    fun restorePlayPurchases() {
        billingManager.restorePurchases()
    }

    fun setSubscriptionPlan(plan: SubscriptionPlan) {
        val current = uiState.value.profile
        val isPro = plan != SubscriptionPlan.FREE
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(
                    isProMember = isPro,
                    billingPlan = plan.name
                )
            )
            localNav.update {
                it.copy(
                    snackbarMessage = if (isPro) "FormPulse ${plan.label} enabled (preview)" else "Switched to Free Tier"
                )
            }
        }
    }

    fun grantRewardedAdCredit() {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(aiBonusCredits = (current.aiBonusCredits + 1).coerceAtMost(20))
            )
            localNav.update {
                it.copy(
                    showRewardedAdDialog = false,
                    snackbarMessage = "+1 Bonus AI credit unlocked!"
                )
            }
        }
    }

    fun setAiEnabled(enabled: Boolean) {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(current.copy(aiEnabled = enabled))
        }
    }

    fun setAiModelMode(mode: AiModelMode) {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(current.copy(aiModelMode = mode.name))
        }
    }

    fun setOwnsLegacyAi(owns: Boolean, note: String = "") {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(
                    ownsLegacyAi = owns,
                    legacyAiPurchaseNote = if (owns) note.ifBlank { "Restored legacy AI access" } else ""
                )
            )
            localNav.update {
                it.copy(
                    snackbarMessage = if (owns) {
                        "Previously owned AI features restored — unlimited AI unlocked"
                    } else {
                        "Legacy AI ownership flag turned off"
                    }
                )
            }
        }
    }

    private fun canConsumeCloudCredit(profile: UserProfileEntity): Boolean {
        if (profile.isProMember || profile.ownsLegacyAi) return true
        val used = if (profile.aiCreditsDateKey == todayKey) profile.aiCreditsUsedToday else 0
        return used < FREE_DAILY_AI_CREDITS || profile.aiBonusCredits > 0
    }

    private suspend fun consumeCloudAiCredit() {
        val profile = uiState.value.profile
        if (profile.isProMember || profile.ownsLegacyAi) return
        val usedToday = if (profile.aiCreditsDateKey == todayKey) profile.aiCreditsUsedToday else 0
        val updated = if (usedToday < FREE_DAILY_AI_CREDITS) {
            profile.copy(
                aiCreditsDateKey = todayKey,
                aiCreditsUsedToday = usedToday + 1
            )
        } else {
            profile.copy(
                aiCreditsDateKey = todayKey,
                aiBonusCredits = (profile.aiBonusCredits - 1).coerceAtLeast(0)
            )
        }
        repository.saveProfile(updated)
    }

    fun generateAiDietPlan(request: AiDietRequest) {
        val currentState = uiState.value
        val mode = currentState.aiModelMode
        if (!currentState.profile.aiEnabled) {
            _aiDietState.value = AiDietUiState.Error(
                "AI features are currently turned off in Preferences. Enable AI or switch to On-Device Rules."
            )
            return
        }
        if (mode.usesCloud && !canConsumeCloudCredit(currentState.profile)) {
            localNav.update { it.copy(showProPaywallSheet = true, snackbarMessage = "Daily free AI credits used — watch an ad or upgrade to Pro") }
            return
        }
        aiDietJob?.cancel()
        aiDietJob = viewModelScope.launch {
            _aiDietState.value = AiDietUiState.Loading(
                if (mode == AiModelMode.MOBILE_OFFLINE) "Building meal plan on-device..." else "Connecting to ${mode.label}..."
            )
            try {
                val result = aiDietGenerator.generateDietPlan(request, modelMode = mode) { status ->
                    _aiDietState.value = AiDietUiState.Loading(status)
                }
                if (mode.usesCloud) consumeCloudAiCredit()
                _aiDietState.value = AiDietUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e("FormPulseViewModel", "AI diet generation timed out", e)
                _aiDietState.value = AiDietUiState.Error(
                    "Generation timed out. Please check your connection and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("FormPulseViewModel", "AI diet generation failed", e)
                _aiDietState.value = AiDietUiState.Error(
                    e.localizedMessage ?: "Unable to generate a tailored diet plan right now."
                )
            }
        }
    }

    fun toggleLogAiGeneratedMeal(meal: AiGeneratedMeal) {
        val existing = uiState.value.todayMealLogs.firstOrNull { it.planMealId == meal.id }
        viewModelScope.launch {
            if (existing != null) {
                repository.deleteMealLog(existing.id)
                localNav.update { it.copy(snackbarMessage = "Removed ${meal.name}") }
            } else {
                repository.logMeal(
                    MealLogEntity(
                        planMealId = meal.id,
                        name = meal.name,
                        category = meal.category.name,
                        calories = meal.calories,
                        proteinGrams = meal.proteinGrams,
                        carbsGrams = meal.carbsGrams,
                        fatGrams = meal.fatGrams,
                        dateKey = todayKey
                    )
                )
                localNav.update { it.copy(snackbarMessage = "Logged ${meal.name} (${meal.calories} kcal)") }
            }
        }
    }

    fun logAllAiGeneratedMeals(meals: List<AiGeneratedMeal>) {
        val loggedIds = uiState.value.loggedPlanMealIds
        val toAdd = meals.filter { it.id !in loggedIds }
        if (toAdd.isEmpty()) return
        viewModelScope.launch {
            toAdd.forEach { meal ->
                repository.logMeal(
                    MealLogEntity(
                        planMealId = meal.id,
                        name = meal.name,
                        category = meal.category.name,
                        calories = meal.calories,
                        proteinGrams = meal.proteinGrams,
                        carbsGrams = meal.carbsGrams,
                        fatGrams = meal.fatGrams,
                        dateKey = todayKey
                    )
                )
            }
            localNav.update {
                it.copy(snackbarMessage = "Logged ${toAdd.size} meals (+${toAdd.sumOf { m -> m.calories }} kcal)")
            }
        }
    }

    fun selectTimerMode(mode: TimerToolMode) {
        timerStateFlow.update { it.copy(mode = mode) }
    }

    fun toggleTimerSound() {
        timerStateFlow.update { state ->
            val next = !state.soundEnabled
            soundPlayer.soundEnabled = next
            state.copy(soundEnabled = next)
        }
    }

    fun toggleTimerHaptics() {
        timerStateFlow.update { it.copy(hapticsEnabled = !it.hapticsEnabled) }
    }

    fun updateTimerWorkSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(10, 600)
        timerStateFlow.update { state ->
            val syncRemaining = state.phase == IntervalPhase.READY || (state.phase == IntervalPhase.WORK && !state.isRunning)
            state.copy(
                workSeconds = clamped,
                remainingSeconds = if (syncRemaining) clamped else state.remainingSeconds
            )
        }
    }

    fun updateTimerRestSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(0, 300)
        timerStateFlow.update { state ->
            val syncRemaining = state.phase == IntervalPhase.REST && !state.isRunning
            state.copy(
                restSeconds = clamped,
                remainingSeconds = if (syncRemaining) clamped.coerceAtLeast(1) else state.remainingSeconds
            )
        }
    }

    fun updateTimerRounds(rounds: Int) {
        val clamped = rounds.coerceIn(1, 12)
        timerStateFlow.update { state ->
            state.copy(
                totalRounds = clamped,
                currentRound = state.currentRound.coerceAtMost(clamped)
            )
        }
    }

    fun toggleCountdownStartPause() {
        val current = timerStateFlow.value
        if (current.isRunning) {
            countdownToolJob?.cancel()
            timerStateFlow.update { it.copy(isRunning = false) }
            return
        }
        val startingState = if (current.phase == IntervalPhase.READY || current.phase == IntervalPhase.COMPLETE) {
            current.copy(
                phase = IntervalPhase.WORK,
                currentRound = 1,
                remainingSeconds = current.workSeconds,
                isRunning = true
            )
        } else {
            current.copy(isRunning = true)
        }
        timerStateFlow.value = startingState
        soundPlayer.playRestComplete()
        startCountdownToolTicker()
    }

    fun resetCountdown() {
        countdownToolJob?.cancel()
        timerStateFlow.update {
            it.copy(
                phase = IntervalPhase.READY,
                currentRound = 1,
                remainingSeconds = it.workSeconds,
                isRunning = false
            )
        }
    }

    fun skipCountdownPhase() {
        val state = timerStateFlow.value
        if (state.phase == IntervalPhase.READY || state.phase == IntervalPhase.COMPLETE) return
        advanceCountdownPhase(state)
    }

    private fun startCountdownToolTicker() {
        countdownToolJob?.cancel()
        countdownToolJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = timerStateFlow.value
                if (!state.isRunning || state.phase == IntervalPhase.READY || state.phase == IntervalPhase.COMPLETE) break
                val nextRem = state.remainingSeconds - 1
                if (nextRem in 1..3) {
                    soundPlayer.playCountdownTick()
                }
                if (nextRem <= 0) {
                    advanceCountdownPhase(state)
                } else {
                    timerStateFlow.value = state.copy(remainingSeconds = nextRem)
                }
            }
        }
    }

    private fun advanceCountdownPhase(state: WorkoutTimerState) {
        if (state.phase == IntervalPhase.WORK) {
            if (state.currentRound >= state.totalRounds) {
                countdownToolJob?.cancel()
                soundPlayer.playWorkoutComplete()
                if (uiState.value.profile.voiceEnabled) {
                    voiceCoach.speak("Timer complete! All ${state.totalRounds} sets finished.")
                }
                timerStateFlow.value = state.copy(
                    phase = IntervalPhase.COMPLETE,
                    remainingSeconds = 0,
                    isRunning = false
                )
            } else if (state.restSeconds > 0) {
                soundPlayer.playSetComplete()
                timerStateFlow.value = state.copy(
                    phase = IntervalPhase.REST,
                    remainingSeconds = state.restSeconds
                )
            } else {
                soundPlayer.playSetComplete()
                timerStateFlow.value = state.copy(
                    phase = IntervalPhase.WORK,
                    currentRound = state.currentRound + 1,
                    remainingSeconds = state.workSeconds
                )
            }
        } else if (state.phase == IntervalPhase.REST) {
            soundPlayer.playRestComplete()
            timerStateFlow.value = state.copy(
                phase = IntervalPhase.WORK,
                currentRound = (state.currentRound + 1).coerceAtMost(state.totalRounds),
                remainingSeconds = state.workSeconds
            )
        }
    }

    fun toggleStopwatchStartPause() {
        val current = timerStateFlow.value
        if (current.isStopwatchRunning) {
            stopwatchToolJob?.cancel()
            timerStateFlow.update { it.copy(isStopwatchRunning = false) }
            return
        }
        stopwatchBaseMillis = System.currentTimeMillis() - current.stopwatchMillis
        timerStateFlow.update { it.copy(isStopwatchRunning = true) }
        stopwatchToolJob?.cancel()
        stopwatchToolJob = viewModelScope.launch {
            while (true) {
                delay(40L)
                val nowElapsed = (System.currentTimeMillis() - stopwatchBaseMillis).coerceAtLeast(0L)
                timerStateFlow.update { it.copy(stopwatchMillis = nowElapsed) }
            }
        }
    }

    fun resetStopwatch() {
        stopwatchToolJob?.cancel()
        timerStateFlow.update {
            it.copy(
                stopwatchMillis = 0L,
                isStopwatchRunning = false,
                laps = emptyList()
            )
        }
    }

    fun recordStopwatchLap() {
        val current = timerStateFlow.value
        val total = current.stopwatchMillis
        if (total <= 0L) return
        val prevTotal = current.laps.lastOrNull()?.totalMillis ?: 0L
        val split = (total - prevTotal).coerceAtLeast(0L)
        val lap = StopwatchLap(
            number = current.laps.size + 1,
            splitMillis = split,
            totalMillis = total
        )
        soundPlayer.playLap()
        timerStateFlow.update { it.copy(laps = it.laps + lap) }
    }

    fun jumpToExercise(index: Int) {
        val state = playerFlow.value ?: return
        val safeIdx = index.coerceIn(0, state.workout.exercises.lastIndex)
        val ex = state.workout.exercises[safeIdx]
        halfwayCueSpoken = false
        playerFlow.value = state.copy(
            currentExerciseIndex = safeIdx,
            currentSet = 1,
            isResting = false,
            remainingSeconds = ex.durationSeconds
        )
        if (uiState.value.profile.voiceAutoCues) {
            voiceCoach.speak("Switching to ${ex.name}. ${ex.voiceIntro}")
        }
    }

    // ---------------- GUIDED WORKOUT PLAYER ----------------

    fun startWorkout(workout: WorkoutPlan) {
        val first = workout.exercises.firstOrNull() ?: return
        halfwayCueSpoken = false
        playerFlow.value = WorkoutPlayerState(
            workout = workout,
            currentExerciseIndex = 0,
            currentSet = 1,
            isResting = false,
            isPaused = false,
            remainingSeconds = first.durationSeconds,
            totalRestSeconds = first.restSeconds
        )
        localNav.update { it.copy(activeDetailWorkout = null) }
        if (uiState.value.profile.voiceAutoCues) {
            voiceCoach.speak("Starting ${workout.title}. ${first.voiceIntro}")
        }
        startTicker()
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = playerFlow.value ?: break
                if (state.isPaused || state.isFinished) continue

                val nextElapsed = state.elapsedWorkoutSeconds + 1
                if (state.isResting) {
                    val nextRem = state.remainingSeconds - 1
                    when (nextRem) {
                        3 -> {
                            soundPlayer.playCountdownTick()
                            if (uiState.value.profile.voiceAutoCues) voiceCoach.speak("Three")
                        }
                        2 -> {
                            soundPlayer.playCountdownTick()
                            if (uiState.value.profile.voiceAutoCues) voiceCoach.speak("Two")
                        }
                        1 -> {
                            soundPlayer.playCountdownTick()
                            if (uiState.value.profile.voiceAutoCues) voiceCoach.speak("One")
                        }
                    }
                    if (nextRem <= 0) {
                        advanceAfterRest(state.copy(elapsedWorkoutSeconds = nextElapsed))
                    } else {
                        playerFlow.value = state.copy(
                            remainingSeconds = nextRem,
                            elapsedWorkoutSeconds = nextElapsed
                        )
                    }
                } else {
                    val ex = state.currentExercise
                    if (ex.isTimed) {
                        val nextRem = state.remainingSeconds - 1
                        val halfway = ex.durationSeconds / 2
                        if (!halfwayCueSpoken && nextRem == halfway && halfway >= 8) {
                            halfwayCueSpoken = true
                            if (uiState.value.profile.voiceAutoCues) {
                                voiceCoach.speak("Halfway there! ${ex.voiceTip}")
                            }
                        } else if (nextRem in 1..3) {
                            soundPlayer.playCountdownTick()
                            if (uiState.value.profile.voiceAutoCues) voiceCoach.speak(nextRem.toString())
                        }
                        if (nextRem <= 0) {
                            completeCurrentSetInternal(state.copy(elapsedWorkoutSeconds = nextElapsed))
                        } else {
                            playerFlow.value = state.copy(
                                remainingSeconds = nextRem,
                                elapsedWorkoutSeconds = nextElapsed
                            )
                        }
                    } else {
                        // Rep-based move still tracks elapsed workout time
                        playerFlow.value = state.copy(elapsedWorkoutSeconds = nextElapsed)
                    }
                }
            }
        }
    }

    fun togglePlayerPause() {
        playerFlow.update { state ->
            state?.copy(isPaused = !state.isPaused)
        }
    }

    fun toggleAnimationPause() {
        playerFlow.update { state ->
            state?.copy(isAnimationPaused = !state.isAnimationPaused)
        }
    }

    fun cycleAnimationSpeed() {
        playerFlow.update { state ->
            if (state == null) return@update null
            val nextSpeed = when (state.animationSpeed) {
                0.5f -> 1.0f
                1.0f -> 1.5f
                else -> 0.5f
            }
            state.copy(animationSpeed = nextSpeed)
        }
    }

    fun replayCurrentVoiceCue() {
        val state = playerFlow.value ?: return
        val ex = state.currentExercise
        if (state.isResting) {
            val upcoming = if (state.currentSet < ex.sets) ex else state.nextExercise
            if (upcoming != null) {
                voiceCoach.speak("Rest and breathe. Up next: ${upcoming.name}. ${upcoming.breathingCue}")
            }
        } else {
            voiceCoach.speak("${ex.name}. ${ex.voiceTip} ${ex.breathingCue}")
        }
    }

    fun completeCurrentSet() {
        val state = playerFlow.value ?: return
        if (state.isFinished) return
        if (state.isResting) {
            advanceAfterRest(state)
        } else {
            completeCurrentSetInternal(state)
        }
    }

    fun addRestSeconds(extra: Int) {
        playerFlow.update { state ->
            if (state == null || !state.isResting) return@update state
            state.copy(
                remainingSeconds = (state.remainingSeconds + extra).coerceAtLeast(5),
                totalRestSeconds = maxOf(state.totalRestSeconds, state.remainingSeconds + extra)
            )
        }
    }

    fun previousExercise() {
        val state = playerFlow.value ?: return
        val prevIndex = (state.currentExerciseIndex - 1).coerceAtLeast(0)
        val prevEx = state.workout.exercises[prevIndex]
        halfwayCueSpoken = false
        playerFlow.value = state.copy(
            currentExerciseIndex = prevIndex,
            currentSet = 1,
            isResting = false,
            remainingSeconds = prevEx.durationSeconds
        )
        if (uiState.value.profile.voiceAutoCues) {
            voiceCoach.speak(prevEx.voiceIntro)
        }
    }

    private fun completeCurrentSetInternal(state: WorkoutPlayerState) {
        val ex = state.currentExercise
        val updatedBurn = state.caloriesBurnedSoFar + ex.caloriesPerSet
        val updatedSets = state.completedSetsCount + 1
        val isLastSetOfEx = state.currentSet >= ex.sets
        val isLastEx = state.currentExerciseIndex >= state.workout.exercises.lastIndex

        if (isLastSetOfEx && isLastEx) {
            finishWorkoutInternal(
                state.copy(
                    caloriesBurnedSoFar = updatedBurn,
                    completedSetsCount = updatedSets,
                    isFinished = true,
                    isResting = false
                )
            )
            return
        }

        val rest = ex.restSeconds.coerceAtLeast(10)
        soundPlayer.playSetComplete()
        val upcoming = if (isLastSetOfEx) state.nextExercise else ex
        if (uiState.value.profile.voiceAutoCues) {
            val nextText = upcoming?.let { "Up next: ${it.name}." } ?: ""
            voiceCoach.speak("Great set! Rest for $rest seconds. $nextText")
        }
        playerFlow.value = state.copy(
            caloriesBurnedSoFar = updatedBurn,
            completedSetsCount = updatedSets,
            isResting = true,
            remainingSeconds = rest,
            totalRestSeconds = rest
        )
    }

    private fun advanceAfterRest(state: WorkoutPlayerState) {
        val ex = state.currentExercise
        val isLastSetOfEx = state.currentSet >= ex.sets
        halfwayCueSpoken = false
        soundPlayer.playRestComplete()
        if (isLastSetOfEx) {
            val nextIdx = (state.currentExerciseIndex + 1).coerceAtMost(state.workout.exercises.lastIndex)
            val nextEx = state.workout.exercises[nextIdx]
            playerFlow.value = state.copy(
                currentExerciseIndex = nextIdx,
                currentSet = 1,
                isResting = false,
                remainingSeconds = nextEx.durationSeconds
            )
            if (uiState.value.profile.voiceAutoCues) {
                voiceCoach.speak("Let's go! ${nextEx.voiceIntro}")
            }
        } else {
            val nextSet = state.currentSet + 1
            playerFlow.value = state.copy(
                currentSet = nextSet,
                isResting = false,
                remainingSeconds = ex.durationSeconds
            )
            if (uiState.value.profile.voiceAutoCues) {
                voiceCoach.speak("Set $nextSet of ${ex.sets}. ${ex.name}, begin!")
            }
        }
    }

    private fun finishWorkoutInternal(finalState: WorkoutPlayerState) {
        timerJob?.cancel()
        soundPlayer.playWorkoutComplete()
        playerFlow.value = finalState
        if (uiState.value.profile.voiceAutoCues) {
            voiceCoach.speak(
                "Workout complete! Amazing work on ${finalState.workout.title}. " +
                    "You burned ${finalState.caloriesBurnedSoFar} calories. Your daily calorie budget has been updated."
            )
        }
        viewModelScope.launch {
            repository.logWorkout(
                WorkoutLogEntity(
                    workoutId = finalState.workout.id,
                    workoutTitle = finalState.workout.title,
                    equipmentMode = finalState.workout.equipmentMode.name,
                    durationSeconds = finalState.elapsedWorkoutSeconds.coerceAtLeast(60),
                    caloriesBurned = finalState.caloriesBurnedSoFar.coerceAtLeast(finalState.workout.estimatedCalories / 4),
                    exercisesCompleted = finalState.currentExerciseIndex + 1,
                    dateKey = todayKey
                )
            )
        }
    }

    fun exitWorkoutPlayer(logPartial: Boolean = false) {
        val state = playerFlow.value
        timerJob?.cancel()
        voiceCoach.stop()
        if (logPartial && state != null && !state.isFinished && state.completedSetsCount > 0) {
            viewModelScope.launch {
                repository.logWorkout(
                    WorkoutLogEntity(
                        workoutId = state.workout.id,
                        workoutTitle = state.workout.title,
                        equipmentMode = state.workout.equipmentMode.name,
                        durationSeconds = state.elapsedWorkoutSeconds.coerceAtLeast(30),
                        caloriesBurned = state.caloriesBurnedSoFar,
                        exercisesCompleted = state.currentExerciseIndex + 1,
                        dateKey = todayKey
                    )
                )
                localNav.update {
                    it.copy(snackbarMessage = "Saved session (+${state.caloriesBurnedSoFar} kcal burned)")
                }
            }
        }
        playerFlow.value = null
    }

    override fun onCleared() {
        aiJob?.cancel()
        aiDietJob?.cancel()
        timerJob?.cancel()
        countdownToolJob?.cancel()
        stopwatchToolJob?.cancel()
        voiceCoach.release()
        soundPlayer.release()
        billingManager.endConnection()
        super.onCleared()
    }

    private data class DbCore(
        val profile: UserProfileEntity,
        val allWorkouts: List<WorkoutLogEntity>,
        val allMeals: List<MealLogEntity>,
        val allWater: List<WaterLogEntity>
    )

    private data class DbSnapshot(
        val profile: UserProfileEntity,
        val allWorkouts: List<WorkoutLogEntity>,
        val allMeals: List<MealLogEntity>,
        val allWater: List<WaterLogEntity>,
        val allWeights: List<WeightLogEntity>,
        val allMeasurements: List<BodyMeasurementEntity>,
        val groceryCheckedKeys: Set<String>
    )
}
