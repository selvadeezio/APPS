package com.example.data.model

import androidx.compose.runtime.Immutable

enum class EquipmentMode(val label: String, val shortLabel: String, val description: String) {
    NO_EQUIPMENT("Bodyweight Only", "Bodyweight", "Zero gear — train anywhere"),
    HOME_WEIGHTS("Home Weights", "Home Gear", "Dumbbells, kettlebell & bands"),
    FULL_GYM("Full Gym", "Full Gym", "Barbells, cables, bench & machines")
}

enum class EquipmentType(val label: String) {
    NONE("Bodyweight"),
    MAT("Yoga Mat"),
    DUMBBELLS("Dumbbells"),
    KETTLEBELL("Kettlebell"),
    RESISTANCE_BAND("Resistance Band"),
    PULL_UP_BAR("Pull-Up Bar"),
    JUMP_ROPE("Jump Rope"),
    BENCH("Bench / Step"),
    BARBELL("Barbell"),
    CABLE_MACHINE("Cable Machine"),
    SQUAT_RACK("Squat Rack")
}

enum class AnimationType {
    SQUAT,
    PUSH_UP,
    LUNGE,
    PLANK,
    DEADLIFT,
    SHOULDER_PRESS,
    ROW,
    BICEP_CURL,
    JUMPING_JACK,
    GLUTE_BRIDGE,
    PULL_UP,
    STRETCH,
    BURPEE,
    CRUNCH
}

enum class Difficulty(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class WorkoutFocus(val label: String) {
    ALL("All"),
    FULL_BODY("Full Body"),
    FAT_BURN("Fat Burn"),
    STRENGTH("Strength"),
    LOWER_BODY("Lower Body"),
    UPPER_BODY("Upper Body"),
    CORE_MOBILITY("Core & Mobility")
}

enum class MuscleGroup(val label: String) {
    CHEST("Chest"),
    BACK("Back"),
    SHOULDERS("Shoulders"),
    ARMS("Arms"),
    CORE("Core"),
    GLUTES("Glutes"),
    QUADS("Quads"),
    HAMSTRINGS("Hamstrings"),
    CALVES("Calves"),
    FULL_BODY("Full Body"),
    MOBILITY("Mobility")
}

enum class MealCategory(val label: String, val sortOrder: Int) {
    BREAKFAST("Breakfast", 0),
    LUNCH("Lunch", 1),
    SNACK("Snack", 2),
    DINNER("Dinner", 3)
}

enum class BiologicalSex(val label: String) {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other")
}

enum class ActivityLevel(val label: String, val multiplier: Float, val summary: String) {
    SEDENTARY("Desk / Light", 1.25f, "Mostly seated, 1–2 walks"),
    LIGHT("Lightly Active", 1.4f, "Light exercise 2–3 days"),
    MODERATE("Active", 1.55f, "Training 3–5 days/week"),
    ATHLETE("Very Active", 1.72f, "Daily intense training")
}

enum class FitnessGoal(val label: String, val calorieDelta: Int, val summary: String) {
    WEIGHT_LOSS("Lose Fat", -400, "Lean deficit to burn body fat"),
    MAINTAIN("Stay Fit", 0, "Balanced energy & conditioning"),
    MUSCLE_GAIN("Build Muscle", 300, "Focused surplus for strength")
}

enum class DietPersona(
    val title: String,
    val badge: String,
    val subtitle: String,
    val proteinPct: Int,
    val carbsPct: Int,
    val fatPct: Int,
    val defaultCalorieAdjustment: Int,
    val targetAudience: String
) {
    WEIGHT_LOSS(
        title = "Fat Burn Cut",
        badge = "High Protein",
        subtitle = "Sustained satiety with a moderate calorie deficit",
        proteinPct = 38, carbsPct = 32, fatPct = 30,
        defaultCalorieAdjustment = -400,
        targetAudience = "People aiming for steady fat loss"
    ),
    MUSCLE_GAIN(
        title = "Muscle Builder",
        badge = "High Energy",
        subtitle = "Calorie surplus with complex carbs for hypertrophy",
        proteinPct = 30, carbsPct = 45, fatPct = 25,
        defaultCalorieAdjustment = 350,
        targetAudience = "Lifters & athletes building mass"
    ),
    BALANCED(
        title = "Balanced Everyday",
        badge = "Sustainable",
        subtitle = "Whole-food Mediterranean-style macro balance",
        proteinPct = 28, carbsPct = 44, fatPct = 28,
        defaultCalorieAdjustment = 0,
        targetAudience = "Active adults maintaining health"
    ),
    VEGETARIAN(
        title = "Vegetarian Athlete",
        badge = "Meat-Free",
        subtitle = "Eggs, dairy, legumes & tofu for complete amino acids",
        proteinPct = 28, carbsPct = 44, fatPct = 28,
        defaultCalorieAdjustment = 0,
        targetAudience = "Vegetarians training regularly"
    ),
    VEGAN(
        title = "Plant-Powered Vegan",
        badge = "100% Plant",
        subtitle = "Lentils, tempeh, quinoa & seeds for clean performance",
        proteinPct = 26, carbsPct = 48, fatPct = 26,
        defaultCalorieAdjustment = 0,
        targetAudience = "Plant-based fitness enthusiasts"
    ),
    KETO(
        title = "Keto Low-Carb",
        badge = "<35g Carbs",
        subtitle = "Ketogenic healthy fats & quality proteins",
        proteinPct = 26, carbsPct = 7, fatPct = 67,
        defaultCalorieAdjustment = -200,
        targetAudience = "Low-carb & metabolic reset seekers"
    ),
    DIABETIC_FRIENDLY(
        title = "Low-GI Blood Sugar",
        badge = "Steady Glucose",
        subtitle = "High-fiber, slow-digesting carbs & lean proteins",
        proteinPct = 32, carbsPct = 34, fatPct = 34,
        defaultCalorieAdjustment = -150,
        targetAudience = "Insulin-conscious & diabetic-friendly"
    ),
    SENIOR_VITALITY(
        title = "Senior Vitality 55+",
        badge = "Bone & Joint",
        subtitle = "Calcium, vitamin D, anti-inflammatory & easy digestion",
        proteinPct = 30, carbsPct = 40, fatPct = 30,
        defaultCalorieAdjustment = 0,
        targetAudience = "Older adults preserving strength"
    ),
    DESK_WORKER(
        title = "Busy Desk Pro",
        badge = "10-Min Prep",
        subtitle = "Zero-crash energy with quick no-fuss high-protein meals",
        proteinPct = 32, carbsPct = 38, fatPct = 30,
        defaultCalorieAdjustment = -150,
        targetAudience = "Professionals with tight schedules"
    )
}

@Immutable
data class Exercise(
    val id: String,
    val name: String,
    val animationType: AnimationType,
    val primaryMuscles: List<MuscleGroup>,
    val equipment: EquipmentType,
    val sets: Int,
    val repsOrSeconds: String,
    val isTimed: Boolean,
    val durationSeconds: Int,
    val restSeconds: Int,
    val caloriesPerSet: Int,
    val tempoLabel: String, // e.g. "LOWER • HOLD • DRIVE"
    val breathingCue: String,
    val formCues: List<String>,
    val voiceIntro: String,
    val voiceTip: String,
    val modification: String
)

@Immutable
data class WorkoutPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val dayIndex: Int?, // 0 = Mon .. 6 = Sun, null = library quick session
    val equipmentMode: EquipmentMode,
    val focus: WorkoutFocus,
    val difficulty: Difficulty,
    val estimatedMinutes: Int,
    val estimatedCalories: Int,
    val requiredEquipment: List<EquipmentType>,
    val targetMuscles: List<MuscleGroup>,
    val coachNote: String,
    val exercises: List<Exercise>
)

