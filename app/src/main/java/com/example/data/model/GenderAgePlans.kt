package com.example.data.model

import androidx.compose.runtime.Immutable

enum class PlanTrack(val label: String, val shortLabel: String) {
    MEN("Men's Plans", "Men"),
    WOMEN("Women's Plans", "Women");

    fun toBiologicalSex(): BiologicalSex = when (this) {
        MEN -> BiologicalSex.MALE
        WOMEN -> BiologicalSex.FEMALE
    }

    companion object {
        fun fromSex(sex: BiologicalSex): PlanTrack = when (sex) {
            BiologicalSex.FEMALE -> WOMEN
            BiologicalSex.MALE, BiologicalSex.OTHER -> MEN
        }
    }
}

enum class AgeGroup(
    val label: String,
    val title: String,
    val minAge: Int,
    val maxAge: Int,
    val representativeAge: Int
) {
    AGE_18_29("18–29", "Peak Athletic", 18, 29, 24),
    AGE_30_44("30–44", "Prime Strength", 30, 44, 36),
    AGE_45_59("45–59", "Longevity & Balance", 45, 59, 51),
    AGE_60_PLUS("60+", "Active Vitality", 60, 120, 65);

    companion object {
        fun fromAge(age: Int): AgeGroup = when {
            age < 30 -> AGE_18_29
            age < 45 -> AGE_30_44
            age < 60 -> AGE_45_59
            else -> AGE_60_PLUS
        }
    }
}

@Immutable
data class DemographicPlan(
    val id: String,
    val track: PlanTrack,
    val ageGroup: AgeGroup,
    val title: String,
    val tagline: String,
    val weeklySplit: String,
    val recommendedDaysPerWeek: Int,
    val recommendedMinutes: Int,
    val restGuidance: String,
    val nutritionTip: String,
    val trainingFocusSummary: String,
    val keyFocusAreas: List<String>,
    val recommendedGoal: FitnessGoal,
    val recommendedPersona: DietPersona,
    val recommendedEquipment: EquipmentMode,
    val workoutPlan: WorkoutPlan
)

/**
 * Curated men's and women's workout & nutrition tracks tailored by age bracket.
 * Adapts volume, tempo, rest intervals, joint protection, and dietary persona guidance.
 */
object GenderAgePlanCatalog {

    private fun ex(
        id: String,
        name: String,
        anim: AnimationType,
        muscles: List<MuscleGroup>,
        equipment: EquipmentType,
        sets: Int,
        repsOrSeconds: String,
        isTimed: Boolean,
        durationSeconds: Int,
        restSeconds: Int,
        caloriesPerSet: Int,
        tempo: String,
        breathing: String,
        cues: List<String>,
        voiceIntro: String,
        voiceTip: String,
        mod: String
    ) = Exercise(
        id = id,
        name = name,
        animationType = anim,
        primaryMuscles = muscles,
        equipment = equipment,
        sets = sets,
        repsOrSeconds = repsOrSeconds,
        isTimed = isTimed,
        durationSeconds = durationSeconds,
        restSeconds = restSeconds,
        caloriesPerSet = caloriesPerSet,
        tempoLabel = tempo,
        breathingCue = breathing,
        formCues = cues,
        voiceIntro = voiceIntro,
        voiceTip = voiceTip,
        modification = mod
    )

