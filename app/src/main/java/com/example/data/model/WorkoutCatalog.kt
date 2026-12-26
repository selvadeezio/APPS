package com.example.data.model

object WorkoutCatalog {

    val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val dayFullNames = listOf(
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    )

    // -------------------- SHARED EXERCISE LIBRARY --------------------

    private val exBodyweightSquat = Exercise(
        id = "bw_squat",
        name = "Bodyweight Squat",
        animationType = AnimationType.SQUAT,
        primaryMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES),
        equipment = EquipmentType.NONE,
        sets = 3,
        repsOrSeconds = "15 reps",
        isTimed = false,
        durationSeconds = 40,
        restSeconds = 30,
        caloriesPerSet = 16,
        tempoLabel = "LOWER • PAUSE • DRIVE",
        breathingCue = "Inhale lowering down, exhale pushing up",
        formCues = listOf(
            "Feet shoulder-width apart, toes turned slightly out",
            "Keep your chest proud and spine neutral",
            "Track knees smoothly over your middle toes",
            "Drive through the full foot and squeeze glutes at the top"
        ),
        voiceIntro = "Next up: Bodyweight Squats. Stand tall, brace your core, and sit back as if into a chair.",
        voiceTip = "Keep your heels planted firmly and drive your knees outward as you rise.",
        modification = "Use a chair behind you to tap your hips for controlled depth."
    )

    private val exGobletSquat = Exercise(
        id = "goblet_squat",
        name = "Goblet Squat",
        animationType = AnimationType.SQUAT,
        primaryMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES, MuscleGroup.CORE),
        equipment = EquipmentType.KETTLEBELL,
        sets = 3,
        repsOrSeconds = "12 reps",
        isTimed = false,
        durationSeconds = 45,
        restSeconds = 45,
        caloriesPerSet = 22,
        tempoLabel = "3s LOWER • 1s HOLD • DRIVE",
        breathingCue = "Brace and inhale down, exhale hard on ascent",
        formCues = listOf(
            "Hold the kettlebell or dumbbell tight at chest height",
            "Keep elbows tucked just inside your knees at the bottom",
            "Maintain a tall upright torso throughout the rep",
            "Stand up explosively without locking knees"
        ),
        voiceIntro = "Goblet Squats. Hold your weight tight to your chest, elbows tucked in. Let's move with control.",
        voiceTip = "Squeeze your upper back so the weight stays pinned to your chest.",
        modification = "Reduce weight or switch to bodyweight squats for your final set."
    )

    private val exPushUp = Exercise(
        id = "bw_pushup",
        name = "Classic Push-Up",
        animationType = AnimationType.PUSH_UP,
        primaryMuscles = listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.ARMS),
        equipment = EquipmentType.MAT,
        sets = 3,
        repsOrSeconds = "12 reps",
        isTimed = false,
        durationSeconds = 35,
        restSeconds = 30,
        caloriesPerSet = 15,
        tempoLabel = "LOWER • TOUCH • PRESS",
        breathingCue = "Inhale as chest lowers, exhale as you press up",
        formCues = listOf(
            "Hands stacked directly beneath shoulders, fingers spread",
            "Form one straight line from head through heels",
            "Elbows angle back around 45 degrees from ribs",
            "Press the floor away until arms are cleanly extended"
        ),
        voiceIntro = "Classic Push-Ups. Lock in a strong plank line from crown to heel. Lower your chest smoothly.",
        voiceTip = "Squeeze your glutes so your lower back stays flat and strong.",
        modification = "Drop knees gently to the mat or elevate hands on a sturdy bench."
    )

    private val exDumbbellPushUp = Exercise(
        id = "db_press_pushup",
        name = "Weighted Chest Press",
        animationType = AnimationType.PUSH_UP,
        primaryMuscles = listOf(MuscleGroup.CHEST, MuscleGroup.ARMS, MuscleGroup.SHOULDERS),
        equipment = EquipmentType.DUMBBELLS,
        sets = 3,
        repsOrSeconds = "12 reps",
        isTimed = false,
        durationSeconds = 45,
        restSeconds = 45,
        caloriesPerSet = 20,
        tempoLabel = "CONTROL • PAUSE • PRESS",
        breathingCue = "Inhale lowering elbows, exhale pressing tall",
        formCues = listOf(
            "Grip dumbbells with wrists neutral and strong",
            "Lower smoothly until elbows hover just past the torso",
            "Drive weights upward cleanly without slamming together",
            "Keep shoulder blades pinned down and back"
        ),
        voiceIntro = "Weighted Chest Press using dumbbells. Keep your shoulders anchored and wrists stacked.",
        voiceTip = "Control the descent for a full two seconds to maximize chest tension.",
        modification = "Use a lighter pair of dumbbells or perform floor press."
    )

    private val exReverseLunge = Exercise(
        id = "bw_lunge",
        name = "Alternating Reverse Lunge",
        animationType = AnimationType.LUNGE,
        primaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS),
        equipment = EquipmentType.NONE,
        sets = 3,
        repsOrSeconds = "12 each leg",
        isTimed = false,
        durationSeconds = 45,
        restSeconds = 30,
        caloriesPerSet = 18,
        tempoLabel = "STEP BACK • DROP • DRIVE",
        breathingCue = "Inhale stepping back, exhale pushing to stand",
        formCues = listOf(
            "Step straight back on the ball of your rear foot",
            "Lower back knee gently toward the floor at 90 degrees",
            "Keep front heel firmly grounded and torso tall",
            "Pull back to standing through the front glute"
        ),
        voiceIntro = "Alternating Reverse Lunges. Step back softly, kiss the back knee toward the mat, and power up.",
        voiceTip = "Keep your front knee aligned right above your ankle.",
        modification = "Hold onto a wall or doorway lightly for extra balance."
    )

    private val exDumbbellLunge = Exercise(
        id = "db_lunge",
        name = "Dumbbell Reverse Lunge",
        animationType = AnimationType.LUNGE,
        primaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS),
        equipment = EquipmentType.DUMBBELLS,
        sets = 3,
        repsOrSeconds = "10 each leg",
        isTimed = false,
        durationSeconds = 50,
        restSeconds = 45,
        caloriesPerSet = 24,
        tempoLabel = "STEP • HOLD • DRIVE",
        breathingCue = "Inhale down, exhale through the front heel",
        formCues = listOf(
            "Hold dumbbells solidly at your sides, shoulders relaxed",
            "Take a controlled stride backward keeping hips square",
            "Avoid leaning sharply forward as you fatigue",
            "Alternate legs with rhythmic stability"
        ),
        voiceIntro = "Dumbbell Reverse Lunges. Shoulders back, weights hanging strong at your sides.",
        voiceTip = "Think tall spine and drive explosively through your front foot.",
        modification = "Rack one dumbbell at chest height or go unweighted."
    )

    private val exForearmPlank = Exercise(
        id = "forearm_plank",
        name = "Forearm Plank Hold",
        animationType = AnimationType.PLANK,
        primaryMuscles = listOf(MuscleGroup.CORE, MuscleGroup.SHOULDERS),
        equipment = EquipmentType.MAT,
        sets = 3,
        repsOrSeconds = "40 sec",
        isTimed = true,
        durationSeconds = 40,
        restSeconds = 25,
        caloriesPerSet = 12,
        tempoLabel = "BRACE • BREATHE • HOLD",
        breathingCue = "Slow, steady nasal inhales and crisp exhales",
        formCues = listOf(
            "Elbows stacked directly underneath your shoulders",
            "Gaze slightly ahead of your hands for a neutral neck",
            "Pull ribs gently toward hips to engage deep abs",
            "Squeeze quads and glutes to keep hips level"
        ),
        voiceIntro = "Forearm Plank Hold. Elbows under shoulders, ribs tucked, breathe steadily for 40 seconds.",
        voiceTip = "Halfway! Keep your hips from sagging and push the floor away with your forearms.",
        modification = "Hold on your knees while keeping torso rigid and straight."
    )

    private val exJumpingJacks = Exercise(
        id = "jumping_jacks",
        name = "Power Jumping Jacks",
        animationType = AnimationType.JUMPING_JACK,
        primaryMuscles = listOf(MuscleGroup.FULL_BODY, MuscleGroup.CALVES),
        equipment = EquipmentType.NONE,
        sets = 3,
        repsOrSeconds = "40 sec",
        isTimed = true,
        durationSeconds = 40,
        restSeconds = 20,
        caloriesPerSet = 22,
        tempoLabel = "FAST • LIGHT • RHYTHM",
        breathingCue = "Exhale rhythmically every two jumps",
        formCues = listOf(
            "Land softly on the balls of your feet",
            "Sweep arms overhead into a crisp wide arc",
            "Keep core lightly engaged and neck relaxed",
            "Maintain a steady upbeat cardio cadence"
        ),
        voiceIntro = "Power Jumping Jacks for 40 seconds. Light on your feet, arms all the way overhead!",
        voiceTip = "Stay bouncy and smooth—great pace!",
        modification = "Step one foot out at a time for zero-impact cardio."
    )

    private val exJumpRope = Exercise(
        id = "jump_rope",
        name = "Speed Jump Rope",
        animationType = AnimationType.JUMPING_JACK,
        primaryMuscles = listOf(MuscleGroup.CALVES, MuscleGroup.FULL_BODY),
        equipment = EquipmentType.JUMP_ROPE,
        sets = 3,
        repsOrSeconds = "45 sec",
        isTimed = true,
        durationSeconds = 45,
        restSeconds = 25,
        caloriesPerSet = 28,
        tempoLabel = "WRISTS • BOUNCE • PACE",
        breathingCue = "Relaxed rhythmic breathing through the nose",
        formCues = listOf(
            "Turn the rope from your wrists, not your shoulders",
            "Keep elbows close to your ribcage",
            "Jump only 1 to 2 inches off the ground",
            "Keep knees soft on every landing"
        ),
        voiceIntro = "Speed Jump Rope for 45 seconds. Small quick hops and fast wrists!",
        voiceTip = "Keep shoulders relaxed and stare straight ahead.",
        modification = "Simulate turning the rope without jumping high."
    )

    private val exRomanianDeadlift = Exercise(
        id = "db_rdl",
        name = "Dumbbell Romanian Deadlift",
        animationType = AnimationType.DEADLIFT,
        primaryMuscles = listOf(MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.BACK),
        equipment = EquipmentType.DUMBBELLS,
        sets = 3,
        repsOrSeconds = "12 reps",
        isTimed = false,
        durationSeconds = 45,
        restSeconds = 45,
        caloriesPerSet = 22,
        tempoLabel = "HINGE • STRETCH • SNAP",
        breathingCue = "Inhale hinging back, exhale locking hips forward",
        formCues = listOf(
            "Soft bend in knees, push hips straight backward",
            "Slide dumbbells close down the front of your thighs",
            "Stop as soon as hamstrings feel a deep crisp stretch",
            "Drive hips forward and squeeze glutes at the top"
        ),
        voiceIntro = "Dumbbell Romanian Deadlifts. Keep the weights glued to your legs and hinge straight back.",
        voiceTip = "Neutral flat back—imagine closing a car door behind you with your hips.",
        modification = "Use lighter dumbbells or practice the hip hinge with hands on hips."
    )

    private val exGoodMorning = Exercise(
        id = "bw_good_morning",
        name = "Bodyweight Hip Hinge",
        animationType = AnimationType.DEADLIFT,
        primaryMuscles = listOf(MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.BACK),
        equipment = EquipmentType.NONE,
        sets = 3,
        repsOrSeconds = "15 reps",
        isTimed = false,
        durationSeconds = 40,
        restSeconds = 25,
        caloriesPerSet = 14,
        tempoLabel = "HINGE • PAUSE • SQUEEZE",
        breathingCue = "Inhale hinging forward, exhale rising tall",
        formCues = listOf(
            "Place fingertips lightly behind ears, elbows wide",
            "Unlock knees slightly and push hips far back",
            "Feel the stretch load into your hamstrings",
            "Snap upright with a firm glute squeeze"
        ),
        voiceIntro = "Bodyweight Hip Hinges. Hands light behind your head, lengthen your spine and hinge back.",
        voiceTip = "Keep your chin gently tucked so your neck stays aligned with your back.",
        modification = "Cross arms over your chest if shoulders feel tight."
    )

    private val exShoulderPress = Exercise(
        id = "db_shoulder_press",
        name = "Overhead Dumbbell Press",
        animationType = AnimationType.SHOULDER_PRESS,
        primaryMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.ARMS, MuscleGroup.CORE),
        equipment = EquipmentType.DUMBBELLS,
        sets = 3,
        repsOrSeconds = "12 reps",
        isTimed = false,
        durationSeconds = 40,
        restSeconds = 40,
        caloriesPerSet = 19,
        tempoLabel = "DRIVE • LOCK • CONTROL",
        breathingCue = "Exhale pressing overhead, inhale lowering down",
        formCues = listOf(
            "Start weights at ear level, palms forward",
            "Brace abs and squeeze glutes to avoid arching",
            "Press smoothly overhead until biceps frame ears",
            "Lower under control back to starting angle"
        ),
        voiceIntro = "Overhead Dumbbell Press. Brace your core tight so all power drives straight overhead.",
        voiceTip = "Keep ribs tucked down—don't flare your lower back.",
        modification = "Press seated on a bench or alternate one arm at a time."
    )

    private val exPikePushUp = Exercise(
        id = "bw_pike_press",
        name = "Pike Shoulder Push-Up",
        animationType = AnimationType.SHOULDER_PRESS,
        primaryMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.ARMS),
        equipment = EquipmentType.MAT,
        sets = 3,
        repsOrSeconds = "10 reps",
        isTimed = false,
        durationSeconds = 35,
        restSeconds = 35,
        caloriesPerSet = 17,
        tempoLabel = "DIP • HOLD • PUSH",
        breathingCue = "Inhale lowering crown toward mat, exhale pushing away",
        formCues = listOf(
            "Lift hips high into an inverted V shape",
            "Bend elbows slightly back and lower forehead diagonally",
            "Press strongly back up to full arm extension",
            "Keep gaze back toward your knees"
        ),
        voiceIntro = "Pike Shoulder Push-Ups. Lift those hips high and target the front shoulders.",
        voiceTip = "Form a triangle between your hands and head at the bottom.",
        modification = "Shorten range of motion or bend knees slightly."
    )

    private val exBentOverRow = Exercise(
        id = "db_bent_row",
        name = "Bent-Over Dumbbell Row",
        animationType = AnimationType.ROW,
        primaryMuscles = listOf(MuscleGroup.BACK, MuscleGroup.ARMS),
        equipment = EquipmentType.DUMBBELLS,
        sets = 3,
        repsOrSeconds = "12 reps",
        isTimed = false,
        durationSeconds = 45,
        restSeconds = 40,
        caloriesPerSet = 21,
        tempoLabel = "PULL • SQUEEZE • LOWER",
        breathingCue = "Exhale pulling elbows to hips, inhale lowering",
        formCues = listOf(
            "Hinge torso forward to roughly 45 degrees",
            "Pull elbows back smoothly toward your hip pockets",
            "Pause and squeeze shoulder blades together hard",
            "Lower dumbbells with zero momentum"
        ),
        voiceIntro = "Bent-Over Dumbbell Rows. Flat strong back, pull those elbows straight toward your hips.",
        voiceTip = "Pause for one full beat at the top to wake up your upper back.",
        modification = "Perform single-arm supported rows resting one hand on a bench."
    )

    private val exBandRow = Exercise(
        id = "band_row",
        name = "Resistance Band Row",
        animationType = AnimationType.ROW,
        primaryMuscles = listOf(MuscleGroup.BACK, MuscleGroup.SHOULDERS),
        equipment = EquipmentType.RESISTANCE_BAND,
        sets = 3,
        repsOrSeconds = "15 reps",
        isTimed = false,
        durationSeconds = 40,
        restSeconds = 30,
        caloriesPerSet = 16,
        tempoLabel = "DRIVE • HOLD • RELEASE",
        breathingCue = "Exhale pulling back, inhale extending forward",
        formCues = listOf(
            "Keep chest proud and shoulders away from ears",
            "Draw band handles back beside your ribs",
            "Squeeze mid-back muscles firmly for 1 second",
            "Control the return tension slowly"
        ),
        voiceIntro = "Resistance Band Rows. Keep your chest tall and squeeze right between your shoulder blades.",
        voiceTip = "Don't let the band snap you back forward—own every inch.",
        modification = "Stand closer to the anchor or lighten band tension."
    )

    private val exSupermanRow = Exercise(
        id = "bw_superman",
        name = "Superman Back Pull",
        animationType = AnimationType.ROW,
        primaryMuscles = listOf(MuscleGroup.BACK, MuscleGroup.GLUTES),
        equipment = EquipmentType.MAT,
        sets = 3,
        repsOrSeconds = "14 reps",
        isTimed = false,
        durationSeconds = 40,
        restSeconds = 25,
        caloriesPerSet = 13,
        tempoLabel = "LIFT • PULL • LOWER",
        breathingCue = "Exhale lifting and squeezing, inhale lowering",
        formCues = listOf(
            "Lie face down with arms extended long overhead",
            "Gently lift chest, arms, and thighs off the mat",
            "Pull elbows back into a W shape squeezing upper back",
            "Extend long again before softly lowering down"
        ),
        voiceIntro = "Superman Back Pulls. Zero equipment needed to sculpt strong posture muscles.",
        voiceTip = "Keep your gaze softly down toward the mat to protect your neck.",
        modification = "Keep toes lightly grounded and lift only the upper chest."
    )

    private val exBicepCurl = Exercise(
        id = "db_curl",
        name = "Dumbbell Bicep Curl",
        animationType = AnimationType.BICEP_CURL,
        primaryMuscles = listOf(MuscleGroup.ARMS),
        equipment = EquipmentType.DUMBBELLS,
        sets = 3,
        repsOrSeconds = "12 reps",
        isTimed = false,
        durationSeconds = 35,
        restSeconds = 30,
        caloriesPerSet = 15,
        tempoLabel = "CURL • SQUEEZE • LOWER",
        breathingCue = "Exhale curling up, inhale controlling down",
        formCues = listOf(
            "Pin elbows firmly next to your ribcage",
            "Rotate palms upward and curl smoothly to shoulders",
            "Avoid swinging hips or leaning backward",
            "Take 2 full seconds lowering to full extension"
        ),
        voiceIntro = "Dumbbell Bicep Curls. Glue those elbows to your sides and curl with zero swing.",
        voiceTip = "Slow negatives build crisp arm definition faster than speed.",
        modification = "Alternate left and right arms to reduce lower-back fatigue."
    )

    private val exGluteBridge = Exercise(
        id = "glute_bridge",
        name = "Power Glute Bridge",
        animationType = AnimationType.GLUTE_BRIDGE,
        primaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS, MuscleGroup.CORE),
        equipment = EquipmentType.MAT,
        sets = 3,
        repsOrSeconds = "16 reps",
        isTimed = false,
        durationSeconds = 40,
        restSeconds = 25,
        caloriesPerSet = 14,
        tempoLabel = "DRIVE • HOLD • LOWER",
        breathingCue = "Exhale thrusting hips up, inhale lowering down",
        formCues = listOf(
            "Lie back with knees bent and heels close to glutes",
            "Drive through heels to lift hips until knees-to-shoulders align",
            "Hold peak squeeze for a crisp 1 second",
            "Lower smoothly without losing core tension"
        ),
        voiceIntro = "Power Glute Bridges. Drive straight through your heels and squeeze glutes firmly at the top.",
        voiceTip = "Keep ribs stacked over hips—don't over-arch your lower back.",
        modification = "Pause 3 seconds at the top of each rep for extra burn."
    )

    private val exBurpee = Exercise(
        id = "burpee",
        name = "Athletic Burpee",
        animationType = AnimationType.BURPEE,
        primaryMuscles = listOf(MuscleGroup.FULL_BODY, MuscleGroup.CHEST, MuscleGroup.QUADS),
        equipment = EquipmentType.NONE,
        sets = 3,
        repsOrSeconds = "35 sec",
        isTimed = true,
        durationSeconds = 35,
        restSeconds = 35,
        caloriesPerSet = 28,
        tempoLabel = "DROP • SNAP • EXPLODE",
        breathingCue = "Exhale popping up, steady breath on the drop",
        formCues = listOf(
            "Plant palms firmly under shoulders, jump back into plank",
            "Keep midline tight through the drop",
            "Snap feet forward softly outside your hands",
            "Explode vertically into a light overhead clap"
        ),
        voiceIntro = "Athletic Burpees! Give me 35 crisp seconds of full-body power.",
        voiceTip = "Smooth rhythm beats frantic speed—keep breathing!",
        modification = "Step feet back and forward smoothly and skip the final jump."
    )

    private val exBicycleCrunch = Exercise(
        id = "bicycle_crunch",
        name = "Core Bicycle Crunch",
        animationType = AnimationType.CRUNCH,
        primaryMuscles = listOf(MuscleGroup.CORE),
        equipment = EquipmentType.MAT,
        sets = 3,
        repsOrSeconds = "40 sec",
        isTimed = true,
        durationSeconds = 40,
        restSeconds = 25,
        caloriesPerSet = 14,
        tempoLabel = "TWIST • EXTEND • FLOW",
        breathingCue = "Exhale on every cross-body shoulder twist",
        formCues = listOf(
            "Press lower back firmly into the yoga mat",
            "Bring opposite shoulder—not just elbow—toward knee",
            "Extend the opposite leg long at 45 degrees",
            "Keep fingertips light behind ears with zero neck pull"
        ),
        voiceIntro = "Core Bicycle Crunches for 40 seconds. Rotate from your ribcage and lengthen the kicking leg.",
        voiceTip = "Slow it down slightly to feel every oblique contraction.",
        modification = "Keep heels slightly higher to protect the lower back."
    )

    private val exPullUp = Exercise(
        id = "pull_up",
        name = "Strict Pull-Up / Chin-Up",
        animationType = AnimationType.PULL_UP,
        primaryMuscles = listOf(MuscleGroup.BACK, MuscleGroup.ARMS),
        equipment = EquipmentType.PULL_UP_BAR,
        sets = 3,
        repsOrSeconds = "8 reps",
        isTimed = false,
        durationSeconds = 40,
        restSeconds = 50,
        caloriesPerSet = 24,
        tempoLabel = "PULL • CLEAR • LOWER",
        breathingCue = "Exhale pulling chin above bar, inhale lowering",
        formCues = listOf(
            "Start in an active dead hang with shoulders packed down",
            "Drive elbows downward toward your pockets",
            "Clear chin cleanly above the bar",
            "Control the descent smoothly all the way down"
        ),
        voiceIntro = "Strict Pull-Ups. Engage your lats first, pull your chest tall toward the bar.",
        voiceTip = "Avoid kipping or swinging your legs—pure crisp control.",
        modification = "Loop a heavy resistance band around the bar for knee assistance."
    )

    private val exMobilityStretch = Exercise(
        id = "mobility_stretch",
        name = "Full-Body Recovery Flow",
        animationType = AnimationType.STRETCH,
        primaryMuscles = listOf(MuscleGroup.MOBILITY, MuscleGroup.BACK, MuscleGroup.HAMSTRINGS),
        equipment = EquipmentType.MAT,
        sets = 2,
        repsOrSeconds = "45 sec",
        isTimed = true,
        durationSeconds = 45,
        restSeconds = 15,
        caloriesPerSet = 8,
        tempoLabel = "LENGTHEN • EXHALE • RELEASE",
        breathingCue = "Deep 4-second inhale, long 6-second exhale",
        formCues = listOf(
            "Move smoothly without bouncing into any stretch",
            "Relax jaw, shoulders, and brow completely",
            "Breathe deeply into tight hip flexors and shoulders",
            "Hold end range with calm steady awareness"
        ),
        voiceIntro = "Full-Body Recovery Flow. Slow everything down and reward your muscles with deep breathing.",
        voiceTip = "Let your exhale soften every tight joint a little further.",
        modification = "Keep a gentle bend in your knees for comfort."
    )

    // -------------------- 7-DAY DAILY SPLIT (NO EQUIPMENT) --------------------

    private val dailyNoEquipment = listOf(
        WorkoutPlan(
            id = "daily_mon_bw",
            title = "Full-Body Ignition",
            subtitle = "Strength & metabolic kickoff",
            dayIndex = 0,
            equipmentMode = EquipmentMode.NO_EQUIPMENT,
            focus = WorkoutFocus.FULL_BODY,
            difficulty = Difficulty.BEGINNER,
            estimatedMinutes = 18,
            estimatedCalories = 185,
            requiredEquipment = listOf(EquipmentType.MAT),
            targetMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.CHEST, MuscleGroup.CORE, MuscleGroup.GLUTES),
            coachNote = "Start the week strong with clean tempo and crisp posture. Zero gear required.",
            exercises = listOf(exJumpingJacks, exBodyweightSquat, exPushUp, exReverseLunge, exForearmPlank)
        ),
        WorkoutPlan(
            id = "daily_tue_bw",
            title = "Sweat & Burn HIIT",
            subtitle = "High-energy bodyweight conditioning",
            dayIndex = 1,
            equipmentMode = EquipmentMode.NO_EQUIPMENT,
            focus = WorkoutFocus.FAT_BURN,
            difficulty = Difficulty.INTERMEDIATE,
            estimatedMinutes = 20,
            estimatedCalories = 240,
            requiredEquipment = listOf(EquipmentType.NONE),
            targetMuscles = listOf(MuscleGroup.FULL_BODY, MuscleGroup.CALVES, MuscleGroup.CORE),
            coachNote = "Short rests keep your heart rate elevated for maximal calorie afterburn.",
            exercises = listOf(exJumpingJacks, exBurpee, exBodyweightSquat, exBicycleCrunch, exForearmPlank)
        ),
        WorkoutPlan(
            id = "daily_wed_bw",
            title = "Core & Posture Reset",
            subtitle = "Deep midline stability + spine care",
            dayIndex = 2,
            equipmentMode = EquipmentMode.NO_EQUIPMENT,
            focus = WorkoutFocus.CORE_MOBILITY,
            difficulty = Difficulty.BEGINNER,
            estimatedMinutes = 16,
            estimatedCalories = 135,
            requiredEquipment = listOf(EquipmentType.MAT),
            targetMuscles = listOf(MuscleGroup.CORE, MuscleGroup.BACK, MuscleGroup.MOBILITY),
            coachNote = "Slow intentional reps build a rock-solid core and relieve desk-posture stiffness.",
            exercises = listOf(exSupermanRow, exGluteBridge, exBicycleCrunch, exForearmPlank, exMobilityStretch)
        ),
        WorkoutPlan(
            id = "daily_thu_bw",
            title = "Lower-Body Power",
            subtitle = "Sculpt glutes, quads & hamstrings",
            dayIndex = 3,
            equipmentMode = EquipmentMode.NO_EQUIPMENT,
            focus = WorkoutFocus.LOWER_BODY,
            difficulty = Difficulty.INTERMEDIATE,
            estimatedMinutes = 19,
            estimatedCalories = 205,
            requiredEquipment = listOf(EquipmentType.MAT),
            targetMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS),
            coachNote = "Pause for one beat at the bottom of every squat and lunge for serious muscle tone.",
            exercises = listOf(exBodyweightSquat, exReverseLunge, exGoodMorning, exGluteBridge, exJumpingJacks)
        ),
        WorkoutPlan(
            id = "daily_fri_bw",
            title = "Upper Body Sculpt",
            subtitle = "Chest, shoulders & back without weights",
            dayIndex = 4,
            equipmentMode = EquipmentMode.NO_EQUIPMENT,
            focus = WorkoutFocus.UPPER_BODY,
            difficulty = Difficulty.INTERMEDIATE,
            estimatedMinutes = 18,
            estimatedCalories = 175,
            requiredEquipment = listOf(EquipmentType.MAT),
            targetMuscles = listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.BACK, MuscleGroup.ARMS),
            coachNote = "Slow lowering phases turn your own bodyweight into serious resistance.",
            exercises = listOf(exPushUp, exPikePushUp, exSupermanRow, exForearmPlank, exMobilityStretch)
        ),
        WorkoutPlan(
            id = "daily_sat_bw",
            title = "Weekend Cardio Shred",
            subtitle = "Athletic fat-loss finisher",
            dayIndex = 5,
            equipmentMode = EquipmentMode.NO_EQUIPMENT,
            focus = WorkoutFocus.FAT_BURN,
            difficulty = Difficulty.ADVANCED,
            estimatedMinutes = 22,
            estimatedCalories = 270,
            requiredEquipment = listOf(EquipmentType.NONE),
            targetMuscles = listOf(MuscleGroup.FULL_BODY, MuscleGroup.CORE, MuscleGroup.QUADS),
            coachNote = "Push cleanly through the timed intervals and earn your recovery day!",
            exercises = listOf(exJumpingJacks, exBurpee, exReverseLunge, exPushUp, exBicycleCrunch)
        ),
        WorkoutPlan(
            id = "daily_sun_bw",
            title = "Sunday Mobility & Flow",
            subtitle = "Active recovery & joint freedom",
            dayIndex = 6,
            equipmentMode = EquipmentMode.NO_EQUIPMENT,
            focus = WorkoutFocus.CORE_MOBILITY,
            difficulty = Difficulty.BEGINNER,
            estimatedMinutes = 14,
            estimatedCalories = 95,
            requiredEquipment = listOf(EquipmentType.MAT),
            targetMuscles = listOf(MuscleGroup.MOBILITY, MuscleGroup.BACK, MuscleGroup.CORE),
            coachNote = "Today is about feeling lighter, looser, and ready for a stronger week ahead.",
            exercises = listOf(exMobilityStretch, exGoodMorning, exGluteBridge, exSupermanRow, exMobilityStretch)
        )
    )

    // -------------------- 7-DAY DAILY SPLIT (HOME WEIGHTS) --------------------

    private val dailyHomeWeights = listOf(
        WorkoutPlan(
            id = "daily_mon_home",
            title = "Strength Foundation",
            subtitle = "Dumbbell & kettlebell total body",
            dayIndex = 0,
            equipmentMode = EquipmentMode.HOME_WEIGHTS,
            focus = WorkoutFocus.STRENGTH,
            difficulty = Difficulty.INTERMEDIATE,
            estimatedMinutes = 24,
            estimatedCalories = 260,
            requiredEquipment = listOf(EquipmentType.DUMBBELLS, EquipmentType.KETTLEBELL, EquipmentType.MAT),
            targetMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.CORE),
            coachNote = "Pick a challenging weight where the last 2 reps feel firm with clean technique.",
            exercises = listOf(exGobletSquat, exDumbbellPushUp, exBentOverRow, exShoulderPress, exForearmPlank)
        ),
        WorkoutPlan(
            id = "daily_tue_home",
            title = "Metabolic Conditioning",
            subtitle = "Jump rope + weighted power flow",
            dayIndex = 1,
            equipmentMode = EquipmentMode.HOME_WEIGHTS,
            focus = WorkoutFocus.FAT_BURN,
            difficulty = Difficulty.INTERMEDIATE,
            estimatedMinutes = 22,
            estimatedCalories = 290,
            requiredEquipment = listOf(EquipmentType.JUMP_ROPE, EquipmentType.KETTLEBELL, EquipmentType.DUMBBELLS),
            targetMuscles = listOf(MuscleGroup.FULL_BODY, MuscleGroup.CALVES, MuscleGroup.GLUTES),
            coachNote = "Pair crisp jump-rope intervals with controlled compound lifts.",
            exercises = listOf(exJumpRope, exGobletSquat, exDumbbellLunge, exBentOverRow, exBicycleCrunch)
        ),
        WorkoutPlan(
            id = "daily_wed_home",
            title = "Band & Core Resilience",
            subtitle = "Low-impact tension + posture reset",
            dayIndex = 2,
            equipmentMode = EquipmentMode.HOME_WEIGHTS,
            focus = WorkoutFocus.CORE_MOBILITY,
            difficulty = Difficulty.BEGINNER,
            estimatedMinutes = 19,
            estimatedCalories = 165,
            requiredEquipment = listOf(EquipmentType.RESISTANCE_BAND, EquipmentType.MAT),
            targetMuscles = listOf(MuscleGroup.BACK, MuscleGroup.CORE, MuscleGroup.MOBILITY),
            coachNote = "Constant band tension builds bulletproof shoulders and upper back stability.",
            exercises = listOf(exBandRow, exGluteBridge, exBicycleCrunch, exForearmPlank, exMobilityStretch)
        ),
        WorkoutPlan(
            id = "daily_thu_home",
            title = "Weighted Lower Body",
            subtitle = "Posterior chain & quad strength",
            dayIndex = 3,
            equipmentMode = EquipmentMode.HOME_WEIGHTS,
            focus = WorkoutFocus.LOWER_BODY,
            difficulty = Difficulty.INTERMEDIATE,
            estimatedMinutes = 25,
            estimatedCalories = 275,
            requiredEquipment = listOf(EquipmentType.KETTLEBELL, EquipmentType.DUMBBELLS, EquipmentType.MAT),
            targetMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS, MuscleGroup.QUADS),
            coachNote = "Control the eccentric on RDLs to really ignite your hamstrings and glutes.",
            exercises = listOf(exGobletSquat, exRomanianDeadlift, exDumbbellLunge, exGluteBridge, exJumpRope)
        ),
        WorkoutPlan(
            id = "daily_fri_home",
            title = "Upper Push & Pull",
            subtitle = "Balanced arms, back & chest hypertrophy",
            dayIndex = 4,
            equipmentMode = EquipmentMode.HOME_WEIGHTS,
            focus = WorkoutFocus.UPPER_BODY,
            difficulty = Difficulty.ADVANCED,
            estimatedMinutes = 26,
            estimatedCalories = 255,
            requiredEquipment = listOf(EquipmentType.DUMBBELLS, EquipmentType.RESISTANCE_BAND),
            targetMuscles = listOf(MuscleGroup.BACK, MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.ARMS),
            coachNote = "Alternate pressing and pulling movements to save energy while maximizing pump.",
            exercises = listOf(exDumbbellPushUp, exBandRow, exShoulderPress, exBentOverRow, exBicepCurl)
        ),
        WorkoutPlan(
            id = "daily_sat_home",
            title = "Athletic HIIT Complex",
            subtitle = "Peak calorie burn with dumbbells",
            dayIndex = 5,
            equipmentMode = EquipmentMode.HOME_WEIGHTS,
            focus = WorkoutFocus.FAT_BURN,
            difficulty = Difficulty.ADVANCED,
            estimatedMinutes = 24,
            estimatedCalories = 320,
            requiredEquipment = listOf(EquipmentType.JUMP_ROPE, EquipmentType.DUMBBELLS, EquipmentType.KETTLEBELL),
            targetMuscles = listOf(MuscleGroup.FULL_BODY, MuscleGroup.SHOULDERS, MuscleGroup.QUADS),
            coachNote = "Keep rests tight and breathe steadily through the jump rope transitions.",
            exercises = listOf(exJumpRope, exGobletSquat, exShoulderPress, exRomanianDeadlift, exBurpee)
        ),
        WorkoutPlan(
            id = "daily_sun_home",
            title = "Band Recovery & Stretch",
            subtitle = "Restore range of motion & relax",
            dayIndex = 6,
            equipmentMode = EquipmentMode.HOME_WEIGHTS,
            focus = WorkoutFocus.CORE_MOBILITY,
            difficulty = Difficulty.BEGINNER,
            estimatedMinutes = 15,
            estimatedCalories = 105,
            requiredEquipment = listOf(EquipmentType.RESISTANCE_BAND, EquipmentType.MAT),
            targetMuscles = listOf(MuscleGroup.MOBILITY, MuscleGroup.BACK, MuscleGroup.SHOULDERS),
            coachNote = "Active blood flow speeds recovery so you start Monday stronger than ever.",
            exercises = listOf(exMobilityStretch, exBandRow, exGluteBridge, exMobilityStretch)
        )
    )

    // -------------------- FULL GYM EXERCISES --------------------

    private val exBarbellSquat = Exercise(
        id = "bb_squat",
        name = "Barbell Back Squat",
        animationType = AnimationType.SQUAT,
        primaryMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES, MuscleGroup.CORE),
        equipment = EquipmentType.SQUAT_RACK,
        sets = 4,
        repsOrSeconds = "8 reps",
        isTimed = false,
        durationSeconds = 50,
        restSeconds = 60,
        caloriesPerSet = 28,
        tempoLabel = "BRACE • DESCEND • DRIVE",
        breathingCue = "Deep breath into belly before lowering, exhale near top",
        formCues = listOf(
            "Bar rests snugly across upper traps, shoulder blades squeezed",
            "Feet shoulder-width apart with even tripod pressure",
            "Break at hips and knees together down to parallel",
            "Drive straight upward keeping chest tall"
        ),
        voiceIntro = "Barbell Back Squats. Step cleanly out of the rack, brace your core hard, and lower under control.",
        voiceTip = "Push your knees slightly out and drive the floor away through mid-foot.",
        modification = "Use box squats to dial in depth or switch to a goblet squat."
    )

    private val exBarbellBench = Exercise(
        id = "bb_bench",
        name = "Barbell Bench Press",
        animationType = AnimationType.PUSH_UP,
        primaryMuscles = listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.ARMS),
        equipment = EquipmentType.BARBELL,
        sets = 4,
        repsOrSeconds = "8 reps",
        isTimed = false,
        durationSeconds = 45,
        restSeconds = 60,
        caloriesPerSet = 24,
        tempoLabel = "LOWER • TOUCH • PRESS",
        breathingCue = "Inhale lowering to chest, exhale driving to lockout",
        formCues = listOf(
            "Plant feet flat on floor and pin shoulder blades into bench",
            "Grip bar slightly wider than shoulders with straight wrists",
            "Lower smoothly to mid-chest with 45-degree elbow path",
            "Drive bar slightly back over shoulders at lockout"
        ),
        voiceIntro = "Barbell Bench Press. Eyes under the bar, shoulders pinned down, control every inch.",
        voiceTip = "Keep feet driven into the ground for crisp full-body stability.",
        modification = "Substitute flat dumbbell press if shoulders feel tight."
    )

    private val exBarbellRdl = Exercise(
        id = "bb_rdl",
        name = "Barbell Romanian Deadlift",
        animationType = AnimationType.DEADLIFT,
        primaryMuscles = listOf(MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.BACK),
        equipment = EquipmentType.BARBELL,
        sets = 4,
        repsOrSeconds = "10 reps",
        isTimed = false,
        durationSeconds = 50,
        restSeconds = 55,
        caloriesPerSet = 26,
        tempoLabel = "HINGE • LOAD • LOCK",
        breathingCue = "Inhale hinging back, exhale thrusting hips forward",
        formCues = listOf(
            "Keep barbell grazing close down your thighs and shins",
            "Push hips far behind heels with soft locked knees",
            "Maintain neutral flat spine from skull to tailbone",
            "Snap hips tall squeezing glutes at lockout"
        ),
        voiceIntro = "Barbell Romanian Deadlifts. Lock your lats down tight and slide the bar along your legs.",
        voiceTip = "Stop the descent when your hips finish moving backward.",
        modification = "Use lighter bumper plates or dumbbell RDLs."
    )

    private val exCableRow = Exercise(
        id = "cable_row",
        name = "Seated Cable Row",
        animationType = AnimationType.ROW,
        primaryMuscles = listOf(MuscleGroup.BACK, MuscleGroup.ARMS, MuscleGroup.SHOULDERS),
        equipment = EquipmentType.CABLE_MACHINE,
        sets = 3,
        repsOrSeconds = "12 reps",
        isTimed = false,
        durationSeconds = 40,
        restSeconds = 45,
        caloriesPerSet = 20,
        tempoLabel = "PULL • SQUEEZE • STRETCH",
        breathingCue = "Exhale pulling handle to sternum, inhale releasing",
        formCues = listOf(
            "Sit tall with chest lifted and soft bend in knees",
            "Lead the pull with elbows sweeping past your ribs",
            "Pause 1 second with shoulder blades pinched tightly",
            "Allow a full controlled forward stretch each rep"
        ),
        voiceIntro = "Seated Cable Rows. Stay tall in your torso and squeeze hard between your shoulder blades.",
        voiceTip = "Avoid swinging your lower back—isolate the upper back.",
        modification = "Swap handle for a wide-grip attachment to target rear delts."
    )

    private val exBarbellRow = Exercise(
        id = "bb_row",
        name = "Barbell Bent-Over Row",
        animationType = AnimationType.ROW,
        primaryMuscles = listOf(MuscleGroup.BACK, MuscleGroup.CORE, MuscleGroup.ARMS),
        equipment = EquipmentType.BARBELL,
        sets = 3,
        repsOrSeconds = "10 reps",
        isTimed = false,
        durationSeconds = 45,
        restSeconds = 50,
        caloriesPerSet = 25,
        tempoLabel = "ROW • HOLD • LOWER",
        breathingCue = "Exhale rowing to lower ribs, inhale extending",
        formCues = listOf(
            "Hinge torso strong near 45 degrees, brace abs",
            "Pull barbell straight toward your lower ribcage",
            "Squeeze lats tightly before controlling the drop",
            "Keep neck neutral watching the floor ahead"
        ),
        voiceIntro = "Barbell Bent-Over Rows. Lock in a strong hinge and drive elbows to the ceiling.",
        voiceTip = "Keep the bar close to your body line throughout every rep.",
        modification = "Use a chest-supported bench or seated cable row."
    )

    // -------------------- 7-DAY DAILY SPLIT (FULL GYM) --------------------

    private val dailyFullGym = listOf(
        WorkoutPlan(
            id = "daily_mon_gym",
            title = "Barbell Strength Day",
            subtitle = "Heavy compound full-body power",
            dayIndex = 0,
            equipmentMode = EquipmentMode.FULL_GYM,
            focus = WorkoutFocus.STRENGTH,
            difficulty = Difficulty.ADVANCED,
            estimatedMinutes = 36,
            estimatedCalories = 345,
            requiredEquipment = listOf(EquipmentType.SQUAT_RACK, EquipmentType.BARBELL, EquipmentType.BENCH, EquipmentType.CABLE_MACHINE),
            targetMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.CORE),
            coachNote = "Add progressive weight on your final set only if bar speed and posture stay crisp.",
            exercises = listOf(exBarbellSquat, exBarbellBench, exCableRow, exShoulderPress, exForearmPlank)
        ),
        WorkoutPlan(
            id = "daily_tue_gym",
            title = "Hypertrophy Burn & Rope",
            subtitle = "High-output conditioning + cables",
            dayIndex = 1,
            equipmentMode = EquipmentMode.FULL_GYM,
            focus = WorkoutFocus.FAT_BURN,
            difficulty = Difficulty.INTERMEDIATE,
            estimatedMinutes = 30,
            estimatedCalories = 370,
            requiredEquipment = listOf(EquipmentType.JUMP_ROPE, EquipmentType.BARBELL, EquipmentType.DUMBBELLS, EquipmentType.CABLE_MACHINE),
            targetMuscles = listOf(MuscleGroup.FULL_BODY, MuscleGroup.HAMSTRINGS, MuscleGroup.BACK),
            coachNote = "Keep transition times crisp to maximize aerobic burn alongside loaded lifts.",
            exercises = listOf(exJumpRope, exBarbellRdl, exDumbbellLunge, exCableRow, exBicycleCrunch)
        ),
        WorkoutPlan(
            id = "daily_wed_gym",
            title = "Back, Core & Mobility",
            subtitle = "Lat pulls, cables & spine stability",
            dayIndex = 2,
            equipmentMode = EquipmentMode.FULL_GYM,
            focus = WorkoutFocus.CORE_MOBILITY,
            difficulty = Difficulty.INTERMEDIATE,
            estimatedMinutes = 26,
            estimatedCalories = 215,
            requiredEquipment = listOf(EquipmentType.PULL_UP_BAR, EquipmentType.CABLE_MACHINE, EquipmentType.MAT),
            targetMuscles = listOf(MuscleGroup.BACK, MuscleGroup.CORE, MuscleGroup.MOBILITY),
            coachNote = "Focus on deep mind-muscle back engagement and crisp breathing.",
            exercises = listOf(exPullUp, exCableRow, exGluteBridge, exForearmPlank, exMobilityStretch)
        ),
        WorkoutPlan(
            id = "daily_thu_gym",
            title = "Heavy Leg Architecture",
            subtitle = "Squat rack & posterior chain focus",
            dayIndex = 3,
            equipmentMode = EquipmentMode.FULL_GYM,
            focus = WorkoutFocus.LOWER_BODY,
            difficulty = Difficulty.ADVANCED,
            estimatedMinutes = 38,
            estimatedCalories = 365,
            requiredEquipment = listOf(EquipmentType.SQUAT_RACK, EquipmentType.BARBELL, EquipmentType.DUMBBELLS),
            targetMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES),
            coachNote = "Earn maximum range on every squat and feel the hamstring stretch on RDLs.",
            exercises = listOf(exBarbellSquat, exBarbellRdl, exDumbbellLunge, exGluteBridge, exJumpRope)
        ),
        WorkoutPlan(
            id = "daily_fri_gym",
            title = "Upper Push-Pull Classic",
            subtitle = "Bench, rows, pull-ups & arms",
            dayIndex = 4,
            equipmentMode = EquipmentMode.FULL_GYM,
            focus = WorkoutFocus.UPPER_BODY,
            difficulty = Difficulty.ADVANCED,
            estimatedMinutes = 36,
            estimatedCalories = 330,
            requiredEquipment = listOf(EquipmentType.BARBELL, EquipmentType.BENCH, EquipmentType.PULL_UP_BAR, EquipmentType.DUMBBELLS),
            targetMuscles = listOf(MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.SHOULDERS, MuscleGroup.ARMS),
            coachNote = "Super-clean chest and back contrast for massive upper-body strength.",
            exercises = listOf(exBarbellBench, exBarbellRow, exPullUp, exShoulderPress, exBicepCurl)
        ),
        WorkoutPlan(
            id = "daily_sat_gym",
            title = "Athletic Performance Metcon",
            subtitle = "Total-body barbell + cardio finisher",
            dayIndex = 5,
            equipmentMode = EquipmentMode.FULL_GYM,
            focus = WorkoutFocus.FAT_BURN,
            difficulty = Difficulty.ADVANCED,
            estimatedMinutes = 32,
            estimatedCalories = 410,
            requiredEquipment = listOf(EquipmentType.BARBELL, EquipmentType.JUMP_ROPE, EquipmentType.CABLE_MACHINE),
            targetMuscles = listOf(MuscleGroup.FULL_BODY, MuscleGroup.SHOULDERS, MuscleGroup.QUADS),
            coachNote = "Leave everything on the gym floor today—tomorrow is full recovery!",
            exercises = listOf(exJumpRope, exBarbellSquat, exBarbellBench, exCableRow, exBurpee)
        ),
        WorkoutPlan(
            id = "daily_sun_gym",
            title = "Gym Recovery & Cable Flow",
            subtitle = "Light joint flush & stretching",
            dayIndex = 6,
            equipmentMode = EquipmentMode.FULL_GYM,
            focus = WorkoutFocus.CORE_MOBILITY,
            difficulty = Difficulty.BEGINNER,
            estimatedMinutes = 18,
            estimatedCalories = 125,
            requiredEquipment = listOf(EquipmentType.CABLE_MACHINE, EquipmentType.MAT),
            targetMuscles = listOf(MuscleGroup.MOBILITY, MuscleGroup.BACK, MuscleGroup.CORE),
            coachNote = "Easy light weights only—leave feeling energized and taller.",
            exercises = listOf(exMobilityStretch, exCableRow, exGluteBridge, exMobilityStretch)
        )
    )

    // -------------------- QUICK STANDALONE WORKOUTS --------------------

    private val quickSessions = listOf(
        WorkoutPlan(
            id = "quick_morning_bw",
            title = "10-Min Morning Energy",
            subtitle = "Wake up joints & boost metabolism",
            dayIndex = null,
            equipmentMode = EquipmentMode.NO_EQUIPMENT,
            focus = WorkoutFocus.FULL_BODY,
            difficulty = Difficulty.BEGINNER,
            estimatedMinutes = 10,
            estimatedCalories = 105,
            requiredEquipment = listOf(EquipmentType.NONE),
            targetMuscles = listOf(MuscleGroup.FULL_BODY, MuscleGroup.MOBILITY),
            coachNote = "Perfect right after waking up—get blood flowing before coffee!",
            exercises = listOf(exJumpingJacks, exBodyweightSquat, exPushUp, exMobilityStretch)
        ),
        WorkoutPlan(
            id = "quick_arms_home",
            title = "Express Arms & Shoulders",
            subtitle = "Crisp dumbbell upper pump",
            dayIndex = null,
            equipmentMode = EquipmentMode.HOME_WEIGHTS,
            focus = WorkoutFocus.UPPER_BODY,
            difficulty = Difficulty.INTERMEDIATE,
            estimatedMinutes = 14,
            estimatedCalories = 150,
            requiredEquipment = listOf(EquipmentType.DUMBBELLS),
            targetMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.ARMS, MuscleGroup.BACK),
            coachNote = "Focus on mind-muscle connection and controlled 2-second lowering.",
            exercises = listOf(exShoulderPress, exBicepCurl, exBentOverRow)
        ),
        WorkoutPlan(
            id = "quick_barbell_gym",
            title = "20-Min Barbell Blitz",
            subtitle = "Squat, bench & row power trio",
            dayIndex = null,
            equipmentMode = EquipmentMode.FULL_GYM,
            focus = WorkoutFocus.STRENGTH,
            difficulty = Difficulty.ADVANCED,
            estimatedMinutes = 20,
            estimatedCalories = 235,
            requiredEquipment = listOf(EquipmentType.BARBELL, EquipmentType.BENCH, EquipmentType.SQUAT_RACK),
            targetMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.CHEST, MuscleGroup.BACK),
            coachNote = "Short on time at the gym? These three lifts cover almost every muscle.",
            exercises = listOf(exBarbellSquat, exBarbellBench, exBarbellRow)
        )
    )

    val allWorkouts: List<WorkoutPlan> = dailyNoEquipment + dailyHomeWeights + dailyFullGym + quickSessions

    fun dailyWorkoutFor(dayIndex: Int, mode: EquipmentMode): WorkoutPlan {
        val safeDay = dayIndex.coerceIn(0, 6)
        val source = when (mode) {
            EquipmentMode.NO_EQUIPMENT -> dailyNoEquipment
            EquipmentMode.HOME_WEIGHTS -> dailyHomeWeights
            EquipmentMode.FULL_GYM -> dailyFullGym
        }
        return source[safeDay]
    }

    fun workoutsForMode(mode: EquipmentMode): List<WorkoutPlan> {
        return allWorkouts.filter { it.equipmentMode == mode }
    }

    fun findById(id: String): WorkoutPlan? = allWorkouts.firstOrNull { it.id == id }
}
