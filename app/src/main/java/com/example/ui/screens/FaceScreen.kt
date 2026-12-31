package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.AnalysisRecord
import com.example.data.model.AiModule
import com.example.data.model.FaceSubTab
import com.example.data.model.UserSettings
import com.example.ui.AuraViewModel
import com.example.ui.ModuleUiState
import com.example.ui.components.ApiKeyMissingBanner
import com.example.ui.components.AskAiActionRow
import com.example.ui.components.AuraAnimatedBar
import com.example.ui.components.AuraCard
import com.example.ui.components.AuraPill
import com.example.ui.components.AuraPrimaryButton
import com.example.ui.components.AuraScoreGauge
import com.example.ui.components.AuraSectionHeader
import com.example.ui.components.GlobalRuleBlock
import com.example.ui.components.ModuleModelChip
import com.example.ui.components.ModuleStatusBanner
import com.example.ui.components.PhotoActionButtons
import com.example.ui.components.SubTabStrip
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAuraAccent
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusMint
import com.example.ui.theme.StatusRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ToothShadeA1
import com.example.ui.theme.ToothShadeA2
import com.example.ui.theme.ToothShadeA3
import com.example.ui.theme.ToothShadeB1
import com.example.ui.theme.ToothShadeB2
import com.example.ui.theme.ToothShadeC3
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

