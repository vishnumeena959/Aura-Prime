package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ConditionFeature
import com.example.data.FeatureConditionData
import com.example.data.local.AnalysisRecord
import com.example.data.local.FeatureConditionScoreEntity
import com.example.data.local.PhotoEntry
import com.example.data.model.AiModule
import com.example.data.model.UserSettings
import com.example.ui.AuraViewModel
import com.example.ui.ModuleUiState
import com.example.ui.components.AskAiActionRow
import com.example.ui.components.AuraCard
import com.example.ui.components.AuraPill
import com.example.ui.components.AuraPrimaryButton
import com.example.ui.components.AuraSecondaryButton
import com.example.ui.components.AuraSectionHeader
import com.example.ui.components.GlobalRuleBlock
import com.example.ui.components.ModuleModelChip
import com.example.ui.components.ModuleStatusBanner
import com.example.ui.components.PhotoActionButtons
import com.example.ui.theme.LocalAuraAccent
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusMint
import com.example.ui.theme.StatusRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import org.json.JSONObject
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt

private data class ParsedConditionFeature(
    val feature: ConditionFeature,
    val currentScore: Float,
    val potentialScore: Float,
    val timeRange: String,
    val observation: String,
    val homeCare: List<String>,
    val budgetProducts: List<String>,
    val specialistNote: String,
    val timeline: String,
    val expectedResult: String,
    val fallback: String,
)

