package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ExerciseTierData
import com.example.data.SeedContent
import com.example.data.local.AnalysisRecord
import com.example.data.local.PlanExerciseEntity
import com.example.data.local.WorkoutLogEntity
import com.example.data.model.AiModule
import com.example.data.model.ExerciseTier
import com.example.data.model.UserSettings
import com.example.ui.AuraViewModel
import com.example.ui.ModuleUiState
import com.example.ui.components.AskAiActionRow
import com.example.ui.components.AuraCard
import com.example.ui.components.AuraPill
import com.example.ui.components.AuraPrimaryButton
import com.example.ui.components.AuraSecondaryButton
import com.example.ui.components.AuraSectionHeader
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
import kotlinx.coroutines.delay
import org.json.JSONObject
import kotlin.math.roundToInt

@Composable
internal fun GymSection(
    settings: UserSettings,
    cached: AnalysisRecord?,
    uiState: ModuleUiState,
    workoutLogs: List<WorkoutLogEntity>,
    planExercises: List<PlanExerciseEntity>,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    val strings = LocalAppStrings.current

    val goals = listOf("Fat Loss", "Muscle Gain", "Recomp", "General Health")
    val daysOptions = listOf(2, 3, 4, 5, 6)
    val equipmentOptions = listOf("Full Gym", "Dumbbells Only", "Bodyweight/Home")

    var splitIdx by remember { mutableIntStateOf(0) }
    var isHomeVariant by remember { mutableStateOf(settings.gymEquipment == "Bodyweight/Home") }
    var logExerciseName by remember { mutableStateOf<String?>(null) }
    var weightInput by remember(settings.userWeightKg) { mutableStateOf(settings.userWeightKg.roundToInt().toString()) }

    // Consent gate before sending optional body photo to Gemini
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var adultChecked by remember(settings.gymAdultConfirmed) { mutableStateOf(settings.gymAdultConfirmed) }

    // Tier list filters
    var selectedMuscle by remember { mutableStateOf("All") }
    var selectedTier by remember { mutableStateOf<ExerciseTier?>(null) }

    // Built-in Rest Timer state
    var restDurationSec by remember { mutableIntStateOf(90) }
    var restRemainingSec by remember { mutableIntStateOf(90) }
    var restRunning by remember { mutableStateOf(false) }

    LaunchedEffect(restRunning, restRemainingSec) {
        if (restRunning && restRemainingSec > 0) {
            delay(1000)
            restRemainingSec--
        } else if (restRemainingSec == 0 && restRunning) {
            restRunning = false
        }
    }

    val json = remember(cached?.jsonResult) {
        cached?.jsonResult?.let { runCatching { JSONObject(it) }.getOrNull() }
    }
    val proteinTarget = json?.optInt("protein_target_g", -1)?.takeIf { it > 0 }
        ?: (settings.userWeightKg * 1.6f).roundToInt()
    val calorieTarget = when (settings.gymGoal) {
        "Fat Loss" -> (settings.userWeightKg * 26).roundToInt()
        "Muscle Gain" -> (settings.userWeightKg * 34).roundToInt()
        else -> (settings.userWeightKg * 30).roundToInt()
    }
    val splitDays = if (splitIdx == 0) SeedContent.workout4DaySplit else SeedContent.workout5DaySplit
    val gymContext = "Goal: ${settings.gymGoal}, Days/week: ${settings.gymDaysPerWeek}, Equipment: ${settings.gymEquipment}, Weight: ${settings.userWeightKg}kg. Adults only, body-neutral, no steroids or extreme diets, no future photo."

    val filteredTierExercises = remember(selectedMuscle, selectedTier) {
        ExerciseTierData.allExercises.filter { ex ->
            (selectedMuscle == "All" || ex.muscle == selectedMuscle) &&
                (selectedTier == null || ex.tier == selectedTier)
        }
    }
    val savedNames = remember(planExercises) {
        planExercises.map { it.exerciseName.lowercase() }.toSet()
    }

    // Weekly Progress Review stats (last 7 days)
    val weekCutoff = remember(workoutLogs.size) { System.currentTimeMillis() - 7L * 86_400_000L }
    val weeklyLogs = remember(workoutLogs, weekCutoff) { workoutLogs.filter { it.timestampMs >= weekCutoff } }
    val weeklyPrs = remember(weeklyLogs) { weeklyLogs.count { it.isPr } }
    val weeklyVolume = remember(weeklyLogs) { weeklyLogs.sumOf { (it.weightKg * it.reps).toDouble() }.roundToInt() }
    val weeklyUniqueExercises = remember(weeklyLogs) { weeklyLogs.map { it.exerciseName.lowercase() }.toSet().size }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuraSectionHeader(
            title = strings.gymTitle,
            subtitle = strings.gymSubtitle,
            trailing = {
                ModuleModelChip(
                    settings.effectiveModelFor("gym"),
                    settings.moduleModelOverrides.containsKey("gym"),
                ) { vm.setModuleModelOverride("gym", it) }
            },
        )
        ModuleStatusBanner(
            uiState,
            onRetry = { vm.runModuleAnalysis(AiModule.GYM, extraContext = gymContext) },
            onOpenSettings = onOpenSettings,
        )

        // 1. Custom Split Planner (Goal + Days + Equipment + Optional 18+ Body Photo)
        AuraCard(highlighted = true) {
            Text(strings.gymPlannerTitle, style = MaterialTheme.typography.titleLarge, color = accent.accent)
            Spacer(Modifier.height(4.dp))
            Text(
                "Body-neutral coaching: no ratings, no shaming, no steroids or extreme diets, no generated future photo.",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
            Spacer(Modifier.height(10.dp))

            Text("Goal", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Spacer(Modifier.height(4.dp))
            SubTabStrip(
                tabs = goals,
                selectedIndex = goals.indexOf(settings.gymGoal).coerceAtLeast(0),
                onSelect = { idx -> vm.setGymPreferences(goals[idx], settings.gymDaysPerWeek, settings.gymEquipment) },
            )

            Spacer(Modifier.height(8.dp))
            Text("Days per Week", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                daysOptions.forEach { d ->
                    val selected = settings.gymDaysPerWeek == d
                    Surface(
                        onClick = { vm.setGymPreferences(settings.gymGoal, d, settings.gymEquipment) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) accent.accent else ObsidianElevated,
                        border = BorderStroke(1.dp, if (selected) accent.accent else ObsidianBorder),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                    ) {
                        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text("${d}d", style = MaterialTheme.typography.labelMedium, color = if (selected) TextOnAccent else TextSecondary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("Equipment", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Spacer(Modifier.height(4.dp))
            SubTabStrip(
                tabs = equipmentOptions,
                selectedIndex = equipmentOptions.indexOf(settings.gymEquipment).coerceAtLeast(0),
                onSelect = { idx ->
                    val eq = equipmentOptions[idx]
                    vm.setGymPreferences(settings.gymGoal, settings.gymDaysPerWeek, eq)
                    isHomeVariant = eq == "Bodyweight/Home"
                },
            )

            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Protein Target", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("${proteinTarget}g/day", style = MaterialTheme.typography.titleMedium, color = StatusMint)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Est. Calories", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("$calorieTarget kcal/day", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
            }

            Spacer(Modifier.height(10.dp))
            AuraPrimaryButton(
                text = "Generate Split Plan",
                icon = Icons.Default.AutoAwesome,
                onClick = { vm.runModuleAnalysis(AiModule.GYM, extraContext = gymContext) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "gym_generate_split_button",
            )
            Spacer(Modifier.height(8.dp))
            Text("Optional Adult (18+) Photo — asks consent before sending to Gemini", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(Modifier.height(6.dp))
            PhotoActionButtons(
                createCameraUri = { vm.createCameraCaptureUri().first },
                onPhotoReady = { uri -> pendingPhotoUri = uri },
                galleryLabel = "Optional Photo",
                cameraLabel = "Take Photo",
            )
        }

        // 2. AI Recommended Split + Realistic 4 / 12 / 24 Week Milestones
        if (json != null) {
            AuraCard(highlighted = false) {
                val recSplit = json.optString("recommended_split")
                val rationale = json.optString("split_rationale")
                if (recSplit.isNotBlank()) {
                    AuraPill("RECOMMENDED SPLIT", accent.accent)
                    Spacer(Modifier.height(6.dp))
                    Text(recSplit, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    if (rationale.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(rationale, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
                val focusArr = json.optJSONArray("focus_areas")
                if (focusArr != null && focusArr.length() > 0) {
                    Spacer(Modifier.height(10.dp))
                    Text("Focus Areas", style = MaterialTheme.typography.titleSmall, color = accent.accent)
                    for (i in 0 until focusArr.length()) {
                        Text("• ${focusArr.optString(i)}", style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.padding(vertical = 1.dp))
                    }
                }
                val schedArr = json.optJSONArray("weekly_schedule")
                if (schedArr != null && schedArr.length() > 0) {
                    Spacer(Modifier.height(10.dp))
                    Text("Weekly Schedule", style = MaterialTheme.typography.titleSmall, color = accent.accent)
                    for (i in 0 until schedArr.length()) {
                        val item = schedArr.optJSONObject(i) ?: continue
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianElevated)
                                .padding(8.dp),
                        ) {
                            Text("${item.optString("day")} · ${item.optString("focus")}", style = MaterialTheme.typography.labelMedium, color = StatusMint)
                            Text(item.optString("notes"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(strings.gymMilestonesTitle, style = MaterialTheme.typography.titleSmall, color = accent.accent)
                Spacer(Modifier.height(4.dp))
                MilestoneRow("4 Weeks", json.optString("milestone_4w").ifBlank { "Consistent habit, cleaner form, and steadier energy." })
                MilestoneRow("12 Weeks", json.optString("milestone_12w").ifBlank { "Measurable rep & weight gains across main lifts." })
                MilestoneRow("24 Weeks", json.optString("milestone_24w").ifBlank { "Noticeable posture, strength, and sustainable body-composition progress." })

                val calGuide = json.optString("calorie_guidance")
                val safety = json.optString("safety_note")
                val fallback = json.optString("fallback")
                if (calGuide.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("Nutrition: $calGuide", style = MaterialTheme.typography.bodySmall, color = StatusMint)
                }
                if (safety.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text("${strings.gymSafetyNote}: $safety", style = MaterialTheme.typography.bodySmall, color = StatusAmber)
                }
                if (fallback.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text("Fallback: $fallback", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
        } else {
            AuraCard {
                Text(strings.gymMilestonesTitle, style = MaterialTheme.typography.titleMedium, color = accent.accent)
                Spacer(Modifier.height(6.dp))
                MilestoneRow("4 Weeks", "Lock in your schedule, master controlled form, and track baseline sets.")
                MilestoneRow("12 Weeks", "Steady progressive overload: more clean reps, slight weight bumps, better stamina.")
                MilestoneRow("24 Weeks", "Visible posture & strength improvements built sustainably — no crash diets or fake photos.")
            }
        }

        // 3. Built-in Live Rest Timer
        AuraCard(highlighted = restRunning) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = accent.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.gymRestTimerTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Text(
                    text = String.format(java.util.Locale.US, "%d:%02d", restRemainingSec / 60, restRemainingSec % 60),
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (restRemainingSec == 0) StatusMint else accent.accent,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(30, 60, 90, 120, 180).forEach { sec ->
                    val active = restDurationSec == sec
                    Surface(
                        onClick = {
                            restDurationSec = sec
                            restRemainingSec = sec
                            restRunning = false
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) accent.accent else ObsidianElevated,
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text("${sec}s", style = MaterialTheme.typography.labelSmall, color = if (active) TextOnAccent else TextSecondary)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                AuraPrimaryButton(
                    text = if (restRunning) "Pause" else "Start Rest",
                    icon = if (restRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                    onClick = {
                        if (restRemainingSec == 0) restRemainingSec = restDurationSec
                        restRunning = !restRunning
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "gym_rest_timer_toggle",
                )
                AuraSecondaryButton(
                    text = "Reset",
                    icon = Icons.Default.Refresh,
                    onClick = {
                        restRunning = false
                        restRemainingSec = restDurationSec
                    },
                )
            }
        }

        // 4. My Saved Plan (One-tap additions from Tier List)
        AuraCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = accent.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${strings.gymMyPlanTitle} (${planExercises.size})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
            }
            Spacer(Modifier.height(6.dp))
            if (planExercises.isEmpty()) {
                Text("Tap 'Add to Plan' on any exercise in the tier list below to build your personal routine.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            } else {
                planExercises.forEach { p ->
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
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AuraPill("${p.tier}-Tier", tierColor(p.tier))
                                Text(p.exerciseName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            }
                            Text("${p.muscleGroup} · ${p.sets}×${p.reps} · Rest ${p.restSec}s", style = MaterialTheme.typography.labelSmall, color = StatusMint)
                            Text(p.formCue, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        IconButton(onClick = {
                            restDurationSec = p.restSec
                            restRemainingSec = p.restSec
                            restRunning = true
                        }) {
                            Icon(Icons.Default.Timer, contentDescription = "Start rest timer", tint = StatusMint)
                        }
                        IconButton(onClick = { logExerciseName = p.exerciseName }) {
                            Icon(Icons.Default.Add, contentDescription = "Log set", tint = accent.accent)
                        }
                        IconButton(onClick = { vm.deletePlanExercise(p.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Remove from plan", tint = StatusRose)
                        }
                    }
                }
            }
        }

        // 5. Filterable Exercise Tier List (S / A / B / C / F)
        AuraCard {
            Text(strings.gymTierListTitle, style = MaterialTheme.typography.titleLarge, color = accent.accent)
            Spacer(Modifier.height(4.dp))
            Text(strings.gymTierDisclaimer, style = MaterialTheme.typography.labelSmall, color = StatusAmber)
            Spacer(Modifier.height(8.dp))

            // Tier legend
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                ExerciseTier.entries.forEach { t ->
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${t.label}:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = tierColor(t.label), modifier = Modifier.width(20.dp))
                        Text(t.meaning, style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            // Muscle filter
            SubTabStrip(
                tabs = ExerciseTierData.muscleGroups,
                selectedIndex = ExerciseTierData.muscleGroups.indexOf(selectedMuscle).coerceAtLeast(0),
                onSelect = { selectedMuscle = ExerciseTierData.muscleGroups[it] },
            )
            Spacer(Modifier.height(8.dp))

            // Tier filter chips
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val allActive = selectedTier == null
                Surface(
                    onClick = { selectedTier = null },
                    shape = RoundedCornerShape(50),
                    color = if (allActive) accent.accent else ObsidianElevated,
                    border = BorderStroke(1.dp, if (allActive) accent.accent else ObsidianBorder),
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Text("All Tiers", style = MaterialTheme.typography.labelSmall, color = if (allActive) TextOnAccent else TextSecondary)
                    }
                }
                ExerciseTier.entries.forEach { t ->
                    val active = selectedTier == t
                    val col = tierColor(t.label)
                    Surface(
                        onClick = { selectedTier = if (active) null else t },
                        shape = RoundedCornerShape(50),
                        color = if (active) col else ObsidianElevated,
                        border = BorderStroke(1.dp, if (active) col else ObsidianBorder),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text("${t.label}-Tier", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (active) TextOnAccent else col)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            filteredTierExercises.forEach { ex ->
                val isAdded = ex.name.lowercase() in savedNames
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianElevated)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AuraPill(ex.tier.label, tierColor(ex.tier.label))
                            AuraPill(ex.muscle, TextSecondary)
                        }
                        Text(ex.equipment, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Text(ex.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text("${ex.sets} sets × ${ex.reps} · Rest ${ex.restSec}s", style = MaterialTheme.typography.labelSmall, color = StatusMint)
                    Text("Why ${ex.tier.label}-tier: ${ex.whyTier}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("Form: ${ex.formCue}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    Text("Safety: ${ex.safetyNote}", style = MaterialTheme.typography.labelSmall, color = StatusAmber)
                    Text("Overload: ${ex.overloadTip}", style = MaterialTheme.typography.labelSmall, color = accent.accent)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = { vm.addExerciseToPlan(ex) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isAdded) StatusMint.copy(alpha = 0.16f) else accent.accent,
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("add_plan_${ex.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    if (isAdded) Icons.Default.Check else Icons.Default.Add,
                                    contentDescription = if (isAdded) strings.gymAddedToPlan else strings.gymAddToPlan,
                                    tint = if (isAdded) StatusMint else TextOnAccent,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (isAdded) strings.gymAddedToPlan else strings.gymAddToPlan,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isAdded) StatusMint else TextOnAccent,
                                )
                            }
                        }
                        AuraSecondaryButton(text = "Log", onClick = { logExerciseName = ex.name })
                    }
                }
            }
        }

        // 6. Weekly Progress Review
        AuraCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = StatusMint, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.gymWeeklyReviewTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Sets (7d)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("${weeklyLogs.size}", style = MaterialTheme.typography.titleLarge, color = accent.accent)
                }
                Column {
                    Text("PRs", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("$weeklyPrs", style = MaterialTheme.typography.titleLarge, color = StatusMint)
                }
                Column {
                    Text("Volume", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("${weeklyVolume} kg", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
                Column {
                    Text("Moves", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("$weeklyUniqueExercises", style = MaterialTheme.typography.titleLarge, color = TextSecondary)
                }
            }
            Spacer(Modifier.height(8.dp))
            val reviewTip = when {
                weeklyLogs.isEmpty() -> "No sets logged this week yet. Log even 1 session to unlock progressive overload tracking."
                weeklyPrs > 0 -> "Strong week — $weeklyPrs PR(s) hit! Keep sleep 7–8h and repeat good form next week."
                weeklyLogs.size >= 12 -> "Consistent volume ($weeklyVolume kg). Pick 1–2 main lifts to add +1 rep next week."
                else -> "Good start with ${weeklyLogs.size} sets. Aim to hit your ${settings.gymDaysPerWeek}-day weekly target steadily."
            }
            Text(reviewTip, style = MaterialTheme.typography.bodySmall, color = StatusMint)
        }

        // 7. Classic 4-day & 5-day Split Templates
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Surface(onClick = { splitIdx = 0 }, shape = RoundedCornerShape(10.dp), color = if (splitIdx == 0) accent.accent else ObsidianElevated, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text("4-Day Split", style = MaterialTheme.typography.labelMedium, color = if (splitIdx == 0) TextOnAccent else TextSecondary)
                }
            }
            Surface(onClick = { splitIdx = 1 }, shape = RoundedCornerShape(10.dp), color = if (splitIdx == 1) accent.accent else ObsidianElevated, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text("5-Day Split", style = MaterialTheme.typography.labelMedium, color = if (splitIdx == 1) TextOnAccent else TextSecondary)
                }
            }
            Surface(onClick = { isHomeVariant = !isHomeVariant }, shape = RoundedCornerShape(10.dp), color = if (isHomeVariant) StatusMint else ObsidianElevated, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text(if (isHomeVariant) "HOME" else "GYM", style = MaterialTheme.typography.labelMedium, color = if (isHomeVariant) TextOnAccent else TextPrimary)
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

        // 8. Recent Logs, PRs & Progressive Overload Tips
        if (workoutLogs.isNotEmpty()) {
            AuraCard {
                Text("Recent Logs & PRs", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                workoutLogs.take(6).forEach { log ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianElevated)
                            .padding(8.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (log.isPr) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = "PR", tint = accent.accent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(log.exerciseName, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                            }
                            Text(
                                "${log.weightKg}kg × ${log.reps}${if (log.isPr) " · PR!" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (log.isPr) accent.accent else TextSecondary,
                            )
                        }
                        Text(
                            vm.getProgressiveOverloadTip(log.exerciseName, workoutLogs),
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusMint,
                        )
                    }
                }
            }
        }

        // 9. Weekly Weigh-in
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
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent.accent,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                )
                AuraPrimaryButton(text = "Log", onClick = { weightInput.toFloatOrNull()?.let { vm.logWeight(it) } })
            }
        }

        // 10. Balanced Budget Protein Sources (No extreme diets)
        AuraCard {
            Text("15 Budget Indian Protein Sources", style = MaterialTheme.typography.titleLarge, color = accent.accent)
            Spacer(Modifier.height(4.dp))
            Text("Balanced everyday foods — pair with vegetables, carbs & hydration. No crash diets.", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(Modifier.height(8.dp))
            SeedContent.budgetIndianProtein.forEach { (food, info) ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(food, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    Text(info, style = MaterialTheme.typography.labelSmall, color = StatusMint)
                }
            }
        }

        // 11. Posture & Neck/Trap Card + Ask AI
        AuraCard {
            Text("Posture Fix (4 Daily Drills · 10 min)", style = MaterialTheme.typography.titleMedium, color = accent.accent)
            Spacer(Modifier.height(6.dp))
            SeedContent.postureDrills.forEach { (t, d) -> KeyValueRow(t, d) }
            Spacer(Modifier.height(8.dp))
            Text("Light neck curls 3×15 + controlled shrugs 4×12 — stop immediately on any neck or shoulder discomfort.", style = MaterialTheme.typography.bodySmall, color = StatusAmber)
            Spacer(Modifier.height(10.dp))
            AskAiActionRow(onAskAi = { vm.openAskAi(AiModule.GYM, cached?.jsonResult.orEmpty(), cached?.photoPath) })
        }
    }

    // Adult 18+ Consent Dialog BEFORE sending optional body photo to Gemini
    pendingPhotoUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingPhotoUri = null },
            containerColor = ObsidianElevated,
            icon = { Icon(Icons.Default.Shield, contentDescription = null, tint = accent.accent) },
            title = { Text(strings.gymAdultGateTitle, style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.gymAdultGateBody, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = adultChecked,
                            onCheckedChange = { adultChecked = it },
                            colors = CheckboxDefaults.colors(checkedColor = accent.accent, checkmarkColor = TextOnAccent),
                        )
                        Text(strings.gymAdultGateConfirm, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }
            },
            confirmButton = {
                AuraPrimaryButton(
                    text = "Send to Gemini",
                    enabled = adultChecked,
                    onClick = {
                        vm.confirmGymAdult()
                        vm.savePhotoAndAnalyze(uri, AiModule.GYM, extraContext = gymContext)
                        pendingPhotoUri = null
                    },
                    testTag = "gym_consent_send_button",
                )
            },
            dismissButton = {
                AuraSecondaryButton("Cancel", onClick = { pendingPhotoUri = null })
            },
        )
    }

    // Log Workout Set Dialog (with progressive overload tip)
    logExerciseName?.let { exName ->
        val tip = remember(exName, workoutLogs) { vm.getProgressiveOverloadTip(exName, workoutLogs) }
        var wt by remember(exName) { mutableStateOf("20") }
        var rp by remember(exName) { mutableStateOf("10") }
        AlertDialog(
            onDismissRequest = { logExerciseName = null },
            containerColor = ObsidianElevated,
            title = { Text("Log Set · $exName", style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${strings.gymProgressiveTip}: $tip", style = MaterialTheme.typography.labelSmall, color = StatusMint)
                    OutlinedTextField(
                        value = wt,
                        onValueChange = { wt = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Weight (kg)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                    OutlinedTextField(
                        value = rp,
                        onValueChange = { rp = it.filter(Char::isDigit) },
                        label = { Text("Reps") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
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
private fun MilestoneRow(period: String, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianElevated)
            .padding(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(period, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = StatusMint, modifier = Modifier.width(74.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.weight(1f))
    }
}

private fun tierColor(tier: String): Color = when (tier.uppercase()) {
    "S" -> StatusMint
    "A" -> Color(0xFFE8C07A)
    "B" -> Color(0xFF38BDF8)
    "C" -> StatusAmber
    else -> StatusRose
}
