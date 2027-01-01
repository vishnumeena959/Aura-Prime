package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ConditionFeature
import com.example.data.local.FeatureConditionScoreEntity
import com.example.data.local.MetricLogEntity
import com.example.data.local.PhotoEntry
import com.example.ui.AuraViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.ui.components.AuraCard
import com.example.ui.components.AuraPill
import com.example.ui.components.AuraSecondaryButton
import com.example.ui.components.AuraSectionHeader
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
import java.io.File

@Composable
fun ProgressScreen(
    photos: List<PhotoEntry>,
    metrics: List<MetricLogEntity>,
    conditionScores: List<FeatureConditionScoreEntity>,
    storageBytes: Long,
    vm: AuraViewModel,
) {
    val accent = LocalAuraAccent.current
    var metricTab by remember { mutableIntStateOf(0) }
    val metricTypes = listOf("bloat" to "Bloat %", "skin" to "Skin", "tier" to "Condition", "weight" to "Weight")
    var selectedFilter by remember { mutableStateOf("All") }
    val tagOptions = remember(photos) { listOf("All") + photos.map { it.tag }.distinct() }
    val filteredPhotos = remember(photos, selectedFilter) {
        if (selectedFilter == "All") photos else photos.filter { it.tag == selectedFilter }
    }
    var compareAIdx by remember { mutableIntStateOf(0) }
    var compareBIdx by remember { mutableIntStateOf(if (filteredPhotos.size > 1) 1 else 0) }
    var sliderPos by remember { mutableFloatStateOf(0.5f) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            AuraSectionHeader(
                title = "Progress & Photo Vault",
                subtitle = "${photos.size} photos saved locally · ${storageBytes / 1024} KB used",
                trailing = {
                    AuraSecondaryButton("Compress", icon = Icons.Default.Compress, onClick = { vm.compressAllOldPhotos() })
                },
            )
        }

        // Feature Condition Scores: Current vs Potential chart (/10)
        item {
            val latestByKey = remember(conditionScores) {
                conditionScores.groupBy { it.featureKey.lowercase(Locale.US) }
                    .mapValues { (_, list) -> list.maxByOrNull { it.timestampMs } }
            }
            val dateFmt = remember { SimpleDateFormat("dd MMM", Locale.US) }
            AuraCard(highlighted = true, modifier = Modifier.testTag("condition_chart_card")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Feature Condition: Current vs Potential", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Estimate /10 from photo & lighting · No attractiveness rating", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    AuraPill("${latestByKey.size}/7 saved", accent.accent)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(StatusAmber))
                        Text("Current", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(StatusMint))
                        Text("Potential", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
                Spacer(Modifier.height(10.dp))
                ConditionGroupedBarChart(latestByKey = latestByKey)
                Spacer(Modifier.height(6.dp))
                if (conditionScores.isEmpty()) {
                    Text(
                        "Showing baseline care guide estimates. Open Face → Scores to save your own estimates and before/after photos.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                } else {
                    Spacer(Modifier.height(8.dp))
                    Text("Saved Feature History (latest 7)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = accent.accent)
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        conditionScores.take(7).forEach { entry ->
                            val feat = ConditionFeature.fromKey(entry.featureKey)
                            val delta = (entry.potentialScore - entry.currentScore).coerceAtLeast(0f)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianElevated)
                                    .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                entry.beforePhotoPath?.takeIf { File(it).exists() }?.let { bPath ->
                                    AsyncImage(
                                        model = File(bPath),
                                        contentDescription = "${feat.title} before",
                                        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop,
                                    )
                                }
                                entry.afterPhotoPath?.takeIf { File(it).exists() }?.let { aPath ->
                                    AsyncImage(
                                        model = File(aPath),
                                        contentDescription = "${feat.title} after",
                                        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${feat.title} · ${String.format(Locale.US, "%.1f", entry.currentScore)} → ${String.format(Locale.US, "%.1f", entry.potentialScore)} / 10",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        "+${String.format(Locale.US, "%.1f", delta)} est. · ${entry.timeRange} · ${dateFmt.format(Date(entry.timestampMs))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(onClick = { vm.deleteConditionScore(entry.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete score", tint = StatusRose, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Per-metric graph
        item {
            SubTabStrip(tabs = metricTypes.map { it.second }, selectedIndex = metricTab, onSelect = { metricTab = it })
            Spacer(Modifier.height(10.dp))
            val typeKey = metricTypes[metricTab].first
            val points = metrics.filter { it.metricType == typeKey }
            AuraCard(highlighted = true) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${metricTypes[metricTab].second} Trend", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    points.lastOrNull()?.let { AuraPill("Latest: ${it.value.toInt()}", accent.accent) }
                }
                Spacer(Modifier.height(10.dp))
                MetricLineChart(
                    values = points.map { it.value },
                    lineColor = when (typeKey) {
                        "bloat" -> StatusAmber
                        "skin" -> StatusMint
                        "tier" -> accent.accent
                        else -> Color(0xFF38BDF8)
                    },
                )
                Spacer(Modifier.height(6.dp))
                if (points.size >= 2) {
                    val delta = points.last().value - points.first().value
                    Text("Change vs start: ${if (delta >= 0) "+" else ""}${String.format(java.util.Locale.US, "%.1f", delta)}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                } else {
                    Text("Naye scans ya weigh-ins log karo live graph dekhne ke liye.", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
        }

        // Before / After Slider Compare
        if (filteredPhotos.size >= 2) {
            item {
                val safeA = filteredPhotos[compareAIdx.coerceIn(0, filteredPhotos.lastIndex)]
                val safeB = filteredPhotos[compareBIdx.coerceIn(0, filteredPhotos.lastIndex)]
                AuraCard(padding = 12.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Before / After Slider", style = MaterialTheme.typography.titleLarge, color = accent.accent)
                        AuraPill("Drag left ↔ right", TextSecondary, ObsidianElevated)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(onClick = { compareAIdx = (compareAIdx + 1) % filteredPhotos.size }, shape = RoundedCornerShape(8.dp), color = ObsidianElevated, border = BorderStroke(1.dp, ObsidianBorder)) {
                            Text("Before: ${safeA.dateLabel} (${safeA.tag})", style = MaterialTheme.typography.labelSmall, color = TextPrimary, modifier = Modifier.padding(8.dp))
                        }
                        Surface(onClick = { compareBIdx = (compareBIdx + 1) % filteredPhotos.size }, shape = RoundedCornerShape(8.dp), color = ObsidianElevated, border = BorderStroke(1.dp, ObsidianBorder)) {
                            Text("After: ${safeB.dateLabel} (${safeB.tag})", style = MaterialTheme.typography.labelSmall, color = StatusMint, modifier = Modifier.padding(8.dp))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(3f / 3.6f)
                            .clip(RoundedCornerShape(16.dp))
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    sliderPos = (change.position.x / size.width.toFloat()).coerceIn(0.05f, 0.95f)
                                }
                            },
                    ) {
                        AsyncImage(model = File(safeB.filePath), contentDescription = "After photo", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        AsyncImage(
                            model = File(safeA.filePath),
                            contentDescription = "Before photo",
                            modifier = Modifier
                                .fillMaxSize()
                                .drawWithContent {
                                    clipRect(right = size.width * sliderPos) {
                                        this@drawWithContent.drawContent()
                                    }
                                },
                            contentScale = ContentScale.Crop,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(2.dp)
                                .background(accent.accent)
                                .align(Alignment.CenterStart)
                        )
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val x = size.width * sliderPos
                            drawLine(accent.accent, Offset(x, 0f), Offset(x, size.height), strokeWidth = 2.5.dp.toPx())
                            drawCircle(accent.accent, radius = 10.dp.toPx(), center = Offset(x, size.height / 2f))
                        }
                    }
                }
            }
        }

        // Tag filter + Timeline Vault Grid
        item {
            Text("Timeline Vault (Week 1 → Week 12)", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(8.dp))
            SubTabStrip(tabs = tagOptions, selectedIndex = tagOptions.indexOf(selectedFilter).coerceAtLeast(0), onSelect = { selectedFilter = tagOptions[it] })
        }

        if (filteredPhotos.isEmpty()) {
            item {
                AuraCard {
                    Text("Abhi Vault khali hai", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text("Face, Groom ya Body tab se apna pehla photo upload karo. Sab photos locally device pe compress hoke store hongi.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        } else {
            items(filteredPhotos.size) { idx ->
                val photo = filteredPhotos[idx]
                AuraCard(padding = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AsyncImage(
                            model = File(photo.filePath),
                            contentDescription = "Vault photo ${photo.tag}",
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, accent.borderGlow, RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                AuraPill(photo.tag.uppercase(), accent.accent)
                                Text(photo.dateLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("${photo.fileSizeBytes / 1024} KB${if (photo.note.isNotBlank()) " · ${photo.note}" else ""}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            Row {
                                IconButton(onClick = { vm.sharePhoto(photo) }) {
                                    Icon(Icons.Default.Share, contentDescription = "Export photo", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { vm.togglePhotoHidden(photo) }) {
                                    Icon(if (photo.isHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = "Hide/Show photo", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { vm.deletePhoto(photo) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete photo", tint = StatusRose, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun MetricLineChart(values: List<Float>, lineColor: Color) {
    val safeValues = if (values.size >= 2) values else listOf(values.firstOrNull() ?: 50f, (values.firstOrNull() ?: 50f) + 2f)
    val minV = (safeValues.minOrNull() ?: 0f) - 5f
    val maxV = (safeValues.maxOrNull() ?: 100f) + 5f
    val range = (maxV - minV).coerceAtLeast(1f)

    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
        val w = size.width
        val h = size.height
        // Grid lines
        for (i in 0..3) {
            val y = h * i / 3f
            drawLine(ObsidianBorder, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
        }
        val path = Path()
        safeValues.forEachIndexed { idx, v ->
            val x = w * idx / (safeValues.lastIndex.coerceAtLeast(1))
            val y = h - ((v - minV) / range) * h
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(lineColor, radius = 4.dp.toPx(), center = Offset(x, y))
        }
        drawPath(path, color = lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun ConditionGroupedBarChart(latestByKey: Map<String, FeatureConditionScoreEntity?>) {
    val features = ConditionFeature.entries
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .padding(horizontal = 4.dp),
        ) {
            val w = size.width
            val h = size.height
            // Horizontal guide lines for 0, 5, 10
            listOf(0f, 0.5f, 1f).forEach { frac ->
                val y = h * (1f - frac)
                drawLine(ObsidianBorder, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
            }
            val groupW = w / features.size
            val barW = (groupW * 0.28f).coerceAtLeast(6.dp.toPx())
            val gap = 3.dp.toPx()

            features.forEachIndexed { idx, feat ->
                val saved = latestByKey[feat.key]
                val cur = (saved?.currentScore ?: feat.defaultCurrent).coerceIn(0f, 10f)
                val pot = maxOf(cur, (saved?.potentialScore ?: feat.defaultPotential).coerceIn(0f, 10f))
                val curH = (cur / 10f) * (h - 6.dp.toPx())
                val potH = (pot / 10f) * (h - 6.dp.toPx())
                val cx = groupW * idx + groupW / 2f
                val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                drawRoundRect(
                    color = StatusAmber,
                    topLeft = Offset(cx - barW - gap / 2f, h - curH),
                    size = Size(barW, curH),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = StatusMint,
                    topLeft = Offset(cx + gap / 2f, h - potH),
                    size = Size(barW, potH),
                    cornerRadius = corner,
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            features.forEach { feat ->
                val saved = latestByKey[feat.key]
                val cur = saved?.currentScore ?: feat.defaultCurrent
                val pot = maxOf(cur, saved?.potentialScore ?: feat.defaultPotential)
                val shortName = if (feat == ConditionFeature.EYEBROWS) "Brows" else feat.title
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(shortName, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1)
                    Text(
                        "${cur.toInt()}→${pot.toInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

