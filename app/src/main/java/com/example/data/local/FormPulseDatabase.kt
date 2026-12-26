package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        WorkoutLogEntity::class,
        MealLogEntity::class,
        WaterLogEntity::class,
        WeightLogEntity::class,
        GroceryCheckEntity::class,
        BodyMeasurementEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class FormPulseDatabase : RoomDatabase() {
    abstract fun formPulseDao(): FormPulseDao

    companion object {
        @Volatile
        private var INSTANCE: FormPulseDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS weight_logs (
                        dateKey TEXT NOT NULL PRIMARY KEY,
                        weightKg REAL NOT NULL,
                        loggedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS grocery_checks (
                        itemKey TEXT NOT NULL PRIMARY KEY,
                        isChecked INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS body_measurements (
                        dateKey TEXT NOT NULL PRIMARY KEY,
                        weightKg REAL,
                        bodyFatPct REAL,
                        neckCm REAL,
                        chestCm REAL,
                        waistCm REAL,
                        hipsCm REAL,
                        armsCm REAL,
                        thighsCm REAL,
                        calvesCm REAL,
                        notes TEXT NOT NULL DEFAULT '',
                        loggedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN themeMode TEXT NOT NULL DEFAULT 'SYSTEM'")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN accentTheme TEXT NOT NULL DEFAULT 'VOLT'")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN backgroundPreset TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN customBackgroundPath TEXT")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN backgroundDimAlpha REAL NOT NULL DEFAULT 0.80")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN isProMember INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN billingPlan TEXT NOT NULL DEFAULT 'FREE'")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN aiEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN aiModelMode TEXT NOT NULL DEFAULT 'CLOUD_BALANCED'")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN aiCreditsDateKey TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN aiCreditsUsedToday INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN aiBonusCredits INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN ownsLegacyAi INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN legacyAiPurchaseNote TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): FormPulseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FormPulseDatabase::class.java,
                    "formpulse_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
