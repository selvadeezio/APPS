package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FormPulseDao {

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM workout_logs ORDER BY completedAtMillis DESC")
    fun observeAllWorkoutLogs(): Flow<List<WorkoutLogEntity>>

    @Query("SELECT * FROM workout_logs WHERE dateKey = :dateKey ORDER BY completedAtMillis DESC")
    fun observeWorkoutLogsForDate(dateKey: String): Flow<List<WorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutLogEntity)

    @Query("DELETE FROM workout_logs WHERE id = :id")
    suspend fun deleteWorkoutLog(id: Int)

    @Query("SELECT * FROM meal_logs ORDER BY loggedAtMillis DESC")
    fun observeAllMealLogs(): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs WHERE dateKey = :dateKey ORDER BY loggedAtMillis DESC")
    fun observeMealLogsForDate(dateKey: String): Flow<List<MealLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealLog(meal: MealLogEntity)

    @Query("DELETE FROM meal_logs WHERE id = :id")
    suspend fun deleteMealLog(id: Int)

    @Query("DELETE FROM meal_logs WHERE planMealId = :planMealId AND dateKey = :dateKey")
    suspend fun deletePlanMealForDate(planMealId: String, dateKey: String)

    @Query("SELECT * FROM water_logs WHERE dateKey = :dateKey")
    fun observeWaterForDate(dateKey: String): Flow<WaterLogEntity?>

    @Query("SELECT * FROM water_logs")
    fun observeAllWaterLogs(): Flow<List<WaterLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWater(log: WaterLogEntity)

    @Query("SELECT * FROM weight_logs ORDER BY dateKey ASC")
    fun observeAllWeightLogs(): Flow<List<WeightLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeightLog(log: WeightLogEntity)

    @Query("DELETE FROM weight_logs WHERE dateKey = :dateKey")
    suspend fun deleteWeightLog(dateKey: String)

    @Query("SELECT * FROM grocery_checks")
    fun observeGroceryChecks(): Flow<List<GroceryCheckEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroceryCheck(check: GroceryCheckEntity)

    @Query("DELETE FROM grocery_checks WHERE itemKey LIKE :prefix")
    suspend fun clearGroceryChecksForPrefix(prefix: String)

    @Query("DELETE FROM workout_logs")
    suspend fun clearWorkoutLogs()

    @Query("DELETE FROM meal_logs")
    suspend fun clearMealLogs()

    @Query("DELETE FROM water_logs")
    suspend fun clearWaterLogs()

    @Query("DELETE FROM weight_logs")
    suspend fun clearWeightLogs()

    @Query("SELECT * FROM body_measurements ORDER BY dateKey ASC")
    fun observeAllBodyMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBodyMeasurement(entry: BodyMeasurementEntity)

    @Query("DELETE FROM body_measurements WHERE dateKey = :dateKey")
    suspend fun deleteBodyMeasurement(dateKey: String)

    @Query("DELETE FROM grocery_checks")
    suspend fun clearGroceryChecks()

    @Query("DELETE FROM body_measurements")
    suspend fun clearBodyMeasurements()
}
