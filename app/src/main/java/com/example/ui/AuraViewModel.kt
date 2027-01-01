package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AuraPrimeApplication
import com.example.data.ConditionFeature
import com.example.data.ReminderHelper
import com.example.data.SeedContent
import com.example.data.UpdateCheckState
import com.example.data.UpdateManager
import com.example.data.local.AnalysisRecord
import com.example.data.local.ChatCrypto
import com.example.data.local.ChatMemoryEntity
import com.example.data.local.ChatMemoryHelper
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatPhotoEntity
import com.example.data.local.CustomHackEntity
import com.example.data.local.DailyTaskEntity
import com.example.data.local.DecryptedChatPhoto
import com.example.data.local.FeatureConditionScoreEntity
import com.example.data.local.HackBookmarkEntity
import com.example.data.local.MetricLogEntity
import com.example.data.local.PhotoEntry
import com.example.data.local.PlanExerciseEntity
import com.example.data.local.WorkoutLogEntity
import com.example.data.model.AiModule
import com.example.data.model.AppLanguage
import com.example.data.model.HackItem
import com.example.data.model.TieredExercise
import com.example.data.model.UserSettings
import com.example.data.network.AiPrompts
import com.example.data.network.GeminiErrorType
import com.example.data.network.GeminiResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface ConnectionTestState {
    data object Idle : ConnectionTestState
    data object Testing : ConnectionTestState
    data class Connected(val model: String) : ConnectionTestState
    data class Failed(val message: String) : ConnectionTestState
}

data class ModuleUiState(
    val isLoading: Boolean = false,
    val progressText: String = "",
    val error: String? = null,
    val errorType: GeminiErrorType? = null,
    val isOfflineFallback: Boolean = false,
    val previewImagePath: String? = null,
    val isGeneratingPreview: Boolean = false,
    val previewError: String? = null,
)

data class AskAiSheetState(
    val isOpen: Boolean = false,
    val module: AiModule = AiModule.SKIN,
    val attachedContextJson: String = "",
    val attachedPhotoPath: String? = null,
    val quickQuestion: String = "",
    val pendingPhotoUri: Uri? = null,
    val referencedPhotoId: String? = null,
    val showPhotoNotice: Boolean = false,
    val isSending: Boolean = false,
    val error: String? = null,
)

class AuraViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AuraPrimeApplication
    val dao = app.database.auraDao()
    val settingsRepo = app.settingsRepo
    val photoVault = app.photoVault
    private val chatPhotoVault = app.chatPhotoVault
    private val gemini = app.geminiClient
    private val updateManager = UpdateManager(application)

    private val dateKeyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayDateFormat = SimpleDateFormat("dd MMM", Locale.US)

    val todayKey: String get() = dateKeyFormat.format(Date())
    private fun todayDisplay(): String = displayDateFormat.format(Date())

    val settings: StateFlow<UserSettings> = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    val visiblePhotos: StateFlow<List<PhotoEntry>> = dao.observeVisiblePhotos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPhotos: StateFlow<List<PhotoEntry>> = dao.observeAllPhotos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAnalyses: StateFlow<Map<String, AnalysisRecord>> = dao.observeAllAnalyses()
        .map { list -> list.associateBy { it.moduleKey } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val todayTasks: StateFlow<List<DailyTaskEntity>> = dao.observeTasksForDate(todayKey)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentTasks: StateFlow<List<DailyTaskEntity>> = dao.observeRecentTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMetrics: StateFlow<List<MetricLogEntity>> = dao.observeAllMetrics()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workoutLogs: StateFlow<List<WorkoutLogEntity>> = dao.observeWorkoutLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val planExercises: StateFlow<List<PlanExerciseEntity>> = dao.observePlanExercises()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val conditionScores: StateFlow<List<FeatureConditionScoreEntity>> = dao.observeConditionScores()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<Set<String>> = dao.observeBookmarks()
        .map { list -> list.map { it.hackId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val customHacks: StateFlow<List<HackItem>> = dao.observeCustomHacks()
        .map { list ->
            list.map {
                HackItem(it.id, it.category, it.title, it.oneLiner, it.whyItWorks, it.apply30s, isAiGenerated = true)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _moduleStates = MutableStateFlow<Map<String, ModuleUiState>>(emptyMap())
    val moduleStates: StateFlow<Map<String, ModuleUiState>> = _moduleStates.asStateFlow()

    private val _connectionState = MutableStateFlow<ConnectionTestState>(ConnectionTestState.Idle)
    val connectionState: StateFlow<ConnectionTestState> = _connectionState.asStateFlow()

    private val _askAiState = MutableStateFlow(AskAiSheetState())
    val askAiState: StateFlow<AskAiSheetState> = _askAiState.asStateFlow()

    val aboutMeMemory: StateFlow<String> = dao.observeChatMemory(ChatMemoryHelper.ABOUT_ME_KEY)
        .map { entity ->
            if (entity == null) "" else ChatCrypto.decryptStringOrLegacy(entity.encryptedContent).orEmpty()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    private val _decryptedChatPhotoBytes = MutableStateFlow<Map<String, ByteArray>>(emptyMap())
    val decryptedChatPhotoBytes: StateFlow<Map<String, ByteArray>> = _decryptedChatPhotoBytes.asStateFlow()

    private val _storageBytes = MutableStateFlow(0L)
    val storageBytes: StateFlow<Long> = _storageBytes.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)
    val updateState: StateFlow<UpdateCheckState> = _updateState.asStateFlow()

    init {
        viewModelScope.launch {
            refreshStorageBytes()
            seedTodayTasksIfEmpty()
        }
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun clearMessage() {
        _toastMessage.value = null
    }

    fun refreshStorageBytes() {
        _storageBytes.value = photoVault.getTotalStorageBytes()
    }

    fun isOnline(): Boolean = gemini.isOnline()

    fun observeChat(moduleKey: String): Flow<List<ChatMessageEntity>> =
        dao.observeChatForModule(moduleKey).map { list ->
            list.map { msg ->
                val readable = ChatCrypto.decryptStringOrLegacy(msg.text)
                    ?: "[Encrypted message is not available on this device.]"
                msg.copy(text = readable)
            }
        }

    fun observeChatPhotos(moduleKey: String): Flow<List<DecryptedChatPhoto>> =
        dao.observeChatPhotosForModule(moduleKey).map { list ->
            list.map { photo ->
                val desc = ChatCrypto.decryptStringOrLegacy(photo.encryptedDescription)
                    ?: "Description unavailable on this device."
                DecryptedChatPhoto(
                    id = photo.id,
                    moduleKey = photo.moduleKey,
                    encryptedFilePath = photo.encryptedFilePath,
                    label = photo.label,
                    description = desc,
                    timestampMs = photo.timestampMs,
                    fileAvailable = File(photo.encryptedFilePath).exists(),
                )
            }
        }

    fun observeChatSummary(moduleKey: String): Flow<String> =
        dao.observeChatMemory(ChatMemoryHelper.summaryKeyFor(moduleKey)).map { entity ->
            if (entity == null) "" else ChatCrypto.decryptStringOrLegacy(entity.encryptedContent)
                ?: "[Saved summary unavailable on this device.]"
        }

    private suspend fun seedTodayTasksIfEmpty() {
        val current = dao.getAllTasksOnce().filter { it.dateKey == todayKey }
        if (current.isEmpty()) {
            val s = settingsRepo.getSettingsOnce()
            val seeded = SeedContent.generateDefaultTasks(s.selectedGoals, todayKey)
            dao.insertTasks(seeded)
        }
        // Ensure baseline metric chart has initial points if brand new
        val existingMetrics = dao.getAllMetricsOnce()
        if (existingMetrics.isEmpty()) {
            val date = todayDisplay()
            val s = settingsRepo.getSettingsOnce()
            dao.insertMetric(MetricLogEntity(metricType = "bloat", value = s.lastBloatScore.toFloat(), dateLabel = date))
            dao.insertMetric(MetricLogEntity(metricType = "skin", value = s.lastSkinScore.toFloat(), dateLabel = date))
            dao.insertMetric(MetricLogEntity(metricType = "tier", value = s.baselineScore.toFloat(), dateLabel = date))
            dao.insertMetric(MetricLogEntity(metricType = "weight", value = s.userWeightKg, dateLabel = date))
        }
    }

    fun updateModuleState(key: String, transform: (ModuleUiState) -> ModuleUiState) {
        val map = _moduleStates.value.toMutableMap()
        map[key] = transform(map[key] ?: ModuleUiState())
        _moduleStates.value = map
    }

    fun createCameraCaptureUri(): Pair<Uri, File> {
        val file = photoVault.createCameraOutputFile()
        val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
        return uri to file
    }

    fun savePhotoAndAnalyze(
        uri: Uri,
        module: AiModule,
        tag: String = module.key,
        extraContext: String = "",
        skipAiIfNoKey: Boolean = false,
    ) {
        viewModelScope.launch {
            updateModuleState(module.key) {
                it.copy(isLoading = true, progressText = "Photo 1024px pe compress kar raha hoon…", error = null, errorType = null)
            }
            try {
                val (path, bytes) = photoVault.saveCompressedFromUri(uri, tag)
                val photoId = dao.insertPhoto(
                    PhotoEntry(
                        filePath = path,
                        tag = tag,
                        dateLabel = todayDisplay(),
                        fileSizeBytes = bytes,
                    )
                )
                refreshStorageBytes()
                val s = settingsRepo.getSettingsOnce()
                if (skipAiIfNoKey && !s.hasApiKey) {
                    updateModuleState(module.key) { it.copy(isLoading = false, progressText = "") }
                    showMessage("Photo vault me save ho gayi. AI scan ke liye API key add karo.")
                    return@launch
                }
                if (photoId > 0) {
                    runModuleAnalysis(module = module, photoPath = path, extraContext = extraContext, feedbackAngle = 0)
                }
            } catch (e: Exception) {
                updateModuleState(module.key) {
                    it.copy(
                        isLoading = false,
                        progressText = "",
                        error = e.localizedMessage ?: "Photo load karne me problem aayi.",
                        errorType = GeminiErrorType.PHOTO_ISSUE
                    )
                }
            }
        }
    }

    fun saveOnboardingPhoto(uri: Uri, tag: String, onSaved: (String) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val (path, bytes) = photoVault.saveCompressedFromUri(uri, tag)
                dao.insertPhoto(PhotoEntry(filePath = path, tag = tag, dateLabel = todayDisplay(), fileSizeBytes = bytes))
                refreshStorageBytes()
                path
            }.onSuccess { onSaved(it) }
                .onFailure { showMessage(it.localizedMessage ?: "Photo save nahi hui") }
        }
    }

    fun runModuleAnalysis(
        module: AiModule,
        photoPath: String? = null,
        extraContext: String = "",
        feedbackAngle: Int = 0,
    ) {
        viewModelScope.launch {
            val s = settingsRepo.getSettingsOnce()
            val cached = dao.getAnalysis(module.key)
            val resolvedPhotoPath = photoPath ?: cached?.photoPath

            if (!gemini.isOnline()) {
                updateModuleState(module.key) {
                    it.copy(
                        isLoading = false,
                        isOfflineFallback = cached != null,
                        error = if (cached != null) "Offline ho — cached last result dikha raha hai." else "Offline ho bhai. Internet on karke retry karo.",
                        errorType = GeminiErrorType.OFFLINE,
                    )
                }
                return@launch
            }

            if (!s.hasApiKey) {
                updateModuleState(module.key) {
                    it.copy(
                        isLoading = false,
                        error = "API key add karo — Settings → AI Engine kholo.",
                        errorType = GeminiErrorType.MISSING_KEY,
                    )
                }
                return@launch
            }

            val loadingCopy = when (module) {
                AiModule.DEBLOAT -> "Puffiness aur lymph zones map kar raha hoon…"
                AiModule.SKIN -> "Acne, pores aur barrier scan ho raha hai…"
                AiModule.TIER -> "Estimating visible, changeable condition (no ratings/tiers)…"
                AiModule.TEETH -> "Shade scale (A1-B1) aur stains check ho rahe hain…"
                AiModule.HAIRSTYLE -> "Face shape aur hairline map kar raha hoon…"
                AiModule.BEARD -> "Beard density aur jawline line map ho rahi hai…"
                AiModule.AUDIT -> "Brutal look-killers rank kar raha hoon…"
                AiModule.GYM -> "Building your workout split & realistic milestones…"
                AiModule.TAN -> "Estimating undertone & cosmetic fake-tan shade…"
                else -> "${module.title} analyze kar raha hoon…"
            }
            updateModuleState(module.key) {
                it.copy(isLoading = true, progressText = loadingCopy, error = null, errorType = null, isOfflineFallback = false)
            }

            val imageList = if (!resolvedPhotoPath.isNullOrBlank() && File(resolvedPhotoPath).exists()) {
                runCatching { listOf(photoVault.fileToCompressedBase64(resolvedPhotoPath)) }.getOrDefault(emptyList())
            } else emptyList()

            val sys = AiPrompts.baseSystemInstruction(
                s,
                angleNote = when (feedbackAngle) {
                    1 -> "User ko pichla plan boring laga. Fresh, unconventional but safe high-ROI strategy do."
                    2 -> "Time-saver minimal version do."
                    else -> ""
                }
            )
            val prompt = AiPrompts.modulePrompt(module, extraContext, feedbackAngle)

            when (val res = gemini.generateStructuredAnalysis(s, module.key, sys, prompt, imageList)) {
                is GeminiResult.Success -> {
                    val jsonObj = runCatching { JSONObject(res.data) }.getOrNull()
                    val photoErr = jsonObj?.optString("error_photo").orEmpty()
                    if (photoErr.isNotBlank()) {
                        val reason = jsonObj?.optString("reason")
                            ?.ifBlank { "Photo clear nahi hai, dobara lo." }
                            ?: "Photo clear nahi hai, dobara lo."
                        updateModuleState(module.key) {
                            it.copy(isLoading = false, progressText = "", error = reason, errorType = GeminiErrorType.PHOTO_ISSUE)
                        }
                        return@launch
                    }

                    val primaryScore = extractScore(module, jsonObj)
                    val faceShape = jsonObj?.optString("face_shape").takeIf { !it.isNullOrBlank() }
                    dao.upsertAnalysis(
                        AnalysisRecord(
                            moduleKey = module.key,
                            jsonResult = res.data,
                            photoPath = resolvedPhotoPath,
                            modelUsed = res.modelUsed,
                            primaryScore = primaryScore,
                            timestampMs = System.currentTimeMillis(),
                            feedbackAngle = feedbackAngle,
                        )
                    )
                    settingsRepo.recordModuleScan(module.key, primaryScore, faceShape)
                    if (module == AiModule.TAN) {
                        val estShade = jsonObj?.optString("recommended_shade").orEmpty()
                        if (estShade.isNotBlank()) settingsRepo.setTanEstimatedShade(estShade)
                    }
                    if (module == AiModule.TIER && jsonObj != null) {
                        val arr = jsonObj.optJSONArray("features")
                        if (arr != null && arr.length() > 0) {
                            for (i in 0 until arr.length()) {
                                val item = arr.optJSONObject(i) ?: continue
                                val rawKey = item.optString("key").trim().lowercase(Locale.US)
                                if (rawKey.isBlank()) continue
                                val feat = ConditionFeature.fromKey(rawKey)
                                val cur = item.optDouble("current_score", feat.defaultCurrent.toDouble()).toFloat().coerceIn(1f, 10f)
                                val pot = maxOf(cur, item.optDouble("potential_score", feat.defaultPotential.toDouble()).toFloat().coerceIn(1f, 10f))
                                val homeList = mutableListOf<String>()
                                item.optJSONArray("home_care")?.let { hc ->
                                    for (j in 0 until hc.length()) {
                                        val str = hc.optString(j)
                                        if (str.isNotBlank()) homeList.add(str)
                                    }
                                }
                                val prodList = mutableListOf<String>()
                                item.optJSONArray("budget_products")?.let { bp ->
                                    for (j in 0 until bp.length()) {
                                        val str = bp.optString(j)
                                        if (str.isNotBlank()) prodList.add(str)
                                    }
                                }
                                dao.insertConditionScore(
                                    FeatureConditionScoreEntity(
                                        featureKey = feat.key,
                                        currentScore = cur,
                                        potentialScore = pot,
                                        timeRange = item.optString("time_range").ifBlank { feat.realisticTimeRange },
                                        beforePhotoPath = resolvedPhotoPath,
                                        afterPhotoPath = null,
                                        homeCareSummary = homeList.joinToString(" • "),
                                        budgetProductsSummary = prodList.joinToString(" • "),
                                        notes = item.optString("observation").ifBlank { "Photo & lighting estimate only — not a diagnosis." },
                                    )
                                )
                            }
                        }
                    }
                    if (primaryScore != null) {
                        when (module) {
                            AiModule.DEBLOAT -> dao.insertMetric(MetricLogEntity(metricType = "bloat", value = primaryScore.toFloat(), dateLabel = todayDisplay()))
                            AiModule.SKIN -> dao.insertMetric(MetricLogEntity(metricType = "skin", value = primaryScore.toFloat(), dateLabel = todayDisplay()))
                            else -> Unit
                        }
                    }
                    settingsRepo.addXp(30)
                    updateModuleState(module.key) { it.copy(isLoading = false, progressText = "", error = null) }
                    showMessage(if (module == AiModule.TIER) "Condition estimates saved to Progress · +30 XP" else "${module.title} updated · +30 XP")
                }
                is GeminiResult.Error -> {
                    updateModuleState(module.key) {
                        it.copy(
                            isLoading = false,
                            progressText = "",
                            error = res.message,
                            errorType = res.errorType,
                            isOfflineFallback = res.errorType == GeminiErrorType.OFFLINE && cached != null,
                        )
                    }
                }
            }
        }
    }

    fun generateUpgradedPreview(module: AiModule, photoPath: String, prompt: String) {
        if (module == AiModule.GYM) {
            showMessage("Realistic milestones only — future body photos are disabled.")
            return
        }
        viewModelScope.launch {
            val s = settingsRepo.getSettingsOnce()
            if (!s.hasApiKey) {
                updateModuleState(module.key) { it.copy(previewError = "API key add karo Settings me.") }
                return@launch
            }
            updateModuleState(module.key) { it.copy(isGeneratingPreview = true, previewError = null) }
            try {
                val b64 = photoVault.fileToCompressedBase64(photoPath, maxDimension = 768, quality = 78)
                when (val res = gemini.generateImagePreview(s, b64, prompt)) {
                    is GeminiResult.Success -> {
                        val (savedPath, size) = photoVault.saveBase64Image(res.data, "${module.key}_preview")
                        dao.insertPhoto(PhotoEntry(filePath = savedPath, tag = "${module.key}_preview", dateLabel = todayDisplay(), fileSizeBytes = size, note = "AI 'Aise dikhoge' preview"))
                        refreshStorageBytes()
                        updateModuleState(module.key) { it.copy(isGeneratingPreview = false, previewImagePath = savedPath, previewError = null) }
                    }
                    is GeminiResult.Error -> {
                        updateModuleState(module.key) { it.copy(isGeneratingPreview = false, previewError = res.message) }
                    }
                }
            } catch (e: Exception) {
                updateModuleState(module.key) { it.copy(isGeneratingPreview = false, previewError = e.localizedMessage ?: "Preview fail hua.") }
            }
        }
    }

    fun generateFreshAiHacks() {
        viewModelScope.launch {
            val s = settingsRepo.getSettingsOnce()
            if (!s.hasApiKey) {
                showMessage("API key add karo naye AI hacks ke liye.")
                return@launch
            }
            updateModuleState(AiModule.HACKS.key) { it.copy(isLoading = true, progressText = "Naye hacks bana raha hoon…", error = null) }
            val sys = AiPrompts.baseSystemInstruction(s)
            val prompt = AiPrompts.modulePrompt(AiModule.HACKS)
            when (val res = gemini.generateStructuredAnalysis(s, AiModule.HACKS.key, sys, prompt)) {
                is GeminiResult.Success -> {
                    runCatching {
                        val arr = JSONObject(res.data).optJSONArray("hacks") ?: JSONArray()
                        for (i in 0 until arr.length()) {
                            val item = arr.optJSONObject(i) ?: continue
                            dao.insertCustomHack(
                                CustomHackEntity(
                                    id = "ai_${System.currentTimeMillis()}_$i",
                                    category = item.optString("category", "Grooming"),
                                    title = item.optString("title", "Quick Hack"),
                                    oneLiner = item.optString("one_liner"),
                                    whyItWorks = item.optString("why_it_works"),
                                    apply30s = item.optString("apply_30s"),
                                )
                            )
                        }
                    }
                    updateModuleState(AiModule.HACKS.key) { it.copy(isLoading = false, progressText = "") }
                    showMessage("Naye AI hacks add ho gaye!")
                }
                is GeminiResult.Error -> {
                    updateModuleState(AiModule.HACKS.key) { it.copy(isLoading = false, error = res.message, errorType = res.errorType) }
                }
            }
        }
    }

    fun generateDailyTasksWithAi() {
        viewModelScope.launch {
            val s = settingsRepo.getSettingsOnce()
            if (!s.hasApiKey) {
                dao.insertTasks(SeedContent.generateDefaultTasks(s.selectedGoals, todayKey))
                showMessage("Default tasks refresh ho gaye. AI personalized tasks ke liye key add karo.")
                return@launch
            }
            updateModuleState(AiModule.TASKS.key) { it.copy(isLoading = true, progressText = "Aaj ke tasks customize ho rahe hain…", error = null) }
            val sys = AiPrompts.baseSystemInstruction(s)
            val prompt = AiPrompts.modulePrompt(AiModule.TASKS, "Goals: ${s.selectedGoals.joinToString(", ")}, FaceShape: ${s.faceShape}, Tier: ${s.baselineTier}")
            when (val res = gemini.generateStructuredAnalysis(s, AiModule.TASKS.key, sys, prompt)) {
                is GeminiResult.Success -> {
                    val inserted = runCatching {
                        val arr = JSONObject(res.data).optJSONArray("tasks") ?: JSONArray()
                        val list = mutableListOf<DailyTaskEntity>()
                        for (i in 0 until arr.length()) {
                            val t = arr.optJSONObject(i) ?: continue
                            list.add(
                                DailyTaskEntity(
                                    title = t.optString("title"),
                                    detail = t.optString("detail"),
                                    category = t.optString("category", "grooming"),
                                    xpReward = t.optInt("xp", 20),
                                    durationSec = t.optInt("duration_sec", 120),
                                    dateKey = todayKey,
                                )
                            )
                        }
                        if (list.isNotEmpty()) dao.insertTasks(list)
                        list.size
                    }.getOrDefault(0)
                    updateModuleState(AiModule.TASKS.key) { it.copy(isLoading = false, progressText = "") }
                    showMessage(if (inserted > 0) "$inserted AI tasks aaj ke plan me add!" else "Tasks ready.")
                }
                is GeminiResult.Error -> {
                    updateModuleState(AiModule.TASKS.key) { it.copy(isLoading = false, error = res.message, errorType = res.errorType) }
                }
            }
        }
    }

    // Ask AI Sheet
    fun openAskAi(module: AiModule, contextJson: String = "", photoPath: String? = null, quickQuestion: String = "") {
        _askAiState.value = AskAiSheetState(
            isOpen = true,
            module = module,
            attachedContextJson = contextJson,
            attachedPhotoPath = photoPath,
            quickQuestion = quickQuestion,
            pendingPhotoUri = null,
            referencedPhotoId = null,
            showPhotoNotice = false,
        )
        viewModelScope.launch {
            val noticeShown = dao.getChatMemoryOnce(ChatMemoryHelper.PHOTO_NOTICE_KEY) != null
            if (!noticeShown && _askAiState.value.isOpen && _askAiState.value.module == module) {
                _askAiState.value = _askAiState.value.copy(showPhotoNotice = true)
            }
        }
    }

    fun dismissPhotoNotice() {
        _askAiState.value = _askAiState.value.copy(showPhotoNotice = false)
        viewModelScope.launch {
            dao.upsertChatMemory(
                ChatMemoryEntity(
                    memoryKey = ChatMemoryHelper.PHOTO_NOTICE_KEY,
                    encryptedContent = ChatCrypto.encryptString("shown"),
                )
            )
        }
    }

    fun createChatCameraUri(): Pair<Uri, File> {
        val file = chatPhotoVault.createCameraOutputFile()
        val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
        return uri to file
    }

    fun setAskAiPendingPhoto(uri: Uri?) {
        _askAiState.value = _askAiState.value.copy(pendingPhotoUri = uri, error = null)
    }

    fun setAskAiReferencedPhoto(photoId: String?) {
        _askAiState.value = _askAiState.value.copy(referencedPhotoId = photoId)
    }

    fun loadChatPhotoBytes(photoId: String, encryptedPath: String) {
        if (_decryptedChatPhotoBytes.value.containsKey(photoId)) return
        viewModelScope.launch {
            val bytes = chatPhotoVault.readDecryptedBytes(encryptedPath) ?: return@launch
            val updated = _decryptedChatPhotoBytes.value.toMutableMap()
            updated[photoId] = bytes
            _decryptedChatPhotoBytes.value = updated
        }
    }

    fun saveAboutMeMemory(text: String) {
        val clean = text.trim().take(600)
        viewModelScope.launch {
            if (clean.isEmpty()) {
                dao.deleteChatMemory(ChatMemoryHelper.ABOUT_ME_KEY)
                showMessage("About me memory cleared.")
            } else {
                dao.upsertChatMemory(
                    ChatMemoryEntity(
                        memoryKey = ChatMemoryHelper.ABOUT_ME_KEY,
                        encryptedContent = ChatCrypto.encryptString(clean),
                        updatedAtMs = System.currentTimeMillis(),
                    )
                )
                showMessage("About me memory saved locally & encrypted.")
            }
        }
    }

    fun deleteAboutMeMemory() {
        viewModelScope.launch {
            dao.deleteChatMemory(ChatMemoryHelper.ABOUT_ME_KEY)
            showMessage("About me memory deleted.")
        }
    }

    fun closeAskAi() {
        _askAiState.value = _askAiState.value.copy(isOpen = false, error = null, pendingPhotoUri = null, referencedPhotoId = null)
    }

    fun sendAskAiMessage(text: String) {
        val state = _askAiState.value
        val pendingUri = state.pendingPhotoUri
        val clean = text.trim().ifBlank { if (pendingUri != null) "Please analyze this photo." else "" }
        if (clean.isEmpty()) return
        val moduleKey = state.module.key
        val explicitRefId = state.referencedPhotoId

        viewModelScope.launch {
            _askAiState.value = _askAiState.value.copy(isSending = true, error = null)
            val s = settingsRepo.getSettingsOnce()

            // Load existing encrypted photos for THIS chat only (before inserting new photo)
            val existingPhotoEntities = dao.getChatPhotosForModuleOnce(moduleKey)
            val olderDecryptedPhotos = existingPhotoEntities.map { entity ->
                val desc = ChatCrypto.decryptStringOrLegacy(entity.encryptedDescription)
                    ?: "Description unavailable on this device."
                DecryptedChatPhoto(
                    id = entity.id,
                    moduleKey = entity.moduleKey,
                    encryptedFilePath = entity.encryptedFilePath,
                    label = entity.label,
                    description = desc,
                    timestampMs = entity.timestampMs,
                    fileAvailable = File(entity.encryptedFilePath).exists(),
                )
            }

            // If user attached a new photo, encrypt & save it locally in chat_vault
            var newPhotoEntity: ChatPhotoEntity? = null
            var newPhotoBase64: String? = null
            if (pendingUri != null) {
                if (dao.getChatMemoryOnce(ChatMemoryHelper.PHOTO_NOTICE_KEY) == null) {
                    dao.upsertChatMemory(
                        ChatMemoryEntity(
                            memoryKey = ChatMemoryHelper.PHOTO_NOTICE_KEY,
                            encryptedContent = ChatCrypto.encryptString("shown"),
                        )
                    )
                    _askAiState.value = _askAiState.value.copy(showPhotoNotice = false)
                }
                val savedResult = runCatching {
                    val (encPath, encSize) = chatPhotoVault.saveEncryptedFromUri(pendingUri)
                    val label = ChatMemoryHelper.nextPhotoLabel(existingPhotoEntities)
                    val photoId = "cp_${System.currentTimeMillis()}_${existingPhotoEntities.size + 1}"
                    val defaultDesc = "Photo uploaded on ${todayDisplay()} (no detailed description saved)."
                    val entity = ChatPhotoEntity(
                        id = photoId,
                        moduleKey = moduleKey,
                        encryptedFilePath = encPath,
                        encryptedDescription = ChatCrypto.encryptString(defaultDesc),
                        label = label,
                        fileSizeBytes = encSize,
                    )
                    dao.insertChatPhoto(entity)
                    val bytes = chatPhotoVault.readDecryptedBytes(encPath)
                    if (bytes != null) {
                        val map = _decryptedChatPhotoBytes.value.toMutableMap()
                        map[photoId] = bytes
                        _decryptedChatPhotoBytes.value = map
                    }
                    val b64 = chatPhotoVault.readDecryptedBase64(encPath, maxDimension = 768, quality = 78)
                    entity to b64
                }
                savedResult.onSuccess { (entity, b64) ->
                    newPhotoEntity = entity
                    newPhotoBase64 = b64
                }.onFailure { err ->
                    _askAiState.value = _askAiState.value.copy(
                        isSending = false,
                        error = err.localizedMessage ?: "Photo could not be saved locally.",
                    )
                    return@launch
                }
            }

            // Clear composer attachment state right away after saving locally
            _askAiState.value = _askAiState.value.copy(pendingPhotoUri = null, referencedPhotoId = null)

            // Save user message ENCRYPTED locally
            val storedUserText = ChatCrypto.encryptString(clean)
            dao.insertChatMessage(
                ChatMessageEntity(
                    moduleKey = moduleKey,
                    role = "user",
                    text = storedUserText,
                    photoId = newPhotoEntity?.id,
                    isEncrypted = true,
                )
            )

            // Gather strictly SEPARATE history + running summary for this chat
            val allModuleMessages = dao.getChatForModuleOnce(moduleKey).dropLast(1)
            val recentHistory = allModuleMessages.takeLast(ChatMemoryHelper.RECENT_MESSAGE_LIMIT).mapNotNull { msg ->
                val plain = ChatCrypto.decryptStringOrLegacy(msg.text) ?: return@mapNotNull null
                msg.role to plain
            }

            val summaryEntity = dao.getChatMemoryOnce(ChatMemoryHelper.summaryKeyFor(moduleKey))
            val runningSummary = summaryEntity?.let { ChatCrypto.decryptStringOrLegacy(it.encryptedContent) }.orEmpty()
            val aboutMeEntity = dao.getChatMemoryOnce(ChatMemoryHelper.ABOUT_ME_KEY)
            val aboutMe = aboutMeEntity?.let { ChatCrypto.decryptStringOrLegacy(it.encryptedContent) }.orEmpty()

            // Decide if older photo(s) should be re-sent (compare or explicit reference)
            val selection = ChatMemoryHelper.selectPhotosToResend(
                query = clean,
                chatPhotosAscending = olderDecryptedPhotos,
                hasNewPhotoAttached = newPhotoEntity != null,
                explicitPhotoId = explicitRefId,
            )

            val attachedImages = mutableListOf<Pair<String, String>>()
            val actuallyResentLabels = mutableListOf<String>()
            var extraUnavailableNote = selection.availabilityNote
            selection.photosToResend.forEach { oldPhoto ->
                val oldB64 = chatPhotoVault.readDecryptedBase64(oldPhoto.encryptedFilePath, maxDimension = 768, quality = 74)
                if (!oldB64.isNullOrBlank()) {
                    attachedImages.add("${oldPhoto.label} (earlier photo from this chat)" to oldB64)
                    actuallyResentLabels.add(oldPhoto.label)
                } else {
                    extraUnavailableNote = listOfNotNull(
                        extraUnavailableNote,
                        "${oldPhoto.label} could not be decrypted or is missing on this device. Say so clearly instead of guessing.",
                    ).joinToString(" ")
                }
            }
            if (newPhotoEntity != null && !newPhotoBase64.isNullOrBlank()) {
                attachedImages.add("${newPhotoEntity!!.label} (NEW photo just attached now)" to newPhotoBase64!!)
            }

            val baseModuleCtx = state.attachedContextJson.ifBlank {
                dao.getAnalysis(moduleKey)?.jsonResult
                    ?: "User goals: ${s.selectedGoals.joinToString(", ")}, FaceShape: ${s.faceShape}"
            }
            val memoryCtx = ChatMemoryHelper.buildMemoryContextBlock(
                moduleTitle = state.module.title,
                moduleContextJson = baseModuleCtx,
                aboutMe = aboutMe,
                runningSummary = runningSummary,
                olderPhotos = olderDecryptedPhotos,
                resentPhotoLabels = actuallyResentLabels,
                availabilityNote = extraUnavailableNote,
                newPhotoAttached = newPhotoEntity != null,
            )

            val baselinePhotoB64 = if (attachedImages.isEmpty()) {
                state.attachedPhotoPath?.takeIf { File(it).exists() }?.let {
                    runCatching { photoVault.fileToCompressedBase64(it, 768, 70) }.getOrNull()
                }
            } else null

            val sys = AiPrompts.askAiSystemInstruction(
                module = state.module,
                profile = s,
                hasNewPhotoAttached = newPhotoEntity != null,
            )

            when (
                val res = gemini.sendMultiTurnChat(
                    settings = s,
                    moduleKey = moduleKey,
                    systemInstruction = sys,
                    contextSummary = memoryCtx,
                    history = recentHistory,
                    newMessage = clean,
                    photoBase64 = baselinePhotoB64,
                    attachedImages = attachedImages,
                )
            ) {
                is GeminiResult.Success -> {
                    val parsed = ChatMemoryHelper.parsePhotoDescriptionTag(res.data)
                    // Save short encrypted factual description for the newly attached photo
                    if (newPhotoEntity != null && !parsed.photoDescription.isNullOrBlank()) {
                        dao.insertChatPhoto(
                            newPhotoEntity!!.copy(
                                encryptedDescription = ChatCrypto.encryptString(parsed.photoDescription)
                            )
                        )
                    }
                    // Save model reply ENCRYPTED locally
                    dao.insertChatMessage(
                        ChatMessageEntity(
                            moduleKey = moduleKey,
                            role = "model",
                            text = ChatCrypto.encryptString(parsed.visibleText),
                            isEncrypted = true,
                        )
                    )
                    _askAiState.value = _askAiState.value.copy(isSending = false, error = null)
                    maybeUpdateRunningSummary(moduleKey, s)
                }
                is GeminiResult.Error -> {
                    _askAiState.value = _askAiState.value.copy(isSending = false, error = res.message)
                }
            }
        }
    }

    private fun maybeUpdateRunningSummary(moduleKey: String, settings: UserSettings) {
        viewModelScope.launch {
            val allMsgs = dao.getChatForModuleOnce(moduleKey)
            if (allMsgs.size <= ChatMemoryHelper.RECENT_MESSAGE_LIMIT) return@launch
            val olderPool = allMsgs.dropLast(ChatMemoryHelper.RECENT_MESSAGE_LIMIT)
            val summaryKey = ChatMemoryHelper.summaryKeyFor(moduleKey)
            val existing = dao.getChatMemoryOnce(summaryKey)
            val lastId = existing?.summarizedUpToMsgId ?: 0L
            val unsummarized = olderPool.filter { it.id > lastId }
            if (unsummarized.size < ChatMemoryHelper.SUMMARY_TRIGGER_COUNT) return@launch

            val prevSummary = existing?.let { ChatCrypto.decryptStringOrLegacy(it.encryptedContent) }.orEmpty()
            val readablePairs = unsummarized.mapNotNull { msg ->
                val plain = ChatCrypto.decryptStringOrLegacy(msg.text) ?: return@mapNotNull null
                msg.role to plain
            }
            if (readablePairs.isEmpty()) return@launch

            val prompt = AiPrompts.chatSummaryPrompt(prevSummary, readablePairs)
            when (val res = gemini.summarizeChatMemory(settings, moduleKey, prompt)) {
                is GeminiResult.Success -> {
                    val newSummary = res.data.trim().take(900)
                    if (newSummary.isNotBlank()) {
                        dao.upsertChatMemory(
                            ChatMemoryEntity(
                                memoryKey = summaryKey,
                                encryptedContent = ChatCrypto.encryptString(newSummary),
                                summarizedUpToMsgId = unsummarized.maxOf { it.id },
                                updatedAtMs = System.currentTimeMillis(),
                            )
                        )
                    }
                }
                is GeminiResult.Error -> Unit
            }
        }
    }

    fun deleteSingleChatPhoto(photoId: String) {
        viewModelScope.launch {
            val photo = dao.getChatPhotoById(photoId) ?: return@launch
            chatPhotoVault.deleteEncryptedFile(photo.encryptedFilePath)
            dao.detachPhotoFromMessages(photoId)
            dao.deleteChatPhotoById(photoId)
            val map = _decryptedChatPhotoBytes.value.toMutableMap()
            map.remove(photoId)
            _decryptedChatPhotoBytes.value = map
            if (_askAiState.value.referencedPhotoId == photoId) {
                _askAiState.value = _askAiState.value.copy(referencedPhotoId = null)
            }
            showMessage("${photo.label} deleted from encrypted storage.")
        }
    }

    fun clearModuleChat(moduleKey: String) {
        viewModelScope.launch {
            val photos = dao.getChatPhotosForModuleOnce(moduleKey)
            val map = _decryptedChatPhotoBytes.value.toMutableMap()
            photos.forEach { p ->
                chatPhotoVault.deleteEncryptedFile(p.encryptedFilePath)
                map.remove(p.id)
            }
            _decryptedChatPhotoBytes.value = map
            dao.clearChatPhotosForModule(moduleKey)
            dao.clearChatForModule(moduleKey)
            dao.deleteChatMemory(ChatMemoryHelper.summaryKeyFor(moduleKey))
            if (_askAiState.value.module.key == moduleKey) {
                _askAiState.value = _askAiState.value.copy(pendingPhotoUri = null, referencedPhotoId = null)
            }
            showMessage("This chat's messages, summary, and photos were deleted.")
        }
    }

    fun deleteAllChatMemory() {
        viewModelScope.launch {
            chatPhotoVault.clearAllChatVaultFiles()
            _decryptedChatPhotoBytes.value = emptyMap()
            dao.clearAllChatPhotos()
            dao.clearChats()
            dao.clearAllChatMemory()
            _askAiState.value = _askAiState.value.copy(pendingPhotoUri = null, referencedPhotoId = null, showPhotoNotice = true)
            showMessage("All chat memory, summaries, About me, and chat photos deleted.")
        }
    }

    fun addReplyToDailyTasks(moduleTitle: String, replyText: String) {
        viewModelScope.launch {
            val shortTitle = replyText.lineSequence().firstOrNull { it.isNotBlank() }?.take(48) ?: "$moduleTitle Action"
            dao.insertTask(
                DailyTaskEntity(
                    title = shortTitle,
                    detail = replyText.take(220),
                    category = moduleTitle.lowercase().take(12),
                    xpReward = 20,
                    durationSec = 180,
                    dateKey = todayKey,
                )
            )
            settingsRepo.addXp(5)
            showMessage("Daily tasks me add ho gaya! +5 XP")
        }
    }

    // Task controls
    fun toggleTask(task: DailyTaskEntity) {
        viewModelScope.launch {
            val newState = !task.isCompleted
            dao.setTaskCompleted(task.id, newState)
            if (newState) {
                settingsRepo.addXp(task.xpReward)
                settingsRepo.markTaskCompletedToday(todayKey)
            } else {
                settingsRepo.addXp(-task.xpReward)
            }
        }
    }

    fun useStreakFreeze() {
        viewModelScope.launch {
            settingsRepo.useStreakFreeze()
            showMessage("Streak freeze activate hua — aaj miss hone pe bhi streak safe!")
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch { dao.deleteTaskById(id) }
    }

    // Bookmarks
    fun toggleBookmark(hack: HackItem) {
        viewModelScope.launch {
            if (bookmarks.value.contains(hack.id)) {
                dao.deleteBookmark(hack.id)
            } else {
                dao.insertBookmark(
                    HackBookmarkEntity(
                        hackId = hack.id,
                        title = hack.title,
                        category = hack.category,
                        oneLiner = hack.oneLiner,
                        whyItWorks = hack.whyItWorks,
                        apply30s = hack.apply30s,
                    )
                )
                showMessage("Hack bookmarked!")
            }
        }
    }

    // Workout progressive overload logger
    fun logWorkoutSet(exerciseName: String, weightKg: Float, reps: Int) {
        viewModelScope.launch {
            val prevMax = dao.getMaxWeightForExercise(exerciseName) ?: 0f
            val isPr = weightKg > prevMax && weightKg > 0f
            dao.insertWorkoutLog(WorkoutLogEntity(exerciseName = exerciseName, weightKg = weightKg, reps = reps, isPr = isPr))
            settingsRepo.addXp(if (isPr) 35 else 15)
            showMessage(if (isPr) "NEW PR! $exerciseName · ${weightKg}kg × $reps (+35 XP)" else "Set logged (+15 XP)")
        }
    }

    fun logWeight(weightKg: Float) {
        viewModelScope.launch {
            val s = settingsRepo.getSettingsOnce()
            settingsRepo.updateProfile(s.userName, s.userAge, s.userGender, weightKg)
            dao.insertMetric(MetricLogEntity(metricType = "weight", value = weightKg, dateLabel = todayDisplay()))
            showMessage("Weight logged: ${weightKg}kg")
        }
    }

    // Exercise Tier List -> Saved Plan
    fun addExerciseToPlan(ex: TieredExercise) {
        viewModelScope.launch {
            val existing = dao.getAllPlanExercisesOnce().any { it.exerciseName.equals(ex.name, ignoreCase = true) }
            if (existing) {
                showMessage("${ex.name} is already in your plan.")
                return@launch
            }
            dao.insertPlanExercise(
                PlanExerciseEntity(
                    exerciseName = ex.name,
                    muscleGroup = ex.muscle,
                    tier = ex.tier.label,
                    sets = ex.sets,
                    reps = ex.reps,
                    restSec = ex.restSec,
                    formCue = ex.formCue,
                    safetyNote = ex.safetyNote,
                )
            )
            settingsRepo.addXp(10)
            showMessage("Added ${ex.name} (${ex.tier.label}-Tier) to your plan · +10 XP")
        }
    }

    fun deletePlanExercise(id: Long) {
        viewModelScope.launch {
            dao.deletePlanExerciseById(id)
            showMessage("Removed from plan.")
        }
    }

    fun getProgressiveOverloadTip(exerciseName: String, logs: List<WorkoutLogEntity>): String {
        val history = logs.filter { it.exerciseName.equals(exerciseName, ignoreCase = true) }
            .sortedByDescending { it.timestampMs }
        if (history.isEmpty()) {
            return "Log your first working set with clean form and 1–2 reps in reserve."
        }
        val latest = history.first()
        val prev = history.getOrNull(1)
        return when {
            latest.reps >= 12 -> "Hit ${latest.reps} reps at ${latest.weightKg}kg — try +2–2.5kg next session while keeping clean control."
            prev != null && latest.weightKg == prev.weightKg && latest.reps <= prev.reps ->
                "Same load/reps (${latest.weightKg}kg × ${latest.reps}). Add 1 rep next time, sleep 7–8h, or take an extra 30s rest."
            latest.reps in 8..11 -> "Aim for ${latest.reps + 1} clean reps at ${latest.weightKg}kg before increasing weight."
            else -> "Build rep quality at ${latest.weightKg}kg (${latest.reps} reps) with a slow 2s lowering phase."
        }
    }

    // Photo Vault management
    fun togglePhotoHidden(photo: PhotoEntry) {
        viewModelScope.launch { dao.setPhotoHidden(photo.id, !photo.isHidden) }
    }

    fun deletePhoto(photo: PhotoEntry) {
        viewModelScope.launch {
            photoVault.deleteFile(photo.filePath)
            dao.deletePhoto(photo)
            refreshStorageBytes()
            showMessage("Photo delete ho gayi.")
        }
    }

    fun compressAllOldPhotos() {
        viewModelScope.launch {
            val (count, saved) = photoVault.recompressExistingPhotos()
            refreshStorageBytes()
            val kb = saved / 1024
            showMessage(if (count > 0) "$count photos compress hui · ${kb}KB save!" else "Sab photos already compact hain.")
        }
    }

    fun sharePhoto(photo: PhotoEntry) {
        runCatching {
            val file = File(photo.filePath)
            if (!file.exists()) return
            val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            app.startActivity(Intent.createChooser(intent, "Photo export karo").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    // Settings actions
    fun saveApiKey(key: String) {
        viewModelScope.launch {
            settingsRepo.setApiKey(key)
            _connectionState.value = ConnectionTestState.Idle
            showMessage("API key local device pe save ho gayi.")
        }
    }

    fun clearApiKey() {
        viewModelScope.launch {
            settingsRepo.clearApiKey()
            _connectionState.value = ConnectionTestState.Idle
            showMessage("API key clear ho gayi.")
        }
    }

    fun testApiConnection(keyOverride: String? = null) {
        viewModelScope.launch {
            val s = settingsRepo.getSettingsOnce()
            val key = (keyOverride ?: s.apiKey).trim()
            val model = s.activeGlobalModel
            _connectionState.value = ConnectionTestState.Testing
            when (val res = gemini.testConnection(key, model)) {
                is GeminiResult.Success -> {
                    _connectionState.value = ConnectionTestState.Connected(res.modelUsed)
                }
                is GeminiResult.Error -> {
                    _connectionState.value = ConnectionTestState.Failed(res.message)
                }
            }
        }
    }

    fun setGlobalModel(modelId: String) {
        viewModelScope.launch { settingsRepo.setSelectedModel(modelId) }
    }

    fun setCustomModel(enabled: Boolean, modelId: String) {
        viewModelScope.launch { settingsRepo.setCustomModel(enabled, modelId) }
    }

    fun setModuleModelOverride(moduleKey: String, modelId: String?) {
        viewModelScope.launch {
            settingsRepo.setModuleModelOverride(moduleKey, modelId)
            showMessage(if (modelId.isNullOrBlank()) "Global default model set." else "$moduleKey → $modelId")
        }
    }

    fun setAdvancedParams(temp: Float, maxTokens: Int, jsonMode: Boolean) {
        viewModelScope.launch { settingsRepo.setAdvancedParams(temp, maxTokens, jsonMode) }
    }

    fun setAccent(id: String) {
        viewModelScope.launch { settingsRepo.setAccent(id) }
    }

    fun setBrandName(name: String) {
        viewModelScope.launch { settingsRepo.setBrandName(name) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val s = settingsRepo.getSettingsOnce()
            setReminderEnabledAndTime(enabled, s.reminderHour, s.reminderMinute)
        }
    }

    fun setReminderEnabledAndTime(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepo.setNotificationsEnabled(enabled)
            settingsRepo.setReminderTime(hour, minute)
            if (enabled) {
                ReminderHelper.scheduleDailyReminder(app, hour, minute)
                val formatted = String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))
                showMessage("Daily reminder set for $formatted")
            } else {
                ReminderHelper.cancelDailyReminder(app)
                showMessage("Daily reminder paused.")
            }
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsRepo.setAppLanguage(language.code)
            showMessage("Language: ${language.label}")
        }
    }

    fun setGymPreferences(goal: String, daysPerWeek: Int, equipment: String) {
        viewModelScope.launch {
            settingsRepo.setGymPreferences(goal, daysPerWeek, equipment)
        }
    }

    fun confirmGymAdult() {
        viewModelScope.launch {
            settingsRepo.setGymAdultConfirmed(true)
        }
    }

    fun confirmConditionAdult() {
        viewModelScope.launch {
            settingsRepo.setConditionAdultConfirmed(true)
        }
    }

    fun saveConditionPhoto(uri: Uri, featureKey: String, isAfter: Boolean, onSaved: (String) -> Unit = {}) {
        val cleanKey = featureKey.lowercase(Locale.US)
        val suffix = if (isAfter) "after" else "before"
        val tag = "cond_${cleanKey}_$suffix"
        val label = if (isAfter) "After" else "Before"
        viewModelScope.launch {
            runCatching {
                val (path, bytes) = photoVault.saveCompressedFromUri(uri, tag)
                dao.insertPhoto(
                    PhotoEntry(
                        filePath = path,
                        tag = tag,
                        dateLabel = todayDisplay(),
                        fileSizeBytes = bytes,
                        note = "${ConditionFeature.fromKey(cleanKey).title} $label photo",
                    )
                )
                refreshStorageBytes()
                path
            }.onSuccess { path ->
                onSaved(path)
                showMessage("${ConditionFeature.fromKey(cleanKey).title} $label photo saved locally.")
            }.onFailure {
                showMessage(it.localizedMessage ?: "Unable to save photo.")
            }
        }
    }

    fun saveConditionScore(
        featureKey: String,
        currentScore: Float,
        potentialScore: Float,
        timeRange: String,
        beforePhotoPath: String? = null,
        afterPhotoPath: String? = null,
        homeCareSummary: String = "",
        budgetProductsSummary: String = "",
        notes: String = "",
    ) {
        viewModelScope.launch {
            val feat = ConditionFeature.fromKey(featureKey)
            val safeCurrent = currentScore.coerceIn(1f, 10f)
            val safePotential = maxOf(safeCurrent, potentialScore.coerceIn(1f, 10f))
            dao.insertConditionScore(
                FeatureConditionScoreEntity(
                    featureKey = feat.key,
                    currentScore = safeCurrent,
                    potentialScore = safePotential,
                    timeRange = timeRange.ifBlank { feat.realisticTimeRange },
                    beforePhotoPath = beforePhotoPath,
                    afterPhotoPath = afterPhotoPath,
                    homeCareSummary = homeCareSummary,
                    budgetProductsSummary = budgetProductsSummary,
                    notes = notes,
                )
            )
            settingsRepo.addXp(10)
            showMessage("${feat.title} condition estimate saved to Progress · +10 XP")
        }
    }

    fun saveAllConditionScores(items: List<FeatureConditionScoreEntity>) {
        viewModelScope.launch {
            items.forEach { dao.insertConditionScore(it) }
            settingsRepo.addXp(25)
            showMessage("All ${items.size} feature condition estimates saved to Progress · +25 XP")
        }
    }

    fun deleteConditionScore(id: Long) {
        viewModelScope.launch {
            dao.deleteConditionScoreById(id)
            showMessage("Saved condition score deleted.")
        }
    }

    fun addConditionTasksToToday(
        feature: ConditionFeature,
        homeCare: List<String>,
        products: List<String>,
    ) {
        viewModelScope.launch {
            val existingTitles = dao.getAllTasksOnce()
                .filter { it.dateKey == todayKey }
                .map { it.title.lowercase(Locale.US) }
                .toSet()
            val toAdd = mutableListOf<DailyTaskEntity>()
            val homeTitle = "${feature.title}: Natural care"
            if (!existingTitles.contains(homeTitle.lowercase(Locale.US))) {
                toAdd.add(
                    DailyTaskEntity(
                        title = homeTitle,
                        detail = homeCare.firstOrNull() ?: feature.homeCareSteps.first(),
                        category = feature.key,
                        xpReward = 15,
                        durationSec = 180,
                        dateKey = todayKey,
                    )
                )
            }
            val prodTitle = "${feature.title}: Budget routine"
            if (!existingTitles.contains(prodTitle.lowercase(Locale.US))) {
                toAdd.add(
                    DailyTaskEntity(
                        title = prodTitle,
                        detail = products.firstOrNull() ?: feature.budgetProductTypes.first(),
                        category = feature.key,
                        xpReward = 15,
                        durationSec = 120,
                        dateKey = todayKey,
                    )
                )
            }
            if (toAdd.isEmpty()) {
                showMessage("${feature.title} care tasks are already on today's list.")
            } else {
                dao.insertTasks(toAdd)
                settingsRepo.addXp(5)
                showMessage("Added ${toAdd.size} ${feature.title} tasks to today's list · +5 XP")
            }
        }
    }

    fun setGithubRepo(repo: String) {
        viewModelScope.launch {
            settingsRepo.setGithubRepo(repo)
        }
    }

    fun setTanPreferences(targetShade: String, productType: String, progressPercent: Int) {
        viewModelScope.launch {
            settingsRepo.setTanPreferences(targetShade, productType, progressPercent)
        }
    }

    fun saveTanProgressPhoto(uri: Uri, isAfter: Boolean) {
        val tag = if (isAfter) "tan_after" else "tan_before"
        val label = if (isAfter) "After" else "Before"
        viewModelScope.launch {
            runCatching {
                val (path, bytes) = photoVault.saveCompressedFromUri(uri, tag)
                dao.insertPhoto(
                    PhotoEntry(
                        filePath = path,
                        tag = tag,
                        dateLabel = todayDisplay(),
                        fileSizeBytes = bytes,
                        note = "Tan Studio $label photo",
                    )
                )
                refreshStorageBytes()
            }.onSuccess {
                showMessage("Tan Studio $label photo saved to local vault.")
            }.onFailure {
                showMessage(it.localizedMessage ?: "Unable to save photo.")
            }
        }
    }

    fun addSpfTaskForToday() {
        viewModelScope.launch {
            val exists = dao.getAllTasksOnce().any {
                it.dateKey == todayKey && it.title.contains("SPF 30+", ignoreCase = true)
            }
            if (exists) {
                showMessage("SPF 30+ reminder is already in today's tasks.")
                return@launch
            }
            dao.insertTask(
                DailyTaskEntity(
                    title = "Apply Broad-Spectrum SPF 30+",
                    detail = "Fake tan gives ZERO UV protection. Apply generously every morning and reapply every 2 hours outdoors.",
                    category = "skin",
                    xpReward = 20,
                    durationSec = 60,
                    dateKey = todayKey,
                )
            )
            showMessage("Added SPF 30+ reminder to today's tasks!")
        }
    }

    fun checkForUpdate(repoOverride: String? = null) {
        viewModelScope.launch {
            val s = settingsRepo.getSettingsOnce()
            val repo = (repoOverride ?: s.githubRepo).trim()
            if (repo.isNotBlank()) settingsRepo.setGithubRepo(repo)
            _updateState.value = UpdateCheckState.Checking
            _updateState.value = updateManager.checkLatestRelease(repo)
        }
    }

    fun downloadUpdate(info: UpdateCheckState.UpdateAvailable) {
        viewModelScope.launch {
            _updateState.value = UpdateCheckState.Downloading(0, info.assetName)
            val result = updateManager.downloadApk(info.downloadUrl, info.assetName) { pct ->
                _updateState.value = UpdateCheckState.Downloading(pct, info.assetName)
            }
            _updateState.value = result
        }
    }

    fun installUpdate(apkFile: File) {
        updateManager.launchInstallIntent(apkFile).onFailure { err ->
            showMessage(err.localizedMessage ?: "Unable to launch installer.")
        }
    }

    fun setWeightUnit(unit: String) {
        viewModelScope.launch { settingsRepo.setWeightUnit(unit) }
    }

    fun updateProfile(name: String, age: Int, gender: String, weightKg: Float) {
        viewModelScope.launch {
            settingsRepo.updateProfile(name, age, gender, weightKg)
            showMessage("Profile updated!")
        }
    }

    fun saveOnboardingStep1And2(name: String, age: Int, gender: String, goals: Set<String>) {
        viewModelScope.launch {
            val s = settingsRepo.getSettingsOnce()
            settingsRepo.updateProfile(name, age, gender, s.userWeightKg)
            settingsRepo.updateGoals(goals)
        }
    }

    fun finishOnboarding(tier: String, score: Int, summaryJson: String) {
        viewModelScope.launch {
            settingsRepo.completeOnboarding(summaryJson, tier, score)
            val s = settingsRepo.getSettingsOnce()
            dao.clearTasks()
            dao.insertTasks(SeedContent.generateDefaultTasks(s.selectedGoals, todayKey))
        }
    }

    fun exportAllDataJson() {
        viewModelScope.launch {
            runCatching {
                val s = settingsRepo.getSettingsOnce()
                val root = JSONObject().apply {
                    put("app", s.brandName)
                    put("exportedAt", System.currentTimeMillis())
                    put("profile", JSONObject().apply {
                        put("name", s.userName)
                        put("age", s.userAge)
                        put("gender", s.userGender)
                        put("weightKg", s.userWeightKg)
                        put("goals", JSONArray(s.selectedGoals.toList()))
                        put("xp", s.xp)
                        put("streakDays", s.streakDays)
                        put("tier", s.baselineTier)
                        put("score", s.baselineScore)
                    })
                    put("analyses", JSONArray().apply {
                        dao.getAllAnalysesOnce().forEach {
                            put(JSONObject().apply {
                                put("module", it.moduleKey)
                                put("model", it.modelUsed)
                                put("score", it.primaryScore)
                                put("json", it.jsonResult)
                            })
                        }
                    })
                    put("tasks", JSONArray().apply {
                        dao.getAllTasksOnce().forEach {
                            put(JSONObject().apply {
                                put("title", it.title)
                                put("category", it.category)
                                put("done", it.isCompleted)
                                put("date", it.dateKey)
                            })
                        }
                    })
                    put("metrics", JSONArray().apply {
                        dao.getAllMetricsOnce().forEach {
                            put(JSONObject().apply {
                                put("type", it.metricType)
                                put("value", it.value)
                                put("date", it.dateLabel)
                            })
                        }
                    })
                    put("workoutLogs", JSONArray().apply {
                        dao.getAllWorkoutsOnce().forEach {
                            put(JSONObject().apply {
                                put("exerciseName", it.exerciseName)
                                put("weightKg", it.weightKg)
                                put("reps", it.reps)
                                put("isPr", it.isPr)
                                put("timestampMs", it.timestampMs)
                            })
                        }
                    })
                    put("planExercises", JSONArray().apply {
                        dao.getAllPlanExercisesOnce().forEach {
                            put(JSONObject().apply {
                                put("exerciseName", it.exerciseName)
                                put("muscleGroup", it.muscleGroup)
                                put("tier", it.tier)
                                put("sets", it.sets)
                                put("reps", it.reps)
                                put("restSec", it.restSec)
                            })
                        }
                    })
                    put("conditionScores", JSONArray().apply {
                        dao.getAllConditionScoresOnce().forEach {
                            put(JSONObject().apply {
                                put("featureKey", it.featureKey)
                                put("currentScore", it.currentScore)
                                put("potentialScore", it.potentialScore)
                                put("timeRange", it.timeRange)
                                put("beforePhotoPath", it.beforePhotoPath ?: "")
                                put("afterPhotoPath", it.afterPhotoPath ?: "")
                                put("notes", it.notes)
                                put("timestampMs", it.timestampMs)
                            })
                        }
                    })
                    put("settings", JSONObject().apply {
                        put("language", s.appLanguage)
                        put("gymGoal", s.gymGoal)
                        put("gymDaysPerWeek", s.gymDaysPerWeek)
                        put("gymEquipment", s.gymEquipment)
                        put("reminderHour", s.reminderHour)
                        put("reminderMinute", s.reminderMinute)
                        put("githubRepo", s.githubRepo)
                        put("tanTargetShade", s.tanTargetShade)
                        put("tanProductType", s.tanProductType)
                        put("tanProgressPercent", s.tanProgressPercent)
                        put("tanEstimatedShade", s.tanEstimatedShade)
                    })
                }
                val file = File(app.cacheDir, "aura_prime_export.json")
                file.writeText(root.toString(2))
                val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                app.startActivity(Intent.createChooser(share, "Export AURA PRIME JSON").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.onFailure { showMessage("Export error: ${it.localizedMessage}") }
        }
    }

    fun resetEntireApp() {
        viewModelScope.launch {
            ReminderHelper.cancelDailyReminder(app)
            photoVault.clearAllVaultFiles()
            chatPhotoVault.clearAllChatVaultFiles()
            _decryptedChatPhotoBytes.value = emptyMap()
            dao.clearPhotos()
            dao.clearAnalyses()
            dao.clearTasks()
            dao.clearAllChatPhotos()
            dao.clearChats()
            dao.clearAllChatMemory()
            dao.clearMetrics()
            dao.clearWorkouts()
            dao.clearPlanExercises()
            dao.clearConditionScores()
            dao.clearBookmarks()
            dao.clearCustomHacks()
            settingsRepo.resetAll()
            refreshStorageBytes()
            _connectionState.value = ConnectionTestState.Idle
            _updateState.value = UpdateCheckState.Idle
            showMessage("App reset ho gaya.")
        }
    }

    private fun extractScore(module: AiModule, json: JSONObject?): Int? {
        if (json == null) return null
        return when (module) {
            AiModule.DEBLOAT -> json.optInt("puffiness_score", -1).takeIf { it >= 0 }
            AiModule.SKIN -> json.optInt("glow_score", -1).takeIf { it >= 0 }
            AiModule.TIER -> null
            else -> json.optInt("score", -1).takeIf { it >= 0 }
        }
    }
}
