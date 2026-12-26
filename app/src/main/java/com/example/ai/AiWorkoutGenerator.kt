package com.example.ai

import android.util.Log
import com.example.data.model.AgeGroup
import com.example.data.model.AnimationType
import com.example.data.model.BiologicalSex
import com.example.data.model.Difficulty
import com.example.data.model.EquipmentMode
import com.example.data.model.EquipmentType
import com.example.data.model.Exercise
import com.example.data.model.GenderAgePlanCatalog
import com.example.data.model.MuscleGroup
import com.example.data.model.WorkoutFocus
import com.example.data.model.WorkoutPlan
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiWorkoutGenerator"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

enum class EnergyLevel(val label: String, val detail: String) {
    LOW("Low", "Light flow & joint-friendly recovery"),
    MODERATE("Steady", "Balanced intensity & clean form"),
    HIGH("High", "Peak output & athletic conditioning")
}

enum class SorenessArea(val label: String) {
    SHOULDERS("Shoulders"),
    CHEST("Chest"),
    BACK("Back"),
    ARMS("Arms"),
    CORE("Core"),
    GLUTES("Glutes"),
    QUADS("Quads"),
    HAMSTRINGS("Hamstrings"),
    CALVES("Calves"),
    KNEES("Knees")
}

data class AiWorkoutRequest(
    val energyLevel: EnergyLevel = EnergyLevel.MODERATE,
    val sorenessAreas: Set<SorenessArea> = emptySet(),
    val equipmentMode: EquipmentMode = EquipmentMode.NO_EQUIPMENT,
    val durationMinutes: Int = 25,
    val focus: WorkoutFocus = WorkoutFocus.ALL,
    val extraNotes: String = "",
    val fitnessGoalLabel: String = "Stay Fit",
    val userSex: BiologicalSex = BiologicalSex.MALE,
    val userAge: Int = 29
)

data class AiGeneratedRoutineResult(
    val workout: WorkoutPlan,
    val adaptationSummary: String,
    val modelUsed: String
)

sealed interface AiWorkoutUiState {
    data object Idle : AiWorkoutUiState
    data class Loading(val statusMessage: String) : AiWorkoutUiState
    data class Success(val result: AiGeneratedRoutineResult) : AiWorkoutUiState
    data class Error(val message: String) : AiWorkoutUiState
}

class AiWorkoutGenerator {

