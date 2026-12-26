package com.example.ai

import android.util.Log
import com.example.data.model.AgeGroup
import com.example.data.model.BiologicalSex
import com.example.data.model.DietPersona
import com.example.data.model.FitnessGoal
import com.example.data.model.GenderAgePlanCatalog
import com.example.data.model.MealCategory
import com.example.data.model.MealPlanItem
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

private const val TAG = "AiDietGenerator"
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

enum class DietPlanScope(val label: String, val detail: String) {
    FULL_DAY("Full Day (4 Meals)", "Breakfast, Lunch, Snack & Dinner"),
    POST_WORKOUT("Single Recovery Meal", "High-protein meal matching remaining kcal")
}

enum class PrepSpeedOption(val label: String, val maxMinutes: Int) {
    QUICK("10m Quick", 10),
    BALANCED("20m Balanced", 20),
    COOKING("30m+ Chef", 40)
}

enum class CuisinePreference(val label: String) {
    ANY("Any Style"),
    MEDITERRANEAN("Mediterranean"),
    ASIAN("Asian Fusion"),
    MEXICAN("Mexican Fresh"),
    BOWLS("Power Bowls"),
    CLASSIC("Simple Home")
}

data class AiDietRequest(
    val fitnessGoal: FitnessGoal,
    val dietPersona: DietPersona,
    val targetCalories: Int,
    val targetProteinGrams: Int,
    val targetCarbsGrams: Int,
    val targetFatGrams: Int,
    val caloriesRemaining: Int,
    val workoutBurnToday: Int,
    val scope: DietPlanScope = DietPlanScope.FULL_DAY,
    val prepSpeed: PrepSpeedOption = PrepSpeedOption.BALANCED,
    val cuisine: CuisinePreference = CuisinePreference.ANY,
    val exclusions: String = "",
    val userSex: BiologicalSex = BiologicalSex.MALE,
    val userAge: Int = 29
)

data class AiGeneratedMeal(
    val id: String,
    val name: String,
    val description: String,
    val category: MealCategory,
    val calories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val fiberGrams: Int,
    val prepMinutes: Int,
    val ingredients: List<String>,
    val benefitTag: String
) {
    fun toMealPlanItem(persona: DietPersona): MealPlanItem = MealPlanItem(
        id = id,
        persona = persona,
        category = category,
        name = name,
        description = description,
        calories = calories,
        proteinGrams = proteinGrams,
        carbsGrams = carbsGrams,
        fatGrams = fatGrams,
        fiberGrams = fiberGrams,
        prepMinutes = prepMinutes,
        ingredients = ingredients,
        benefitTag = benefitTag
    )
}

data class AiDietPlanResult(
    val planTitle: String,
    val strategySummary: String,
    val dailyCaloriesEstimate: Int,
    val totalProteinGrams: Int,
    val totalCarbsGrams: Int,
    val totalFatGrams: Int,
    val meals: List<AiGeneratedMeal>,
    val modelUsed: String
)

sealed interface AiDietUiState {
    data object Idle : AiDietUiState
    data class Loading(val statusMessage: String) : AiDietUiState
    data class Success(val result: AiDietPlanResult) : AiDietUiState
    data class Error(val message: String) : AiDietUiState
}

class AiDietGenerator {