@Composable
internal fun FeatureConditionSection(
    settings: UserSettings,
    cached: AnalysisRecord?,
    uiState: ModuleUiState,
    conditionScores: List<FeatureConditionScoreEntity>,
    photos: List<PhotoEntry>,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    val json = remember(cached?.jsonResult) {
        cached?.jsonResult?.let { runCatching { JSONObject(it) }.getOrNull() }
    }

    val latestByFeature = remember(conditionScores) {
        conditionScores.groupBy { it.featureKey.lowercase(Locale.US) }
            .mapValues { (_, list) -> list.maxByOrNull { it.timestampMs } }
    }

    val parsedFeatures = remember(json, latestByFeature) {
        val aiMap = buildMap<String, JSONObject> {
            val arr = json?.optJSONArray("features")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val key = obj.optString("key").trim().lowercase(Locale.US)
                    if (key.isNotBlank()) put(key, obj)
                }
            }
        }
        ConditionFeature.entries.map { feature ->
            val ai = aiMap[feature.key]
            val saved = latestByFeature[feature.key]
            val cur = when {
                ai != null && ai.has("current_score") -> ai.optDouble("current_score", feature.defaultCurrent.toDouble()).toFloat()
                saved != null -> saved.currentScore
                else -> feature.defaultCurrent
            }.coerceIn(1f, 10f)
            val potRaw = when {
                ai != null && ai.has("potential_score") -> ai.optDouble("potential_score", feature.defaultPotential.toDouble()).toFloat()
                saved != null -> saved.potentialScore
                else -> feature.defaultPotential
            }.coerceIn(1f, 10f)
            val pot = maxOf(cur, potRaw)
            val timeRange = ai?.optString("time_range")?.ifBlank { null }
                ?: saved?.timeRange?.ifBlank { null }
                ?: feature.realisticTimeRange
            val homeCare = jsonArrayToList(ai?.optJSONArray("home_care")).ifEmpty { feature.homeCareSteps }
            val products = jsonArrayToList(ai?.optJSONArray("budget_products")).ifEmpty { feature.budgetProductTypes }
            ParsedConditionFeature(
                feature = feature,
                currentScore = cur,
                potentialScore = pot,
                timeRange = timeRange,
                observation = ai?.optString("observation")?.ifBlank { null }
                    ?: "Visible, changeable condition estimate based on photo and lighting.",
                homeCare = homeCare,
                budgetProducts = products,
                specialistNote = ai?.optString("specialist_note")?.ifBlank { null }
                    ?: feature.specialistWarning,
                timeline = ai?.optString("timeline")?.ifBlank { null } ?: timeRange,
                expectedResult = ai?.optString("expected_result")?.ifBlank { null }
                    ?: "Steadier hydration, cleaner grooming, and healthier visible upkeep.",
                fallback = ai?.optString("fallback")?.ifBlank { null }
                    ?: "Stick to gentle basics if sensitive; stop any product that stings or irritates.",
            )
        }
    }

    val currentDrafts = remember(parsedFeatures) {
        mutableStateMapOf<String, Float>().apply {
            parsedFeatures.forEach { put(it.feature.key, it.currentScore) }
        }
    }
    val potentialDrafts = remember(parsedFeatures) {
        mutableStateMapOf<String, Float>().apply {
            parsedFeatures.forEach { put(it.feature.key, it.potentialScore) }
        }
    }

    var pendingPhotoUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var adultChecked by remember(settings.conditionAdultConfirmed) {
        mutableStateOf(settings.conditionAdultConfirmed)
    }

    // Always ask consent BEFORE sending an optional photo to Gemini
    pendingPhotoUri?.let { uriToSend ->
        AlertDialog(
            onDismissRequest = { pendingPhotoUri = null },
            containerColor = ObsidianCard,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = accent.accent)
                    Spacer(Modifier.width(8.dp))
                    Text("Send Photo to Gemini?", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Adults only (18+). Sending this optional photo to Google Gemini uses your in-app API key to estimate visible, changeable condition (not a diagnosis, never attractiveness or face value).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Text(
                        "Your photo is also saved locally in your Progress vault so you can track before/after changes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Checkbox(
                            checked = adultChecked,
                            onCheckedChange = { adultChecked = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = accent.accent,
                                uncheckedColor = TextMuted,
                            ),
                            modifier = Modifier.testTag("condition_adult_checkbox"),
                        )
                        Text(
                            "I confirm I am 18+ and consent to sending this photo to Gemini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = adultChecked,
                    onClick = {
                        vm.confirmConditionAdult()
                        val uri = uriToSend
                        pendingPhotoUri = null
                        vm.savePhotoAndAnalyze(uri, AiModule.TIER, tag = "condition")
                    },
                    modifier = Modifier.testTag("condition_consent_send_button"),
                ) {
                    Text("Send & Estimate", color = if (adultChecked) accent.accent else TextMuted)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPhotoUri = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuraSectionHeader(
            title = "Feature Condition Scores",
            subtitle = "7 features · Adults 18+ · Visible, changeable condition only",
            trailing = {
                ModuleModelChip(
                    currentModel = settings.effectiveModelFor(AiModule.TIER.key),
                    isOverridden = settings.moduleModelOverrides.containsKey(AiModule.TIER.key),
                    onSelectModel = { vm.setModuleModelOverride(AiModule.TIER.key, it) },
                )
            },
        )

        // Prominent estimate-only disclaimer
        AuraCard(padding = 12.dp) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.Info, contentDescription = "Estimate notice", tint = StatusAmber, modifier = Modifier.size(20.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AuraPill("ESTIMATE ONLY · NOT A DIAGNOSIS", StatusAmber)
                    Text(
                        json?.optString("disclaimer")?.ifBlank { null } ?: FeatureConditionData.ESTIMATE_DISCLAIMER,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                    )
                }
            }
        }

        // Dentist / Dermatologist banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = StatusRose.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, StatusRose.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Default.HealthAndSafety, contentDescription = "Specialist guidance", tint = StatusRose, modifier = Modifier.size(20.dp))
                Text(
                    json?.optString("specialist_advice")?.ifBlank { null } ?: FeatureConditionData.SPECIALIST_BANNER,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                )
            }
        }

        ModuleStatusBanner(
            state = uiState,
            onRetry = { vm.runModuleAnalysis(AiModule.TIER) },
            onOpenSettings = onOpenSettings,
        )

        // Optional photo scan + Save All controls
        AuraCard(highlighted = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Optional Photo Scan (18+)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        "We ask before sending any photo to Gemini. You can also adjust sliders and log offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                AuraPill("NO TIERS", StatusMint)
            }
            Spacer(Modifier.height(10.dp))
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> pendingPhotoUri = uri },
                galleryLabel = "Upload Selfie",
                cameraLabel = "Take Photo",
            )
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AuraSecondaryButton(
                    text = "Estimate Without Photo",
                    icon = Icons.Default.AutoAwesome,
                    onClick = { vm.runModuleAnalysis(AiModule.TIER, photoPath = null) },
                    modifier = Modifier.weight(1f),
                    testTag = "condition_no_photo_button",
                )
                AuraPrimaryButton(
                    text = "Save All 7",
                    icon = Icons.Default.Save,
                    onClick = {
                        val batch = parsedFeatures.map { item ->
                            val k = item.feature.key
                            val cur = (currentDrafts[k] ?: item.currentScore).coerceIn(1f, 10f)
                            val pot = maxOf(cur, (potentialDrafts[k] ?: item.potentialScore).coerceIn(1f, 10f))
                            val beforePath = photos.firstOrNull { it.tag == "cond_${k}_before" }?.filePath
                                ?: latestByFeature[k]?.beforePhotoPath
                            val afterPath = photos.firstOrNull { it.tag == "cond_${k}_after" }?.filePath
                                ?: latestByFeature[k]?.afterPhotoPath
                            FeatureConditionScoreEntity(
                                featureKey = k,
                                currentScore = roundHalf(cur),
                                potentialScore = roundHalf(pot),
                                timeRange = item.timeRange,
                                beforePhotoPath = beforePath,
                                afterPhotoPath = afterPath,
                                homeCareSummary = item.homeCare.joinToString(" • "),
                                budgetProductsSummary = item.budgetProducts.joinToString(" • "),
                                notes = item.observation,
                            )
                        }
                        vm.saveAllConditionScores(batch)
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "condition_save_all_button",
                )
            }
        }

        // All 7 Feature Condition Cards
        parsedFeatures.forEach { item ->
            val k = item.feature.key
            val currentVal = (currentDrafts[k] ?: item.currentScore).coerceIn(1f, 10f)
            val potentialVal = maxOf(currentVal, (potentialDrafts[k] ?: item.potentialScore).coerceIn(1f, 10f))
            val beforePhoto = remember(photos, k, latestByFeature) {
                photos.firstOrNull { it.tag == "cond_${k}_before" }?.filePath
                    ?: latestByFeature[k]?.beforePhotoPath
            }
            val afterPhoto = remember(photos, k, latestByFeature) {
                photos.firstOrNull { it.tag == "cond_${k}_after" }?.filePath
                    ?: latestByFeature[k]?.afterPhotoPath
            }

            FeatureConditionCard(
                item = item,
                currentScore = currentVal,
                potentialScore = potentialVal,
                beforePhotoPath = beforePhoto,
                afterPhotoPath = afterPhoto,
                createCameraUri = { vm.createCameraCaptureUri().first },
                onCurrentChange = { newVal ->
                    currentDrafts[k] = roundHalf(newVal)
                    if ((potentialDrafts[k] ?: item.potentialScore) < newVal) {
                        potentialDrafts[k] = roundHalf(newVal)
                    }
                },
                onPotentialChange = { newVal ->
                    potentialDrafts[k] = roundHalf(maxOf(currentVal, newVal))
                },
                onAttachBeforePhoto = { uri -> vm.saveConditionPhoto(uri, k, isAfter = false) },
                onAttachAfterPhoto = { uri -> vm.saveConditionPhoto(uri, k, isAfter = true) },
                onSaveScore = {
                    vm.saveConditionScore(
                        featureKey = k,
                        currentScore = roundHalf(currentVal),
                        potentialScore = roundHalf(potentialVal),
                        timeRange = item.timeRange,
                        beforePhotoPath = beforePhoto,
                        afterPhotoPath = afterPhoto,
                        homeCareSummary = item.homeCare.joinToString(" • "),
                        budgetProductsSummary = item.budgetProducts.joinToString(" • "),
                        notes = item.observation,
                    )
                },
                onAddToDailyTasks = {
                    vm.addConditionTasksToToday(item.feature, item.homeCare, item.budgetProducts)
                },
            )
        }

        AuraCard {
            AskAiActionRow(
                onAskAi = {
                    vm.openAskAi(
                        module = AiModule.TIER,
                        contextJson = cached?.jsonResult.orEmpty(),
                        photoPath = cached?.photoPath,
                        quickQuestion = "Which natural home care steps give the steadiest improvement for my lowest visible condition score?",
                    )
                },
                onFeedbackRegen = { vm.runModuleAnalysis(AiModule.TIER, feedbackAngle = 1) },
            )
        }
    }
}

