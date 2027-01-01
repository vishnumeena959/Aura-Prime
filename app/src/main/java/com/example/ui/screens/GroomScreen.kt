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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SeedContent
import com.example.data.local.AnalysisRecord
import com.example.data.local.PhotoEntry
import com.example.data.model.AiModule
import com.example.data.model.GroomSubTab
import com.example.data.model.UserSettings
import com.example.ui.AuraViewModel
import com.example.ui.ModuleUiState
import com.example.ui.components.ApiKeyMissingBanner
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
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusMint
import com.example.ui.theme.StatusRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import org.json.JSONObject
import java.io.File

@Composable
fun GroomScreen(
    settings: UserSettings,
    analyses: Map<String, AnalysisRecord>,
    moduleStates: Map<String, ModuleUiState>,
    photos: List<PhotoEntry>,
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
                tabs = GroomSubTab.entries.map { strings.groomSubTab(it) },
                selectedIndex = selectedSubTab,
                onSelect = onSelectSubTab,
            )
        }
        if (!settings.hasApiKey) {
            item { ApiKeyMissingBanner(onOpenSettings = onOpenSettings) }
        }
        item {
            when (GroomSubTab.entries[selectedSubTab.coerceIn(0, GroomSubTab.entries.lastIndex)]) {
                GroomSubTab.HAIRSTYLE -> HairstyleSection(settings, analyses["hairstyle"], moduleStates["hairstyle"] ?: ModuleUiState(), vm, onOpenSettings)
                GroomSubTab.BEARD -> BeardSection(settings, analyses["beard"], moduleStates["beard"] ?: ModuleUiState(), vm, onOpenSettings)
                GroomSubTab.TRACKER -> BrowBeardTrackerSection(settings, analyses["tracker"], moduleStates["tracker"] ?: ModuleUiState(), vm, onOpenSettings)
                GroomSubTab.FASHION -> FashionSection(settings, analyses["fashion"], moduleStates["fashion"] ?: ModuleUiState(), vm, onOpenSettings)
                GroomSubTab.TAN -> TanStudioSection(settings, analyses["tan"], moduleStates["tan"] ?: ModuleUiState(), photos, vm, onOpenSettings)
                GroomSubTab.AUDIT -> LookAuditSection(settings, analyses["audit"], moduleStates["audit"] ?: ModuleUiState(), vm, onOpenSettings)
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun HairstyleSection(
    settings: UserSettings,
    cached: AnalysisRecord?,
    uiState: ModuleUiState,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    val json = remember(cached?.jsonResult) { cached?.jsonResult?.let { runCatching { JSONObject(it) }.getOrNull() } }
    val faceShape = json?.optString("face_shape")?.ifBlank { null } ?: settings.faceShape

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuraSectionHeader(
            title = "Hairstyle Engine",
            subtitle = "Detected face shape: $faceShape · Barber script ready",
            trailing = {
                ModuleModelChip(settings.effectiveModelFor("hairstyle"), settings.moduleModelOverrides.containsKey("hairstyle")) { vm.setModuleModelOverride("hairstyle", it) }
            },
        )
        ModuleStatusBanner(uiState, onRetry = { vm.runModuleAnalysis(AiModule.HAIRSTYLE) }, onOpenSettings = onOpenSettings)

        AuraCard(highlighted = true) {
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> vm.savePhotoAndAnalyze(uri, AiModule.HAIRSTYLE) },
                galleryLabel = "Face + Hair Photo",
                cameraLabel = "Scan Hairline",
            )
            cached?.photoPath?.takeIf { File(it).exists() }?.let { path ->
                Spacer(Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(14.dp))) {
                    AsyncImage(model = File(path), contentDescription = "Hairline scan", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawLine(
                            color = accent.accent,
                            start = Offset(size.width * 0.22f, size.height * 0.28f),
                            end = Offset(size.width * 0.78f, size.height * 0.28f),
                            strokeWidth = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
                        )
                    }
                    AuraPill("HAIRLINE MAP", accent.accent, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp))
                }
            }
        }

        // 3 Reference Thumbnail Styles
        Text("3 Best Style References", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        val styles = listOf(
            Triple(R.drawable.img_hair_textured_crop, "Textured Crop · Mid Taper", "Top 2.5 inch textured chop, sides 0.5 mid taper fade, natural matte fringe. Barber ko bolo: 'sides 0.5 se blend karo, top scissor texturize'."),
            Triple(R.drawable.img_hair_slick_flow, "Medium Flow / Curtains", "Top 4–5 inch middle/off-center part, sides scissor taper over ears. Product: light sea-salt spray + fingers blow-dry."),
            Triple(R.drawable.img_hair_taper_fade, "Low Taper + Short Quiff", "Sharp low taper near ears/nape, top 2.5–3 inch pushed forward & up. Product: matte clay pea-size."),
        )
        styles.forEach { (resId, title, script) ->
            AuraCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val preview = if (LocalInspectionMode.current) painterResource(resId) else null
                    AsyncImage(
                        model = resId,
                        contentDescription = title,
                        placeholder = preview,
                        error = preview,
                        modifier = Modifier.size(84.dp).clip(RoundedCornerShape(14.dp)).border(1.dp, accent.borderGlow, RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = accent.accent)
                        Spacer(Modifier.height(4.dp))
                        Text(script, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }

        AuraCard {
            Text("Face Shape Matrix", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(8.dp))
            SeedContent.faceShapeMatrix.forEach { (shape, best, avoid) ->
                KeyValueRow(shape, "Best: $best\nAvoid: $avoid")
            }
            Spacer(Modifier.height(8.dp))
            Text("Hair Care: 2–3x/wk mild shampoo · 1x/wk light coconut/rosemary oil · ketoconazole if dandruff · protein & iron check for hair fall.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(10.dp))
            AskAiActionRow(
                onAskAi = { vm.openAskAi(AiModule.HAIRSTYLE, cached?.jsonResult.orEmpty(), cached?.photoPath) },
                onFeedbackRegen = { vm.runModuleAnalysis(AiModule.HAIRSTYLE, feedbackAngle = 1) },
            )
        }
    }
}

@Composable
private fun BeardSection(
    settings: UserSettings,
    cached: AnalysisRecord?,
    uiState: ModuleUiState,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    val json = remember(cached?.jsonResult) { cached?.jsonResult?.let { runCatching { JSONObject(it) }.getOrNull() } }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuraSectionHeader(
            title = "Haircut + Beard Guide",
            subtitle = "Face shape paired beard & neckline mm guide",
            trailing = {
                ModuleModelChip(settings.effectiveModelFor("beard"), settings.moduleModelOverrides.containsKey("beard")) { vm.setModuleModelOverride("beard", it) }
            },
        )
        ModuleStatusBanner(uiState, onRetry = { vm.runModuleAnalysis(AiModule.BEARD) }, onOpenSettings = onOpenSettings)
        AuraCard(highlighted = true) {
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> vm.savePhotoAndAnalyze(uri, AiModule.BEARD) },
                galleryLabel = "Beard Photo",
                cameraLabel = "Analyze Jaw",
            )
        }
        AuraCard {
            KeyValueRow("Designer Stubble (3–4mm)", "Best overall jawline booster. Cheekline natural, neckline 2-finger above Adam's apple.")
            KeyValueRow("Short Boxed (6–9mm)", "Strong chin elongation — great for round/soft jaw.")
            KeyValueRow("Clean Shave", "Best if beard patchy hai — messy patchy fuzz se 2x cleaner.")
            KeyValueRow("Neckline + Cheekline", "Jaw curve ke 2 ungli upar U-shape line; cheek high stray hairs clean razor.")
            KeyValueRow("Thin Beard 12-Week Plan", "Derma-roller 0.5mm 1x/week + rosemary/castor oil (doctor consult before minoxidil 5%). Trim weekly 3mm.")
            Spacer(Modifier.height(8.dp))
            GlobalRuleBlock(
                timeline = json?.optString("timeline")?.ifBlank { null } ?: "2 hafte crisp lines · 12 hafte density boost",
                expectedResult = json?.optString("expected_result")?.ifBlank { null } ?: "Visual chin sharpness & cleaner lower-third framing.",
                fallback = json?.optString("fallback")?.ifBlank { null } ?: "Patchy side? Zero shame — clean shave ya 1.5mm tight shadow.",
            )
            Spacer(Modifier.height(12.dp))
            AskAiActionRow(
                onAskAi = { vm.openAskAi(AiModule.BEARD, cached?.jsonResult.orEmpty(), cached?.photoPath) },
                onFeedbackRegen = { vm.runModuleAnalysis(AiModule.BEARD, feedbackAngle = 1) },
            )
        }
    }
}