    private val dietPlanSchema = Schema.obj(
        properties = mapOf(
            "planTitle" to Schema.string(description = "Catchy concise meal plan title (3-5 words)"),
            "strategySummary" to Schema.string(description = "1-2 sentences explaining how this plan hits the user's fitness goal and macro split"),
            "dailyCaloriesEstimate" to Schema.integer(description = "Sum of calories across generated meals"),
            "meals" to Schema.array(
                description = "List of healthy meals (4 meals for FULL_DAY: BREAKFAST, LUNCH, SNACK, DINNER; or 1 meal for POST_WORKOUT)",
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(description = "Appetizing healthy meal name"),
                        "description" to Schema.string(description = "Concise 1-2 sentence preparation & flavor description"),
                        "category" to Schema.enumeration(
                            values = MealCategory.entries.map { it.name },
                            description = "Meal category"
                        ),
                        "calories" to Schema.integer(description = "Meal calories"),
                        "proteinGrams" to Schema.integer(description = "Protein grams"),
                        "carbsGrams" to Schema.integer(description = "Carbohydrates grams"),
                        "fatGrams" to Schema.integer(description = "Healthy fats grams"),
                        "fiberGrams" to Schema.integer(description = "Dietary fiber grams"),
                        "prepMinutes" to Schema.integer(description = "Realistic prep time in minutes"),
                        "benefitTag" to Schema.string(description = "Short 2-3 word goal benefit tag like 'High Protein' or 'Sustained Energy'"),
                        "ingredients" to Schema.array(
                            items = Schema.string(),
                            description = "4 to 6 key whole-food ingredients"
                        )
                    )
                )
            )
        )
    )

    private val systemPrompt = content("system") {
        text(
            "You are FormPulse's certified sports nutritionist AI. Create realistic, appetizing, whole-food healthy meal plans " +
                "tailored strictly to the user's daily fitness goal, dietary persona (e.g. vegan, keto, high-protein, diabetic-friendly, etc.), " +
                "exact calorie and macro targets, prep-time limit, cuisine preference, and allergies/exclusions. " +
                "Never include excluded or allergic ingredients. Make sure calories closely match (4*protein + 4*carbs + 9*fat). " +
                "Return strictly valid JSON matching the schema."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = dietPlanSchema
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

    suspend fun generateDietPlan(
        request: AiDietRequest,
        modelMode: AiModelMode = AiModelMode.CLOUD_BALANCED,
        onStatus: (String) -> Unit
    ): AiDietPlanResult {
        if (modelMode == AiModelMode.MOBILE_OFFLINE) {
            onStatus("Building meal plan on-device...")
            return LocalMobileDietPlanner.buildDietPlan(request)
        }
        val targetForScope = when (request.scope) {
            DietPlanScope.FULL_DAY -> "${request.targetCalories} kcal total (${request.targetProteinGrams}g P / ${request.targetCarbsGrams}g C / ${request.targetFatGrams}g F)"
            DietPlanScope.POST_WORKOUT -> "${request.caloriesRemaining.coerceIn(320, 900)} kcal single recovery meal"
        }
        val ageGroup = AgeGroup.fromAge(request.userAge)
        val demoPlan = GenderAgePlanCatalog.planForProfile(request.userSex, request.userAge)
        val prompt = buildString {
            appendLine("Create a tailored healthy meal plan for today.")
            appendLine("Athlete profile: ${request.userSex.label}, age ${request.userAge} (${ageGroup.label} yrs — ${demoPlan.title}).")
            appendLine("Age & gender nutrition priority: ${demoPlan.nutritionTip}")
            appendLine("Scope: ${request.scope.name} (${request.scope.detail})")
            appendLine("Fitness Goal: ${request.fitnessGoal.label}")
            appendLine("Dietary Type / Persona: ${request.dietPersona.title} (${request.dietPersona.proteinPct}% P / ${request.dietPersona.carbsPct}% C / ${request.dietPersona.fatPct}% F)")
            appendLine("Target Nutrition: $targetForScope")
            appendLine("Workout calories burned today already added to budget: ${request.workoutBurnToday} kcal")
            appendLine("Maximum prep time per meal: ${request.prepSpeed.maxMinutes} minutes (${request.prepSpeed.label})")
            appendLine("Cuisine preference: ${request.cuisine.label}")
            if (request.exclusions.isNotBlank()) {
                appendLine("Strict allergies / exclusions to avoid: ${request.exclusions.trim()}")
            }
            if (request.scope == DietPlanScope.FULL_DAY) {
                appendLine("Generate exactly 4 meals: 1 BREAKFAST, 1 LUNCH, 1 SNACK, 1 DINNER summing close to ${request.targetCalories} kcal.")
            } else {
                appendLine("Generate 1 ideal post-workout recovery meal fitting ${request.caloriesRemaining.coerceIn(320, 900)} kcal.")
            }
        }

        val (jsonString, usedModel) = if (modelMode == AiModelMode.CLOUD_FAST) {
            val res = withTimeout(FALLBACK_TIMEOUT_MS) {
                onStatus("Generating with fast mobile nutrition model...")
                val buffer = StringBuilder()
                var receivedAny = false
                fallbackModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        if (!receivedAny) {
                            receivedAny = true
                            onStatus("Balancing protein, carbs, fats & prep times...")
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
                    if (name == "gemini-4-hydrogen") "Crafting your tailored meal plan..." else "Retrying with fast nutrition model..."
                )
            val buffer = StringBuilder()
            var receivedAny = false
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    if (!receivedAny) {
                        receivedAny = true
                        onStatus("Balancing protein, carbs, fats & prep times...")
                    }
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Gemini returned an empty meal plan response.")
        }

        return parseDietPlanJson(jsonString, usedModel)
    }

    private fun parseDietPlanJson(jsonString: String, modelUsed: String): AiDietPlanResult {
        val root = JSONObject(jsonString)
        val planTitle = root.optString("planTitle").ifBlank { "Tailored Daily Menu" }
        val strategySummary = root.optString("strategySummary")
            .ifBlank { "Balanced whole-food meals aligned with your calories and fitness goal." }
        val mealsArray = root.getJSONArray("meals")
        val stamp = System.currentTimeMillis()
        val parsedMeals = mutableListOf<AiGeneratedMeal>()

        for (i in 0 until mealsArray.length()) {
            val obj = mealsArray.getJSONObject(i)
            val ingredientsArray = obj.optJSONArray("ingredients")
            val ingredients = if (ingredientsArray != null && ingredientsArray.length() > 0) {
                (0 until ingredientsArray.length()).mapNotNull { idx ->
                    ingredientsArray.optString(idx).takeIf { it.isNotBlank() }
                }
            } else {
                listOf("Fresh whole foods", "Herbs & olive oil")
            }
            val category = enumOrDefault(obj.optString("category"), MealCategory.LUNCH)
            val protein = obj.optInt("proteinGrams", 28).coerceIn(1, 150)
            val carbs = obj.optInt("carbsGrams", 35).coerceIn(0, 220)
            val fat = obj.optInt("fatGrams", 14).coerceIn(0, 120)
            val computedCals = (protein * 4 + carbs * 4 + fat * 9).coerceAtLeast(60)
            val calories = obj.optInt("calories", computedCals).coerceIn(50, 1800)

            parsedMeals.add(
                AiGeneratedMeal(
                    id = "ai_meal_${stamp}_$i",
                    name = obj.optString("name").ifBlank { "Balanced ${category.label}" },
                    description = obj.optString("description").ifBlank { "Freshly prepared nutrient-dense meal." },
                    category = category,
                    calories = calories,
                    proteinGrams = protein,
                    carbsGrams = carbs,
                    fatGrams = fat,
                    fiberGrams = obj.optInt("fiberGrams", 6).coerceIn(0, 40),
                    prepMinutes = obj.optInt("prepMinutes", 15).coerceIn(3, 90),
                    ingredients = ingredients,
                    benefitTag = obj.optString("benefitTag").ifBlank { "Goal Match" }
                )
            )
        }

        if (parsedMeals.isEmpty()) {
            throw IllegalStateException("No meals were generated. Please try again.")
        }

        val totalCals = parsedMeals.sumOf { it.calories }
        val totalP = parsedMeals.sumOf { it.proteinGrams }
        val totalC = parsedMeals.sumOf { it.carbsGrams }
        val totalF = parsedMeals.sumOf { it.fatGrams }

        return AiDietPlanResult(
            planTitle = planTitle,
            strategySummary = strategySummary,
            dailyCaloriesEstimate = totalCals,
            totalProteinGrams = totalP,
            totalCarbsGrams = totalC,
            totalFatGrams = totalF,
            meals = parsedMeals,
            modelUsed = modelUsed
        )
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, fallback: T): T {
        return enumValues<T>().firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) } ?: fallback
    }
}