@Composable
fun FaceScreen(
    settings: UserSettings,
    analyses: Map<String, AnalysisRecord>,
    moduleStates: Map<String, ModuleUiState>,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SubTabStrip(
                tabs = FaceSubTab.entries.map { strings.faceSubTab(it) },
                selectedIndex = selectedSubTab,
                onSelect = onSelectSubTab,
            )
        }
        if (!settings.hasApiKey) {
            item { ApiKeyMissingBanner(onOpenSettings = onOpenSettings) }
        }
        item {
            when (FaceSubTab.entries[selectedSubTab.coerceIn(0, FaceSubTab.entries.lastIndex)]) {
                FaceSubTab.DEBLOAT -> DebloatModuleSection(settings, analyses["debloat"], moduleStates["debloat"] ?: ModuleUiState(), vm, onOpenSettings)
                FaceSubTab.SKIN -> SkinModuleSection(settings, analyses["skin"], moduleStates["skin"] ?: ModuleUiState(), vm, onOpenSettings)
                FaceSubTab.FEATURES -> LipsEyesBrowsSection(settings, analyses, moduleStates, vm, onOpenSettings)
                FaceSubTab.TIER -> TierModuleSection(settings, analyses["tier"], moduleStates["tier"] ?: ModuleUiState(), vm, onOpenSettings)
                FaceSubTab.TEETH -> TeethModuleSection(settings, analyses["teeth"], moduleStates["teeth"] ?: ModuleUiState(), vm, onOpenSettings)
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun DebloatModuleSection(
    settings: UserSettings,
    cached: AnalysisRecord?,
    uiState: ModuleUiState,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    val json = remember(cached?.jsonResult) { cached?.jsonResult?.let { runCatching { JSONObject(it) }.getOrNull() } }
    val score = json?.optInt("puffiness_score", settings.lastBloatScore) ?: settings.lastBloatScore
    val severity = json?.optString("severity", "moderate") ?: "moderate"
    val bloatLabel = json?.optString("bloat_label").takeIf { !it.isNullOrBlank() } ?: "Subah khali pet selfie lo accurate % ke liye."

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuraSectionHeader(
            title = "Debloat Scanner",
            subtitle = "Morning empty-stomach selfie · Re-scan every 48h",
            trailing = {
                ModuleModelChip(
                    currentModel = settings.effectiveModelFor("debloat"),
                    isOverridden = settings.moduleModelOverrides.containsKey("debloat"),
                    onSelectModel = { vm.setModuleModelOverride("debloat", it) },
                )
            },
        )
        ModuleStatusBanner(uiState, onRetry = { vm.runModuleAnalysis(AiModule.DEBLOAT) }, onOpenSettings = onOpenSettings)

        AuraCard(highlighted = true) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                AuraScoreGauge(score = score, label = "BLOAT %", accentColor = if (score > 60) StatusRose else if (score > 38) StatusAmber else StatusMint)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AuraPill("SEVERITY: ${severity.uppercase()}", if (severity == "high") StatusRose else StatusAmber)
                    Text(bloatLabel, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text("Sodium likelihood: ${json?.optString("sodium_bloat_likelihood", "Medium — late night salt/water check")}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("Width vs baseline: ${json?.optString("face_width_vs_baseline_delta", "Baseline pending")}", style = MaterialTheme.typography.labelSmall, color = accent.accent)
                }
            }
            Spacer(Modifier.height(12.dp))
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> vm.savePhotoAndAnalyze(uri, AiModule.DEBLOAT) },
                galleryLabel = "Upload Selfie",
                cameraLabel = "Subah Scan",
            )
        }

        // Photo with heat markers if available
        cached?.photoPath?.takeIf { File(it).exists() }?.let { path ->
            AuraCard(padding = 12.dp) {
                Text("Puffy Zone Heat Markers", style = MaterialTheme.typography.titleSmall, color = accent.accent)
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(14.dp))) {
                    AsyncImage(model = File(path), contentDescription = "Debloat scan photo", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    val areas = json?.optJSONArray("puffy_areas")
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val defaultPoints = listOf(
                            Triple(0.36f, 0.42f, 0.65f),
                            Triple(0.64f, 0.42f, 0.65f),
                            Triple(0.32f, 0.56f, 0.55f),
                            Triple(0.68f, 0.56f, 0.55f),
                            Triple(0.50f, 0.72f, 0.70f),
                        )
                        if (areas != null && areas.length() > 0) {
                            for (i in 0 until areas.length()) {
                                val a = areas.optJSONObject(i) ?: continue
                                val px = a.optDouble("x", 0.5).toFloat().coerceIn(0.1f, 0.9f)
                                val py = a.optDouble("y", 0.5).toFloat().coerceIn(0.1f, 0.9f)
                                val intensity = (a.optInt("score", 60) / 100f).coerceIn(0.25f, 1f)
                                drawCircle(
                                    color = (if (intensity > 0.6f) StatusRose else StatusAmber).copy(alpha = 0.38f),
                                    radius = size.minDimension * 0.11f * intensity,
                                    center = Offset(size.width * px, size.height * py),
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 4.dp.toPx(),
                                    center = Offset(size.width * px, size.height * py),
                                )
                            }
                        } else {
                            defaultPoints.forEach { (px, py, inten) ->
                                drawCircle(
                                    color = StatusAmber.copy(alpha = 0.32f),
                                    radius = size.minDimension * 0.1f * inten,
                                    center = Offset(size.width * px, size.height * py),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                AuraPrimaryButton(
                    text = if (uiState.isGeneratingPreview) "Generating Preview…" else "Aise Dikhoge (7-Day Preview)",
                    icon = Icons.Default.AutoFixHigh,
                    enabled = !uiState.isGeneratingPreview,
                    onClick = {
                        vm.generateUpgradedPreview(
                            AiModule.DEBLOAT,
                            path,
                            "Subtle realistic facial debloat preview of the exact same person after 14 days of low sodium and lymphatic drainage. Keep identity identical, slightly less under-eye and cheek puffiness, cleaner jawline contour, natural lighting."
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                uiState.previewError?.let {
                    Spacer(Modifier.height(6.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = StatusAmber)
                }
                uiState.previewImagePath?.takeIf { File(it).exists() }?.let { prev ->
                    Spacer(Modifier.height(10.dp))
                    Text("Expected 7–14 Day Mockup:", style = MaterialTheme.typography.labelMedium, color = StatusMint)
                    Spacer(Modifier.height(6.dp))
                    AsyncImage(model = File(prev), contentDescription = "Aise dikhoge preview", modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Crop)
                }
            }
        }

        // 3-Phase Debloat Protocol
        AuraCard {
            Text("3-Phase Debloat Protocol", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(8.dp))
            ProtocolBlock(
                "0–60 MIN INSTANT",
                StatusMint,
                jsonArrayToList(json?.optJSONArray("phase_0_60m")).ifEmpty {
                    listOf(
                        "Cold water splash / ice dunk — 30 sec (3×10s).",
                        "10 min brisk walk — circulation kickstart.",
                        "500ml paani + pinch salt-free potassium / lemon.",
                        "5 min lymphatic massage: chin → jawline → ears → collarbone downward.",
                    )
                },
            )
            Spacer(Modifier.height(10.dp))
            ProtocolBlock(
                "AAJ KA DIN",
                accent.accent,
                jsonArrayToList(json?.optJSONArray("phase_today")).ifEmpty {
                    listOf(
                        "Sodium strictly <2g (chips, maggi, achar, soy sauce ZERO).",
                        "Dairy, refined sugar aur alcohol aaj band.",
                        "3L paani evenly spread across day.",
                        "7–8h neend with extra thin head elevation pillow.",
                    )
                },
            )
            Spacer(Modifier.height(10.dp))
            ProtocolBlock(
                "7–14 DIN CONSISTENT",
                StatusAmber,
                jsonArrayToList(json?.optJSONArray("phase_7_14d")).ifEmpty {
                    listOf(
                        "Fixed sleep/wake time (±30 min).",
                        "Daily potassium food: banana, coconut water, spinach.",
                        "10 min morning sun + gentle gua sha / knuckles drain.",
                    )
                },
            )
            Spacer(Modifier.height(10.dp))
            GlobalRuleBlock(
                timeline = json?.optString("timeline").takeIf { !it.isNullOrBlank() } ?: "Aaj se 60–70% bloat 3 din me nikal jayega, baaki 10–14 din.",
                expectedResult = json?.optString("expected_result").takeIf { !it.isNullOrBlank() } ?: "Sharper cheekbone separation + tighter under-eye & jawline.",
                fallback = json?.optString("fallback").takeIf { !it.isNullOrBlank() } ?: "Electrolyte na mile to 1 glass coconut water ya nimbu + kala namak pinch.",
            )
            Spacer(Modifier.height(12.dp))
            AskAiActionRow(
                onAskAi = { vm.openAskAi(AiModule.DEBLOAT, cached?.jsonResult.orEmpty(), cached?.photoPath) },
                onFeedbackRegen = { vm.runModuleAnalysis(AiModule.DEBLOAT, feedbackAngle = 1) },
            )
        }
    }
}

@Composable
private fun SkinModuleSection(
    settings: UserSettings,
    cached: AnalysisRecord?,
    uiState: ModuleUiState,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    var modeTab by remember { mutableIntStateOf(0) } // 0 = Natural, 1 = Budget Products
    val json = remember(cached?.jsonResult) { cached?.jsonResult?.let { runCatching { JSONObject(it) }.getOrNull() } }
    val glowScore = json?.optInt("glow_score", settings.lastSkinScore) ?: settings.lastSkinScore

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuraSectionHeader(
            title = "Skin Analyzer",
            subtitle = "Dual mode: Gharelu kitchen + Budget India (<₹500)",
            trailing = {
                ModuleModelChip(
                    currentModel = settings.effectiveModelFor("skin"),
                    isOverridden = settings.moduleModelOverrides.containsKey("skin"),
                    onSelectModel = { vm.setModuleModelOverride("skin", it) },
                )
            },
        )
        ModuleStatusBanner(uiState, onRetry = { vm.runModuleAnalysis(AiModule.SKIN) }, onOpenSettings = onOpenSettings)

        AuraCard(highlighted = true) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AuraScoreGauge(score = glowScore, label = "GLOW", size = 104.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(json?.optString("summary")?.ifBlank { null } ?: "Selfie upload karo acne, marks, tan, pores & dark circles map karne ke liye.", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    AuraPill("SPF 50 ROZ · NON-NEGOTIABLE", StatusMint)
                }
            }
            Spacer(Modifier.height(12.dp))
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> vm.savePhotoAndAnalyze(uri, AiModule.SKIN) },
                galleryLabel = "Skin Photo",
                cameraLabel = "Scan Face",
            )
        }

        SubTabStrip(tabs = listOf("A) Gharelu / Natural", "B) Budget (<₹500)"), selectedIndex = modeTab, onSelect = { modeTab = it })

        if (modeTab == 0) {
            AuraCard {
                Text("Kitchen Remedies (Exact Ratio & Timing)", style = MaterialTheme.typography.titleLarge, color = accent.accent)
                Spacer(Modifier.height(8.dp))
                val remedies = json?.optJSONArray("natural_remedies")
                if (remedies != null && remedies.length() > 0) {
                    for (i in 0 until remedies.length()) {
                        val r = remedies.optJSONObject(i) ?: continue
                        KeyValueRow(r.optString("issue"), "${r.optString("recipe")} · ${r.optString("time")} · ${r.optString("frequency")} · ${r.optString("timeline")}")
                    }
                } else {
                    KeyValueRow("Acne / Oil", "Multani mitti + rose water (2:1), 10 min, 2x/wk · 3–4 hafte me farak")
                    KeyValueRow("Acne Marks / PIH", "Raw honey + haldi pinch (1:0.2), 10 min, 3x/wk · 4–6 hafte")
                    KeyValueRow("Tan / Dullness", "Besan + dahi + haldi (2:1:0.2), 12 min, 2x/wk · 2–3 hafte")
                    KeyValueRow("Dark Circles", "Chilled green tea bag compress 10 min roz · 2 hafte")
                    KeyValueRow("Pores / Texture", "Ice cube wrap glide 45s after wash · daily")
                }
            }
        } else {
            AuraCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Budget India (<₹500)", style = MaterialTheme.typography.titleLarge, color = accent.accent)
                    AuraPill(json?.optString("budget_total_inr")?.ifBlank { null } ?: "Total ~₹980", StatusMint)
                }
                Spacer(Modifier.height(8.dp))
                val products = json?.optJSONArray("budget_products")
                if (products != null && products.length() > 0) {
                    for (i in 0 until products.length()) {
                        val p = products.optJSONObject(i) ?: continue
                        KeyValueRow("${p.optString("issue")} · ${p.optString("price_inr")}", "${p.optString("product")} (${p.optString("when")}) · Avoid: ${p.optString("avoid")}")
                    }
                } else {
                    KeyValueRow("Cleanser · ₹220–₹299", "Gentle Salicylic 1–2% face wash (PM) / Hydrating wash (AM)")
                    KeyValueRow("Treatment · ₹249–₹349", "Niacinamide 5% ya Adapalene 0.1% (PM pea-size, acne)")
                    KeyValueRow("Moisturizer · ₹199–₹275", "Oil-free Ceramide / Hyaluronic gel cream (AM & PM)")
                    KeyValueRow("SPF 50 · ₹299–₹399", "Matte Gel Sunscreen PA++++ (2-finger roz subah)")
                }
                Spacer(Modifier.height(8.dp))
                Text("AM: Cleanse → Moisturizer → SPF 50  |  PM: Cleanse → Active (alt day) → Moisturizer", style = MaterialTheme.typography.labelSmall, color = StatusMint)
            }
        }

        AuraCard {
            Text("Kya Avoid Karo", style = MaterialTheme.typography.titleSmall, color = StatusRose)
            Spacer(Modifier.height(4.dp))
            Text("• Harsh walnut scrubs, lemon seedha skin pe, toothpaste on pimple\n• Fragrance-heavy soaps & >2x/day washing\n• Bina SPF 50 dhoop me nikalna", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(10.dp))
            GlobalRuleBlock(
                timeline = json?.optString("timeline_7d")?.ifBlank { null }?.let { "7d: $it | 30d: ${json.optString("timeline_30d")}" } ?: "7 din: less oil/redness · 30 din: visible marks fade & even glow.",
                expectedResult = "Clean barrier, fewer active breakouts, brighter even tone.",
                fallback = json?.optString("fallback")?.ifBlank { null } ?: "Budget tight hai? Sirf Gentle Cleanser + SPF 50 se start karo.",
            )
            Spacer(Modifier.height(12.dp))
            AskAiActionRow(
                onAskAi = { vm.openAskAi(AiModule.SKIN, cached?.jsonResult.orEmpty(), cached?.photoPath) },
                onFeedbackRegen = { vm.runModuleAnalysis(AiModule.SKIN, feedbackAngle = 1) },
            )
        }
    }
}

