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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.MetricLogEntity
import com.example.data.local.PhotoEntry
import com.example.ui.AuraViewModel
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
    storageBytes: Long,
    vm: AuraViewModel,
) {
    val accent = LocalAuraAccent.current
    var metricTab by remember { mutableIntStateOf(0) }
    val metricTypes = listOf("bloat" to "Bloat %", "skin" to "Skin", "tier" to "Tier Score", "weight" to "Weight")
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
