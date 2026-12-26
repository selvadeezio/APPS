package com.example.ai

import com.example.data.model.AgeGroup
import com.example.data.model.AnimationType
import com.example.data.model.Difficulty
import com.example.data.model.DietCatalog
import com.example.data.model.EquipmentMode
import com.example.data.model.EquipmentType
import com.example.data.model.Exercise
import com.example.data.model.GenderAgePlanCatalog
import com.example.data.model.MealCategory
import com.example.data.model.MuscleGroup
import com.example.data.model.WorkoutCatalog
import com.example.data.model.WorkoutFocus
import com.example.data.model.WorkoutPlan
import kotlin.math.abs

const val FREE_DAILY_AI_CREDITS = 3

enum class SubscriptionPlan(
    val label: String,
    val priceText: String,
    val billingNote: String,
    val savingsBadge: String? = null
) {
    FREE(
        label = "Free",
        priceText = "$0",
        billingNote = "Daily workouts, timers & 3 free AI plans/day"
    ),
    MONTHLY(
        label = "Pro Monthly",
        priceText = "$6.99/mo",
        billingNote = "Cancel anytime • Unlimited AI & analytics"
    ),
    ANNUAL(
        label = "Pro Annual",
        priceText = "$39.99/yr",
        billingNote = "7-day free trial • Only $3.33/mo",
        savingsBadge = "SAVE 52%"
    )
}

enum class AiModelMode(
    val label: String,
    val shortLabel: String,
    val badge: String,
    val description: String,
    val usesCloud: Boolean
) {
    CLOUD_BALANCED(
        label = "Gemini Balanced",
        shortLabel = "Balanced",
        badge = "BEST QUALITY",
        description = "Cloud AI with automatic fast failover for deeply tailored routines & menus",
        usesCloud = true
    ),
    CLOUD_FAST(
        label = "Gemini Fast Mobile",
        shortLabel = "Fast Mobile",
        badge = "LOW DATA",
        description = "Lightweight cloud model tuned for quick mobile replies & battery efficiency",
        usesCloud = true
    ),
    MOBILE_OFFLINE(
        label = "On-Device Rules",
        shortLabel = "Offline",
        badge = "NO NETWORK",
        description = "Instant local planner built into your phone — zero data & zero AI credits used",
        usesCloud = false
    )
}

/**
 * Deterministic on-device workout planner used strictly when the user explicitly
 * selects [AiModelMode.MOBILE_OFFLINE] (zero cloud calls, instant offline response).
 */
object LocalMobileWorkoutPlanner {
    fun buildWorkout(request: AiWorkoutRequest): AiGeneratedRoutineResult {
        val stamp = System.currentTimeMillis()
        val soreMuscles = request.sorenessAreas.mapNotNull { area ->
            when (area) {
                SorenessArea.SHOULDERS -> MuscleGroup.SHOULDERS
                SorenessArea.CHEST -> MuscleGroup.CHEST
                SorenessArea.BACK -> MuscleGroup.BACK
                SorenessArea.ARMS -> MuscleGroup.ARMS
                SorenessArea.CORE -> MuscleGroup.CORE
                SorenessArea.GLUTES -> MuscleGroup.GLUTES
                SorenessArea.QUADS, SorenessArea.KNEES -> MuscleGroup.QUADS
                SorenessArea.HAMSTRINGS -> MuscleGroup.HAMSTRINGS
                SorenessArea.CALVES -> MuscleGroup.CALVES
            }
        }.toSet()

        val allExercises = WorkoutCatalog.allWorkouts
            .filter { it.equipmentMode == request.equipmentMode }
            .flatMap { it.exercises }
            .distinctBy { it.name.lowercase() }

        val targetCount = when {
            request.durationMinutes <= 15 -> 4
            request.durationMinutes <= 25 -> 5
            else -> 6
        }

        val focusFiltered = allExercises.filter { ex ->
            val protectsSore = ex.primaryMuscles.none { it in soreMuscles }
            val matchesFocus = when (request.focus) {
                WorkoutFocus.ALL, WorkoutFocus.FULL_BODY, WorkoutFocus.FAT_BURN -> true
                WorkoutFocus.UPPER_BODY -> ex.primaryMuscles.any {
                    it in setOf(MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.SHOULDERS, MuscleGroup.ARMS)
                }
                WorkoutFocus.LOWER_BODY -> ex.primaryMuscles.any {
                    it in setOf(MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.CALVES)
                }
                WorkoutFocus.CORE_MOBILITY -> ex.primaryMuscles.any {
                    it in setOf(MuscleGroup.CORE, MuscleGroup.MOBILITY)
                }
                WorkoutFocus.STRENGTH -> ex.animationType !in setOf(AnimationType.JUMPING_JACK, AnimationType.STRETCH)
            }
            protectsSore && matchesFocus
        }

        val chosen = (if (focusFiltered.size >= targetCount) focusFiltered else allExercises)
            .sortedBy {
                val isLowImpact = it.animationType in setOf(AnimationType.STRETCH, AnimationType.PLANK, AnimationType.GLUTE_BRIDGE)
                when (request.energyLevel) {
                    EnergyLevel.LOW -> if (isLowImpact) 0 else 1
                    EnergyLevel.HIGH -> if (isLowImpact) 1 else 0
                    EnergyLevel.MODERATE -> 0
                }
            }
            .take(targetCount)
            .mapIndexed { idx, base ->
                val setsAdj = when (request.energyLevel) {
                    EnergyLevel.LOW -> (base.sets - 1).coerceAtLeast(2)
                    EnergyLevel.HIGH -> (base.sets + 1).coerceAtMost(4)
                    EnergyLevel.MODERATE -> base.sets
                }
                val restAdj = when (request.energyLevel) {
                    EnergyLevel.LOW -> (base.restSeconds + 15).coerceAtMost(90)
                    EnergyLevel.HIGH -> (base.restSeconds - 10).coerceAtLeast(25)
                    EnergyLevel.MODERATE -> base.restSeconds
                }
                base.copy(
                    id = "offline_${stamp}_$idx",
                    sets = setsAdj,
                    restSeconds = restAdj
                )
            }

        val difficulty = when (request.energyLevel) {
            EnergyLevel.LOW -> Difficulty.BEGINNER
            EnergyLevel.MODERATE -> Difficulty.INTERMEDIATE
            EnergyLevel.HIGH -> Difficulty.ADVANCED
        }
        val sorenessSummary = if (request.sorenessAreas.isEmpty()) {
            "no sore-area restrictions"
        } else {
            "protecting ${request.sorenessAreas.joinToString(", ") { it.label.lowercase() }}"
        }
        val demoPlan = GenderAgePlanCatalog.planForProfile(request.userSex, request.userAge)
        val ageGroup = AgeGroup.fromAge(request.userAge)
        val plan = WorkoutPlan(
            id = "offline_routine_$stamp",
            title = "${demoPlan.track.shortLabel} ${ageGroup.label} • ${request.energyLevel.label} Flow",
            subtitle = "${request.equipmentMode.shortLabel} • ${chosen.size} smart-selected moves",
            dayIndex = null,
            equipmentMode = request.equipmentMode,
            focus = if (request.focus == WorkoutFocus.ALL) WorkoutFocus.FULL_BODY else request.focus,
            difficulty = difficulty,
            estimatedMinutes = request.durationMinutes.coerceIn(10, 60),
            estimatedCalories = chosen.sumOf { it.caloriesPerSet * it.sets }.coerceAtLeast(90),
            requiredEquipment = chosen.map { it.equipment }.ifEmpty { listOf(EquipmentType.NONE) }.distinct(),
            targetMuscles = chosen.flatMap { it.primaryMuscles }.distinct(),
            coachNote = "Built instantly on-device for ${demoPlan.track.label} (${ageGroup.label} yrs). ${demoPlan.restGuidance}",
            exercises = chosen
        )

        return AiGeneratedRoutineResult(
            workout = plan,
            adaptationSummary = "On-device selection for ${demoPlan.track.shortLabel} (${ageGroup.label} yrs), ${request.energyLevel.label.lowercase()} energy, ${request.equipmentMode.label}, and $sorenessSummary.",
            modelUsed = "On-Device Mobile Rules"
        )
    }
}