@Composable
private fun LipsEyesBrowsSection(
    settings: UserSettings,
    analyses: Map<String, AnalysisRecord>,
    moduleStates: Map<String, ModuleUiState>,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    var innerTab by remember { mutableIntStateOf(0) } // 0 Lips, 1 Eyes, 2 Brows
    val module = when (innerTab) {
        0 -> AiModule.LIPS
        1 -> AiModule.EYES
        else -> AiModule.BROWS
    }
    val cached = analyses[module.key]
    val uiState = moduleStates[module.key] ?: ModuleUiState()
    val json = remember(cached?.jsonResult) { cached?.jsonResult?.let { runCatching { JSONObject(it) }.getOrNull() } }
    val accent = LocalAuraAccent.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SubTabStrip(tabs = listOf("Lips", "Eyes", "Eyebrows"), selectedIndex = innerTab, onSelect = { innerTab = it })
        ModuleStatusBanner(uiState, onRetry = { vm.runModuleAnalysis(module) }, onOpenSettings = onOpenSettings)

        AuraCard(highlighted = true) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(module.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                ModuleModelChip(settings.effectiveModelFor(module.key), settings.moduleModelOverrides.containsKey(module.key)) { vm.setModuleModelOverride(module.key, it) }
            }
            Spacer(Modifier.height(8.dp))
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> vm.savePhotoAndAnalyze(uri, module) },
                galleryLabel = "${module.title} Photo",
                cameraLabel = "Scan",
            )
        }

        AuraCard {
            when (innerTab) {
                0 -> {
                    Text("Fuller Lips + Natural Pink/Red", style = MaterialTheme.typography.titleMedium, color = accent.accent)
                    Spacer(Modifier.height(6.dp))
                    KeyValueRow("Growth / Volume", "5 min daily lip massage, honey+sugar scrub 2x/wk, nasal breathing, lip-pumping 5×3 sets.")
                    KeyValueRow("Natural Colour", "Beetroot+honey pack 10 min, pomegranate dab, rose water+glycerin overnight, DIY chukandar tint.")
                    KeyValueRow("Budget Product", "SPF tinted lip balm (₹149–₹250) ya subtle lip stain.")
                    Spacer(Modifier.height(8.dp))
                    GlobalRuleBlock("2–3 hafte colour · 4–6 hafte slight fullness", "Soft hydrated pink-tinted lips.", "Sensitive ho to sirf pure ghee/vaseline overnight.")
                }
                1 -> {
                    Text("Eyes · Shape: ${json?.optString("eye_shape")?.ifBlank { null } ?: "Scan needed"}", style = MaterialTheme.typography.titleMedium, color = accent.accent)
                    Spacer(Modifier.height(6.dp))
                    KeyValueRow("Dark Circles / Puff", "Cold steel spoon 2 min, kheera slice 10 min, green tea bag compress, head-elevated sleep.")
                    KeyValueRow("Grooming Tips", "Tight brow-to-eye gap keep clean, eyelash curl 10s, neutral matte concealer (if needed).")
                    KeyValueRow("Budget Under-Eye", "Caffeine 5% + peptide under-eye serum (₹299–₹449).")
                    Spacer(Modifier.height(8.dp))
                    GlobalRuleBlock("7 din puffiness down · 4 hafte dark circles fade", "Alert, rested, sharper hunter-eye frame.", "Neend 7h na mile to chilled spoon + 500ml paani subah.")
                }
                else -> {
                    Text("Eyebrows · Growth & Trim Map", style = MaterialTheme.typography.titleMedium, color = accent.accent)
                    Spacer(Modifier.height(6.dp))
                    KeyValueRow("Growth Serum", "Castor oil + almond oil (1:1) nightly spoolie se. Derma-roller 0.5mm 1x/week.")
                    KeyValueRow("Face-Shape Fit", "Straight thick slight-arch brow for ${settings.faceShape} face. Tail outer eye corner tak.")
                    KeyValueRow("Keep vs Remove", "Keep: dense inner head + natural thickness. Remove: center unibrow + stray lower lid dots.")
                    Spacer(Modifier.height(8.dp))
                    GlobalRuleBlock("8–12 hafte natural thickness", "Bold masculine eye frame (zero over-pluck).", "Derma-roller na ho to finger circulation massage 2 min/night.")
                }
            }
            Spacer(Modifier.height(12.dp))
            AskAiActionRow(
                onAskAi = { vm.openAskAi(module, cached?.jsonResult.orEmpty(), cached?.photoPath) },
                onFeedbackRegen = { vm.runModuleAnalysis(module, feedbackAngle = 1) },
            )
        }
    }
}

