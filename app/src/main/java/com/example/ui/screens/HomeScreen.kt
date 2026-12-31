package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SeedContent
import com.example.data.local.DailyTaskEntity
import com.example.data.model.AiModule
import com.example.data.model.UserSettings
import com.example.ui.AuraViewModel
import com.example.ui.ModuleUiState
import com.example.ui.components.ApiKeyMissingBanner
import com.example.ui.components.AuraCard
import com.example.ui.components.AuraPill
import com.example.ui.components.AuraPrimaryButton
import com.example.ui.components.AuraSecondaryButton
import com.example.ui.components.AuraSectionHeader
import com.example.ui.components.ModuleStatusBanner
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
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    settings: UserSettings,
    tasks: List<DailyTaskEntity>,
    recentTasks: List<DailyTaskEntity>,
    tasksModuleState: ModuleUiState,
    vm: AuraViewModel,
    onOpenSettings: () -> Unit,
    onJumpInstantFixes: () -> Unit,
    onJumpDebloat: () -> Unit,
    onJumpTier: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    val strings = LocalAppStrings.current
    var showWeeklyReview by remember { mutableStateOf(false) }
    var activeTimerTask by remember { mutableStateOf<DailyTaskEntity?>(null) }

    val completedCount = tasks.count { it.isCompleted }
    val completionRatio = if (tasks.isEmpty()) 0f else completedCount.toFloat() / tasks.size
    val xpProgress by animateFloatAsState(
        targetValue = (settings.xp % 500) / 500f,
        animationSpec = tween(700),
        label = "xp_bar",
    )
    val level = (settings.xp / 500) + 1
    val todayHack = remember {
        val dayIdx = (System.currentTimeMillis() / 86_400_000L).toInt() % SeedContent.seededHacks.size
        SeedContent.seededHacks[dayIdx]
    }
    val now = System.currentTimeMillis()
    val bloatDue = settings.lastBloatScanMs == 0L || (now - settings.lastBloatScanMs) > 48L * 3600_000L
    val tierDue = settings.lastTierScanMs == 0L || (now - settings.lastTierScanMs) > 14L * 86_400_000L

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Inline API Key banner if missing
        if (!settings.hasApiKey) {
            item { ApiKeyMissingBanner(onOpenSettings = onOpenSettings) }
        }

        // Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, accent.borderGlow, RoundedCornerShape(22.dp)),
            ) {
                val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_banner) else null
                AsyncImage(
                    model = R.drawable.img_hero_banner,
                    contentDescription = "Aura Prime hero banner",
                    placeholder = preview,
                    error = preview,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xEE0A0A0B), Color(0xBB0A0A0B), Color(0x550A0A0B))
                            )
                        )
                )
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${strings.homeGreetingPrefix} ${settings.userName.ifBlank { "Bhai" }} 👋",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimary,
                            )
                            Text(
                                strings.homeMissionSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Surface(
                            onClick = onJumpTier,
                            shape = RoundedCornerShape(14.dp),
                            color = accent.accentDim,
                            border = BorderStroke(1.dp, accent.accent),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(settings.baselineTier, style = MaterialTheme.typography.titleLarge, color = accent.accent)
                                Text("${settings.baselineScore}/100", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Bloat + Skin status chips
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AuraPill("Bloat: ${settings.lastBloatScore}%", if (settings.lastBloatScore > 55) StatusRose else StatusMint)
                        AuraPill("Skin: ${settings.lastSkinScore}", accent.accent)
                        AuraPill(settings.activeGlobalModel.removePrefix("gemini-"), TextSecondary, ObsidianElevated)
                    }

                    Spacer(Modifier.height(14.dp))

                    // XP bar + Streak + Freeze
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalFireDepartment, contentDescription = "Streak", tint = StatusAmber, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${settings.streakDays}-day streak", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        }
                        Text("LVL $level · ${settings.xp} XP", style = MaterialTheme.typography.labelMedium, color = accent.accent)
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { xpProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = accent.accent,
                        trackColor = ObsidianBorder,
                    )
                    if (settings.streakFreezesLeft > 0) {
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Freezes left: ${settings.streakFreezesLeft}/week", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            TextButton(onClick = { vm.useStreakFreeze() }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                                Icon(Icons.Default.AcUnit, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF38BDF8))
                                Spacer(Modifier.width(4.dp))
                                Text("Use Freeze", style = MaterialTheme.typography.labelSmall, color = Color(0xFF38BDF8))
                            }
                        }
                    }
                }
            }
        }

        // Quick Shortcut Row: Instant 2-min fix + Re-scan reminders
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AuraCard(
                    highlighted = true,
                    padding = 14.dp,
                    modifier = Modifier.weight(1f).testTag("home_instant_fix_card"),
                    onClick = onJumpInstantFixes,
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = "Instant fixes", tint = accent.accent, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(6.dp))
                    Text(strings.homeInstantFix, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text("Event se pehle turant glow", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                AuraCard(
                    padding = 14.dp,
                    modifier = Modifier.weight(1f),
                    onClick = onJumpDebloat,
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = "Re-scan reminder", tint = if (bloatDue) StatusAmber else StatusMint, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(6.dp))
                    Text(if (bloatDue) "Debloat Scan Due" else "Scan Fresh", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text(if (tierDue) "14d tier re-scan ready" else "48h puffiness check", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }

        // Aaj Ka Hack
        item {
            AuraCard(padding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AuraPill("AAJ KA HACK · ${todayHack.category.uppercase()}", accent.accent)
                    TextButton(onClick = {
                        vm.openAskAi(
                            AiModule.HACKS,
                            contextJson = "${todayHack.title}: ${todayHack.oneLiner}. ${todayHack.whyItWorks}",
                        )
                    }) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Ask AI", tint = accent.accent, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.homeAskAi, style = MaterialTheme.typography.labelSmall, color = accent.accent)
                    }
                }
                Text(todayHack.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(todayHack.oneLiner, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Text("30s Step: ${todayHack.apply30s}", style = MaterialTheme.typography.bodySmall, color = StatusMint)
            }
        }

        // Daily Task Engine Header
        item {
            AuraSectionHeader(
                title = "${strings.homeTasksHeader} ($completedCount/${tasks.size})",
                subtitle = "Long-press kisi bhi task pe → Ask AI ('skip kar sakta hoon?')",
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { showWeeklyReview = true }) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "Weekly Review", tint = accent.accent)
                        }
                        IconButton(onClick = { vm.generateDailyTasksWithAi() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Regenerate AI tasks", tint = TextSecondary)
                        }
                    }
                },
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { completionRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50)),
                color = StatusMint,
                trackColor = ObsidianBorder,
            )
            Spacer(Modifier.height(6.dp))
            ModuleStatusBanner(state = tasksModuleState, onRetry = { vm.generateDailyTasksWithAi() }, onOpenSettings = onOpenSettings)
        }

        // Tasks List
        items(tasks, key = { it.id }) { task ->
            AuraCard(
                padding = 12.dp,
                highlighted = !task.isCompleted && task.category in listOf("debloat", "skin"),
                modifier = Modifier.combinedClickable(
                    onClick = { vm.toggleTask(task) },
                    onLongClick = {
                        vm.openAskAi(
                            AiModule.TASKS,
                            contextJson = "Task: ${task.title} — ${task.detail} (${task.category})",
                            quickQuestion = "Ye task skip kar sakta hoon? Easy version do",
                        )
                    },
                ),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (task.isCompleted) "Done" else "Incomplete",
                        tint = if (task.isCompleted) StatusMint else accent.accent,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = if (task.isCompleted) TextMuted else TextPrimary,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(task.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            AuraPill(task.category.uppercase(), accent.accent)
                            AuraPill("+${task.xpReward} XP", StatusMint)
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { activeTimerTask = task }) {
                            Icon(Icons.Default.Timer, contentDescription = "Start task timer", tint = accent.accent)
                        }
                        IconButton(onClick = { vm.deleteTask(task.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete task", tint = TextMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }

    // Task Countdown Timer Dialog
    activeTimerTask?.let { task ->
        var remaining by remember(task.id) { mutableIntStateOf(task.durationSec.coerceAtLeast(30)) }
        var running by remember { mutableStateOf(true) }
        LaunchedEffect(running, remaining) {
            if (running && remaining > 0) {
                delay(1000)
                remaining--
            }
        }
        AlertDialog(
            onDismissRequest = { activeTimerTask = null },
            containerColor = ObsidianElevated,
            title = { Text(task.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    val m = remaining / 60
                    val s = remaining % 60
                    Text(
                        String.format(java.util.Locale.US, "%02d:%02d", m, s),
                        style = MaterialTheme.typography.displayLarge,
                        color = if (remaining == 0) StatusMint else accent.accent,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(task.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            },
            confirmButton = {
                AuraPrimaryButton(
                    text = if (remaining == 0) "Mark Done" else if (running) "Pause" else "Resume",
                    onClick = {
                        if (remaining == 0) {
                            if (!task.isCompleted) vm.toggleTask(task)
                            activeTimerTask = null
                        } else running = !running
                    },
                )
            },
            dismissButton = {
                AuraSecondaryButton(text = "Close", onClick = { activeTimerTask = null })
            },
        )
    }

    // Weekly Review Dialog
    if (showWeeklyReview) {
        val total = recentTasks.size.coerceAtLeast(1)
        val done = recentTasks.count { it.isCompleted }
        val pct = (done * 100) / total
        val topCategory = recentTasks.filter { it.isCompleted }.groupBy { it.category }.maxByOrNull { it.value.size }?.key ?: "debloat"
        val missedCategory = recentTasks.filter { !it.isCompleted }.groupBy { it.category }.maxByOrNull { it.value.size }?.key ?: "none"
        AlertDialog(
            onDismissRequest = { showWeeklyReview = false },
            containerColor = ObsidianElevated,
            title = { Text("Weekly Review", style = MaterialTheme.typography.headlineMedium, color = accent.accent) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Completion: $pct% ($done / ${recentTasks.size} tasks)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("Best discipline: ${topCategory.uppercase()}", style = MaterialTheme.typography.bodySmall, color = StatusMint)
                    Text("Most skipped: ${missedCategory.uppercase()}", style = MaterialTheme.typography.bodySmall, color = StatusAmber)
                    Text(
                        "Next week adjust: Har skipped category ka 2-min micro version set karo taaki streak na toote.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            },
            confirmButton = {
                AuraPrimaryButton(text = "Got It", onClick = { showWeeklyReview = false })
            },
        )
    }
}