    private val workoutSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short energetic workout title (3-5 words)"),
            "subtitle" to Schema.string(description = "Concise 1-line summary of the tailored session"),
            "adaptationSummary" to Schema.string(description = "Brief explanation of how the routine adapted to the user's energy, soreness, and equipment"),
            "coachNote" to Schema.string(description = "Actionable safety and pacing coaching note"),
            "difficulty" to Schema.enumeration(
                values = Difficulty.entries.map { it.name },
                description = "Overall intensity matching energy level"
            ),
            "focus" to Schema.enumeration(
                values = WorkoutFocus.entries.filter { it != WorkoutFocus.ALL }.map { it.name },
                description = "Primary workout focus"
            ),
            "estimatedMinutes" to Schema.integer(description = "Estimated total workout minutes"),
            "estimatedCalories" to Schema.integer(description = "Estimated total calories burned"),
            "exercises" to Schema.array(
                description = "5 to 7 tailored exercises ordered warm-up to finisher",
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(description = "Exercise name"),
                        "animationType" to Schema.enumeration(
                            values = AnimationType.entries.map { it.name },
                            description = "Closest visual movement animation"
                        ),
                        "primaryMuscle" to Schema.enumeration(
                            values = MuscleGroup.entries.map { it.name },
                            description = "Primary target muscle group"
                        ),
                        "equipment" to Schema.enumeration(
                            values = EquipmentType.entries.map { it.name },
                            description = "Required equipment matching the user's equipment mode"
                        ),
                        "sets" to Schema.integer(description = "Number of sets (2 to 4)"),
                        "repsOrSeconds" to Schema.string(description = "Short target like '12 reps' or '40 sec'"),
                        "isTimed" to Schema.boolean(description = "True if timed hold/interval, false if rep-based"),
                        "durationSeconds" to Schema.integer(description = "Seconds per set (20 to 60)"),
                        "restSeconds" to Schema.integer(description = "Rest seconds between sets (20 to 90)"),
                        "caloriesPerSet" to Schema.integer(description = "Estimated calories burned per set (6 to 28)"),
                        "tempoLabel" to Schema.string(description = "3-word uppercase cue like 'LOWER • HOLD • DRIVE'"),
                        "breathingCue" to Schema.string(description = "Short inhale/exhale cue"),
                        "formCues" to Schema.array(
                            items = Schema.string(),
                            description = "2 to 3 crisp form cues"
                        ),
                        "voiceIntro" to Schema.string(description = "Friendly 1-sentence coach spoken introduction"),
                        "voiceTip" to Schema.string(description = "Short spoken mid-set encouragement cue"),
                        "modification" to Schema.string(description = "Easier low-impact alternative")
                    )
                )
            )
        )
    )

    private val systemPrompt = content("system") {
        text(
            "You are FormPulse's certified personal trainer AI. Create safe, effective, well-paced daily workout variations " +
                "tailored strictly to the user's energy level, sore/fatigued muscle areas, available equipment, and target duration. " +
                "Never overload heavily sore muscles or joints — offer smart alternatives, mobility drills, or antagonist muscle focus instead. " +
                "Respect equipment strictly: NO_EQUIPMENT uses only NONE or MAT; HOME_WEIGHTS uses NONE, MAT, DUMBBELLS, KETTLEBELL, RESISTANCE_BAND, PULL_UP_BAR, JUMP_ROPE, or BENCH; " +
                "FULL_GYM may use any listed equipment type. Return strictly valid JSON matching the schema."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = workoutSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel, String) -> T
    ): Pair<T, String> {
        try {
            val res = withTimeout(PRIMARY_TIMEOUT_MS) {
                block(primaryModel, "gemini-4-hydrogen")
            }
            return res to "gemini-4-hydrogen"
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        val fallbackRes = withTimeout(FALLBACK_TIMEOUT_MS) {
            block(fallbackModel, "gemini-3.5-flash-lite")
        }
        return fallbackRes to "gemini-3.5-flash-lite"
    }

    suspend fun generateWorkout(
        request: AiWorkoutRequest,
        modelMode: AiModelMode = AiModelMode.CLOUD_BALANCED,
        onStatus: (String) -> Unit
    ): AiGeneratedRoutineResult {
        if (modelMode == AiModelMode.MOBILE_OFFLINE) {
            onStatus("Building routine on-device...")
            return LocalMobileWorkoutPlanner.buildWorkout(request)
        }
        val sorenessText = if (request.sorenessAreas.isEmpty()) {
            "None reported"
        } else {
            request.sorenessAreas.joinToString(", ") { it.label }
        }
        val focusText = if (request.focus == WorkoutFocus.ALL) "Auto-select best balanced focus avoiding sore areas" else request.focus.label
        val ageGroup = AgeGroup.fromAge(request.userAge)
        val demoPlan = GenderAgePlanCatalog.planForProfile(request.userSex, request.userAge)
        val prompt = buildString {
            appendLine("Create a customized workout routine variation for today.")
            appendLine("Athlete profile: ${request.userSex.label}, age ${request.userAge} (${ageGroup.label} yrs — ${demoPlan.title}).")
            appendLine("Age & gender guidance: ${demoPlan.trainingFocusSummary} Rest guidance: ${demoPlan.restGuidance}")
            appendLine("Energy level: ${request.energyLevel.label} (${request.energyLevel.detail})")
            appendLine("Sore or sensitive areas to protect: $sorenessText")
            appendLine("Equipment mode: ${request.equipmentMode.name} (${request.equipmentMode.label} — ${request.equipmentMode.description})")
            appendLine("Target duration: ${request.durationMinutes} minutes")
            appendLine("Requested focus: $focusText")
            appendLine("Overall fitness goal: ${request.fitnessGoalLabel}")
            if (request.extraNotes.isNotBlank()) {
                appendLine("Additional user notes: ${request.extraNotes.trim()}")
            }
            appendLine("Generate 5 to 6 exercises with realistic sets, reps/seconds, rest intervals, form cues, and voice coaching lines suitable for this age bracket.")
        }

        val (jsonString, usedModel) = if (modelMode == AiModelMode.CLOUD_FAST) {
            val res = withTimeout(FALLBACK_TIMEOUT_MS) {
                onStatus("Generating with fast mobile model...")
                val buffer = StringBuilder()
                var receivedAny = false
                fallbackModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        if (!receivedAny) {
                            receivedAny = true
                            onStatus("Refining sets, cues & form guidance...")
                        }
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }
            res to "gemini-3.5-flash-lite"
        } else {
            runWithFallback { model, name ->
                onStatus(
                    if (name == "gemini-4-hydrogen") "Designing your custom routine..." else "Retrying with fast model..."
                )
            val buffer = StringBuilder()
            var receivedAny = false
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    if (!receivedAny) {
                        receivedAny = true
                        onStatus("Refining sets, cues & form guidance...")
                    }
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Gemini returned an empty workout response.")
        }

        return parseWorkoutJson(
            jsonString = jsonString,
            request = request,
            modelUsed = usedModel
        )
    }

    private fun parseWorkoutJson(
        jsonString: String,
        request: AiWorkoutRequest,
        modelUsed: String
    ): AiGeneratedRoutineResult {
        val root = JSONObject(jsonString)
        val title = root.optString("title").ifBlank { "AI Custom Session" }
        val subtitle = root.optString("subtitle").ifBlank { "Tailored to your energy & recovery" }
        val adaptationSummary = root.optString("adaptationSummary")
            .ifBlank { "Adapted for ${request.energyLevel.label.lowercase()} energy and ${request.equipmentMode.label}." }
        val coachNote = root.optString("coachNote")
            .ifBlank { "Move with steady control and listen to your body on every set." }
        val difficulty = enumOrDefault(root.optString("difficulty"), Difficulty.INTERMEDIATE)
        val focus = enumOrDefault(root.optString("focus"), WorkoutFocus.FULL_BODY)

        val exArray = root.getJSONArray("exercises")
        val stamp = System.currentTimeMillis()
        val parsedExercises = mutableListOf<Exercise>()

        for (i in 0 until exArray.length()) {
            val obj = exArray.getJSONObject(i)
            val cuesArray = obj.optJSONArray("formCues")
            val cues = if (cuesArray != null && cuesArray.length() > 0) {
                (0 until cuesArray.length()).mapNotNull { idx ->
                    cuesArray.optString(idx).takeIf { it.isNotBlank() }
                }
            } else {
                listOf("Keep your core braced and spine neutral.", "Control both lifting and lowering phases.")
            }
            val equipment = sanitizeEquipment(
                raw = enumOrDefault(obj.optString("equipment"), EquipmentType.NONE),
                mode = request.equipmentMode
            )
            val primaryMuscle = enumOrDefault(obj.optString("primaryMuscle"), MuscleGroup.FULL_BODY)
            val anim = enumOrDefault(obj.optString("animationType"), AnimationType.SQUAT)
            val sets = obj.optInt("sets", 3).coerceIn(1, 5)
            val isTimed = obj.optBoolean("isTimed", false)
            val durationSeconds = obj.optInt("durationSeconds", 35).coerceIn(15, 90)
            val restSeconds = obj.optInt("restSeconds", 45).coerceIn(15, 120)
            val repsOrSeconds = obj.optString("repsOrSeconds")
                .ifBlank { if (isTimed) "$durationSeconds sec" else "10-12 reps" }

            parsedExercises.add(
                Exercise(
                    id = "ai_${stamp}_$i",
                    name = obj.optString("name").ifBlank { "Exercise ${i + 1}" },
                    animationType = anim,
                    primaryMuscles = listOf(primaryMuscle),
                    equipment = equipment,
                    sets = sets,
                    repsOrSeconds = repsOrSeconds,
                    isTimed = isTimed,
                    durationSeconds = durationSeconds,
                    restSeconds = restSeconds,
                    caloriesPerSet = obj.optInt("caloriesPerSet", 14).coerceIn(5, 35),
                    tempoLabel = obj.optString("tempoLabel").ifBlank { "CONTROL • HOLD • DRIVE" },
                    breathingCue = obj.optString("breathingCue").ifBlank { "Exhale on effort, inhale on return." },
                    formCues = cues,
                    voiceIntro = obj.optString("voiceIntro").ifBlank { "Let's focus on smooth, controlled form." },
                    voiceTip = obj.optString("voiceTip").ifBlank { "Stay strong and breathe steadily." },
                    modification = obj.optString("modification").ifBlank { "Slow the tempo or reduce range if needed." }
                )
            )
        }

        if (parsedExercises.isEmpty()) {
            throw IllegalStateException("No exercises were generated. Please try again.")
        }

        val computedBurn = parsedExercises.sumOf { it.caloriesPerSet * it.sets }.coerceAtLeast(80)
        val workout = WorkoutPlan(
            id = "ai_routine_$stamp",
            title = title,
            subtitle = subtitle,
            dayIndex = null,
            equipmentMode = request.equipmentMode,
            focus = if (focus == WorkoutFocus.ALL) WorkoutFocus.FULL_BODY else focus,
            difficulty = difficulty,
            estimatedMinutes = root.optInt("estimatedMinutes", request.durationMinutes).coerceIn(10, 75),
            estimatedCalories = root.optInt("estimatedCalories", computedBurn).coerceIn(60, 900),
            requiredEquipment = parsedExercises.map { it.equipment }.distinct(),
            targetMuscles = parsedExercises.flatMap { it.primaryMuscles }.distinct(),
            coachNote = coachNote,
            exercises = parsedExercises
        )

        return AiGeneratedRoutineResult(
            workout = workout,
            adaptationSummary = adaptationSummary,
            modelUsed = modelUsed
        )
    }

    private fun sanitizeEquipment(raw: EquipmentType, mode: EquipmentMode): EquipmentType {
        return when (mode) {
            EquipmentMode.NO_EQUIPMENT -> if (raw == EquipmentType.MAT || raw == EquipmentType.NONE) raw else EquipmentType.NONE
            EquipmentMode.HOME_WEIGHTS -> when (raw) {
                EquipmentType.BARBELL, EquipmentType.CABLE_MACHINE, EquipmentType.SQUAT_RACK -> EquipmentType.DUMBBELLS
                else -> raw
            }
            EquipmentMode.FULL_GYM -> raw
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, fallback: T): T {
        return enumValues<T>().firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) } ?: fallback
    }
}