@Composable
private fun TierModuleSection(
    settings: UserSettings,
    cached: AnalysisRecord?,
    uiState: ModuleUiState,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    val json = remember(cached?.jsonResult) { cached?.jsonResult?.let { runCatching { JSONObject(it) }.getOrNull() } }
    val tier = json?.optString("tier")?.ifBlank { null } ?: settings.baselineTier
    val score = json?.optInt("overall_score", settings.baselineScore) ?: settings.baselineScore
    val tiers = listOf("LTN", "MTN", "HTN", "Chadlite", "Chad")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuraSectionHeader(
            title = "Tier Rating (Honest)",
            subtitle = "No inflation · Re-scan every 14 days",
            trailing = {
                ModuleModelChip(settings.effectiveModelFor("tier"), settings.moduleModelOverrides.containsKey("tier")) { vm.setModuleModelOverride("tier", it) }
            },
        )
        ModuleStatusBanner(uiState, onRetry = { vm.runModuleAnalysis(AiModule.TIER) }, onOpenSettings = onOpenSettings)

        AuraCard(highlighted = true) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AuraPill("TUM ABHI IS STAGE PE HO", accent.accent)
                    Text(tier, style = MaterialTheme.typography.displayLarge, color = accent.accent)
                    Text(json?.optString("stage_note")?.ifBlank { null } ?: "Honest baseline rating. Front neutral photo upload karke full 12-metric scan karo.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                AuraScoreGauge(score = score, label = "SCORE", subLabel = "/100")
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                tiers.forEach { t ->
                    val active = t.equals(tier, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) accent.accent else ObsidianElevated)
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(t, style = MaterialTheme.typography.labelSmall, color = if (active) Color(0xFF0A0A0B) else TextMuted, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> vm.savePhotoAndAnalyze(uri, AiModule.TIER) },
                galleryLabel = "Upload Selfie",
                cameraLabel = "14d Re-scan",
            )
        }

        // Weakest Link Highlight
        AuraCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = "Weakest link", tint = StatusRose, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Weakest Link (Pehle Ye Fix Karo)", style = MaterialTheme.typography.titleMedium, color = StatusRose)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                json?.optString("weakest_link")?.ifBlank { null } ?: "Facial bloat + Skin clarity + Grooming frame — ye teen highest ROI blockers hain jo 30–60 din me dramatic jump dete hain.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
            )
        }

        // 12 Sub-scores
        AuraCard {
            Text("12 Sub-Scores (/10)", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(10.dp))
            val subs = json?.optJSONArray("sub_scores")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (subs != null && subs.length() > 0) {
                    for (i in 0 until subs.length()) {
                        val s = subs.optJSONObject(i) ?: continue
                        AuraAnimatedBar(s.optString("label"), s.optDouble("score", 5.5).toFloat(), 10f, s.optString("reason"))
                    }
                } else {
                    listOf(
                        Triple("Jawline", 5.6f, "Scan se exact gonial/bloat separation niklega"),
                        Triple("Cheekbones", 5.8f, "Debloat se zygomatic hollow sharp hoga"),
                        Triple("Canthal Tilt", 5.5f, "Brow framing & squinch posture key"),
                        Triple("Symmetry", 6.2f, "Back sleeping & equal chewing maintain"),
                        Triple("Midface Ratio", 5.9f, "Hairstyle volume balance help karega"),
                        Triple("Skin", 5.2f, "SPF 50 + marks fade = biggest jump"),
                        Triple("Hair", 6.0f, "Face-shape taper fade upgrade"),
                        Triple("Teeth", 5.5f, "A3 → A1 target in 3–4 hafte"),
                        Triple("Grooming", 5.1f, "Brows, neck line, nails sharp rakho"),
                        Triple("Body Fat", 5.6f, "12–14% BF = natural face chisel"),
                        Triple("Style", 5.0f, "Fitted neutrals > loud logos"),
                        Triple("Posture", 5.3f, "Chin tucks + wall angels daily"),
                    ).forEach { (l, v, r) -> AuraAnimatedBar(l, v, 10f, r) }
                }
            }
        }

        AuraCard {
            val nextTier = json?.optString("next_tier_target")?.ifBlank { null } ?: "HTN"
            val days = json?.optInt("next_tier_days", 90) ?: 90
            Text("$tier → $nextTier Plan (~$days Din)", style = MaterialTheme.typography.titleLarge, color = accent.accent)
            Spacer(Modifier.height(8.dp))
            val plan = jsonArrayToList(json?.optJSONArray("next_tier_plan")).ifEmpty {
                listOf(
                    "Day 1–14: Debloat strict (<2g sodium, 3L water) + brow/beard line set.",
                    "Day 15–45: AM/PM budget skin routine + tailored haircut + daily posture.",
                    "Day 46–90: Lean down toward 12–14% BF + neck curls + capsule wardrobe.",
                )
            }
            plan.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.padding(vertical = 2.dp)) }
            Spacer(Modifier.height(10.dp))
            GlobalRuleBlock(
                timeline = "Realistic: $days din consistent follow karne par tier jump",
                expectedResult = json?.optString("expected_result")?.ifBlank { null } ?: "+0.7 to +1.2 point realistic SMV/harmony jump.",
                fallback = json?.optString("fallback")?.ifBlank { null } ?: "Bone structure genetic hai — soft-maxxing levers (BF%, skin, hair, fit) pe 100% max karo.",
            )
            Spacer(Modifier.height(12.dp))
            AskAiActionRow(
                onAskAi = { vm.openAskAi(AiModule.TIER, cached?.jsonResult.orEmpty(), cached?.photoPath, "Main $tier kyu hoon? Sabse pehle kya fix karun?") },
                onFeedbackRegen = { vm.runModuleAnalysis(AiModule.TIER, feedbackAngle = 1) },
            )
        }
    }
}

