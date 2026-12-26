package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Alex",
    val age: Int = 29,
    val heightCm: Int = 172,
    val weightKg: Float = 72f,
    val sex: String = "MALE",
    val activityLevel: String = "MODERATE",
    val fitnessGoal: String = "WEIGHT_LOSS",
    val dietPersona: String = "WEIGHT_LOSS",
    val equipmentMode: String = "NO_EQUIPMENT",
    val customCalorieTarget: Int? = null,
    val voiceEnabled: Boolean = true,
    val voiceRate: Float = 1.0f,
    val voiceAutoCues: Boolean = true,
    val hapticEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val themeMode: String = "SYSTEM",
    val accentTheme: String = "VOLT",
    val backgroundPreset: String = "NONE",
    val customBackgroundPath: String? = null,
    val backgroundDimAlpha: Float = 0.80f,
    val isProMember: Boolean = false,
    val billingPlan: String = "FREE",
    val aiEnabled: Boolean = true,
    val aiModelMode: String = "CLOUD_BALANCED",
    val aiCreditsDateKey: String = "",
    val aiCreditsUsedToday: Int = 0,
    val aiBonusCredits: Int = 0,
    val ownsLegacyAi: Boolean = false,
    val legacyAiPurchaseNote: String = ""
)

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workoutId: String,
    val workoutTitle: String,
    val equipmentMode: String,
    val durationSeconds: Int,
    val caloriesBurned: Int,
    val exercisesCompleted: Int,
    val dateKey: String, // yyyy-MM-dd
    val completedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "meal_logs")
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val planMealId: String? = null,
    val name: String,
    val category: String, // BREAKFAST, LUNCH, SNACK, DINNER
    val calories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val dateKey: String, // yyyy-MM-dd
    val loggedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey val dateKey: String, // yyyy-MM-dd
    val milliliters: Int = 0
)

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey val dateKey: String, // yyyy-MM-dd (one latest weigh-in per day)
    val weightKg: Float,
    val loggedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "grocery_checks")
data class GroceryCheckEntity(
    @PrimaryKey val itemKey: String, // "${persona.name}::$ingredient"
    val isChecked: Boolean = true
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey val dateKey: String, // yyyy-MM-dd (one latest snapshot per day)
    val weightKg: Float? = null,
    val bodyFatPct: Float? = null,
    val neckCm: Float? = null,
    val chestCm: Float? = null,
    val waistCm: Float? = null,
    val hipsCm: Float? = null,
    val armsCm: Float? = null,
    val thighsCm: Float? = null,
    val calvesCm: Float? = null,
    val notes: String = "",
    val loggedAtMillis: Long = System.currentTimeMillis()
)