@Composable
private fun FeatureConditionCard(
    item: ParsedConditionFeature,
    currentScore: Float,
    potentialScore: Float,
    beforePhotoPath: String?,
    afterPhotoPath: String?,
    createCameraUri: () -> android.net.Uri,
    onCurrentChange: (Float) -> Unit,
    onPotentialChange: (Float) -> Unit,
    onAttachBeforePhoto: (android.net.Uri) -> Unit,
    onAttachAfterPhoto: (android.net.Uri) -> Unit,
    onSaveScore: () -> Unit,
    onAddToDailyTasks: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    var expanded by remember { mutableStateOf(item.feature == ConditionFeature.EYES || item.feature == ConditionFeature.SKIN) }

    AuraCard(padding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(item.feature.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    AuraPill("ESTIMATE", TextSecondary, ObsidianElevated)
                }
                Text(item.feature.visibleCriteria, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            IconButton(onClick = { expanded = !expanded }) {
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse ${item.feature.title}" else "Expand ${item.feature.title}",
                    tint = accent.accent,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Current vs Potential visual comparison bars (/10)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "Current: ${formatScore(currentScore)} / 10",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = StatusAmber,
            )
            Text(
                "Potential: ${formatScore(potentialScore)} / 10",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = StatusMint,
            )
        }
        Spacer(Modifier.height(6.dp))
        ConditionDualBar(currentScore = currentScore, potentialScore = potentialScore)
        Spacer(Modifier.height(6.dp))
        AuraPill("Realistic time range: ${item.timeRange}", accent.accent)

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(item.observation, style = MaterialTheme.typography.bodySmall, color = TextSecondary)

                // Adjustable sliders for manual tracking / offline updates
                Column {
                    Text("Adjust Current (${formatScore(currentScore)}/10)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Slider(
                        value = currentScore,
                        onValueChange = onCurrentChange,
                        valueRange = 1f..10f,
                        steps = 17,
                        colors = SliderDefaults.colors(
                            thumbColor = StatusAmber,
                            activeTrackColor = StatusAmber,
                            inactiveTrackColor = ObsidianElevated,
                        ),
                    )
                    Text("Adjust Potential (${formatScore(potentialScore)}/10)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Slider(
                        value = potentialScore,
                        onValueChange = onPotentialChange,
                        valueRange = 1f..10f,
                        steps = 17,
                        colors = SliderDefaults.colors(
                            thumbColor = StatusMint,
                            activeTrackColor = StatusMint,
                            inactiveTrackColor = ObsidianElevated,
                        ),
                    )
                }

                // Natural Home Care
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AuraPill("NATURAL HOME CARE", StatusMint)
                    item.homeCare.forEach { step ->
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(start = 4.dp)) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 7.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(StatusMint),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(step, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                    }
                }

                // Budget Product Types
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AuraPill("BUDGET PRODUCT TYPES", accent.accent)
                    item.budgetProducts.forEach { product ->
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(start = 4.dp)) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 7.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(accent.accent),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(product, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                    }
                }

                // Specialist note
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusRose.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, StatusRose.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "${item.feature.specialistType}: ${item.specialistNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        modifier = Modifier.padding(10.dp),
                    )
                }

                // Before / After photo thumbnails & attach
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FeaturePhotoSlot(
                        label = "Before",
                        photoPath = beforePhotoPath,
                        createCameraUri = createCameraUri,
                        onPhotoReady = onAttachBeforePhoto,
                        modifier = Modifier.weight(1f),
                    )
                    FeaturePhotoSlot(
                        label = "After",
                        photoPath = afterPhotoPath,
                        createCameraUri = createCameraUri,
                        onPhotoReady = onAttachAfterPhoto,
                        modifier = Modifier.weight(1f),
                    )
                }

                GlobalRuleBlock(
                    timeline = item.timeline,
                    expectedResult = item.expectedResult,
                    fallback = item.fallback,
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AuraSecondaryButton(
                text = "Save Score",
                icon = Icons.Default.BookmarkAdd,
                onClick = onSaveScore,
                modifier = Modifier.weight(1f),
                testTag = "condition_save_${item.feature.key}",
            )
            AuraPrimaryButton(
                text = "Add Tasks",
                icon = Icons.Default.AddTask,
                onClick = onAddToDailyTasks,
                modifier = Modifier.weight(1f),
                testTag = "condition_add_tasks_${item.feature.key}",
            )
        }
    }
}

