package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SeedContent
import com.example.data.model.AppBrand
import com.example.data.model.UserSettings
import com.example.ui.components.AuraCard
import com.example.ui.components.AuraPill
import com.example.ui.components.AuraPrimaryButton
import com.example.ui.components.AuraScoreGauge
import com.example.ui.components.AuraSecondaryButton
import com.example.ui.components.PhotoActionButtons
import com.example.ui.theme.LocalAuraAccent
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.StatusMint
import com.example.ui.theme.StatusRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun SplashScreen(
    brandName: String,
    onFinished: () -> Unit,
) {
    val accent = LocalAuraAccent.current
    val pulse = rememberInfiniteTransition(label = "splash_pulse")
    val scale by pulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logo_scale",
    )
    LaunchedEffect(Unit) {
        delay(1500)
        onFinished()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(accent.accent.copy(alpha = 0.16f), ObsidianBase),
                    radius = 700f,
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .scale(scale)
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.5.dp, accent.accent.copy(alpha = 0.6f), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center,
            ) {
                val preview = if (LocalInspectionMode.current) painterResource(R.drawable.ic_aura_logo) else null
                AsyncImage(
                    model = R.drawable.ic_aura_logo,
                    contentDescription = "AURA PRIME logo",
                    placeholder = preview,
                    error = preview,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = brandName,
                style = MaterialTheme.typography.displayMedium.copy(letterSpacing = 4.sp),
                color = accent.accent,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = AppBrand.fromName(brandName).tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingFlow(
    settings: UserSettings,
    createCameraUri: () -> Uri,
    onSaveStep1And2: (name: String, age: Int, gender: String, goals: Set<String>) -> Unit,
    onSavePhoto: (uri: Uri, tag: String, onDone: (String) -> Unit) -> Unit,
    onFinish: (tier: String, score: Int, summaryJson: String) -> Unit,
) {
    val accent = LocalAuraAccent.current
    var step by remember { mutableIntStateOf(0) } // 0..4
    var name by remember { mutableStateOf(settings.userName) }
    var ageText by remember { mutableStateOf(settings.userAge.toString()) }
    var gender by remember { mutableStateOf(settings.userGender.ifBlank { "Male" }) }
    var goals by remember { mutableStateOf(settings.selectedGoals.ifEmpty { setOf("Debloat", "Skin", "Jawline") }) }
    var selfiePath by remember { mutableStateOf<String?>(null) }
    var bodyPath by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        // Progress header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (step > 0) {
                IconButton(onClick = { step-- }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
            } else {
                Spacer(Modifier.width(48.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "SETUP · ${step + 1} / 5",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                    color = accent.accent,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (step + 1) / 5f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50)),
                    color = accent.accent,
                    trackColor = ObsidianBorder,
                )
            }
            Spacer(Modifier.width(48.dp))
        }

        Spacer(Modifier.height(18.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            AnimatedContent(targetState = step, label = "onboarding_step") { current ->
                when (current) {
                    0 -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_banner) else null
                        AsyncImage(
                            model = R.drawable.img_hero_banner,
                            contentDescription = "Aura Prime hero banner",
                            placeholder = previewHero,
                            error = previewHero,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 7.5f)
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, accent.borderGlow, RoundedCornerShape(20.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Text("Apna baseline set karo", style = MaterialTheme.typography.displayMedium, color = TextPrimary)
                        Text(
                            "No login. Sab data sirf tumhare phone me save hoga. Honest Hinglish coaching, zero bakwaas.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Naam") },
                            placeholder = { Text("e.g. Rohan") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_name_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = outlinedColors(accent.accent),
                        )
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { if (it.length <= 2) ageText = it.filter(Char::isDigit) },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = outlinedColors(accent.accent),
                        )
                        Text("Gender", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("Male", "Female", "Other").forEach { g ->
                                val selected = gender == g
                                Surface(
                                    onClick = { gender = g },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) accent.accent else ObsidianElevated,
                                    border = BorderStroke(1.dp, if (selected) accent.accent else ObsidianBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize(),
                                ) {
                                    Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                        Text(g, style = MaterialTheme.typography.labelLarge, color = if (selected) TextOnAccent else TextPrimary)
                                    }
                                }
                            }
                        }
                    }

                    1 -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Kya upgrade karna hai?", style = MaterialTheme.typography.displayMedium, color = TextPrimary)
                        Text(
                            "Multiple goals select karo — daily task engine aur priority plan isse derive hoga.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SeedContent.allGoals.forEach { goal ->
                                val selected = goal in goals
                                Surface(
                                    onClick = {
                                        goals = if (selected && goals.size > 1) goals - goal else goals + goal
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) accent.accentDim else ObsidianElevated,
                                    border = BorderStroke(1.dp, if (selected) accent.accent else ObsidianBorder),
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (selected) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = accent.accent, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                        }
                                        Text(
                                            goal,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) accent.accent else TextPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    2 -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Baseline Selfie", style = MaterialTheme.typography.displayMedium, color = TextPrimary)
                        Text(
                            "Front neutral face, good window light, lens eye-level. Ye photo 1024px pe compress hoke local Vault me save hogi.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                        AuraCard(highlighted = selfiePath != null, padding = 16.dp) {
                            if (selfiePath != null && File(selfiePath!!).exists()) {
                                AsyncImage(
                                    model = File(selfiePath!!),
                                    contentDescription = "Baseline selfie preview",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(3f / 4f)
                                        .clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                                Spacer(Modifier.height(10.dp))
                                AuraPill("✓ Baseline selfie saved locally", StatusMint)
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = accent.accent, modifier = Modifier.size(36.dp))
                                    Text("Neutral expression · No flash · Single face", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("Baad me Settings me API key add karke live AI scan chalega.", style = MaterialTheme.typography.bodySmall, color = TextMuted, textAlign = TextAlign.Center)
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            PhotoActionButtons(
                                createCameraUri = createCameraUri,
                                onPhotoReady = { uri -> onSavePhoto(uri, "baseline") { selfiePath = it } },
                                galleryLabel = "Upload Selfie",
                                cameraLabel = "Selfie Lo",
                            )
                        }
                    }

                    3 -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Body Photo (Optional)", style = MaterialTheme.typography.displayMedium, color = TextPrimary)
                        Text(
                            "Body fat % estimate aur build type ke liye full/upper body photo daalo — ya seedha next dabao.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                        AuraCard(highlighted = bodyPath != null, padding = 16.dp) {
                            if (bodyPath != null && File(bodyPath!!).exists()) {
                                AsyncImage(
                                    model = File(bodyPath!!),
                                    contentDescription = "Body baseline photo",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(3f / 4f)
                                        .clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                                Spacer(Modifier.height(10.dp))
                                AuraPill("✓ Body baseline saved", StatusMint)
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text("Skip karke baad me Body tab se add kar sakte ho.", style = MaterialTheme.typography.bodySmall, color = TextMuted, textAlign = TextAlign.Center)
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            PhotoActionButtons(
                                createCameraUri = createCameraUri,
                                onPhotoReady = { uri -> onSavePhoto(uri, "body") { bodyPath = it } },
                                galleryLabel = "Body Photo",
                                cameraLabel = "Camera",
                            )
                        }
                    }

                    4 -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Starter Plan Ready", style = MaterialTheme.typography.displayMedium, color = TextPrimary)
                        Text(
                            "Starting snapshot for ${name.ifBlank { "Friend" }}. Open Face → Scores anytime for photo-estimated condition scores (not a diagnosis, no attractiveness ratings).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                        AuraCard(highlighted = true) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    AuraPill("CARE BASELINE", accent.accent)
                                    Spacer(Modifier.height(8.dp))
                                    Text("7 Features", style = MaterialTheme.typography.displayMedium, color = accent.accent)
                                    Text("Eyes, brows, teeth, lips, skin, hair & beard", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                AuraScoreGauge(score = 60, label = "ESTIMATE", subLabel = "/100")
                            }
                        }
                        AuraCard {
                            Text("Top 3 High-ROI Problems To Fix First", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Spacer(Modifier.height(10.dp))
                            listOf(
                                "1. Morning Face Bloat" to "Sodium <2g + 3L water + cold dunk — 3 din me 60% drop.",
                                "2. Skin Barrier & Tan" to "AM Cleanser + SPF 50 + weekly clay pack — 30 din me glow.",
                                "3. Hairline & Posture Frame" to "Sharp taper fade + daily chin tucks — instant visual lift.",
                            ).forEach { (title, sub) ->
                                Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 6.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(StatusRose)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text(sub, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                            }
                        }
                        AuraCard {
                            Text("30-Din Roadmap Preview", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Spacer(Modifier.height(8.dp))
                            Text("• Day 1–7: Debloat reset + SPF lock + eyebrow/neck cleanup", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("• Day 8–21: Haircut upgrade + AM/PM budget skin routine + posture", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("• Day 22–30: Progressive gym split + teeth shade boost + re-scan", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        AuraPrimaryButton(
            text = when (step) {
                0 -> "Continue"
                1 -> "Goals Lock Karo"
                2 -> if (selfiePath != null) "Next Step" else "Skip for now & Next"
                3 -> if (bodyPath != null) "See Baseline Report" else "Skip & See Report"
                else -> "Start Daily Dashboard"
            },
            icon = Icons.AutoMirrored.Filled.ArrowForward,
            onClick = {
                when (step) {
                    0 -> {
                        val age = ageText.toIntOrNull() ?: 22
                        onSaveStep1And2(name.ifBlank { "Bhai" }, age, gender, goals)
                        step = 1
                    }
                    1 -> {
                        val age = ageText.toIntOrNull() ?: 22
                        onSaveStep1And2(name.ifBlank { "Bhai" }, age, gender, goals)
                        step = 2
                    }
                    2, 3 -> step++
                    4 -> onFinish("BASELINE", 60, """{"baseline":"condition_only","goals":"${goals.joinToString(",")}"}""")
                }
            },
            modifier = Modifier.fillMaxWidth(),
            testTag = "onboarding_next_button",
        )
    }
}

@Composable
private fun outlinedColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accent,
    unfocusedBorderColor = ObsidianBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = accent,
    unfocusedLabelColor = TextMuted,
    focusedContainerColor = ObsidianElevated,
    unfocusedContainerColor = ObsidianElevated,
)