/**
 * Deterministic on-device meal plan selector used strictly when the user explicitly
 * selects [AiModelMode.MOBILE_OFFLINE] (zero cloud calls, instant offline response).
 */
object LocalMobileDietPlanner {
    fun buildDietPlan(request: AiDietRequest): AiDietPlanResult {
        val stamp = System.currentTimeMillis()
        val exclusions = request.exclusions
            .split(",", ";", "\n")
            .map { it.trim().lowercase() }
            .filter { it.length >= 2 }

        val personaPool = DietCatalog.mealsForPersona(request.dietPersona).filter { meal ->
            val haystack = (meal.name + " " + meal.description + " " + meal.ingredients.joinToString(" ")).lowercase()
            exclusions.none { excluded -> excluded in haystack } &&
                meal.prepMinutes <= (request.prepSpeed.maxMinutes + 10)
        }.ifEmpty {
            DietCatalog.mealsForPersona(request.dietPersona)
        }

        val selectedItems = when (request.scope) {
            DietPlanScope.FULL_DAY -> {
                MealCategory.entries.mapNotNull { category ->
                    personaPool.firstOrNull { it.category == category }
                        ?: DietCatalog.mealsForPersona(request.dietPersona).firstOrNull { it.category == category }
                }
            }
            DietPlanScope.POST_WORKOUT -> {
                val targetKcal = request.caloriesRemaining.coerceIn(300, 900)
                listOfNotNull(personaPool.minByOrNull { abs(it.calories - targetKcal) })
            }
        }

        val generated = selectedItems.mapIndexed { idx, item ->
            AiGeneratedMeal(
                id = "offline_meal_${stamp}_$idx",
                name = item.name,
                description = item.description,
                category = item.category,
                calories = item.calories,
                proteinGrams = item.proteinGrams,
                carbsGrams = item.carbsGrams,
                fatGrams = item.fatGrams,
                fiberGrams = item.fiberGrams,
                prepMinutes = item.prepMinutes,
                ingredients = item.ingredients,
                benefitTag = item.benefitTag
            )
        }

        val demoPlan = GenderAgePlanCatalog.planForProfile(request.userSex, request.userAge)
        return AiDietPlanResult(
            planTitle = "${demoPlan.track.shortLabel} ${demoPlan.ageGroup.label} • ${request.dietPersona.title}",
            strategySummary = "${demoPlan.nutritionTip} Built instantly on-device matching ${request.fitnessGoal.label}.",
            dailyCaloriesEstimate = generated.sumOf { it.calories },
            totalProteinGrams = generated.sumOf { it.proteinGrams },
            totalCarbsGrams = generated.sumOf { it.carbsGrams },
            totalFatGrams = generated.sumOf { it.fatGrams },
            meals = generated,
            modelUsed = "On-Device Mobile Rules"
        )
    }
}