@Composable
private fun BrowBeardTrackerSection(
    settings: UserSettings,
    cached: AnalysisRecord?,
    uiState: ModuleUiState,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    var showBrowOverlay by remember { mutableStateOf(true) }
    var showBeardOverlay by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuraSectionHeader(
            title = "Brow + Beard Shape Map",
            subtitle = "Interactive zone overlay · 7-day trim schedule",
            trailing = {
                ModuleModelChip(settings.effectiveModelFor("tracker"), settings.moduleModelOverrides.containsKey("tracker")) { vm.setModuleModelOverride("tracker", it) }
            },
        )
        ModuleStatusBanner(uiState, onRetry = { vm.runModuleAnalysis(AiModule.TRACKER) }, onOpenSettings = onOpenSettings)
        AuraCard(highlighted = true) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = { showBrowOverlay = !showBrowOverlay },
                    shape = RoundedCornerShape(50),
                    color = if (showBrowOverlay) accent.accent else ObsidianElevated,
                    border = BorderStroke(1.dp, if (showBrowOverlay) accent.accent else ObsidianBorder),
                ) {
                    Text("Brow Zones", style = MaterialTheme.typography.labelSmall, color = if (showBrowOverlay) Color(0xFF0A0A0B) else TextSecondary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
                Surface(
                    onClick = { showBeardOverlay = !showBeardOverlay },
                    shape = RoundedCornerShape(50),
                    color = if (showBeardOverlay) StatusMint else ObsidianElevated,
                    border = BorderStroke(1.dp, if (showBeardOverlay) StatusMint else ObsidianBorder),
                ) {
                    Text("Beard Lines", style = MaterialTheme.typography.labelSmall, color = if (showBeardOverlay) Color(0xFF0A0A0B) else TextSecondary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 3.6f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ObsidianElevated)
                    .border(1.dp, accent.borderGlow, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                val photo = cached?.photoPath?.takeIf { File(it).exists() }
                if (photo != null) {
                    AsyncImage(model = File(photo), contentDescription = "Shape overlay", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Text("Upload photo for live guide overlay", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    if (showBrowOverlay) {
                        // Brow Head / Arch / Tail lines
                        drawLine(accent.accent, Offset(w * 0.25f, h * 0.34f), Offset(w * 0.44f, h * 0.31f), strokeWidth = 3.dp.toPx())
                        drawLine(accent.accent, Offset(w * 0.75f, h * 0.34f), Offset(w * 0.56f, h * 0.31f), strokeWidth = 3.dp.toPx())
                        // Center gap marker
                        drawLine(StatusRose, Offset(w * 0.46f, h * 0.28f), Offset(w * 0.54f, h * 0.28f), strokeWidth = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
                    }
                    if (showBeardOverlay) {
                        // Cheekline
                        drawLine(StatusMint, Offset(w * 0.22f, h * 0.56f), Offset(w * 0.42f, h * 0.67f), strokeWidth = 3.dp.toPx())
                        drawLine(StatusMint, Offset(w * 0.78f, h * 0.56f), Offset(w * 0.58f, h * 0.67f), strokeWidth = 3.dp.toPx())
                        // Neckline
                        drawLine(StatusAmber, Offset(w * 0.28f, h * 0.80f), Offset(w * 0.50f, h * 0.86f), strokeWidth = 3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)))
                        drawLine(StatusAmber, Offset(w * 0.72f, h * 0.80f), Offset(w * 0.50f, h * 0.86f), strokeWidth = 3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> vm.savePhotoAndAnalyze(uri, AiModule.TRACKER) },
                galleryLabel = "Upload Face",
                cameraLabel = "Take Photo",
            )
        }
        AuraCard {
            Text("7-Day Maintenance Schedule", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text("• Mon/Thu: Neckline & cheek stray clean (0mm foil/razor)\n• Sun: Full stubble trim (3mm/4.5mm guard) + brow center tweeze\n• Nightly: Spoolie brow brush + castor-almond oil", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(10.dp))
            AskAiActionRow(onAskAi = { vm.openAskAi(AiModule.TRACKER, cached?.jsonResult.orEmpty(), cached?.photoPath) })
        }
    }
}

@Composable
private fun FashionSection(
    settings: UserSettings,
    cached: AnalysisRecord?,
    uiState: ModuleUiState,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    var occasionIdx by remember { mutableIntStateOf(0) }
    val occasions = listOf("Casual", "College", "Office", "Date", "Function")
    val selectedOccasion = occasions[occasionIdx]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuraSectionHeader(
            title = "Fashionmaxxing",
            subtitle = "Palettes · 15 outfit recipes · ₹1500 capsule",
            trailing = {
                ModuleModelChip(settings.effectiveModelFor("fashion"), settings.moduleModelOverrides.containsKey("fashion")) { vm.setModuleModelOverride("fashion", it) }
            },
        )
        ModuleStatusBanner(uiState, onRetry = { vm.runModuleAnalysis(AiModule.FASHION) }, onOpenSettings = onOpenSettings)

        AuraCard(highlighted = true) {
            Text("Best 6 Colours (High-Contrast Safe)", style = MaterialTheme.typography.titleSmall, color = StatusMint)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Black" to Color(0xFF141416), "Navy" to Color(0xFF1E293B), "Olive" to Color(0xFF4B5B38), "Ecru" to Color(0xFFE7DFCF), "Wine" to Color(0xFF6B2135), "Charcoal" to Color(0xFF3F3F46)).forEach { (name, c) ->
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.fillMaxWidth().height(34.dp).clip(RoundedCornerShape(8.dp)).background(c).border(1.dp, ObsidianBorder, RoundedCornerShape(8.dp)))
                        Text(name, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Avoid 6 Clashes", style = MaterialTheme.typography.titleSmall, color = StatusRose)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Neon" to Color(0xFFC6FF00), "Cyan" to Color(0xFF00E5FF), "HotPink" to Color(0xFFFF4081), "Orange" to Color(0xFFFF6D00), "Lime" to Color(0xFF76FF03), "WashGrey" to Color(0xFFBDBDBD)).forEach { (name, c) ->
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.fillMaxWidth().height(26.dp).clip(RoundedCornerShape(6.dp)).background(c))
                        Text(name, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> vm.savePhotoAndAnalyze(uri, AiModule.FASHION) },
                galleryLabel = "Undertone Scan",
                cameraLabel = "Fit Check",
            )
        }

        SubTabStrip(tabs = occasions, selectedIndex = occasionIdx, onSelect = { occasionIdx = it })

        SeedContent.outfitFormulas.filter { it.occasion == selectedOccasion }.forEach { outfit ->
            AuraCard(padding = 14.dp) {
                Text(outfit.title, style = MaterialTheme.typography.titleMedium, color = accent.accent)
                Spacer(Modifier.height(4.dp))
                Text("Top: ${outfit.top}\nBottom: ${outfit.bottom}\nShoes: ${outfit.shoes}\nLayer/Acc: ${outfit.layer}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            }
        }

        AuraCard {
            KeyValueRow("Glasses Frame (${settings.faceShape})", "Best: Rectangular, Wayfarer, Browline · Avoid: Tiny round, neon rims.")
            KeyValueRow("Accessories", "Chain 20–22\" thin (3mm) · Minimal analog watch (40mm max) · 1 ring max · Matching belt+shoe leather.")
            KeyValueRow("Fit Rules", "Shoulder seam exactly bone pe · Sleeve wrist bone pe · Pant crisp slight break · Clean white shoes.")
            KeyValueRow("₹1500 Capsule Starter", "Black heavyweight tee (₹399) + White crew tee (₹349) + Olive/Black shirt (₹749) — 6 combos ready!")
            Spacer(Modifier.height(10.dp))
            AskAiActionRow(onAskAi = { vm.openAskAi(AiModule.FASHION, cached?.jsonResult.orEmpty(), cached?.photoPath) })
        }
    }
}

@Composable
private fun LookAuditSection(
    settings: UserSettings,
    cached: AnalysisRecord?,
    uiState: ModuleUiState,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    val json = remember(cached?.jsonResult) { cached?.jsonResult?.let { runCatching { JSONObject(it) }.getOrNull() } }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuraSectionHeader(
            title = "Kya Ghatiya Dikha Raha Hai",
            subtitle = "Brutal ranked Look Audit + Upgraded Target Preview",
            trailing = {
                ModuleModelChip(settings.effectiveModelFor("audit"), settings.moduleModelOverrides.containsKey("audit")) { vm.setModuleModelOverride("audit", it) }
            },
        )
        ModuleStatusBanner(uiState, onRetry = { vm.runModuleAnalysis(AiModule.AUDIT) }, onOpenSettings = onOpenSettings)

        AuraCard(highlighted = true) {
            Text(
                json?.optString("verdict")?.ifBlank { null } ?: "Apna face ya full-body photo daalo — brutal honest top look-killers rank honge (with exact days to fix).",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
            )
            Spacer(Modifier.height(12.dp))
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> vm.savePhotoAndAnalyze(uri, AiModule.AUDIT) },
                galleryLabel = "Audit Photo",
                cameraLabel = "Take Photo",
            )
            cached?.photoPath?.takeIf { File(it).exists() }?.let { path ->
                Spacer(Modifier.height(10.dp))
                AuraPrimaryButton(
                    text = if (uiState.isGeneratingPreview) "Upgrading Preview…" else "Same Photo, Upgraded Preview",
                    icon = Icons.Default.AutoFixHigh,
                    enabled = !uiState.isGeneratingPreview,
                    onClick = {
                        vm.generateUpgradedPreview(
                            AiModule.AUDIT,
                            path,
                            "Realistic glow-up version of the exact same person. Keep facial identity completely identical, improve hairstyle to a sharp modern taper fade, clean groomed eyebrows and crisp stubble, fitted minimalist black shirt, reduced puffiness, studio lighting."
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
                    AsyncImage(model = File(prev), contentDescription = "Upgraded target preview", modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Crop)
                }
            }
        }

        AuraCard {
            Text("Ranked Look-Killers", style = MaterialTheme.typography.titleLarge, color = StatusRose)
            Spacer(Modifier.height(8.dp))
            val killers = json?.optJSONArray("look_killers")
            if (killers != null && killers.length() > 0) {
                for (i in 0 until killers.length()) {
                    val k = killers.optJSONObject(i) ?: continue
                    val sev = k.optString("severity", "medium").uppercase()
                    val sevColor = if (sev == "HIGH") StatusRose else StatusAmber
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianElevated)
                            .padding(10.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("#${k.optInt("rank", i + 1)} ${k.optString("item")}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            AuraPill("$sev · ${k.optInt("days", 7)}d", sevColor)
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(k.optString("reason"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("Fix: ${k.optString("fix")}", style = MaterialTheme.typography.bodySmall, color = StatusMint)
                    }
                }
            } else {
                listOf(
                    Triple("#1 Haircut / Sides", "HIGH · 1d", "Puffy sides face wide banate hain → Low/mid taper fade cut."),
                    Triple("#2 Facial Bloat", "HIGH · 3d", "Sodium/water retention hides jaw → <2g salt + 3L water."),
                    Triple("#3 Skin & Tan", "MEDIUM · 21d", "Dull uneven tone → Cleanser + SPF 50 + weekly clay pack."),
                    Triple("#4 Posture / Neck", "MEDIUM · 14d", "Forward head kills jawline → Chin tucks + wall angels daily."),
                    Triple("#5 Sloppy Fit", "LOW · 1d", "Baggy shoulders shrink frame → Fitted dark solid tops."),
                ).forEach { (title, badge, desc) ->
                    KeyValueRow("$title ($badge)", desc)
                }
            }
            Spacer(Modifier.height(10.dp))
            AskAiActionRow(
                onAskAi = { vm.openAskAi(AiModule.AUDIT, cached?.jsonResult.orEmpty(), cached?.photoPath, "Sabse pehle kaunsa killer fix karun?") },
                onFeedbackRegen = { vm.runModuleAnalysis(AiModule.AUDIT, feedbackAngle = 1) },
            )
        }
    }
}