@Immutable
data class MealPlanItem(
    val id: String,
    val persona: DietPersona,
    val category: MealCategory,
    val name: String,
    val description: String,
    val calories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val fiberGrams: Int,
    val prepMinutes: Int,
    val ingredients: List<String>,
    val benefitTag: String
)

@Immutable
data class DailyCaloriePoint(
    val dateKey: String,
    val dayLabel: String,
    val caloriesIn: Int,
    val caloriesBurned: Int,
    val workoutMinutes: Int,
    val waterMl: Int
)

@Immutable
data class MacroTargets(
    val baseCalories: Int,
    val workoutBurnBonus: Int,
    val calories: Int, // baseCalories + workoutBurnBonus
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val waterMl: Int
)

@Immutable
data class WorkoutPlayerState(
    val workout: WorkoutPlan,
    val currentExerciseIndex: Int = 0,
    val currentSet: Int = 1,
    val isResting: Boolean = false,
    val isPaused: Boolean = false,
    val remainingSeconds: Int = 30,
    val totalRestSeconds: Int = 30,
    val elapsedWorkoutSeconds: Int = 0,
    val caloriesBurnedSoFar: Int = 0,
    val completedSetsCount: Int = 0,
    val isFinished: Boolean = false,
    val animationSpeed: Float = 1.0f,
    val isAnimationPaused: Boolean = false
) {
    val currentExercise: Exercise
        get() = workout.exercises[currentExerciseIndex.coerceIn(workout.exercises.indices)]

    val nextExercise: Exercise?
        get() = workout.exercises.getOrNull(currentExerciseIndex + 1)

    val totalSetsInWorkout: Int
        get() = workout.exercises.sumOf { it.sets }.coerceAtLeast(1)

    val overallProgress: Float
        get() = (completedSetsCount.toFloat() / totalSetsInWorkout.toFloat()).coerceIn(0f, 1f)
}
