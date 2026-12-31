package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
    ],
    version = 1,
    exportSchema = false,
)
abstract class AuraDatabase : RoomDatabase() {
    abstract fun auraDao(): AuraDao

    companion object {
        @Volatile private var INSTANCE: AuraDatabase? = null

        fun getInstance(context: Context): AuraDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AuraDatabase::class.java,
                    "aura_prime.db",
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
