package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.TanStudioData
import com.example.data.local.AnalysisRecord
import com.example.data.local.PhotoEntry
import com.example.data.model.AiModule
import com.example.data.model.TanProductType
import com.example.data.model.TanShade
import com.example.data.model.UserSettings
import com.example.ui.AuraViewModel
import com.example.ui.ModuleUiState
import com.example.ui.components.AskAiActionRow
import com.example.ui.components.AuraCard
import com.example.ui.components.AuraPill
import com.example.ui.components.AuraPrimaryButton
import com.example.ui.components.AuraSectionHeader
import com.example.ui.components.GlobalRuleBlock
import com.example.ui.components.ModuleModelChip
import com.example.ui.components.ModuleStatusBanner
import com.example.ui.components.PhotoActionButtons
import com.example.ui.components.SubTabStrip
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAuraAccent
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusMint
import com.example.ui.theme.StatusRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.math.roundToInt

@Composable
internal fun TanStudioSection(
    settings: UserSettings,
    cached: AnalysisRecord?,
    uiState: ModuleUiState,
    photos: List<PhotoEntry>,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    val strings = LocalAppStrings.current

    val targetShade = TanShade.fromName(settings.tanTargetShade)
    val selectedProduct = TanProductType.fromName(settings.tanProductType)
    val guide = remember(selectedProduct) { TanStudioData.guideFor(selectedProduct) }
    var progressDraft by remember(settings.tanProgressPercent) { mutableFloatStateOf(settings.tanProgressPercent.toFloat()) }
    var manualUndertoneIdx by remember { mutableIntStateOf(1) } // Neutral default
    val manualEstimate = TanStudioData.undertoneOptions[manualUndertoneIdx.coerceIn(0, TanStudioData.undertoneOptions.lastIndex)]

    val beforePhotos = remember(photos) { photos.filter { it.tag == "tan_before" } }
    val afterPhotos = remember(photos) { photos.filter { it.tag == "tan_after" } }
    var beforeIdx by remember { mutableIntStateOf(0) }
    var afterIdx by remember { mutableIntStateOf(0) }
    var sliderPos by remember { mutableFloatStateOf(0.5f) }

    val json = remember(cached?.jsonResult) {
        cached?.jsonResult?.let { runCatching { JSONObject(it) }.getOrNull() }
    }
    val aiShadeName = json?.optString("recommended_shade")?.takeIf { it.isNotBlank() }
        ?: settings.tanEstimatedShade.takeIf { it.isNotBlank() }
    val aiShade = aiShadeName?.let { TanShade.fromName(it) }
    val tanContext = "User selected undertone=${manualEstimate.undertone}, target=${targetShade.displayName}, product=${selectedProduct.label}. Estimate only. Self-tanner, gradual lotion, and bronzer only; no sunbathing, tanning beds, injections, sprays, or pills. Include patch test, steps, removal, and SPF 30+ reminder."

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuraSectionHeader(
            title = strings.tanTitle,
            subtitle = strings.tanSubtitle,
            trailing = {
                ModuleModelChip(
                    settings.effectiveModelFor(AiModule.TAN.key),
                    settings.moduleModelOverrides.containsKey(AiModule.TAN.key),
                ) { vm.setModuleModelOverride(AiModule.TAN.key, it) }
            },
        )
        ModuleStatusBanner(
            uiState,
            onRetry = { vm.runModuleAnalysis(AiModule.TAN, extraContext = tanContext) },
            onOpenSettings = onOpenSettings,
        )

        // 1. Optional Selfie -> Estimated Undertone & Fake-Tan Shade
        AuraCard(highlighted = true) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Undertone & Shade Estimate", style = MaterialTheme.typography.titleLarge, color = accent.accent)
                AuraPill("ESTIMATE ONLY", StatusAmber)
            }
            Spacer(Modifier.height(4.dp))
            Text(strings.tanEstimateNote, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Spacer(Modifier.height(10.dp))

            // 3 Fake-Tan Shade Swatches (Golden / Bronze / Warm)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TanShade.entries.forEach { shade ->
                    val isRecommended = (aiShade ?: manualEstimate.suggestedShade) == shade
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianElevated)
                            .border(
                                BorderStroke(if (isRecommended) 2.dp else 1.dp, if (isRecommended) accent.accent else ObsidianBorder),
                                RoundedCornerShape(14.dp),
                            )
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(shade.swatchHex), Color(shade.highlightHex))
                                    )
                                ),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(shade.displayName, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        if (isRecommended) {
                            Text("Est. Match", style = MaterialTheme.typography.labelSmall, color = StatusMint)
                        } else {
                            Text(shade.bestFor.substringBefore(" "), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text("Quick Undertone Picker (works without selfie)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Spacer(Modifier.height(4.dp))
            SubTabStrip(
                tabs = TanStudioData.undertoneOptions.map { it.undertone },
                selectedIndex = manualUndertoneIdx,
                onSelect = { manualUndertoneIdx = it },
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianElevated)
                    .padding(10.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = accent.accent, modifier = Modifier.size(16.dp))
                Text(
                    "Estimated match for ${manualEstimate.undertone} undertone: ${manualEstimate.suggestedShade.displayName}. ${manualEstimate.explanation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }

            Spacer(Modifier.height(10.dp))
            Text("Optional Selfie — AI shade estimate (Golden / Bronze / Warm)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(Modifier.height(6.dp))
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri ->
                    vm.savePhotoAndAnalyze(uri, AiModule.TAN, tag = "tan_selfie", extraContext = tanContext)
                },
                galleryLabel = "Selfie Estimate",
                cameraLabel = "Take Selfie",
            )
            Spacer(Modifier.height(8.dp))
            AuraPrimaryButton(
                text = "Estimate Shade (Text Only)",
                icon = Icons.Default.AutoAwesome,
                onClick = { vm.runModuleAnalysis(AiModule.TAN, extraContext = tanContext) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "tan_estimate_text_button",
            )
        }

        // 2. AI Shade Estimate Output (if available)
        if (json != null) {
            AuraCard {
                val estUndertone = json.optString("undertone_estimate")
                val recShade = json.optString("recommended_shade")
                val disclaimer = json.optString("estimate_disclaimer")
                val reason = json.optString("shade_reason")
                val bestProd = json.optString("best_product_type")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("AI Shade Estimate", style = MaterialTheme.typography.titleMedium, color = accent.accent)
                    if (recShade.isNotBlank()) AuraPill("$recShade (est.)", StatusMint)
                }
                Spacer(Modifier.height(4.dp))
                if (estUndertone.isNotBlank()) {
                    Text("Estimated undertone: $estUndertone", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                }
                if (bestProd.isNotBlank()) {
                    Text("Suggested product: $bestProd", style = MaterialTheme.typography.labelSmall, color = StatusMint)
                }
                if (reason.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(reason, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                if (disclaimer.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(disclaimer, style = MaterialTheme.typography.labelSmall, color = StatusAmber)
                }
                Spacer(Modifier.height(8.dp))
                JsonListSection("Patch Test (AI)", json.optJSONArray("patch_test"), StatusAmber)
                JsonListSection("Application Steps (AI)", json.optJSONArray("steps"), TextPrimary)
                JsonListSection("Safe Removal (AI)", json.optJSONArray("removal"), StatusMint)
                val spf = json.optString("spf_reminder")
                if (spf.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text("SPF: $spf", style = MaterialTheme.typography.labelSmall, color = StatusAmber)
                }
                Spacer(Modifier.height(8.dp))
                GlobalRuleBlock(
                    timeline = json.optString("timeline").ifBlank { "Builds in 4–8h (self-tanner) or 2–4d (gradual)." },
                    expectedResult = json.optString("expected_result").ifBlank { "Subtle cosmetic warmth." },
                    fallback = json.optString("fallback").ifBlank { "Use wash-off bronzer or gradual lotion first." },
                )
            }
        }

        // 3. Target Shade & Progress Tracker
        AuraCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings.tanTargetProgressTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                AuraPill("${progressDraft.roundToInt()}%", accent.accent)
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TanShade.entries.forEach { shade ->
                    val active = targetShade == shade
                    Surface(
                        onClick = { vm.setTanPreferences(shade.name, selectedProduct.name, progressDraft.roundToInt()) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) accent.accentDim else ObsidianElevated,
                        border = BorderStroke(if (active) 2.dp else 1.dp, if (active) accent.accent else ObsidianBorder),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("tan_target_${shade.name.lowercase()}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(shade.swatchHex)))
                            Spacer(Modifier.width(6.dp))
                            Text(shade.displayName, style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium), color = if (active) TextPrimary else TextSecondary)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(targetShade.finishNote, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Shade Progress", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(TanStudioData.progressStageLabel(progressDraft.roundToInt()), style = MaterialTheme.typography.labelSmall, color = StatusMint)
            }
            Slider(
                value = progressDraft,
                onValueChange = { progressDraft = it },
                onValueChangeFinished = {
                    vm.setTanPreferences(targetShade.name, selectedProduct.name, progressDraft.roundToInt())
                },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(thumbColor = Color(targetShade.highlightHex), activeTrackColor = Color(targetShade.swatchHex)),
                modifier = Modifier.testTag("tan_progress_slider"),
            )
            LinearProgressIndicator(
                progress = { (progressDraft / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                color = Color(targetShade.swatchHex),
                trackColor = ObsidianBorder,
            )
        }

        // 4. Before / After Tan Photos (Stored locally in Room Vault)
        AuraCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings.tanBeforeAfterTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                AuraPill("${beforePhotos.size} / ${afterPhotos.size}", StatusMint)
            }
            Spacer(Modifier.height(4.dp))
            Text("Saved locally in your Photo Vault. Take both in the same lighting for an honest comparison.", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(Modifier.height(8.dp))
            Text("Before Photo (Baseline)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Spacer(Modifier.height(4.dp))
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> vm.saveTanProgressPhoto(uri, isAfter = false) },
                galleryLabel = "Before Gallery",
                cameraLabel = "Before Cam",
            )
            Spacer(Modifier.height(8.dp))
            Text("After Photo (Progress)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Spacer(Modifier.height(4.dp))
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> vm.saveTanProgressPhoto(uri, isAfter = true) },
                galleryLabel = "After Gallery",
                cameraLabel = "After Cam",
            )

            if (beforePhotos.isNotEmpty() && afterPhotos.isNotEmpty()) {
                val safeBefore = beforePhotos[beforeIdx.coerceIn(0, beforePhotos.lastIndex)]
                val safeAfter = afterPhotos[afterIdx.coerceIn(0, afterPhotos.lastIndex)]
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = { beforeIdx = (beforeIdx + 1) % beforePhotos.size },
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianElevated,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Text("Before: ${safeBefore.dateLabel}", style = MaterialTheme.typography.labelSmall, color = TextPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                    }
                    Surface(
                        onClick = { afterIdx = (afterIdx + 1) % afterPhotos.size },
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianElevated,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Text("After: ${safeAfter.dateLabel}", style = MaterialTheme.typography.labelSmall, color = StatusMint, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 3.4f)
                        .clip(RoundedCornerShape(16.dp))
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures { change, _ ->
                                change.consume()
                                sliderPos = (change.position.x / size.width.toFloat()).coerceIn(0.05f, 0.95f)
                            }
                        },
                ) {
                    AsyncImage(model = File(safeAfter.filePath), contentDescription = "After tan photo", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    AsyncImage(
                        model = File(safeBefore.filePath),
                        contentDescription = "Before tan photo",
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithContent {
                                clipRect(right = size.width * sliderPos) {
                                    this@drawWithContent.drawContent()
                                }
                            },
                        contentScale = ContentScale.Crop,
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val x = size.width * sliderPos
                        drawLine(accent.accent, Offset(x, 0f), Offset(x, size.height), strokeWidth = 2.5.dp.toPx())
                        drawCircle(accent.accent, radius = 10.dp.toPx(), center = Offset(x, size.height / 2f))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("Drag left ↔ right to compare Before vs After.", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            } else if (beforePhotos.isNotEmpty() || afterPhotos.isNotEmpty()) {
                val single = (beforePhotos.firstOrNull() ?: afterPhotos.firstOrNull())
                if (single != null) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AsyncImage(
                            model = File(single.filePath),
                            contentDescription = "Saved tan photo",
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, accent.borderGlow, RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Text(
                            if (beforePhotos.isEmpty()) "Add a Before photo to unlock the comparison slider."
                            else "Add an After photo once your shade develops to compare side-by-side.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }

        // 5. Safe Product Guides (Self-Tanner, Gradual Lotion, Wash-Off Bronzer)
        AuraCard {
            Text(strings.tanSafeProductsTitle, style = MaterialTheme.typography.titleLarge, color = accent.accent)
            Spacer(Modifier.height(6.dp))
            SubTabStrip(
                tabs = TanProductType.entries.map { it.label },
                selectedIndex = TanProductType.entries.indexOf(selectedProduct).coerceAtLeast(0),
                onSelect = { idx ->
                    val chosen = TanProductType.entries[idx]
                    vm.setTanPreferences(targetShade.name, chosen.name, progressDraft.roundToInt())
                },
            )
            Spacer(Modifier.height(8.dp))
            Text(guide.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text("${guide.bestFor} · ${guide.wearTime}", style = MaterialTheme.typography.labelSmall, color = StatusMint)

            Spacer(Modifier.height(10.dp))
            GuideStepBlock("1. 24-Hour Patch Test", guide.patchTest, StatusAmber)
            Spacer(Modifier.height(8.dp))
            GuideStepBlock("2. Application Steps", guide.applicationSteps, accent.accent)
            Spacer(Modifier.height(8.dp))
            GuideStepBlock("3. Gentle Removal", guide.removalSteps, StatusMint)
            Spacer(Modifier.height(8.dp))
            Text(guide.cautionNote, style = MaterialTheme.typography.labelSmall, color = StatusAmber)
        }

        // 6. Prominent SPF 30+ Daily Reminder
        AuraCard(highlighted = true) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.WbSunny, contentDescription = "SPF 30+ reminder", tint = StatusAmber, modifier = Modifier.size(20.dp))
                Text(strings.tanSpfTitle, style = MaterialTheme.typography.titleMedium, color = StatusAmber)
            }
            Spacer(Modifier.height(6.dp))
            Text(strings.tanSpfBody, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            Spacer(Modifier.height(10.dp))
            AuraPrimaryButton(
                text = strings.tanAddSpfTask,
                icon = Icons.Default.AddTask,
                onClick = { vm.addSpfTaskForToday() },
                modifier = Modifier.fillMaxWidth(),
                testTag = "tan_add_spf_task_button",
            )
        }

        // 7. Strict Safety Boundary (NO UV / tanning beds / injections / sprays / pills)
        AuraCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Shield, contentDescription = "Safety boundary", tint = StatusRose, modifier = Modifier.size(18.dp))
                Text(strings.tanNoUnsafeTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            Spacer(Modifier.height(6.dp))
            TanStudioData.safetyRules.forEach { rule ->
                Row(
                    modifier = Modifier.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusMint, modifier = Modifier.size(14.dp).padding(top = 2.dp))
                    Text(rule, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            Spacer(Modifier.height(10.dp))
            AskAiActionRow(onAskAi = { vm.openAskAi(AiModule.TAN, cached?.jsonResult.orEmpty(), cached?.photoPath) })
        }
    }
}

@Composable
private fun GuideStepBlock(title: String, steps: List<String>, titleColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianElevated)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = titleColor)
        steps.forEachIndexed { idx, step ->
            Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
        }
    }
}

@Composable
private fun JsonListSection(title: String, arr: JSONArray?, color: Color) {
    if (arr == null || arr.length() == 0) return
    Column(modifier = Modifier.padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = color)
        for (i in 0 until arr.length()) {
            val line = arr.optString(i)
            if (line.isNotBlank()) Text("• $line", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}