@Composable
private fun ConditionDualBar(currentScore: Float, potentialScore: Float) {
    val curFrac = (currentScore / 10f).coerceIn(0f, 1f)
    val potFrac = (potentialScore / 10f).coerceIn(curFrac, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(ObsidianElevated),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(potFrac)
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(StatusMint.copy(alpha = 0.45f)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(curFrac)
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(StatusAmber),
            )
        }
    }
}

@Composable
private fun FeaturePhotoSlot(
    label: String,
    photoPath: String?,
    createCameraUri: () -> android.net.Uri,
    onPhotoReady: (android.net.Uri) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasPhoto = !photoPath.isNullOrBlank() && File(photoPath).exists()
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianElevated)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("$label Photo", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        if (hasPhoto) {
            AsyncImage(
                model = File(photoPath!!),
                contentDescription = "$label condition photo",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
            )
        }
        PhotoActionButtons(
            createCameraUri = createCameraUri,
            onPhotoReady = onPhotoReady,
            galleryLabel = label,
            cameraLabel = "Cam",
        )
    }
}

private fun roundHalf(value: Float): Float = (value * 2f).roundToInt() / 2f

private fun formatScore(value: Float): String {
    val r = roundHalf(value)
    return if (r % 1f == 0f) r.toInt().toString() else String.format(Locale.US, "%.1f", r)
}