    private val menPlans: List<DemographicPlan> = listOf(
        DemographicPlan(
            id = "plan_men_18_29",
            track = PlanTrack.MEN,
            ageGroup = AgeGroup.AGE_18_29,
            title = "Men's Peak Power & Muscle",
            tagline = "Progressive strength, athletic conditioning & explosive core",
            weeklySplit = "5-day Push / Pull / Legs / Athletic / Recovery split",
            recommendedDaysPerWeek = 5,
            recommendedMinutes = 35,
            restGuidance = "60–90s rest on compounds • 7–8h sleep for muscle recovery",
            nutritionTip = "High protein (1.6–2.0g/kg) paired with complex carbs around heavy lifts.",
            trainingFocusSummary = "Maximize strength foundations, upper-body power, and high-output stamina.",
            keyFocusAreas = listOf("Hypertrophy", "Explosive Power", "Athletic Core"),
            recommendedGoal = FitnessGoal.MUSCLE_GAIN,
            recommendedPersona = DietPersona.MUSCLE_GAIN,
            recommendedEquipment = EquipmentMode.HOME_WEIGHTS,
            workoutPlan = WorkoutPlan(
                id = "ga_men_18_29",
                title = "Men 18–29 • Peak Power",
                subtitle = "Compound strength & athletic conditioning",
                dayIndex = null,
                equipmentMode = EquipmentMode.HOME_WEIGHTS,
                focus = WorkoutFocus.STRENGTH,
                difficulty = Difficulty.ADVANCED,
                estimatedMinutes = 34,
                estimatedCalories = 340,
                requiredEquipment = listOf(EquipmentType.DUMBBELLS, EquipmentType.MAT),
                targetMuscles = listOf(MuscleGroup.CHEST, MuscleGroup.QUADS, MuscleGroup.BACK, MuscleGroup.CORE),
                coachNote = "Push crisp reps with controlled tempo and keep 1–2 solid reps in reserve on your last set.",
                exercises = listOf(
                    ex(
                        "m18_goblet", "Explosive Goblet Squat", AnimationType.SQUAT,
                        listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES), EquipmentType.DUMBBELLS,
                        4, "12 reps", false, 45, 50, 24,
                        "3s LOWER • PAUSE • DRIVE", "Inhale down, exhale driving tall",
                        listOf("Brace core hard before descending", "Drive knees over middle toes", "Power up through full foot"),
                        "Men's Peak Power starter: Explosive Goblet Squats for four strong sets.",
                        "Keep your chest proud and drive up strong!",
                        "Drop the weight for crisp bodyweight tempo squats."
                    ),
                    ex(
                        "m18_pushup", "Tempo Power Push-Up", AnimationType.PUSH_UP,
                        listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.ARMS), EquipmentType.MAT,
                        4, "15 reps", false, 40, 45, 19,
                        "LOWER • HOLD • PRESS", "Inhale down, forceful exhale press",
                        listOf("Hands stacked beneath shoulders", "Elbows angled 45° back", "Lock glutes for a rigid plank line"),
                        "Tempo Power Push-Ups. Full depth chest tap, explosive press up.",
                        "Keep your hips locked straight with your shoulders.",
                        "Elevate hands on a bench or drop to knees on the final set."
                    ),
                    ex(
                        "m18_row", "Dumbbell Renegade Row", AnimationType.ROW,
                        listOf(MuscleGroup.BACK, MuscleGroup.CORE), EquipmentType.DUMBBELLS,
                        3, "10 each arm", false, 45, 50, 20,
                        "PULL • SQUEEZE • CONTROL", "Exhale on row, steady plank breath",
                        listOf("Pull elbow smoothly toward hip", "Avoid twisting your pelvis", "Control the lowering phase"),
                        "Dumbbell Rows for wide back strength and anti-rotation core power.",
                        "Pull through your elbow and keep your neck neutral.",
                        "Perform bent-over two-arm rows instead for easier stability."
                    ),
                    ex(
                        "m18_press", "Overhead Shoulder Press", AnimationType.SHOULDER_PRESS,
                        listOf(MuscleGroup.SHOULDERS, MuscleGroup.ARMS), EquipmentType.DUMBBELLS,
                        3, "12 reps", false, 40, 45, 18,
                        "BRACE • PRESS • LOWER", "Exhale pressing up, inhale down",
                        listOf("Squeeze glutes so lower back stays neutral", "Press straight overhead beside ears", "Lower under control to shoulder height"),
                        "Overhead Shoulder Press. Solid base, clean vertical press.",
                        "Ribs down, press tall through the ceiling!",
                        "Alternate one arm at a time if shoulders fatigue."
                    ),
                    ex(
                        "m18_burpee", "Athletic Burpee Finisher", AnimationType.BURPEE,
                        listOf(MuscleGroup.FULL_BODY, MuscleGroup.QUADS), EquipmentType.NONE,
                        3, "40 sec", true, 40, 35, 28,
                        "DROP • PRESS • JUMP", "Rhythmic short exhales every rep",
                        listOf("Land soft with knees bent", "Keep hips strong in plank", "Snap feet in smoothly"),
                        "Athletic Burpee Finisher for forty seconds. Drive your conditioning peak!",
                        "Keep a sustainable rhythm—almost done!",
                        "Step back and forward instead of jumping for low impact."
                    )
                )
            )
        ),
        DemographicPlan(
            id = "plan_men_30_44",
            track = PlanTrack.MEN,
            ageGroup = AgeGroup.AGE_30_44,
            title = "Men's Metabolic Strength",
            tagline = "Build lean muscle, burn belly fat & protect shoulders/back",
            weeklySplit = "4-day Full-Body Strength + Metabolic Circuits + Mobility",
            recommendedDaysPerWeek = 4,
            recommendedMinutes = 30,
            restGuidance = "45–60s rest • Prioritize warm-ups & thoracic mobility",
            nutritionTip = "Hit 30–40g protein per meal and steady fiber to support metabolism & energy.",
            trainingFocusSummary = "Time-efficient compound circuits that keep fat low and strength rising despite busy schedules.",
            keyFocusAreas = listOf("Lean Muscle", "Fat Burn", "Back & Posture"),
            recommendedGoal = FitnessGoal.WEIGHT_LOSS,
            recommendedPersona = DietPersona.WEIGHT_LOSS,
            recommendedEquipment = EquipmentMode.HOME_WEIGHTS,
            workoutPlan = WorkoutPlan(
                id = "ga_men_30_44",
                title = "Men 30–44 • Metabolic Strength",
                subtitle = "Joint-smart strength & fat-burning pace",
                dayIndex = null,
                equipmentMode = EquipmentMode.HOME_WEIGHTS,
                focus = WorkoutFocus.FAT_BURN,
                difficulty = Difficulty.INTERMEDIATE,
                estimatedMinutes = 28,
                estimatedCalories = 290,
                requiredEquipment = listOf(EquipmentType.DUMBBELLS, EquipmentType.MAT),
                targetMuscles = listOf(MuscleGroup.FULL_BODY, MuscleGroup.BACK, MuscleGroup.CORE, MuscleGroup.GLUTES),
                coachNote = "Pair crisp form with brisk transitions to build strength and boost post-workout calorie burn.",
                exercises = listOf(
                    ex(
                        "m30_rdl", "Dumbbell Romanian Deadlift", AnimationType.DEADLIFT,
                        listOf(MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.BACK), EquipmentType.DUMBBELLS,
                        3, "12 reps", false, 45, 45, 22,
                        "HINGE • STRETCH • SNAP", "Inhale hinging back, exhale rising",
                        listOf("Keep dumbbells close to thighs", "Maintain flat neutral spine", "Push hips back until hamstring stretch"),
                        "Men's Metabolic Strength begins with Dumbbell Romanian Deadlifts.",
                        "Hinge from your hips—don't round your lower back.",
                        "Use lighter weight or perform bodyweight hip hinges."
                    ),
                    ex(
                        "m30_pushup", "Chest & Core Push-Up", AnimationType.PUSH_UP,
                        listOf(MuscleGroup.CHEST, MuscleGroup.CORE, MuscleGroup.ARMS), EquipmentType.MAT,
                        3, "12 reps", false, 40, 40, 17,
                        "LOWER • BRACE • PRESS", "Inhale lowering, exhale pressing",
                        listOf("Spread fingers wide for wrist comfort", "Lower chest close to floor", "Squeeze abs to avoid hip sag"),
                        "Controlled Push-Ups. Protect your shoulders with elbows angled gently back.",
                        "Smooth tempo, lock in every clean rep.",
                        "Perform incline push-ups on a sturdy chair or counter."
                    ),
                    ex(
                        "m30_lunge", "Reverse Lunge to Drive", AnimationType.LUNGE,
                        listOf(MuscleGroup.GLUTES, MuscleGroup.QUADS), EquipmentType.DUMBBELLS,
                        3, "10 each leg", false, 45, 45, 21,
                        "STEP • DROP • DRIVE", "Inhale back, exhale up front heel",
                        listOf("Keep front knee stacked over ankle", "Maintain tall upright chest", "Step softly onto ball of back foot"),
                        "Reverse Lunges build single-leg strength while staying easy on the knees.",
                        "Drive through your front heel with balanced posture.",
                        "Hold no weight and tap lightly near a wall if needed."
                    ),
                    ex(
                        "m30_row", "Posture Bent-Over Row", AnimationType.ROW,
                        listOf(MuscleGroup.BACK, MuscleGroup.SHOULDERS), EquipmentType.DUMBBELLS,
                        3, "12 reps", false, 40, 45, 19,
                        "PULL • HOLD • LOWER", "Exhale pulling elbows back",
                        listOf("Hinge forward with long straight spine", "Squeeze shoulder blades together at top", "Keep neck aligned with torso"),
                        "Posture Bent-Over Rows to counteract desk sitting and strengthen your back.",
                        "Pause one full beat at the top squeeze!",
                        "Support one hand on a bench and row one arm at a time."
                    ),
                    ex(
                        "m30_plank", "Braced Forearm Plank", AnimationType.PLANK,
                        listOf(MuscleGroup.CORE, MuscleGroup.SHOULDERS), EquipmentType.MAT,
                        3, "45 sec", true, 45, 30, 14,
                        "BRACE • BREATHE • HOLD", "Steady slow nasal breathing",
                        listOf("Elbows directly under shoulders", "Tuck ribs gently toward hips", "Keep glutes & quads active"),
                        "Finish strong with a 45-second Forearm Plank Hold.",
                        "Breathe steady and hold a razor-straight line.",
                        "Drop gently to knees while keeping your torso straight."
                    )
                )
            )
        ),
        DemographicPlan(
            id = "plan_men_45_59",
            track = PlanTrack.MEN,
            ageGroup = AgeGroup.AGE_45_59,
            title = "Men's Longevity & Resilience",
            tagline = "Preserve lean muscle, protect joints & sharpen heart health",
            weeklySplit = "3–4 days Strength & Stability + Daily Brisk Mobility",
            recommendedDaysPerWeek = 4,
            recommendedMinutes = 26,
            restGuidance = "60s rest • Focus on smooth 3-second lowering & zero joint strain",
            nutritionTip = "Prioritize omega-3 fats, lean protein (1.4–1.6g/kg), magnesium & hydration.",
            trainingFocusSummary = "Controlled resistance training, posterior chain strength, and thoracic/hip mobility.",
            keyFocusAreas = listOf("Joint Health", "Heart & Stamina", "Muscle Retention"),
            recommendedGoal = FitnessGoal.MAINTAIN,
            recommendedPersona = DietPersona.BALANCED,
            recommendedEquipment = EquipmentMode.NO_EQUIPMENT,
            workoutPlan = WorkoutPlan(
                id = "ga_men_45_59",
                title = "Men 45–59 • Longevity Strength",
                subtitle = "Joint-friendly power, posture & core stability",
                dayIndex = null,
                equipmentMode = EquipmentMode.NO_EQUIPMENT,
                focus = WorkoutFocus.STRENGTH,
                difficulty = Difficulty.INTERMEDIATE,
                estimatedMinutes = 25,
                estimatedCalories = 215,
                requiredEquipment = listOf(EquipmentType.MAT),
                targetMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.BACK, MuscleGroup.CORE, MuscleGroup.MOBILITY),
                coachNote = "Prioritize smooth joint control over speed. Consistency beats intensity every single week.",
                exercises = listOf(
                    ex(
                        "m45_squat", "Controlled Chair Squat", AnimationType.SQUAT,
                        listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES), EquipmentType.NONE,
                        3, "12 reps", false, 45, 50, 16,
                        "3s LOWER • PAUSE • STAND", "Inhale lowering, exhale standing",
                        listOf("Weight balanced evenly across feet", "Keep chest upright and spine neutral", "Smooth pause before rising"),
                        "Men's Longevity session starts with Controlled Chair Squats for knee-friendly strength.",
                        "Lower smoothly with control—no bouncing at the bottom.",
                        "Use a higher chair or hold onto a counter for balance."
                    ),
                    ex(
                        "m45_bridge", "Glute Bridge Hold", AnimationType.GLUTE_BRIDGE,
                        listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS, MuscleGroup.CORE), EquipmentType.MAT,
                        3, "15 reps", false, 40, 40, 14,
                        "DRIVE • SQUEEZE • LOWER", "Exhale lifting hips, inhale down",
                        listOf("Drive firmly through both heels", "Squeeze glutes at top—avoid arching back", "Hold 2 seconds at peak height"),
                        "Glute Bridges to wake up hips and protect your lower back.",
                        "Think long straight line from knees to shoulders.",
                        "Perform smaller range of motion if hamstrings feel tight."
                    ),
                    ex(
                        "m45_pushup", "Joint-Safe Push-Up", AnimationType.PUSH_UP,
                        listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.CORE), EquipmentType.MAT,
                        3, "10 reps", false, 40, 50, 15,
                        "CONTROL • TOUCH • PRESS", "Inhale down, exhale press away",
                        listOf("Keep elbows comfortably tucked 45°", "Neutral neck looking just ahead", "Engage glutes to stabilize spine"),
                        "Joint-Safe Push-Ups. Focus on full control and calm breathing.",
                        "Keep your shoulders down away from your ears.",
                        "Do wall or elevated bench push-ups for gentler shoulder load."
                    ),
                    ex(
                        "m45_plank", "Core Stability Plank", AnimationType.PLANK,
                        listOf(MuscleGroup.CORE, MuscleGroup.BACK), EquipmentType.MAT,
                        3, "35 sec", true, 35, 35, 11,
                        "BRACE • BREATHE • HOLD", "Calm rhythmic breathing",
                        listOf("Stack elbows under shoulders", "Keep hips level with torso", "Avoid holding your breath"),
                        "Thirty-five second Core Stability Plank to guard your spine.",
                        "Steady breath, strong quiet core.",
                        "Hold on your knees with a straight line from head to knee."
                    ),
                    ex(
                        "m45_stretch", "Thoracic & Hip Mobility", AnimationType.STRETCH,
                        listOf(MuscleGroup.MOBILITY, MuscleGroup.BACK), EquipmentType.MAT,
                        2, "50 sec", true, 50, 20, 9,
                        "INHALE • LENGTHEN • RELEASE", "Deep belly inhale, long exhale",
                        listOf("Move slowly without forcing range", "Open chest gently toward the sky", "Relax jaw and shoulders"),
                        "Close with Thoracic and Hip Mobility to leave feeling taller and refreshed.",
                        "Release tension with every slow exhale.",
                        "Pause at any comfortable stretch angle."
                    )
                )
            )
        ),
        DemographicPlan(
            id = "plan_men_60_plus",
            track = PlanTrack.MEN,
            ageGroup = AgeGroup.AGE_60_PLUS,
            title = "Men's Active Vitality 60+",
            tagline = "Balance, joint mobility, bone strength & daily independence",
            weeklySplit = "3 days Gentle Strength + Daily Walks & Balance Flow",
            recommendedDaysPerWeek = 3,
            recommendedMinutes = 20,
            restGuidance = "60–90s rest • Keep movements pain-free & steady",
            nutritionTip = "Focus on protein at every meal, Vitamin D, calcium, and consistent water intake.",
            trainingFocusSummary = "Safe sit-to-stand strength, hip stability, posture, and fall-prevention balance.",
            keyFocusAreas = listOf("Balance", "Mobility", "Functional Strength"),
            recommendedGoal = FitnessGoal.MAINTAIN,
            recommendedPersona = DietPersona.SENIOR_VITALITY,
            recommendedEquipment = EquipmentMode.NO_EQUIPMENT,
            workoutPlan = WorkoutPlan(
                id = "ga_men_60_plus",
                title = "Men 60+ • Active Vitality",
                subtitle = "Low-impact strength, posture & mobility flow",
                dayIndex = null,
                equipmentMode = EquipmentMode.NO_EQUIPMENT,
                focus = WorkoutFocus.CORE_MOBILITY,
                difficulty = Difficulty.BEGINNER,
                estimatedMinutes = 18,
                estimatedCalories = 135,
                requiredEquipment = listOf(EquipmentType.MAT),
                targetMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES, MuscleGroup.MOBILITY, MuscleGroup.CORE),
                coachNote = "Move gently within a pain-free range. Use a wall or sturdy chair whenever you want extra confidence.",
                exercises = listOf(
                    ex(
                        "m60_stretch", "Morning Spine Wake-Up", AnimationType.STRETCH,
                        listOf(MuscleGroup.MOBILITY, MuscleGroup.BACK), EquipmentType.NONE,
                        2, "45 sec", true, 45, 25, 8,
                        "REACH • BREATHE • OPEN", "Slow inhale opening, exhale relaxing",
                        listOf("Lift chest tall and roll shoulders back", "Keep knees soft", "Move only through comfort"),
                        "Men's Active Vitality starts with a gentle Spine Wake-Up.",
                        "Deep smooth breaths help wake up every joint.",
                        "Perform seated on a sturdy chair if preferred."
                    ),
                    ex(
                        "m60_squat", "Sit-to-Stand Box Squat", AnimationType.SQUAT,
                        listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES), EquipmentType.NONE,
                        2, "10 reps", false, 45, 60, 13,
                        "SLOW • TAP • STAND", "Exhale gently as you stand up",
                        listOf("Feet comfortably hip-width apart", "Lightly tap the chair without plopping", "Push evenly through heels"),
                        "Sit-to-Stand Squats build everyday leg strength and confidence.",
                        "Steady pace, tall posture every single rep.",
                        "Hold chair armrests lightly while rising."
                    ),
                    ex(
                        "m60_bridge", "Supportive Glute Bridge", AnimationType.GLUTE_BRIDGE,
                        listOf(MuscleGroup.GLUTES, MuscleGroup.CORE), EquipmentType.MAT,
                        2, "10 reps", false, 40, 50, 11,
                        "LIFT • PAUSE • LOWER", "Exhale lifting, inhale down",
                        listOf("Press gently through heels", "Lift hips to comfortable height", "Lower vertebrae smoothly"),
                        "Supportive Glute Bridges strengthen hips and protect your lower back.",
                        "Keep your breathing easy and relaxed.",
                        "Place a folded towel under your neck for comfort."
                    ),
                    ex(
                        "m60_pushup", "Incline / Knee Push-Up", AnimationType.PUSH_UP,
                        listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS), EquipmentType.MAT,
                        2, "8 reps", false, 35, 60, 12,
                        "GENTLE • PAUSE • PRESS", "Exhale pressing away",
                        listOf("Hands on wall, counter, or mat", "Keep back flat and neck relaxed", "Stop before any shoulder pinch"),
                        "Incline or Knee Push-Ups for safe upper-body pushing strength.",
                        "Small clean range beats rushing.",
                        "Use a sturdy wall for the gentlest variation."
                    ),
                    ex(
                        "m60_cooldown", "Easy Recovery Stretch", AnimationType.STRETCH,
                        listOf(MuscleGroup.MOBILITY, MuscleGroup.FULL_BODY), EquipmentType.MAT,
                        2, "50 sec", true, 50, 20, 7,
                        "BREATHE • SOFTEN • UNWIND", "Slow exhale releasing tension",
                        listOf("Lengthen tall through crown of head", "Keep shoulders relaxed away from ears", "Enjoy steady hydration afterward"),
                        "Finish with an Easy Recovery Stretch. Great work investing in your vitality!",
                        "Notice how loose and energized your body feels.",
                        "Hold any stretch for 10 calm seconds each side."
                    )
                )
            )
        )
    )

    private val womenPlans: List<DemographicPlan> = listOf(
        DemographicPlan(
            id = "plan_women_18_29",
            track = PlanTrack.WOMEN,
            ageGroup = AgeGroup.AGE_18_29,
            title = "Women's Athletic Tone & Power",
            tagline = "Sculpt lower-body power, strong core & athletic endurance",
            weeklySplit = "5-day Glute/Legs / Upper Tone / Conditioning / Core",
            recommendedDaysPerWeek = 5,
            recommendedMinutes = 32,
            restGuidance = "45–60s rest • Great energy window for progressive resistance",
            nutritionTip = "Fuel with iron-rich greens, quality protein (1.4–1.8g/kg) & balanced carbs.",
            trainingFocusSummary = "Glute and leg strength, toned upper body, deep core stability, and joyful energy.",
            keyFocusAreas = listOf("Glute & Leg Power", "Core Sculpt", "Athletic Stamina"),
            recommendedGoal = FitnessGoal.MAINTAIN,
            recommendedPersona = DietPersona.BALANCED,
            recommendedEquipment = EquipmentMode.HOME_WEIGHTS,
            workoutPlan = WorkoutPlan(
                id = "ga_women_18_29",
                title = "Women 18–29 • Athletic Tone",
                subtitle = "Glute power, core stability & full-body sculpt",
                dayIndex = null,
                equipmentMode = EquipmentMode.HOME_WEIGHTS,
                focus = WorkoutFocus.LOWER_BODY,
                difficulty = Difficulty.INTERMEDIATE,
                estimatedMinutes = 30,
                estimatedCalories = 275,
                requiredEquipment = listOf(EquipmentType.DUMBBELLS, EquipmentType.MAT),
                targetMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.QUADS, MuscleGroup.CORE, MuscleGroup.SHOULDERS),
                coachNote = "Prioritize strong glute mind-muscle connection and tall posture through every rep.",
                exercises = listOf(
                    ex(
                        "w18_squat", "Sculpt Goblet Squat", AnimationType.SQUAT,
                        listOf(MuscleGroup.GLUTES, MuscleGroup.QUADS), EquipmentType.DUMBBELLS,
                        4, "14 reps", false, 45, 45, 21,
                        "3s LOWER • PAUSE • SQUEEZE", "Inhale down, exhale squeeze glutes",
                        listOf("Hold weight snug at chest", "Track knees smoothly outward", "Squeeze glutes firmly at the top"),
                        "Women's Athletic Tone begins with four energizing sets of Goblet Squats.",
                        "Sit deep and drive through your whole foot!",
                        "Go bodyweight and add a 2-second pulse at the bottom."
                    ),
                    ex(
                        "w18_lunge", "Sculpt Reverse Lunge", AnimationType.LUNGE,
                        listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS), EquipmentType.DUMBBELLS,
                        3, "12 each leg", false, 50, 45, 20,
                        "STEP • DROP • DRIVE", "Inhale stepping back, exhale rising",
                        listOf("Keep front heel anchored firmly", "Square hips facing straight ahead", "Squeeze back glute gently"),
                        "Reverse Lunges for strong, balanced glutes and legs.",
                        "Stay tall through the crown of your head.",
                        "Perform unweighted alternating lunges."
                    ),
                    ex(
                        "w18_bridge", "Hip Thrust Glute Bridge", AnimationType.GLUTE_BRIDGE,
                        listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS), EquipmentType.MAT,
                        3, "15 reps", false, 40, 35, 16,
                        "DRIVE • 2s HOLD • LOWER", "Exhale lifting, squeeze at peak",
                        listOf("Chin tucked slightly, ribs soft", "Drive hips up using glutes", "Lower smoothly with tension"),
                        "Glute Bridges with a two-second peak squeeze. Feel that burn!",
                        "Hold at the top and really fire the glutes.",
                        "Reduce hold to 1 second if hamstrings cramp."
                    ),
                    ex(
                        "w18_pushup", "Upper Tone Push-Up", AnimationType.PUSH_UP,
                        listOf(MuscleGroup.CHEST, MuscleGroup.ARMS, MuscleGroup.CORE), EquipmentType.MAT,
                        3, "10–12 reps", false, 35, 40, 15,
                        "LOWER • HOLD • PRESS", "Inhale down, exhale pressing tall",
                        listOf("Engage core like a zipper", "Elbows sweep gently back 45°", "Strong straight line head to toe"),
                        "Upper Tone Push-Ups for arms, shoulders, and sleek core strength.",
                        "Drop gently to knees whenever you need to protect form.",
                        "Elevate hands on a sturdy bench for crisp clean depth."
                    ),
                    ex(
                        "w18_jacks", "Cardio Pulse Jacks", AnimationType.JUMPING_JACK,
                        listOf(MuscleGroup.FULL_BODY, MuscleGroup.CALVES), EquipmentType.NONE,
                        3, "40 sec", true, 40, 25, 22,
                        "LIGHT • FAST • RHYTHM", "Exhale every two jumps",
                        listOf("Soft landings on balls of feet", "Reach fingertips high overhead", "Stay bouncy & energized"),
                        "Forty seconds of Cardio Pulse Jacks to finish glowing!",
                        "Light feet, upbeat tempo!",
                        "Step side-to-side rapidly for zero-impact cardio."
                    )
                )
            )
        ),
        DemographicPlan(
            id = "plan_women_30_44",
            track = PlanTrack.WOMEN,
            ageGroup = AgeGroup.AGE_30_44,
            title = "Women's Lean Strength & Energy",
            tagline = "Metabolic sculpting, posture, bone-loading strength & stress relief",
            weeklySplit = "4-day Strength Sculpt + Core Mobility + Low-Impact Cardio",
            recommendedDaysPerWeek = 4,
            recommendedMinutes = 28,
            restGuidance = "45–60s rest • Focus on steady breathing to lower cortisol",
            nutritionTip = "Anchor breakfast with 25–30g protein plus iron, folate & healthy fats.",
            trainingFocusSummary = "Full-body strength that boosts metabolism, shapes lean muscle, and sustains all-day energy.",
            keyFocusAreas = listOf("Full-Body Sculpt", "Energy & Focus", "Bone Loading"),
            recommendedGoal = FitnessGoal.WEIGHT_LOSS,
            recommendedPersona = DietPersona.WEIGHT_LOSS,
            recommendedEquipment = EquipmentMode.HOME_WEIGHTS,
            workoutPlan = WorkoutPlan(
                id = "ga_women_30_44",
                title = "Women 30–44 • Lean Strength",
                subtitle = "Time-efficient sculpting, posture & metabolic lift",
                dayIndex = null,
                equipmentMode = EquipmentMode.HOME_WEIGHTS,
                focus = WorkoutFocus.FULL_BODY,
                difficulty = Difficulty.INTERMEDIATE,
                estimatedMinutes = 27,
                estimatedCalories = 250,
                requiredEquipment = listOf(EquipmentType.DUMBBELLS, EquipmentType.MAT),
                targetMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.BACK, MuscleGroup.CORE, MuscleGroup.SHOULDERS),
                coachNote = "Build lasting energy by pairing controlled strength reps with steady restorative exhales.",
                exercises = listOf(
                    ex(
                        "w30_rdl", "Dumbbell Hinge Deadlift", AnimationType.DEADLIFT,
                        listOf(MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.BACK), EquipmentType.DUMBBELLS,
                        3, "12 reps", false, 45, 45, 20,
                        "HINGE • STRETCH • RISE", "Inhale back, exhale tall",
                        listOf("Soft bend in knees", "Slide weights along thighs", "Draw shoulder blades gently down"),
                        "Women's Lean Strength starts with Dumbbell Hinge Deadlifts for posterior sculpting.",
                        "Long neutral back—squeeze glutes as you stand.",
                        "Perform bodyweight hip hinges with hands behind head."
                    ),
                    ex(
                        "w30_squat", "Tempo Squat to Calf Lift", AnimationType.SQUAT,
                        listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES, MuscleGroup.CALVES), EquipmentType.DUMBBELLS,
                        3, "12 reps", false, 45, 45, 19,
                        "LOWER • HOLD • RISE", "Inhale down, exhale driving tall",
                        listOf("Heels stay grounded during squat", "Keep chest open and proud", "Smoothly control descent"),
                        "Tempo Squats to sculpt thighs, glutes, and boost daily metabolism.",
                        "Even pace down, crisp power up!",
                        "Set dumbbells aside for pure bodyweight flow."
                    ),
                    ex(
                        "w30_press", "Sculpt Shoulder Press", AnimationType.SHOULDER_PRESS,
                        listOf(MuscleGroup.SHOULDERS, MuscleGroup.ARMS), EquipmentType.DUMBBELLS,
                        3, "12 reps", false, 40, 45, 17,
                        "BRACE • PRESS • LOWER", "Exhale overhead, inhale return",
                        listOf("Core braced softly", "Avoid arching lower back", "Lower elbows smoothly to 90°"),
                        "Overhead Shoulder Press for confident, sculpted upper-body posture.",
                        "Relax your jaw and press cleanly overhead.",
                        "Use lighter weights or alternate one arm at a time."
                    ),
                    ex(
                        "w30_row", "Posture Back Row", AnimationType.ROW,
                        listOf(MuscleGroup.BACK, MuscleGroup.SHOULDERS), EquipmentType.DUMBBELLS,
                        3, "12 reps", false, 40, 40, 17,
                        "PULL • SQUEEZE • RELEASE", "Exhale squeezing blades together",
                        listOf("Hinge gently with neutral spine", "Lead pull with elbows", "Hold 1 second at top"),
                        "Posture Back Rows to open your chest and relieve shoulder tightness.",
                        "Think proud collarbones on every rep.",
                        "Perform resistance band rows seated or standing."
                    ),
                    ex(
                        "w30_plank", "Deep Core Plank", AnimationType.PLANK,
                        listOf(MuscleGroup.CORE, MuscleGroup.SHOULDERS), EquipmentType.MAT,
                        3, "40 sec", true, 40, 30, 12,
                        "ZIP • BREATHE • HOLD", "Slow full exhales engaging deep abs",
                        listOf("Elbows stacked right beneath shoulders", "Pull navel gently toward spine", "Keep neck relaxed"),
                        "Close with a 40-second Deep Core Plank for rock-solid posture.",
                        "Breathe deep into your ribs and hold steady.",
                        "Lower knees smoothly to keep your lower back happy."
                    )
                )
            )
        ),
        DemographicPlan(
            id = "plan_women_45_59",
            track = PlanTrack.WOMEN,
            ageGroup = AgeGroup.AGE_45_59,
            title = "Women's Strength & Bone Vitality",
            tagline = "Menopause-smart resistance training, bone density & calm mobility",
            weeklySplit = "3–4 days Resistance & Core + Daily Walking & Stretching",
            recommendedDaysPerWeek = 4,
            recommendedMinutes = 25,
            restGuidance = "60s rest • Steady load supports bones, mood & metabolism",
            nutritionTip = "Emphasize calcium, Vitamin D, magnesium & 30g protein per main meal.",
            trainingFocusSummary = "Strength-first programming to protect bone mineral density, lean muscle, and balance.",
            keyFocusAreas = listOf("Bone Density", "Core & Pelvic Support", "Mobility"),
            recommendedGoal = FitnessGoal.MAINTAIN,
            recommendedPersona = DietPersona.BALANCED,
            recommendedEquipment = EquipmentMode.NO_EQUIPMENT,
            workoutPlan = WorkoutPlan(
                id = "ga_women_45_59",
                title = "Women 45–59 • Bone & Balance",
                subtitle = "Steady resistance, pelvic/core support & flexibility",
                dayIndex = null,
                equipmentMode = EquipmentMode.NO_EQUIPMENT,
                focus = WorkoutFocus.STRENGTH,
                difficulty = Difficulty.INTERMEDIATE,
                estimatedMinutes = 24,
                estimatedCalories = 195,
                requiredEquipment = listOf(EquipmentType.MAT),
                targetMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.QUADS, MuscleGroup.CORE, MuscleGroup.MOBILITY),
                coachNote = "Prioritize slow, deliberate resistance—your bones and muscles thrive on steady progressive tension.",
                exercises = listOf(
                    ex(
                        "w45_squat", "Bone-Loading Tempo Squat", AnimationType.SQUAT,
                        listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES), EquipmentType.NONE,
                        3, "12 reps", false, 45, 50, 15,
                        "3s LOWER • PAUSE • DRIVE", "Inhale down, exhale engaging pelvic floor & glutes",
                        listOf("Heels grounded firmly", "Chest tall, shoulders soft", "Steady squeeze rising tall"),
                        "Women's Strength and Bone Vitality starts with Bone-Loading Tempo Squats.",
                        "Controlled lowering builds resilient knees and hips.",
                        "Tap lightly to a sturdy chair for added confidence."
                    ),
                    ex(
                        "w45_bridge", "Pelvic-Smart Glute Bridge", AnimationType.GLUTE_BRIDGE,
                        listOf(MuscleGroup.GLUTES, MuscleGroup.CORE, MuscleGroup.HAMSTRINGS), EquipmentType.MAT,
                        3, "14 reps", false, 40, 40, 14,
                        "EXHALE • LIFT • HOLD", "Exhale lifting and softly bracing core",
                        listOf("Drive gently through heels", "Pause 2 seconds at top", "Roll spine softly down"),
                        "Pelvic-Smart Glute Bridges to support hips, glutes, and lower-back harmony.",
                        "Exhale gently as you lift—smooth and powerful.",
                        "Keep feet slightly closer if hamstrings feel tight."
                    ),
                    ex(
                        "w45_pushup", "Incline Strength Push-Up", AnimationType.PUSH_UP,
                        listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.ARMS), EquipmentType.MAT,
                        3, "10 reps", false, 40, 50, 14,
                        "LOWER • BRACE • PRESS", "Inhale down, exhale pressing strong",
                        listOf("Hands directly below shoulders", "Angle elbows comfortably back", "Keep neck aligned with spine"),
                        "Strength Push-Ups build upper-body bone loading and arm tone.",
                        "Use knees or a sturdy bench whenever you like.",
                        "Perform wall push-ups for gentle wrist & shoulder load."
                    ),
                    ex(
                        "w45_lunge", "Balance Reverse Lunge", AnimationType.LUNGE,
                        listOf(MuscleGroup.GLUTES, MuscleGroup.QUADS), EquipmentType.NONE,
                        2, "10 each leg", false, 45, 50, 15,
                        "STEP • BALANCE • RISE", "Inhale stepping back, exhale up",
                        listOf("Focus eyes on a steady spot ahead", "Keep hips square and torso upright", "Step lightly with control"),
                        "Balance Reverse Lunges sharpen stability and single-leg strength.",
                        "Touch a wall lightly anytime to keep crisp balance.",
                        "Perform shallow split-stance squats instead."
                    ),
                    ex(
                        "w45_stretch", "Restorative Spine & Hip Stretch", AnimationType.STRETCH,
                        listOf(MuscleGroup.MOBILITY, MuscleGroup.BACK), EquipmentType.MAT,
                        2, "50 sec", true, 50, 20, 8,
                        "INHALE • OPEN • SOFTEN", "Deep calm breaths into ribcage",
                        listOf("Move smoothly without bouncing", "Open shoulders wide", "Unwind neck and lower back"),
                        "Finish with a Restorative Spine and Hip Stretch. Feel calm and strong.",
                        "Let your shoulders melt away from your ears.",
                        "Pause wherever feels most relieving today."
                    )
                )
            )
        ),
        DemographicPlan(
            id = "plan_women_60_plus",
            track = PlanTrack.WOMEN,
            ageGroup = AgeGroup.AGE_60_PLUS,
            title = "Women's Bone Health & Vitality 60+",
            tagline = "Gentle strength, joyful balance, posture & joint comfort",
            weeklySplit = "3 days Gentle Strength + Daily Walks & Mobility",
            recommendedDaysPerWeek = 3,
            recommendedMinutes = 18,
            restGuidance = "60–90s rest • Pain-free range with steady upright balance",
            nutritionTip = "Focus on calcium, Vitamin D, protein at every meal & steady daily hydration.",
            trainingFocusSummary = "Safe bone-supporting resistance, posture confidence, fall-prevention balance & ease of movement.",
            keyFocusAreas = listOf("Bone Health", "Balance", "Joint Ease"),
            recommendedGoal = FitnessGoal.MAINTAIN,
            recommendedPersona = DietPersona.SENIOR_VITALITY,
            recommendedEquipment = EquipmentMode.NO_EQUIPMENT,
            workoutPlan = WorkoutPlan(
                id = "ga_women_60_plus",
                title = "Women 60+ • Bone & Vitality",
                subtitle = "Low-impact strength, balance & gentle mobility",
                dayIndex = null,
                equipmentMode = EquipmentMode.NO_EQUIPMENT,
                focus = WorkoutFocus.CORE_MOBILITY,
                difficulty = Difficulty.BEGINNER,
                estimatedMinutes = 18,
                estimatedCalories = 125,
                requiredEquipment = listOf(EquipmentType.MAT),
                targetMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES, MuscleGroup.MOBILITY, MuscleGroup.CORE),
                coachNote = "Keep a sturdy chair or wall nearby for balance whenever helpful. Steady consistency builds lifelong strength.",
                exercises = listOf(
                    ex(
                        "w60_stretch", "Gentle Posture Wake-Up", AnimationType.STRETCH,
                        listOf(MuscleGroup.MOBILITY, MuscleGroup.BACK), EquipmentType.NONE,
                        2, "45 sec", true, 45, 25, 7,
                        "TALL • BREATHE • OPEN", "Slow nasal inhale, gentle exhale",
                        listOf("Lift chest and relax shoulders", "Soft bend in knees", "Smooth comfortable circles"),
                        "Women's Bone Health and Vitality starts with a Gentle Posture Wake-Up.",
                        "Deep smooth breaths fuel your movement.",
                        "Perform seated on a firm chair if more comfortable."
                    ),
                    ex(
                        "w60_squat", "Supported Chair Squat", AnimationType.SQUAT,
                        listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES), EquipmentType.NONE,
                        2, "10 reps", false, 45, 60, 12,
                        "SLOW • TAP • STAND", "Exhale calmly as you rise",
                        listOf("Feet steady hip-width apart", "Lightly brush chair seat", "Push evenly through both heels"),
                        "Supported Chair Squats strengthen legs and hips for effortless daily movement.",
                        "Tall chest, calm smooth rhythm.",
                        "Use armrests lightly while standing up."
                    ),
                    ex(
                        "w60_bridge", "Gentle Glute Bridge", AnimationType.GLUTE_BRIDGE,
                        listOf(MuscleGroup.GLUTES, MuscleGroup.CORE), EquipmentType.MAT,
                        2, "10 reps", false, 40, 50, 10,
                        "LIFT • HOLD • LOWER", "Exhale gently lifting hips",
                        listOf("Keep knees hip-width apart", "Lift smoothly to comfort", "Lower slowly with control"),
                        "Gentle Glute Bridges build hip strength and lower-back stability.",
                        "Steady breathing, no tension in your neck.",
                        "Use a smaller hip lift range anytime."
                    ),
                    ex(
                        "w60_pushup", "Wall / Knee Push-Up", AnimationType.PUSH_UP,
                        listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS), EquipmentType.MAT,
                        2, "8 reps", false, 35, 60, 11,
                        "GENTLE • PAUSE • PRESS", "Exhale pressing away",
                        listOf("Place hands softly at chest height", "Keep torso straight and steady", "Pause calmly at each end"),
                        "Wall or Knee Push-Ups keep arms, wrists, and upper posture strong.",
                        "Smooth steady motion—every rep counts!",
                        "Stand closer to the wall for lighter resistance."
                    ),
                    ex(
                        "w60_cooldown", "Calm Mobility Finish", AnimationType.STRETCH,
                        listOf(MuscleGroup.MOBILITY, MuscleGroup.FULL_BODY), EquipmentType.MAT,
                        2, "50 sec", true, 50, 20, 7,
                        "LENGTHEN • RELAX • GLOW", "Long relaxing exhale",
                        listOf("Unwind shoulders and neck", "Keep breathing deep and unhurried", "Have a glass of water right after"),
                        "Finish with a Calm Mobility Stretch. Wonderful work taking care of your vitality!",
                        "Feel how open and light your posture is now.",
                        "Hold gently at any comfortable position."
                    )
                )
            )
        )
    )

    val allPlans: List<DemographicPlan> = menPlans + womenPlans

    fun plansForTrack(track: PlanTrack): List<DemographicPlan> = when (track) {
        PlanTrack.MEN -> menPlans
        PlanTrack.WOMEN -> womenPlans
    }

    fun planFor(track: PlanTrack, ageGroup: AgeGroup): DemographicPlan {
        return plansForTrack(track).firstOrNull { it.ageGroup == ageGroup } ?: menPlans.first()
    }

    fun planForProfile(sex: BiologicalSex, age: Int): DemographicPlan {
        val track = PlanTrack.fromSex(sex)
        val group = AgeGroup.fromAge(age)
        return planFor(track, group)
    }
}
