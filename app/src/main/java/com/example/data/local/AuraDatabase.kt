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
        FeatureConditionScoreEntity::class,
        ChatPhotoEntity::class,
        ChatMemoryEntity::class,
    ],
    version = 4,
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

        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `feature_condition_scores` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `featureKey` TEXT NOT NULL,
                        `currentScore` REAL NOT NULL,
                        `potentialScore` REAL NOT NULL,
                        `timeRange` TEXT NOT NULL,
                        `beforePhotoPath` TEXT,
                        `afterPhotoPath` TEXT,
                        `homeCareSummary` TEXT NOT NULL,
                        `budgetProductsSummary` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `timestampMs` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4: Migration = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `chat_messages` ADD COLUMN `photoId` TEXT")
                db.execSQL("ALTER TABLE `chat_messages` ADD COLUMN `isEncrypted` INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `chat_photos` (
                        `id` TEXT NOT NULL,
                        `moduleKey` TEXT NOT NULL,
                        `encryptedFilePath` TEXT NOT NULL,
                        `encryptedDescription` TEXT NOT NULL,
                        `label` TEXT NOT NULL,
                        `fileSizeBytes` INTEGER NOT NULL,
                        `timestampMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `chat_memory` (
                        `memoryKey` TEXT NOT NULL,
                        `encryptedContent` TEXT NOT NULL,
                        `summarizedUpToMsgId` INTEGER NOT NULL,
                        `updatedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`memoryKey`)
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
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
