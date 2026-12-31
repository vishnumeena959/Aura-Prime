package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.SeedContent
import com.example.data.local.AnalysisRecord
import com.example.data.local.WorkoutLogEntity
import com.example.data.model.AiModule
import com.example.data.model.BodySubTab
import com.example.data.model.HackItem
import com.example.data.model.UserSettings
import com.example.ui.AuraViewModel
import com.example.ui.ModuleUiState
import com.example.ui.components.ApiKeyMissingBanner
import com.example.ui.components.AskAiActionRow
import com.example.ui.components.AuraCard
import com.example.ui.components.AuraPill
import com.example.ui.components.AuraPrimaryButton
import com.example.ui.components.AuraSecondaryButton
import com.example.ui.components.AuraSectionHeader
import com.example.ui.components.GlobalRuleBlock
import com.example.ui.components.MewingDiagramCanvas
import com.example.ui.components.ModuleModelChip
import com.example.ui.components.ModuleStatusBanner
import com.example.ui.components.PhotoActionButtons
import com.example.ui.components.SubTabStrip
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
import kotlinx.coroutines.delay
import org.json.JSONObject
import kotlin.math.roundToInt

@Composable
fun BodyScreen(
    settings: UserSettings,
    analyses: Map<String, AnalysisRecord>,
    moduleStates: Map<String, ModuleUiState>,
    workoutLogs: List<WorkoutLogEntity>,
    bookmarks: Set<String>,
    customHacks: List<HackItem>,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SubTabStrip(
                tabs = BodySubTab.entries.map { it.label },
                selectedIndex = selectedSubTab,
                onSelect = onSelectSubTab,
            )
        }
        if (!settings.hasApiKey && selectedSubTab == 0) {
            item { ApiKeyMissingBanner(onOpenSettings = onOpenSettings) }
        }
        when (BodySubTab.entries[selectedSubTab.coerceIn(0, BodySubTab.entries.lastIndex)]) {
            BodySubTab.GYM -> item { GymSection(settings, analyses["gym"], moduleStates["gym"] ?: ModuleUiState(), workoutLogs, vm, onOpenSettings) }
            BodySubTab.HARDMAXX -> items(SeedContent.hardmaxxProtocols, key = { it.id }) { tech ->
                HardmaxxCard(tech, vm)
            }
            BodySubTab.INSTANT -> items(SeedContent.instantFixes, key = { it.id }) { fix ->
                InstantFixCard(fix, vm)
            }
            BodySubTab.HACKS -> item { HacksSection(settings, bookmarks, customHacks, moduleStates["hacks"] ?: ModuleUiState(), vm, onOpenSettings) }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun GymSection(
    settings: UserSettings,
    cached: AnalysisRecord?,
    uiState: ModuleUiState,
    workoutLogs: List<WorkoutLogEntity>,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    var goalIdx by remember { mutableIntStateOf(0) }
    var splitIdx by remember { mutableIntStateOf(0) } // 0 = 4-day, 1 = 5-day
    var isHomeVariant by remember { mutableStateOf(false) }
    var logExerciseName by remember { mutableStateOf<String?>(null) }
    var weightInput by remember { mutableStateOf(settings.userWeightKg.roundToInt().toString()) }
    val json = remember(cached?.jsonResult) { cached?.jsonResult?.let { runCatching { JSONObject(it) }.getOrNull() } }

    val proteinTarget = (settings.userWeightKg * 1.8f).roundToInt()
    val calorieTarget = when (goalIdx) {
        0 -> (settings.userWeightKg * 26).roundToInt() // fat loss
        1 -> (settings.userWeightKg * 34).roundToInt() // muscle gain
        else -> (settings.userWeightKg * 30).roundToInt() // recomp
    }
    val splitDays = if (splitIdx == 0) SeedContent.workout4DaySplit else SeedContent.workout5DaySplit

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuraSectionHeader(
            title = "Gym / Fitness",
            subtitle = "BF% scan · 4/5-day split · PR tracker",
            trailing = {
                ModuleModelChip(settings.effectiveModelFor("gym"), settings.moduleModelOverrides.containsKey("gym")) { vm.setModuleModelOverride("gym", it) }
            },
        )
        ModuleStatusBanner(uiState, onRetry = { vm.runModuleAnalysis(AiModule.GYM) }, onOpenSettings = onOpenSettings)

        AuraCard(highlighted = true) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Body Fat %", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(json?.optString("body_fat_estimate")?.ifBlank { null } ?: "Scan pending", style = MaterialTheme.typography.titleLarge, color = accent.accent)
                }
                Column {
                    Text("Build Type", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(json?.optString("build_type")?.ifBlank { null } ?: "Athletic / Meso", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
                Column {
                    Text("Protein Target", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("${proteinTarget}g/day", style = MaterialTheme.typography.titleLarge, color = StatusMint)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Est. Calories: $calorieTarget kcal/day · Weigh-in log weekly below.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(10.dp))
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> vm.savePhotoAndAnalyze(uri, AiModule.GYM) },
                galleryLabel = "Body Photo",
                cameraLabel = "Scan Physique",
            )
        }

        SubTabStrip(tabs = listOf("Fat Loss", "Muscle Gain", "Recomp", "Posture Fix"), selectedIndex = goalIdx, onSelect = { goalIdx = it })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Surface(onClick = { splitIdx = 0 }, shape = RoundedCornerShape(10), color = if (splitIdx == 0) accent.accent else ObsidianElevated, modifier = Modifier.weight(1f)) {
                Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text("4-Day Split", style = MaterialTheme.typography.labelMedium, color = if (splitIdx == 0) Color(0xFF0A0A0B) else TextSecondary)
                }
            }
            Surface(onClick = { splitIdx = 1 }, shape = RoundedCornerShape(10), color = if (splitIdx == 1) accent.accent else ObsidianElevated, modifier = Modifier.weight(1f)) {
                Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text("5-Day Split", style = MaterialTheme.typography.labelMedium, color = if (splitIdx == 1) Color(0xFF0A0A0B) else TextSecondary)
                }
            }
            Surface(onClick = { isHomeVariant = !isHomeVariant }, shape = RoundedCornerShape(10), color = if (isHomeVariant) StatusMint else ObsidianElevated, modifier = Modifier.weight(1f)) {
                Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text(if (isHomeVariant) "HOME" else "GYM", style = MaterialTheme.typography.labelMedium, color = if (isHomeVariant) Color(0xFF0A0A0B) else TextPrimary)
                }
            }
        }

        splitDays.forEach { day ->
            AuraCard(padding = 14.dp) {
                Text(day.dayTitle, style = MaterialTheme.typography.titleMedium, color = accent.accent)
                Text(day.focus, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Spacer(Modifier.height(8.dp))
                day.exercises.forEach { ex ->
                    val title = if (isHomeVariant) ex.homeVariant else ex.name
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianElevated)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("${ex.sets} sets × ${ex.reps} · Rest ${ex.rest}", style = MaterialTheme.typography.labelSmall, color = StatusMint)
                            Text(ex.formCue, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        IconButton(onClick = { logExerciseName = title }) {
                            Icon(Icons.Default.Add, contentDescription = "Log set", tint = accent.accent)
                        }
                    }
                }
            }
        }

        // Recent PRs / Logs
        if (workoutLogs.isNotEmpty()) {
            AuraCard {
                Text("Recent Logs & PRs", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                workoutLogs.take(6).forEach { log ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (log.isPr) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = "PR", tint = accent.accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                            }
                            Text(log.exerciseName, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                        Text("${log.weightKg}kg × ${log.reps}${if (log.isPr) " · PR!" else ""}", style = MaterialTheme.typography.labelSmall, color = if (log.isPr) accent.accent else TextSecondary)
                    }
                }
            }
        }

        // Weigh-in logger
        AuraCard {
            Text("Weekly Weigh-In", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Weight (${settings.weightUnit})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent.accent, unfocusedBorderColor = ObsidianBorder, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                )
                AuraPrimaryButton(text = "Log", onClick = { weightInput.toFloatOrNull()?.let { vm.logWeight(it) } })
            }
        }

        // 15 Budget Indian Protein Sources
        AuraCard {
            Text("15 Budget Indian Protein Sources", style = MaterialTheme.typography.titleLarge, color = accent.accent)
            Spacer(Modifier.height(8.dp))
            SeedContent.budgetIndianProtein.forEach { (food, info) ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(food, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    Text(info, style = MaterialTheme.typography.labelSmall, color = StatusMint)
                }
            }
        }

        // Posture 4 Drills + Neck & Trap Card
        AuraCard {
            Text("Posture Fix (4 Daily Drills · 10 min)", style = MaterialTheme.typography.titleMedium, color = accent.accent)
            Spacer(Modifier.height(6.dp))
            SeedContent.postureDrills.forEach { (t, d) -> KeyValueRow(t, d) }
            Spacer(Modifier.height(8.dp))
            Text("Neck + Trap Card: Neck curls 3×15 + Heavy shrugs 4×12 — jawline framing & masculine collar boost.", style = MaterialTheme.typography.bodySmall, color = StatusMint)
            Spacer(Modifier.height(10.dp))
            AskAiActionRow(onAskAi = { vm.openAskAi(AiModule.GYM, cached?.jsonResult.orEmpty(), cached?.photoPath) })
        }
    }

    // Log Workout Set Dialog
    logExerciseName?.let { exName ->
        var wt by remember { mutableStateOf("20") }
        var rp by remember { mutableStateOf("10") }
        AlertDialog(
            onDismissRequest = { logExerciseName = null },
            containerColor = ObsidianElevated,
            title = { Text("Log Set · $exName", style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = wt, onValueChange = { wt = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Weight (kg)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = rp, onValueChange = { rp = it.filter(Char::isDigit) }, label = { Text("Reps") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
            },
            confirmButton = {
                AuraPrimaryButton("Save Set", onClick = {
                    val w = wt.toFloatOrNull() ?: 0f
                    val r = rp.toIntOrNull() ?: 0
                    if (r > 0) vm.logWorkoutSet(exName, w, r)
                    logExerciseName = null
                })
            },
            dismissButton = { AuraSecondaryButton("Cancel", onClick = { logExerciseName = null }) },
        )
    }
}

@Composable
private fun HardmaxxCard(tech: com.example.data.model.HardmaxxTech, vm: AuraViewModel) {
    val accent = LocalAuraAccent.current
    val riskColor = when (tech.riskLevel) {
        "HIGH" -> StatusRose
        "MEDIUM" -> StatusAmber
        else -> StatusMint
    }
    AuraCard(highlighted = tech.hasDiagram) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(tech.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary, modifier = Modifier.weight(1f))
            AuraPill("RISK: ${tech.riskLevel}", riskColor)
        }
        Spacer(Modifier.height(4.dp))
        Text("Area: ${tech.area} · ${tech.duration} · ${tech.frequency}", style = MaterialTheme.typography.labelSmall, color = accent.accent)
        tech.rampWarning?.let {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(StatusRose.copy(alpha = 0.12f)).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Warning, contentDescription = "Warning", tint = StatusRose, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = StatusRose)
            }
        }
        if (tech.hasDiagram) {
            Spacer(Modifier.height(10.dp))
            MewingDiagramCanvas()
        }
        Spacer(Modifier.height(8.dp))
        tech.steps.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.padding(vertical = 1.dp)) }
        Spacer(Modifier.height(8.dp))
        tech.realisticTable.forEach { (period, outcome) ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                Text(period, style = MaterialTheme.typography.labelSmall, color = StatusMint, modifier = Modifier.width(82.dp))
                Text(outcome, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(8.dp))
        GlobalRuleBlock(tech.timeline, tech.risk, tech.fallback)
        Spacer(Modifier.height(10.dp))
        AskAiActionRow(onAskAi = { vm.openAskAi(AiModule.HARDMAXX, contextJson = "${tech.title}: ${tech.area}. ${tech.steps.joinToString("; ")}", quickQuestion = "Ghar pe kya safe tool use karun / dard ho to?") })
    }
}

