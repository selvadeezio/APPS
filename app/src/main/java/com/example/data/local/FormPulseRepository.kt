package com.example.data.local

import com.example.data.model.ActivityLevel
import com.example.data.model.BiologicalSex
import com.example.data.model.DietPersona
import com.example.data.model.FitnessGoal
import com.example.data.model.MacroTargets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class FormPulseRepository(private val dao: FormPulseDao) {

    val profile: Flow<UserProfileEntity> = dao.observeProfile().map { it ?: UserProfileEntity() }
    val allWorkoutLogs: Flow<List<WorkoutLogEntity>> = dao.observeAllWorkoutLogs()
    val allMealLogs: Flow<List<MealLogEntity>> = dao.observeAllMealLogs()
    val allWaterLogs: Flow<List<WaterLogEntity>> = dao.observeAllWaterLogs()
    val allWeightLogs: Flow<List<WeightLogEntity>> = dao.observeAllWeightLogs()
    val groceryChecks: Flow<List<GroceryCheckEntity>> = dao.observeGroceryChecks()
    val allBodyMeasurements: Flow<List<BodyMeasurementEntity>> = dao.observeAllBodyMeasurements()

    fun observeMealsForDate(dateKey: String): Flow<List<MealLogEntity>> =
        dao.observeMealLogsForDate(dateKey)

    fun observeWorkoutsForDate(dateKey: String): Flow<List<WorkoutLogEntity>> =
        dao.observeWorkoutLogsForDate(dateKey)

    fun observeWaterForDate(dateKey: String): Flow<Int> =
        dao.observeWaterForDate(dateKey).map { it?.milliliters ?: 0 }

    suspend fun saveProfile(profile: UserProfileEntity) {
        dao.upsertProfile(profile)
    }

    suspend fun logWorkout(log: WorkoutLogEntity) {
        dao.insertWorkoutLog(log)
    }

    suspend fun deleteWorkoutLog(id: Int) {
        dao.deleteWorkoutLog(id)
    }

    suspend fun logMeal(meal: MealLogEntity) {
        dao.insertMealLog(meal)
    }

    suspend fun removePlanMealForDate(planMealId: String, dateKey: String) {
        dao.deletePlanMealForDate(planMealId, dateKey)
    }

    suspend fun deleteMealLog(id: Int) {
        dao.deleteMealLog(id)
    }

    suspend fun setWater(dateKey: String, milliliters: Int) {
        dao.upsertWater(WaterLogEntity(dateKey = dateKey, milliliters = milliliters.coerceIn(0, 6000)))
    }

    suspend fun logWeight(dateKey: String, weightKg: Float) {
        dao.upsertWeightLog(
            WeightLogEntity(
                dateKey = dateKey,
                weightKg = weightKg.coerceIn(30f, 250f)
            )
        )
    }

    suspend fun deleteWeight(dateKey: String) {
        dao.deleteWeightLog(dateKey)
    }

    suspend fun setGroceryItemChecked(itemKey: String, checked: Boolean) {
        dao.upsertGroceryCheck(GroceryCheckEntity(itemKey = itemKey, isChecked = checked))
    }

    suspend fun clearGroceryForPersona(personaName: String) {
        dao.clearGroceryChecksForPrefix("${personaName}::%")
    }

    suspend fun saveBodyMeasurement(entry: BodyMeasurementEntity) {
        dao.upsertBodyMeasurement(entry)
    }

    suspend fun deleteBodyMeasurement(dateKey: String) {
        dao.deleteBodyMeasurement(dateKey)
    }

    suspend fun resetAllProgress() {
        dao.clearWorkoutLogs()
        dao.clearMealLogs()
        dao.clearWaterLogs()
        dao.clearWeightLogs()
        dao.clearGroceryChecks()
        dao.clearBodyMeasurements()
    }

    companion object {
        fun todayDateKey(): String = formatDateKey(Date())

        fun formatDateKey(date: Date): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
        }

        fun currentDayOfWeekIndex(): Int {
            // Returns 0 = Mon .. 6 = Sun
            val cal = Calendar.getInstance()
            return when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                Calendar.SATURDAY -> 5
                Calendar.SUNDAY -> 6
                else -> 0
            }
        }

        fun lastSevenDateKeys(): List<Pair<String, String>> {
            val cal = Calendar.getInstance()
            val dayFmt = SimpleDateFormat("EEE", Locale.US)
            val result = mutableListOf<Pair<String, String>>()
            cal.add(Calendar.DAY_OF_YEAR, -6)
            for (i in 0..6) {
                val date = cal.time
                result.add(formatDateKey(date) to dayFmt.format(date).take(3))
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            return result
        }

        /**
         * Calculates daily calorie and macro targets using the Mifflin-St Jeor equation
         * adjusted by activity level, fitness goal, selected diet persona, and live
         * calories burned from completed workouts today.
         */
        fun computeTargets(
            profile: UserProfileEntity,
            todayWorkoutCaloriesBurned: Int = 0
        ): MacroTargets {
            val sex = enumValueOrDefault(profile.sex, BiologicalSex.MALE)
            val activity = enumValueOrDefault(profile.activityLevel, ActivityLevel.MODERATE)
            val goal = enumValueOrDefault(profile.fitnessGoal, FitnessGoal.WEIGHT_LOSS)
            val persona = enumValueOrDefault(profile.dietPersona, DietPersona.WEIGHT_LOSS)

            val baseBmr = (10f * profile.weightKg) + (6.25f * profile.heightCm) - (5f * profile.age)
            val sexOffset = when (sex) {
                BiologicalSex.MALE -> 5f
                BiologicalSex.FEMALE -> -161f
                BiologicalSex.OTHER -> -78f
            }
            val tdee = ((baseBmr + sexOffset) * activity.multiplier).roundToInt()
            val baseTarget = profile.customCalorieTarget ?: (tdee + goal.calorieDelta).coerceIn(1300, 4200)
            val bonus = todayWorkoutCaloriesBurned.coerceAtLeast(0)
            val adjustedTarget = (baseTarget + bonus).coerceIn(1300, 5200)

            val proteinGrams = ((adjustedTarget * (persona.proteinPct / 100f)) / 4f).roundToInt()
            val carbsGrams = ((adjustedTarget * (persona.carbsPct / 100f)) / 4f).roundToInt()
            val fatGrams = ((adjustedTarget * (persona.fatPct / 100f)) / 9f).roundToInt()
            val waterMl = ((profile.weightKg * 35f) + (bonus * 1.1f)).roundToInt().coerceIn(2000, 4800)

            return MacroTargets(
                baseCalories = baseTarget,
                workoutBurnBonus = bonus,
                calories = adjustedTarget,
                proteinGrams = proteinGrams,
                carbsGrams = carbsGrams,
                fatGrams = fatGrams,
                waterMl = waterMl
            )
        }

        inline fun <reified T : Enum<T>> enumValueOrDefault(name: String, default: T): T {
            return enumValues<T>().firstOrNull { it.name == name } ?: default
        }

        /**
         * Estimates body fat percentage via the U.S. Navy circumference equation.
         * Returns null when required measurements are missing or geometrically invalid.
         */
        fun estimateBodyFatNavy(
            sex: BiologicalSex,
            heightCm: Int,
            neckCm: Float?,
            waistCm: Float?,
            hipsCm: Float?
        ): Float? {
            if (neckCm == null || waistCm == null || heightCm <= 0) return null
            val bf = when (sex) {
                BiologicalSex.FEMALE -> {
                    val h = hipsCm ?: return null
                    val sum = waistCm + h - neckCm
                    if (sum <= 0f) return null
                    (163.205 * kotlin.math.log10(sum.toDouble()) -
                        97.684 * kotlin.math.log10(heightCm.toDouble()) - 78.387).toFloat()
                }
                BiologicalSex.MALE, BiologicalSex.OTHER -> {
                    val diff = waistCm - neckCm
                    if (diff <= 0f) return null
                    (86.010 * kotlin.math.log10(diff.toDouble()) -
                        70.041 * kotlin.math.log10(heightCm.toDouble()) + 36.76).toFloat()
                }
            }
            return bf.takeIf { it.isFinite() }?.coerceIn(4f, 60f)
        }
    }
}
