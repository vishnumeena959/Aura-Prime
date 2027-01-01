package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AuraDao {
    // Photos
    @Query("SELECT * FROM photos ORDER BY timestampMs DESC")
    fun observeAllPhotos(): Flow<List<PhotoEntry>>

    @Query("SELECT * FROM photos WHERE isHidden = 0 ORDER BY timestampMs DESC")
    fun observeVisiblePhotos(): Flow<List<PhotoEntry>>

    @Query("SELECT * FROM photos ORDER BY timestampMs DESC")
    suspend fun getAllPhotosOnce(): List<PhotoEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: PhotoEntry): Long

    @Query("UPDATE photos SET isHidden = :hidden WHERE id = :id")
    suspend fun setPhotoHidden(id: Long, hidden: Boolean)

    @Query("UPDATE photos SET fileSizeBytes = :size WHERE id = :id")
    suspend fun updatePhotoSize(id: Long, size: Long)

    @Delete
    suspend fun deletePhoto(photo: PhotoEntry)

    // Analysis Cache
    @Query("SELECT * FROM analysis_cache")
    fun observeAllAnalyses(): Flow<List<AnalysisRecord>>

    @Query("SELECT * FROM analysis_cache WHERE moduleKey = :moduleKey LIMIT 1")
    suspend fun getAnalysis(moduleKey: String): AnalysisRecord?

    @Query("SELECT * FROM analysis_cache")
    suspend fun getAllAnalysesOnce(): List<AnalysisRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnalysis(record: AnalysisRecord)

    // Daily Tasks
    @Query("SELECT * FROM daily_tasks WHERE dateKey = :dateKey ORDER BY isCompleted ASC, id ASC")
    fun observeTasksForDate(dateKey: String): Flow<List<DailyTaskEntity>>

    @Query("SELECT * FROM daily_tasks ORDER BY createdAtMs DESC LIMIT 100")
    fun observeRecentTasks(): Flow<List<DailyTaskEntity>>

    @Query("SELECT * FROM daily_tasks")
    suspend fun getAllTasksOnce(): List<DailyTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: DailyTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<DailyTaskEntity>)

    @Query("UPDATE daily_tasks SET isCompleted = :completed WHERE id = :id")
    suspend fun setTaskCompleted(id: Long, completed: Boolean)

    @Query("DELETE FROM daily_tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)

    // Chat Messages
    @Query("SELECT * FROM chat_messages WHERE moduleKey = :moduleKey ORDER BY timestampMs ASC")
    fun observeChatForModule(moduleKey: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE moduleKey = :moduleKey ORDER BY timestampMs ASC")
    suspend fun getChatForModuleOnce(moduleKey: String): List<ChatMessageEntity>

    @Query("SELECT * FROM chat_messages")
    suspend fun getAllChatsOnce(): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(msg: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE moduleKey = :moduleKey")
    suspend fun clearChatForModule(moduleKey: String)

    @Query("UPDATE chat_messages SET photoId = NULL WHERE photoId = :photoId")
    suspend fun detachPhotoFromMessages(photoId: String)

    // Chat Photos (encrypted per-chat attachments)
    @Query("SELECT * FROM chat_photos WHERE moduleKey = :moduleKey ORDER BY timestampMs ASC")
    fun observeChatPhotosForModule(moduleKey: String): Flow<List<ChatPhotoEntity>>

    @Query("SELECT * FROM chat_photos WHERE moduleKey = :moduleKey ORDER BY timestampMs ASC")
    suspend fun getChatPhotosForModuleOnce(moduleKey: String): List<ChatPhotoEntity>

    @Query("SELECT * FROM chat_photos WHERE id = :id LIMIT 1")
    suspend fun getChatPhotoById(id: String): ChatPhotoEntity?

    @Query("SELECT * FROM chat_photos ORDER BY timestampMs ASC")
    suspend fun getAllChatPhotosOnce(): List<ChatPhotoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatPhoto(photo: ChatPhotoEntity)

    @Query("DELETE FROM chat_photos WHERE id = :id")
    suspend fun deleteChatPhotoById(id: String)

    @Query("DELETE FROM chat_photos WHERE moduleKey = :moduleKey")
    suspend fun clearChatPhotosForModule(moduleKey: String)

    @Query("DELETE FROM chat_photos")
    suspend fun clearAllChatPhotos()

    // Chat Memory (encrypted running summaries + About me + one-time notice flag)
    @Query("SELECT * FROM chat_memory WHERE memoryKey = :key LIMIT 1")
    fun observeChatMemory(key: String): Flow<ChatMemoryEntity?>

    @Query("SELECT * FROM chat_memory WHERE memoryKey = :key LIMIT 1")
    suspend fun getChatMemoryOnce(key: String): ChatMemoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChatMemory(memory: ChatMemoryEntity)

    @Query("DELETE FROM chat_memory WHERE memoryKey = :key")
    suspend fun deleteChatMemory(key: String)

    @Query("DELETE FROM chat_memory")
    suspend fun clearAllChatMemory()

    // Metrics
    @Query("SELECT * FROM metric_logs WHERE metricType = :type ORDER BY timestampMs ASC")
    fun observeMetricsByType(type: String): Flow<List<MetricLogEntity>>

    @Query("SELECT * FROM metric_logs ORDER BY timestampMs ASC")
    fun observeAllMetrics(): Flow<List<MetricLogEntity>>

    @Query("SELECT * FROM metric_logs")
    suspend fun getAllMetricsOnce(): List<MetricLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetric(metric: MetricLogEntity)

    // Workout Logs
    @Query("SELECT * FROM workout_logs ORDER BY timestampMs DESC LIMIT 100")
    fun observeWorkoutLogs(): Flow<List<WorkoutLogEntity>>

    @Query("SELECT MAX(weightKg) FROM workout_logs WHERE exerciseName = :exerciseName")
    suspend fun getMaxWeightForExercise(exerciseName: String): Float?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutLogEntity)

    @Query("SELECT * FROM workout_logs ORDER BY timestampMs DESC")
    suspend fun getAllWorkoutsOnce(): List<WorkoutLogEntity>

    // Plan Exercises (from S/A/B/C/F tier list)
    @Query("SELECT * FROM plan_exercises ORDER BY addedAtMs DESC")
    fun observePlanExercises(): Flow<List<PlanExerciseEntity>>

    @Query("SELECT * FROM plan_exercises ORDER BY addedAtMs DESC")
    suspend fun getAllPlanExercisesOnce(): List<PlanExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanExercise(exercise: PlanExerciseEntity)

    @Query("DELETE FROM plan_exercises WHERE id = :id")
    suspend fun deletePlanExerciseById(id: Long)

    // Feature Condition Scores (no attractiveness ratings)
    @Query("SELECT * FROM feature_condition_scores ORDER BY timestampMs DESC")
    fun observeConditionScores(): Flow<List<FeatureConditionScoreEntity>>

    @Query("SELECT * FROM feature_condition_scores ORDER BY timestampMs DESC")
    suspend fun getAllConditionScoresOnce(): List<FeatureConditionScoreEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConditionScore(score: FeatureConditionScoreEntity): Long

    @Query("DELETE FROM feature_condition_scores WHERE id = :id")
    suspend fun deleteConditionScoreById(id: Long)

    // Bookmarks & Custom Hacks
    @Query("SELECT * FROM bookmarked_hacks ORDER BY savedAtMs DESC")
    fun observeBookmarks(): Flow<List<HackBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: HackBookmarkEntity)

    @Query("DELETE FROM bookmarked_hacks WHERE hackId = :hackId")
    suspend fun deleteBookmark(hackId: String)

    @Query("SELECT * FROM custom_hacks ORDER BY createdAtMs DESC")
    fun observeCustomHacks(): Flow<List<CustomHackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomHack(hack: CustomHackEntity)

    // Reset all tables
    @Query("DELETE FROM photos") suspend fun clearPhotos()
    @Query("DELETE FROM analysis_cache") suspend fun clearAnalyses()
    @Query("DELETE FROM daily_tasks") suspend fun clearTasks()
    @Query("DELETE FROM chat_messages") suspend fun clearChats()
    @Query("DELETE FROM metric_logs") suspend fun clearMetrics()
    @Query("DELETE FROM workout_logs") suspend fun clearWorkouts()
    @Query("DELETE FROM plan_exercises") suspend fun clearPlanExercises()
    @Query("DELETE FROM feature_condition_scores") suspend fun clearConditionScores()
    @Query("DELETE FROM bookmarked_hacks") suspend fun clearBookmarks()
    @Query("DELETE FROM custom_hacks") suspend fun clearCustomHacks()
}