@Composable
private fun InstantFixCard(fix: com.example.data.model.InstantFix, vm: AuraViewModel) {
    val accent = LocalAuraAccent.current
    var remaining by remember(fix.id) { mutableIntStateOf(fix.seconds) }
    var running by remember(fix.id) { mutableStateOf(false) }

    LaunchedEffect(running, remaining) {
        if (running && remaining > 0) {
            delay(1000)
            remaining--
        } else if (remaining == 0) {
            running = false
        }
    }

    AuraCard(highlighted = running) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(fix.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(2.dp))
                Text(fix.instruction, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                AuraPill("Effect: ${fix.effect}", StatusMint)
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "${remaining}s",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (remaining == 0) StatusMint else accent.accent,
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { if (remaining == 0) remaining = fix.seconds; running = !running }) {
                        Icon(if (running) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = "Start timer", tint = accent.accent)
                    }
                    IconButton(onClick = { running = false; remaining = fix.seconds }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset timer", tint = TextMuted)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        AskAiActionRow(onAskAi = { vm.openAskAi(AiModule.INSTANT, contextJson = "${fix.title}: ${fix.instruction}", quickQuestion = "Alternative batao agar ye item paas nahi hai?") })
    }
}

@Composable
private fun HacksSection(
    settings: UserSettings,
    bookmarks: Set<String>,
    customHacks: List<HackItem>,
    uiState: ModuleUiState,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    val allHacks = remember(customHacks) { customHacks + SeedContent.seededHacks }
    var filterCat by remember { mutableStateOf("All") }
    val categories = listOf("All", "Saved", "Camera", "Grooming", "Body Language", "Sleep & Salt", "Posture & Voice")
    val filtered = remember(allHacks, filterCat, bookmarks) {
        when (filterCat) {
            "All" -> allHacks
            "Saved" -> allHacks.filter { it.id in bookmarks }
            else -> allHacks.filter { it.category == filterCat }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuraSectionHeader(
            title = "Looksmaxxing Hacks (${allHacks.size})",
            subtitle = "Short, high-ROI, 30-sec actionable wins",
            trailing = {
                AuraSecondaryButton(
                    text = "AI Fresh",
                    icon = Icons.Default.AutoAwesome,
                    onClick = { vm.generateFreshAiHacks() },
                )
            },
        )
        ModuleStatusBanner(uiState, onRetry = { vm.generateFreshAiHacks() }, onOpenSettings = onOpenSettings)
        SubTabStrip(tabs = categories, selectedIndex = categories.indexOf(filterCat).coerceAtLeast(0), onSelect = { filterCat = categories[it] })

        filtered.forEach { hack ->
            val saved = hack.id in bookmarks
            AuraCard(padding = 14.dp, highlighted = hack.isAiGenerated) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AuraPill(if (hack.isAiGenerated) "AI · ${hack.category}" else hack.category, accent.accent)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { vm.toggleBookmark(hack) }) {
                        Icon(if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, contentDescription = "Bookmark hack", tint = if (saved) accent.accent else TextMuted)
                    }
                }
                Text(hack.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(hack.oneLiner, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Text("Kyu kaam karta: ${hack.whyItWorks}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                Text("30s Apply: ${hack.apply30s}", style = MaterialTheme.typography.bodySmall, color = StatusMint)
                Spacer(Modifier.height(8.dp))
                AskAiActionRow(onAskAi = { vm.openAskAi(AiModule.HACKS, contextJson = "${hack.title}: ${hack.oneLiner}. ${hack.whyItWorks}") })
            }
        }
    }
}
