package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PhotoEntry::class,
        AnalysisRecord::class,
        DailyTaskEntity::class,
        ChatMessageEntity::class,
        MetricLogEntity::class,
        WorkoutLogEntity::class,
        HackBookmarkEntity::class,
        CustomHackEntity::class,
        PlanExerciseEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AuraDatabase : RoomDatabase() {
    abstract fun auraDao(): AuraDao

    companion object {
        @Volatile private var INSTANCE: AuraDatabase? = null

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `plan_exercises` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `exerciseName` TEXT NOT NULL,
                        `muscleGroup` TEXT NOT NULL,
                        `tier` TEXT NOT NULL,
                        `sets` TEXT NOT NULL,
                        `reps` TEXT NOT NULL,
                        `restSec` INTEGER NOT NULL,
                        `formCue` TEXT NOT NULL,
                        `safetyNote` TEXT NOT NULL,
                        `addedAtMs` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AuraDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AuraDatabase::class.java,
                    "aura_prime.db",
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
