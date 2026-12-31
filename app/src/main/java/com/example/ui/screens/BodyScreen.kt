package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.data.SeedContent
import com.example.data.local.AnalysisRecord
import com.example.data.local.PlanExerciseEntity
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
import com.example.ui.components.AuraSecondaryButton
import com.example.ui.components.AuraSectionHeader
import com.example.ui.components.GlobalRuleBlock
import com.example.ui.components.MewingDiagramCanvas
import com.example.ui.components.ModuleStatusBanner
import com.example.ui.components.SubTabStrip
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAuraAccent
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusMint
import com.example.ui.theme.StatusRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun BodyScreen(
    settings: UserSettings,
    analyses: Map<String, AnalysisRecord>,
    moduleStates: Map<String, ModuleUiState>,
    workoutLogs: List<WorkoutLogEntity>,
    planExercises: List<PlanExerciseEntity>,
    bookmarks: Set<String>,
    customHacks: List<HackItem>,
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
                tabs = BodySubTab.entries.map { strings.bodySubTab(it) },
                selectedIndex = selectedSubTab,
                onSelect = onSelectSubTab,
            )
        }
        if (!settings.hasApiKey && selectedSubTab == 0) {
            item { ApiKeyMissingBanner(onOpenSettings = onOpenSettings) }
        }
        when (BodySubTab.entries[selectedSubTab.coerceIn(0, BodySubTab.entries.lastIndex)]) {
            BodySubTab.GYM -> item {
                GymSection(
                    settings = settings,
                    cached = analyses["gym"],
                    uiState = moduleStates["gym"] ?: ModuleUiState(),
                    workoutLogs = workoutLogs,
                    planExercises = planExercises,
                    vm = vm,
                    onOpenSettings = onOpenSettings,
                )
            }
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