@Composable
private fun TeethModuleSection(
    settings: UserSettings,
    cached: AnalysisRecord?,
    uiState: ModuleUiState,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    val json = remember(cached?.jsonResult) { cached?.jsonResult?.let { runCatching { JSONObject(it) }.getOrNull() } }
    val currentShade = json?.optString("current_shade")?.ifBlank { null } ?: "A3"
    val targetShade = json?.optString("target_shade")?.ifBlank { null } ?: "B1 / A1"

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuraSectionHeader(
            title = "Teeth Whitening",
            subtitle = "A1–B1 shade guide · Enamel-safe routine",
            trailing = {
                ModuleModelChip(settings.effectiveModelFor("teeth"), settings.moduleModelOverrides.containsKey("teeth")) { vm.setModuleModelOverride("teeth", it) }
            },
        )
        ModuleStatusBanner(uiState, onRetry = { vm.runModuleAnalysis(AiModule.TEETH) }, onOpenSettings = onOpenSettings)

        AuraCard(highlighted = true) {
            Text("Shade Scale: $currentShade → $targetShade", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("A1" to ToothShadeA1, "B1" to ToothShadeB1, "A2" to ToothShadeA2, "B2" to ToothShadeB2, "A3" to ToothShadeA3, "C3" to ToothShadeC3).forEach { (code, col) ->
                    val isCurr = currentShade.contains(code, ignoreCase = true)
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(col)
                                .border(if (isCurr) 2.dp else 0.dp, if (isCurr) accent.accent else Color.Transparent, RoundedCornerShape(8.dp)),
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(code, style = MaterialTheme.typography.labelSmall, color = if (isCurr) accent.accent else TextMuted)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> vm.savePhotoAndAnalyze(uri, AiModule.TEETH) },
                galleryLabel = "Smile Photo",
                cameraLabel = "Scan Teeth",
            )
        }

        AuraCard {
            KeyValueRow("Natural Methods", "Baking soda + lemon drop strictly 1x/wk max · Banana peel inner rub 2 min daily · Coconut oil pull 10 min · Salt+charcoal 1x/wk.")
            KeyValueRow("Budget Products", "Hydrogen peroxide/whitening toothpaste (₹180–₹290) · Whitening strips 14-day (₹450–₹800) · Soft angled brush head.")
            KeyValueRow("Diet Avoid", "Chai, black coffee (straw use karo), cold drink, paan/tobacco, wine.")
            KeyValueRow("Non-Negotiable", "Brush 2×2min + copper/steel tongue scrape + dentist scaling har 6 mahine.")
            Spacer(Modifier.height(8.dp))
            GlobalRuleBlock(
                timeline = json?.optString("timeline")?.ifBlank { null } ?: "2–4 hafte consistent",
                expectedResult = json?.optString("expected_result")?.ifBlank { null } ?: "1–2 shade brighter natural enamel smile.",
                fallback = json?.optString("fallback")?.ifBlank { null } ?: "Sensitivity ho to baking soda/lemon bilkul skip — sirf oil pulling + nano-hydroxyapatite/gentle paste.",
            )
            Spacer(Modifier.height(12.dp))
            AskAiActionRow(
                onAskAi = { vm.openAskAi(AiModule.TEETH, cached?.jsonResult.orEmpty(), cached?.photoPath) },
                onFeedbackRegen = { vm.runModuleAnalysis(AiModule.TEETH, feedbackAngle = 1) },
            )
        }
    }
}

@Composable
fun KeyValueRow(key: String, value: String) {
    val accent = LocalAuraAccent.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianElevated)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
    ) {
        Text(key, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = accent.accent)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
    }
}

@Composable
private fun ProtocolBlock(title: String, color: Color, steps: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        AuraPill(title, color)
        steps.forEach { step ->
            Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(start = 4.dp)) {
                Box(modifier = Modifier.padding(top = 7.dp).size(5.dp).clip(CircleShape).background(color))
                Spacer(Modifier.width(8.dp))
                Text(step, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            }
        }
    }
}

fun jsonArrayToList(arr: JSONArray?): List<String> {
    if (arr == null) return emptyList()
    return buildList {
        for (i in 0 until arr.length()) {
            val s = arr.optString(i)
            if (s.isNotBlank()) add(s)
        }
    }
}
