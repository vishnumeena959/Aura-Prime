package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "photos")
data class PhotoEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val filePath: String,
    val tag: String, // "debloat", "skin", "tier", "body", "teeth", "hair", "beard", "audit", "baseline"
    val dateLabel: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val score: Int? = null,
    val note: String = "",
    val isHidden: Boolean = false,
    val fileSizeBytes: Long = 0L,
)

@Entity(tableName = "analysis_cache")
data class AnalysisRecord(
    @PrimaryKey val moduleKey: String,
    val jsonResult: String,
    val photoPath: String? = null,
    val modelUsed: String = "",
    val primaryScore: Int? = null,
    val timestampMs: Long = System.currentTimeMillis(),
    val feedbackAngle: Int = 0,
)

@Entity(tableName = "daily_tasks")
data class DailyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val detail: String,
    val category: String, // skin, debloat, gym, posture, grooming, style, teeth, hardmaxxing
    val xpReward: Int = 20,
    val durationSec: Int = 120,
    val isCompleted: Boolean = false,
    val dateKey: String,
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleKey: String,
    val role: String, // "user" or "model"
    val text: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val photoId: String? = null,
    @ColumnInfo(defaultValue = "0") val isEncrypted: Boolean = false,
)

@Entity(tableName = "metric_logs")
data class MetricLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val metricType: String, // "bloat", "skin", "tier", "weight"
    val value: Float,
    val dateLabel: String,
    val timestampMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseName: String,
    val weightKg: Float,
    val reps: Int,
    val isPr: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "bookmarked_hacks")
data class HackBookmarkEntity(
    @PrimaryKey val hackId: String,
    val title: String,
    val category: String,
    val oneLiner: String,
    val whyItWorks: String,
    val apply30s: String,
    val savedAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "custom_hacks")
data class CustomHackEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val oneLiner: String,
    val whyItWorks: String,
    val apply30s: String,
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "plan_exercises")
data class PlanExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseName: String,
    val muscleGroup: String,
    val tier: String,
    val sets: String,
    val reps: String,
    val restSec: Int,
    val formCue: String,
    val safetyNote: String,
    val addedAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "feature_condition_scores")
data class FeatureConditionScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val featureKey: String, // eyes, eyebrows, teeth, lips, skin, hair, beard
    val currentScore: Float, // 0..10 estimate
    val potentialScore: Float, // 0..10 estimate
    val timeRange: String,
    val beforePhotoPath: String? = null,
    val afterPhotoPath: String? = null,
    val homeCareSummary: String = "",
    val budgetProductsSummary: String = "",
    val notes: String = "",
    val timestampMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "chat_photos")
data class ChatPhotoEntity(
    @PrimaryKey val id: String,
    val moduleKey: String,
    val encryptedFilePath: String,
    val encryptedDescription: String,
    val label: String,
    val fileSizeBytes: Long,
    val timestampMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "chat_memory")
data class ChatMemoryEntity(
    @PrimaryKey val memoryKey: String, // "about_me", "summary_<moduleKey>", "meta_photo_notice_shown"
    val encryptedContent: String,
    val summarizedUpToMsgId: Long = 0L,
    val updatedAtMs: Long = System.currentTimeMillis(),
)
