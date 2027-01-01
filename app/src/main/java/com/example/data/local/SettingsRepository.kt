package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppBrand
import com.example.data.model.GeminiModelOption
import com.example.data.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.auraDataStore by preferencesDataStore(name = "aura_prime_prefs")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val API_KEY = stringPreferencesKey("api_key")
        val SELECTED_MODEL = stringPreferencesKey("selected_model")
        val USE_CUSTOM_MODEL = booleanPreferencesKey("use_custom_model")
        val CUSTOM_MODEL_ID = stringPreferencesKey("custom_model_id")
        val MODULE_OVERRIDES = stringPreferencesKey("module_overrides_json")
        val TEMPERATURE = floatPreferencesKey("temperature")
        val MAX_OUTPUT_TOKENS = intPreferencesKey("max_output_tokens")
        val STRUCTURED_JSON = booleanPreferencesKey("structured_json_mode")
        val ACCENT_ID = stringPreferencesKey("accent_id")
        val BRAND_NAME = stringPreferencesKey("brand_name")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_AGE = intPreferencesKey("user_age")
        val USER_GENDER = stringPreferencesKey("user_gender")
        val USER_WEIGHT_KG = floatPreferencesKey("user_weight_kg")
        val SELECTED_GOALS = stringPreferencesKey("selected_goals_csv")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val XP = intPreferencesKey("xp")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val STREAK_FREEZES = intPreferencesKey("streak_freezes")
        val LAST_TASK_DATE = stringPreferencesKey("last_task_completed_date")
        val LAST_BLOAT_SCAN_MS = longPreferencesKey("last_bloat_scan_ms")
        val LAST_SKIN_SCAN_MS = longPreferencesKey("last_skin_scan_ms")
        val LAST_TIER_SCAN_MS = longPreferencesKey("last_tier_scan_ms")
        val BASELINE_SUMMARY_JSON = stringPreferencesKey("baseline_summary_json")
        val BASELINE_TIER = stringPreferencesKey("baseline_tier")
        val BASELINE_SCORE = intPreferencesKey("baseline_score")
        val LAST_BLOAT_SCORE = intPreferencesKey("last_bloat_score")
        val LAST_SKIN_SCORE = intPreferencesKey("last_skin_score")
        val FACE_SHAPE = stringPreferencesKey("face_shape")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val GYM_GOAL = stringPreferencesKey("gym_goal")
        val GYM_DAYS_PER_WEEK = intPreferencesKey("gym_days_per_week")
        val GYM_EQUIPMENT = stringPreferencesKey("gym_equipment")
        val GYM_ADULT_CONFIRMED = booleanPreferencesKey("gym_adult_confirmed")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val GITHUB_REPO = stringPreferencesKey("github_repo")
        val TAN_TARGET_SHADE = stringPreferencesKey("tan_target_shade")
        val TAN_PRODUCT_TYPE = stringPreferencesKey("tan_product_type")
        val TAN_PROGRESS_PERCENT = intPreferencesKey("tan_progress_percent")
        val TAN_ESTIMATED_SHADE = stringPreferencesKey("tan_estimated_shade")
        val CONDITION_ADULT_CONFIRMED = booleanPreferencesKey("condition_adult_confirmed")
    }

    val settingsFlow: Flow<UserSettings> = context.auraDataStore.data.map { prefs ->
        val overridesJson = prefs[Keys.MODULE_OVERRIDES].orEmpty()
        val overridesMap = parseOverrides(overridesJson)
        val goalsCsv = prefs[Keys.SELECTED_GOALS].orEmpty()
        UserSettings(
            apiKey = prefs[Keys.API_KEY].orEmpty(),
            selectedModel = prefs[Keys.SELECTED_MODEL] ?: GeminiModelOption.FLASH_25.modelId,
            useCustomModel = prefs[Keys.USE_CUSTOM_MODEL] ?: false,
            customModelId = prefs[Keys.CUSTOM_MODEL_ID].orEmpty(),
            moduleModelOverrides = overridesMap,
            temperature = prefs[Keys.TEMPERATURE] ?: 0.7f,
            maxOutputTokens = prefs[Keys.MAX_OUTPUT_TOKENS] ?: 2048,
            structuredJsonMode = prefs[Keys.STRUCTURED_JSON] ?: true,
            accentId = prefs[Keys.ACCENT_ID] ?: "gold",
            brandName = prefs[Keys.BRAND_NAME] ?: AppBrand.AURA_PRIME.displayName,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            weightUnit = prefs[Keys.WEIGHT_UNIT] ?: "kg",
            userName = prefs[Keys.USER_NAME].orEmpty(),
            userAge = prefs[Keys.USER_AGE] ?: 22,
            userGender = prefs[Keys.USER_GENDER] ?: "Male",
            userWeightKg = prefs[Keys.USER_WEIGHT_KG] ?: 70f,
            selectedGoals = goalsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet(),
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            xp = prefs[Keys.XP] ?: 120,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 1,
            streakFreezesLeft = prefs[Keys.STREAK_FREEZES] ?: 2,
            lastTaskCompletedDate = prefs[Keys.LAST_TASK_DATE].orEmpty(),
            lastBloatScanMs = prefs[Keys.LAST_BLOAT_SCAN_MS] ?: 0L,
            lastSkinScanMs = prefs[Keys.LAST_SKIN_SCAN_MS] ?: 0L,
            lastTierScanMs = prefs[Keys.LAST_TIER_SCAN_MS] ?: 0L,
            baselineSummaryJson = prefs[Keys.BASELINE_SUMMARY_JSON].orEmpty(),
            baselineTier = prefs[Keys.BASELINE_TIER] ?: "BASELINE",
            baselineScore = prefs[Keys.BASELINE_SCORE] ?: 58,
            lastBloatScore = prefs[Keys.LAST_BLOAT_SCORE] ?: 48,
            lastSkinScore = prefs[Keys.LAST_SKIN_SCORE] ?: 62,
            faceShape = prefs[Keys.FACE_SHAPE] ?: "Oval",
            appLanguage = prefs[Keys.APP_LANGUAGE] ?: "hinglish",
            gymGoal = prefs[Keys.GYM_GOAL] ?: "Recomp",
            gymDaysPerWeek = prefs[Keys.GYM_DAYS_PER_WEEK] ?: 4,
            gymEquipment = prefs[Keys.GYM_EQUIPMENT] ?: "Full Gym",
            gymAdultConfirmed = prefs[Keys.GYM_ADULT_CONFIRMED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 8,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            githubRepo = prefs[Keys.GITHUB_REPO].orEmpty(),
            tanTargetShade = prefs[Keys.TAN_TARGET_SHADE] ?: "GOLDEN",
            tanProductType = prefs[Keys.TAN_PRODUCT_TYPE] ?: "GRADUAL_LOTION",
            tanProgressPercent = prefs[Keys.TAN_PROGRESS_PERCENT] ?: 0,
            tanEstimatedShade = prefs[Keys.TAN_ESTIMATED_SHADE].orEmpty(),
            conditionAdultConfirmed = prefs[Keys.CONDITION_ADULT_CONFIRMED] ?: false,
        )
    }

    suspend fun getSettingsOnce(): UserSettings = settingsFlow.first()

    suspend fun setApiKey(key: String) {
        context.auraDataStore.edit { it[Keys.API_KEY] = key.trim() }
    }

    suspend fun clearApiKey() {
        context.auraDataStore.edit { it[Keys.API_KEY] = "" }
    }

    suspend fun setSelectedModel(modelId: String) {
        context.auraDataStore.edit { it[Keys.SELECTED_MODEL] = modelId }
    }

    suspend fun setCustomModel(enabled: Boolean, modelId: String) {
        context.auraDataStore.edit {
            it[Keys.USE_CUSTOM_MODEL] = enabled
            it[Keys.CUSTOM_MODEL_ID] = modelId.trim()
        }
    }

    suspend fun setModuleModelOverride(moduleKey: String, modelId: String?) {
        context.auraDataStore.edit { prefs ->
            val map = parseOverrides(prefs[Keys.MODULE_OVERRIDES].orEmpty()).toMutableMap()
            if (modelId.isNullOrBlank()) map.remove(moduleKey) else map[moduleKey] = modelId.trim()
            val obj = JSONObject()
            map.forEach { (k, v) -> obj.put(k, v) }
            prefs[Keys.MODULE_OVERRIDES] = obj.toString()
        }
    }

    suspend fun setAdvancedParams(temperature: Float, maxOutputTokens: Int, structuredJson: Boolean) {
        context.auraDataStore.edit {
            it[Keys.TEMPERATURE] = temperature.coerceIn(0.2f, 1.0f)
            it[Keys.MAX_OUTPUT_TOKENS] = maxOutputTokens.coerceIn(256, 8192)
            it[Keys.STRUCTURED_JSON] = structuredJson
        }
    }

    suspend fun setAccent(accentId: String) {
        context.auraDataStore.edit { it[Keys.ACCENT_ID] = accentId }
    }

    suspend fun setBrandName(brandName: String) {
        context.auraDataStore.edit { it[Keys.BRAND_NAME] = brandName }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.auraDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setWeightUnit(unit: String) {
        context.auraDataStore.edit { it[Keys.WEIGHT_UNIT] = unit }
    }

    suspend fun updateProfile(name: String, age: Int, gender: String, weightKg: Float) {
        context.auraDataStore.edit {
            it[Keys.USER_NAME] = name.trim()
            it[Keys.USER_AGE] = age.coerceIn(13, 99)
            it[Keys.USER_GENDER] = gender
            it[Keys.USER_WEIGHT_KG] = weightKg.coerceIn(30f, 250f)
        }
    }

    suspend fun updateGoals(goals: Set<String>) {
        context.auraDataStore.edit { it[Keys.SELECTED_GOALS] = goals.joinToString(",") }
    }

    suspend fun completeOnboarding(baselineJson: String, tier: String, score: Int) {
        context.auraDataStore.edit {
            it[Keys.ONBOARDING_COMPLETED] = true
            it[Keys.BASELINE_SUMMARY_JSON] = baselineJson
            it[Keys.BASELINE_TIER] = tier
            it[Keys.BASELINE_SCORE] = score
        }
    }

    suspend fun addXp(delta: Int) {
        context.auraDataStore.edit {
            val current = it[Keys.XP] ?: 0
            it[Keys.XP] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun markTaskCompletedToday(dateKey: String) {
        context.auraDataStore.edit { prefs ->
            val last = prefs[Keys.LAST_TASK_DATE].orEmpty()
            if (last != dateKey) {
                val streak = prefs[Keys.STREAK_DAYS] ?: 1
                prefs[Keys.STREAK_DAYS] = if (last.isEmpty()) 1 else streak + 1
                prefs[Keys.LAST_TASK_DATE] = dateKey
            }
        }
    }

    suspend fun useStreakFreeze() {
        context.auraDataStore.edit { prefs ->
            val left = prefs[Keys.STREAK_FREEZES] ?: 0
            if (left > 0) prefs[Keys.STREAK_FREEZES] = left - 1
        }
    }

    suspend fun recordModuleScan(moduleKey: String, score: Int?, faceShape: String? = null) {
        val now = System.currentTimeMillis()
        context.auraDataStore.edit { prefs ->
            when (moduleKey) {
                "debloat" -> {
                    prefs[Keys.LAST_BLOAT_SCAN_MS] = now
                    if (score != null) prefs[Keys.LAST_BLOAT_SCORE] = score
                }
                "skin" -> {
                    prefs[Keys.LAST_SKIN_SCAN_MS] = now
                    if (score != null) prefs[Keys.LAST_SKIN_SCORE] = score
                }
                "tier" -> {
                    prefs[Keys.LAST_TIER_SCAN_MS] = now
                    if (score != null) prefs[Keys.BASELINE_SCORE] = score
                }
            }
            if (!faceShape.isNullOrBlank()) prefs[Keys.FACE_SHAPE] = faceShape
        }
    }

    suspend fun updateBaselineTier(tier: String, score: Int) {
        context.auraDataStore.edit {
            it[Keys.BASELINE_TIER] = tier
            it[Keys.BASELINE_SCORE] = score
        }
    }

    suspend fun setAppLanguage(languageCode: String) {
        context.auraDataStore.edit { it[Keys.APP_LANGUAGE] = languageCode }
    }

    suspend fun setGymPreferences(goal: String, daysPerWeek: Int, equipment: String) {
        context.auraDataStore.edit {
            it[Keys.GYM_GOAL] = goal
            it[Keys.GYM_DAYS_PER_WEEK] = daysPerWeek.coerceIn(2, 6)
            it[Keys.GYM_EQUIPMENT] = equipment
        }
    }

    suspend fun setGymAdultConfirmed(confirmed: Boolean) {
        context.auraDataStore.edit { it[Keys.GYM_ADULT_CONFIRMED] = confirmed }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.auraDataStore.edit {
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setGithubRepo(repo: String) {
        context.auraDataStore.edit { it[Keys.GITHUB_REPO] = repo.trim().removePrefix("https://github.com/").trim('/') }
    }

    suspend fun setTanPreferences(targetShade: String, productType: String, progressPercent: Int) {
        context.auraDataStore.edit {
            it[Keys.TAN_TARGET_SHADE] = targetShade
            it[Keys.TAN_PRODUCT_TYPE] = productType
            it[Keys.TAN_PROGRESS_PERCENT] = progressPercent.coerceIn(0, 100)
        }
    }

    suspend fun setTanEstimatedShade(estimatedShade: String) {
        context.auraDataStore.edit {
            it[Keys.TAN_ESTIMATED_SHADE] = estimatedShade.trim()
        }
    }

    suspend fun setConditionAdultConfirmed(confirmed: Boolean) {
        context.auraDataStore.edit {
            it[Keys.CONDITION_ADULT_CONFIRMED] = confirmed
        }
    }

    suspend fun resetAll() {
        context.auraDataStore.edit { it.clear() }
    }

    private fun parseOverrides(raw: String): Map<String, String> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, String>()
            obj.keys().forEach { key ->
                val v = obj.optString(key)
                if (v.isNotBlank()) result[key] = v
            }
            result
        }.getOrDefault(emptyMap())
    }
}
