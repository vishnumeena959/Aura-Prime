package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GeminiModelOption
import com.example.ui.ModuleUiState
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAuraAccent
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberDim
import com.example.ui.theme.StatusMint
import com.example.ui.theme.StatusMintDim
import com.example.ui.theme.StatusRose
import com.example.ui.theme.StatusRoseDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AuraCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val accent = LocalAuraAccent.current
    val shape = RoundedCornerShape(20.dp)
    val borderColor = if (highlighted) accent.accent.copy(alpha = 0.55f) else accent.borderGlow.copy(alpha = 0.22f)
    val bgBrush = if (highlighted) {
        Brush.verticalGradient(listOf(accent.accent.copy(alpha = 0.08f), ObsidianCard))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF141418), ObsidianCard))
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgBrush)
            .border(BorderStroke(1.dp, borderColor), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        content = content,
    )
}

@Composable
fun AuraPill(
    text: String,
    color: Color = LocalAuraAccent.current.accent,
    bgColor: Color = color.copy(alpha = 0.14f),
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AuraPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    testTag: String? = null,
) {
    val accent = LocalAuraAccent.current
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accent.accent,
            contentColor = TextOnAccent,
            disabledContainerColor = ObsidianElevated,
            disabledContentColor = TextMuted,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun AuraSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    testTag: String? = null,
) {
    val accent = LocalAuraAccent.current
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (enabled) accent.borderGlow else ObsidianBorder),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = accent.accent)
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.labelMedium, color = TextPrimary, maxLines = 1)
    }
}

@Composable
fun AuraSectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun AuraScoreGauge(
    score: Int,
    label: String,
    subLabel: String = "",
    size: Dp = 120.dp,
    accentColor: Color? = null,
) {
    val targetColor = accentColor ?: when {
        score >= 72 -> StatusMint
        score >= 48 -> LocalAuraAccent.current.accent
        else -> StatusRose
    }
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(score) { started = true }
    val animValue by animateFloatAsState(
        targetValue = if (started) score.coerceIn(0, 100) / 100f else 0f,
        animationSpec = tween(750, easing = FastOutSlowInEasing),
        label = "gauge_anim"
    )
    val count by animateIntAsState(
        targetValue = if (started) score.coerceIn(0, 100) else 0,
        animationSpec = tween(750, easing = FastOutSlowInEasing),
        label = "count_anim"
    )

    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = 10.dp.toPx()
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(stroke / 2f, stroke / 2f)
            drawArc(
                color = ObsidianBorder,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = targetColor,
                startAngle = 140f,
                sweepAngle = 260f * animValue,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 30.sp),
                color = targetColor,
            )
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            if (subLabel.isNotBlank()) {
                Text(subLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
        }
    }
}

@Composable
fun AuraAnimatedBar(
    label: String,
    value: Float,
    maxValue: Float = 10f,
    reason: String? = null,
    color: Color? = null,
) {
    val barColor = color ?: when {
        value / maxValue >= 0.72f -> StatusMint
        value / maxValue >= 0.50f -> LocalAuraAccent.current.accent
        else -> StatusRose
    }
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(value) { started = true }
    val progress by animateFloatAsState(
        targetValue = if (started) (value / maxValue).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(600),
        label = "bar_anim"
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(
                text = String.format(java.util.Locale.US, "%.1f / %.0f", value, maxValue),
                style = MaterialTheme.typography.labelMedium,
                color = barColor,
            )
        }
        Spacer(Modifier.height(5.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = barColor,
            trackColor = ObsidianBorder,
        )
        if (!reason.isNullOrBlank()) {
            Spacer(Modifier.height(3.dp))
            Text(reason, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
    }
}

@Composable
fun ApiKeyMissingBanner(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    AuraCard(
        modifier = modifier.testTag("api_key_missing_banner"),
        highlighted = true,
        padding = 14.dp,
        onClick = onOpenSettings,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(StatusAmberDim),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Key, contentDescription = "API key", tint = StatusAmber, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.apiKeyBannerTitle, style = MaterialTheme.typography.titleSmall, color = StatusAmber)
                Text(
                    strings.apiKeyBannerSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open Settings", tint = StatusAmber, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun ModuleModelChip(
    currentModel: String,
    isOverridden: Boolean,
    onSelectModel: (String?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val accent = LocalAuraAccent.current
    Box {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(50),
            color = if (isOverridden) accent.accentDim else ObsidianElevated,
            border = BorderStroke(1.dp, if (isOverridden) accent.accent else ObsidianBorder),
            modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Memory, contentDescription = "Model selector", tint = accent.accent, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = currentModel.removePrefix("gemini-"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    maxLines = 1,
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = ObsidianElevated,
        ) {
            DropdownMenuItem(
                text = { Text("Use global default", color = TextSecondary, style = MaterialTheme.typography.bodySmall) },
                onClick = {
                    expanded = false
                    onSelectModel(null)
                },
            )
            GeminiModelOption.entries.forEach { opt ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(opt.label, color = if (opt.modelId == currentModel) accent.accent else TextPrimary, style = MaterialTheme.typography.titleSmall)
                            Text(opt.note, color = TextMuted, style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelectModel(opt.modelId)
                    },
                )
            }
        }
    }
}

@Composable
fun ModuleStatusBanner(
    state: ModuleUiState,
    onRetry: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
) {
    AnimatedVisibility(visible = state.isLoading) {
        AuraCard(highlighted = true, padding = 14.dp, modifier = Modifier.padding(bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50)),
                    color = LocalAuraAccent.current.accent,
                    trackColor = ObsidianBorder,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    state.progressText.ifBlank { "Analyzing…" },
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalAuraAccent.current.accent,
                )
            }
        }
    }
    AnimatedVisibility(visible = !state.error.isNullOrBlank()) {
        val isOffline = state.isOfflineFallback
        val color = if (isOffline) StatusAmber else StatusRose
        val bg = if (isOffline) StatusAmberDim else StatusRoseDim
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(bg)
                .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isOffline) {
                    Icon(Icons.Default.CloudOff, contentDescription = "Offline", tint = color, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(state.error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = color, modifier = Modifier.weight(1f))
            }
            if (onRetry != null || onOpenSettings != null) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (onRetry != null) {
                        AuraSecondaryButton(text = "Retry", onClick = onRetry, icon = Icons.Default.Refresh)
                    }
                    if (onOpenSettings != null) {
                        AuraSecondaryButton(text = "Settings", onClick = onOpenSettings, icon = Icons.Default.Key)
                    }
                }
            }
        }
    }
}

@Composable
fun AskAiActionRow(
    onAskAi: () -> Unit,
    onFeedbackRegen: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val accent = LocalAuraAccent.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onAskAi,
            shape = RoundedCornerShape(12.dp),
            color = accent.accentDim,
            border = BorderStroke(1.dp, accent.accent.copy(alpha = 0.4f)),
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("ask_ai_button"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = LocalAppStrings.current.homeAskAi, tint = accent.accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(LocalAppStrings.current.homeAskAi, style = MaterialTheme.typography.labelMedium, color = accent.accent)
            }
        }
        if (onFeedbackRegen != null) {
            Surface(
                onClick = onFeedbackRegen,
                shape = RoundedCornerShape(12.dp),
                color = ObsidianElevated,
                border = BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("feedback_regen_chip"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.ThumbDown, contentDescription = "Boring laga / regenerate", tint = TextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Naya plan", style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun SubTabStrip(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalAuraAccent.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tabs.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Surface(
                onClick = { onSelect(idx) },
                shape = RoundedCornerShape(50),
                color = if (selected) accent.accent else ObsidianCard,
                border = BorderStroke(1.dp, if (selected) accent.accent else ObsidianBorder),
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                        color = if (selected) TextOnAccent else TextSecondary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun GlobalRuleBlock(
    timeline: String,
    expectedResult: String,
    fallback: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AuraInfoLine("TIMELINE", timeline, StatusMint)
        AuraInfoLine("EXPECTED", expectedResult, LocalAuraAccent.current.accent)
        AuraInfoLine("FALLBACK", fallback, StatusAmber)
    }
}

@Composable
fun AuraInfoLine(tag: String, text: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.08f))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = tag,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
            modifier = Modifier.width(68.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun MewingDiagramCanvas(modifier: Modifier = Modifier) {
    val accent = LocalAuraAccent.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0D0D10))
            .border(1.dp, accent.borderGlow, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
            val w = size.width
            val h = size.height
            // Side profile head outline
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.25f, h * 0.15f)
                quadraticTo(w * 0.56f, h * 0.15f, w * 0.60f, h * 0.36f)
                lineTo(w * 0.68f, h * 0.50f) // nose
                lineTo(w * 0.59f, h * 0.55f)
                lineTo(w * 0.60f, h * 0.66f) // lips
                lineTo(w * 0.56f, h * 0.80f) // chin
                lineTo(w * 0.38f, h * 0.82f) // sharp jaw
                lineTo(w * 0.36f, h * 0.94f) // neck
            }
            drawPath(path, color = TextSecondary.copy(alpha = 0.7f), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            // Palate (roof of mouth)
            drawLine(
                color = accent.accent,
                start = Offset(w * 0.42f, h * 0.52f),
                end = Offset(w * 0.56f, h * 0.52f),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            // Tongue suction arrow UP
            drawLine(
                color = StatusMint,
                start = Offset(w * 0.49f, h * 0.66f),
                end = Offset(w * 0.49f, h * 0.55f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(color = StatusMint, radius = 4.dp.toPx(), center = Offset(w * 0.49f, h * 0.54f))
            // Nasal breathing arrow
            drawLine(
                color = Color(0xFF38BDF8),
                start = Offset(w * 0.78f, h * 0.48f),
                end = Offset(w * 0.66f, h * 0.48f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("GOLD = Palate Roof", style = MaterialTheme.typography.labelSmall, color = accent.accent)
            Text("MINT = Tongue Up", style = MaterialTheme.typography.labelSmall, color = StatusMint)
            Text("BLUE = Nasal Breath", style = MaterialTheme.typography.labelSmall, color = Color(0xFF38BDF8))
        }
    }
}
