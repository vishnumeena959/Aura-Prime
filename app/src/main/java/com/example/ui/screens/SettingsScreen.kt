package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.core.content.ContextCompat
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.UpdateCheckState
import com.example.data.model.AppBrand
import com.example.data.model.AppLanguage
import com.example.data.model.GeminiModelOption
import com.example.data.model.UserSettings
import com.example.ui.AuraViewModel
import com.example.ui.ConnectionTestState
import com.example.ui.components.AuraCard
import com.example.ui.components.AuraPill
import com.example.ui.components.AuraPrimaryButton
import com.example.ui.components.AuraSecondaryButton
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AccentOption
import com.example.ui.theme.LocalAuraAccent
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusMint
import com.example.ui.theme.StatusRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import androidx.compose.material3.minimumInteractiveComponentSize
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    connectionState: ConnectionTestState,
    updateState: UpdateCheckState,
    vm: AuraViewModel,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val accent = LocalAuraAccent.current
    val strings = LocalAppStrings.current

    var apiKeyDraft by remember(settings.apiKey) { mutableStateOf(settings.apiKey) }
    var showApiKey by remember { mutableStateOf(false) }
    var modelMenuExpanded by remember { mutableStateOf(false) }
    var customModelDraft by remember(settings.customModelId) { mutableStateOf(settings.customModelId) }
    var customModelError by remember { mutableStateOf<String?>(null) }

    var tempDraft by remember(settings.temperature) { mutableFloatStateOf(settings.temperature) }
    var maxTokensDraft by remember(settings.maxOutputTokens) { mutableStateOf(settings.maxOutputTokens.toString()) }

    var nameDraft by remember(settings.userName) { mutableStateOf(settings.userName) }
    var ageDraft by remember(settings.userAge) { mutableStateOf(settings.userAge.toString()) }
    var weightDraft by remember(settings.userWeightKg) { mutableStateOf(settings.userWeightKg.toInt().toString()) }
    var repoDraft by remember(settings.githubRepo) { mutableStateOf(settings.githubRepo) }
    var hourDraft by remember(settings.reminderHour) { mutableIntStateOf(settings.reminderHour) }
    var minuteDraft by remember(settings.reminderMinute) { mutableIntStateOf(settings.reminderMinute) }
    var showResetDialog by remember { mutableStateOf(false) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            vm.setReminderEnabledAndTime(true, hourDraft, minuteDraft)
        } else {
            vm.showMessage("Notification permission denied — reminders remain off.")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase),
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text(strings.settingsTitle, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // LANGUAGE SWITCHER (Whole App + AI Replies)
            item {
                AuraCard(highlighted = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = accent.accent, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.settingsLanguageTitle, style = MaterialTheme.typography.titleMedium, color = accent.accent)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Controls app labels and Gemini AI response language.", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            val active = settings.language == lang
                            Surface(
                                onClick = { vm.setAppLanguage(lang) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) accent.accent else ObsidianElevated,
                                border = BorderStroke(1.dp, if (active) accent.accent else ObsidianBorder),
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("lang_${lang.code}"),
                            ) {
                                Box(modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.ENGLISH -> "English"
                                            AppLanguage.HINDI -> "हिंदी"
                                            AppLanguage.HINGLISH -> "Hinglish"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                                        color = if (active) TextOnAccent else TextSecondary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 3: AI ENGINE (API Key + Model Selector + Advanced)
            item {
                AuraCard(highlighted = true) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Key, contentDescription = null, tint = accent.accent, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("AI Engine · Gemini", style = MaterialTheme.typography.titleLarge, color = accent.accent)
                        }
                        AuraPill(settings.activeGlobalModel.removePrefix("gemini-"), StatusMint)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("A) API Key (Local device only)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = { apiKeyDraft = it },
                        label = { Text("Gemini API Key") },
                        placeholder = { Text("AIza...") },
                        singleLine = true,
                        visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showApiKey = !showApiKey }) {
                                Icon(if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = "Show/hide key", tint = TextSecondary)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("settings_api_key_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors(accent.accent),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Note: Key sirf tumhare phone ke local storage me save hoti hai — koi third-party server pe nahi jaati.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        AuraPrimaryButton("Save Key", onClick = { vm.saveApiKey(apiKeyDraft) }, modifier = Modifier.weight(1f), testTag = "save_api_key_button")
                        AuraSecondaryButton("Test Connection", onClick = {
                            vm.saveApiKey(apiKeyDraft)
                            vm.testApiConnection(apiKeyDraft)
                        }, modifier = Modifier.weight(1f), testTag = "test_connection_button")
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://aistudio.google.com/apikey"))
                                runCatching { context.startActivity(intent) }
                            },
                            shape = RoundedCornerShape(50),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, accent.borderGlow),
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Key kahan se laayein", style = MaterialTheme.typography.labelSmall, color = accent.accent)
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open AI Studio", tint = accent.accent, modifier = Modifier.size(13.dp))
                            }
                        }
                        AuraSecondaryButton("Clear Key", onClick = {
                            apiKeyDraft = ""
                            vm.clearApiKey()
                        })
                    }

                    // Connection Status Indicator
                    when (connectionState) {
                        ConnectionTestState.Idle -> Unit
                        ConnectionTestState.Testing -> {
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = accent.accent)
                                Text("Testing Gemini connection…", style = MaterialTheme.typography.bodySmall, color = accent.accent)
                            }
                        }
                        is ConnectionTestState.Connected -> {
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Connected", tint = StatusMint, modifier = Modifier.size(18.dp))
                                Text("Connected · ${connectionState.model}", style = MaterialTheme.typography.bodySmall, color = StatusMint)
                            }
                        }
                        is ConnectionTestState.Failed -> {
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Error, contentDescription = "Invalid key", tint = StatusRose, modifier = Modifier.size(18.dp))
                                Text("Invalid / Failed: ${connectionState.message}", style = MaterialTheme.typography.bodySmall, color = StatusRose)
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // B) Model Selector
                    Text("B) Model Selector", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    ExposedDropdownMenuBox(
                        expanded = modelMenuExpanded,
                        onExpandedChange = { modelMenuExpanded = it },
                    ) {
                        val selectedOpt = GeminiModelOption.findById(settings.selectedModel)
                        OutlinedTextField(
                            value = selectedOpt?.let { "${it.label} (${it.modelId})" } ?: settings.selectedModel,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelMenuExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors(accent.accent),
                        )
                        ExposedDropdownMenu(
                            expanded = modelMenuExpanded,
                            onDismissRequest = { modelMenuExpanded = false },
                            containerColor = ObsidianElevated,
                        ) {
                            GeminiModelOption.entries.forEach { opt ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("${opt.label} (${opt.modelId})", style = MaterialTheme.typography.titleSmall, color = if (opt.modelId == settings.selectedModel) accent.accent else TextPrimary)
                                            Text(opt.note, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        }
                                    },
                                    onClick = {
                                        vm.setGlobalModel(opt.modelId)
                                        modelMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Custom Model ID", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Apna exact Gemini model ID type karo", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Switch(
                            checked = settings.useCustomModel,
                            onCheckedChange = { vm.setCustomModel(it, customModelDraft) },
                            colors = SwitchDefaults.colors(checkedTrackColor = accent.accent, checkedThumbColor = Color(0xFF0A0A0B)),
                        )
                    }
                    if (settings.useCustomModel) {
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = customModelDraft,
                                onValueChange = {
                                    customModelDraft = it
                                    customModelError = null
                                },
                                placeholder = { Text("gemini-2.5-flash") },
                                singleLine = true,
                                isError = customModelError != null,
                                supportingText = customModelError?.let { err -> { Text(err, color = StatusRose) } },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors(accent.accent),
                            )
                            AuraPrimaryButton("Apply", onClick = {
                                val cleaned = customModelDraft.trim()
                                val valid = Regex("^[a-zA-Z0-9._-]+$").matches(cleaned)
                                if (cleaned.isEmpty() || !valid) {
                                    customModelError = "Valid model ID daalo (no spaces/symbols)."
                                } else {
                                    customModelError = null
                                    vm.setCustomModel(true, cleaned)
                                }
                            })
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // C) Advanced
                    Text("C) Advanced Parameters", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Temperature", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text(String.format(java.util.Locale.US, "%.2f", tempDraft), style = MaterialTheme.typography.labelMedium, color = accent.accent)
                    }
                    Slider(
                        value = tempDraft,
                        onValueChange = { tempDraft = it },
                        onValueChangeFinished = {
                            vm.setAdvancedParams(tempDraft, maxTokensDraft.toIntOrNull() ?: 2048, settings.structuredJsonMode)
                        },
                        valueRange = 0.2f..1.0f,
                        colors = SliderDefaults.colors(thumbColor = accent.accent, activeTrackColor = accent.accent),
                    )
                    OutlinedTextField(
                        value = maxTokensDraft,
                        onValueChange = {
                            maxTokensDraft = it.filter(Char::isDigit)
                            it.toIntOrNull()?.let { tokens -> vm.setAdvancedParams(tempDraft, tokens, settings.structuredJsonMode) }
                        },
                        label = { Text("Max Output Tokens (256–8192)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors(accent.accent),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Structured JSON mode", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Switch(
                            checked = settings.structuredJsonMode,
                            onCheckedChange = { vm.setAdvancedParams(tempDraft, maxTokensDraft.toIntOrNull() ?: 2048, it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = accent.accent, checkedThumbColor = Color(0xFF0A0A0B)),
                        )
                    }
                }
            }

            // Brand Identity + Accent Switcher
            item {
                AuraCard {
                    Text("Brand Name Switcher", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppBrand.entries.forEach { brand ->
                            val active = settings.brandName == brand.displayName
                            Surface(
                                onClick = { vm.setBrandName(brand.displayName) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) accent.accent else ObsidianElevated,
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                    Text(brand.displayName.split(" ").first(), style = MaterialTheme.typography.labelSmall, color = if (active) Color(0xFF0A0A0B) else TextSecondary, maxLines = 1)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Theme Accent", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AccentOption.entries.forEach { opt ->
                            val active = settings.accentId == opt.id
                            Surface(
                                onClick = { vm.setAccent(opt.id) },
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianElevated,
                                border = BorderStroke(if (active) 2.dp else 1.dp, if (active) opt.primary else ObsidianBorder),
                                modifier = Modifier.weight(1f),
                            ) {
                                Row(modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(opt.primary))
                                    Spacer(Modifier.width(6.dp))
                                    Text(opt.id.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }

            // Profile Edit
            item {
                AuraCard {
                    Text("Profile & Preferences", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = nameDraft, onValueChange = { nameDraft = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.weight(1.4f), colors = fieldColors(accent.accent))
                        OutlinedTextField(value = ageDraft, onValueChange = { ageDraft = it.filter(Char::isDigit) }, label = { Text("Age") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.8f), colors = fieldColors(accent.accent))
                        OutlinedTextField(value = weightDraft, onValueChange = { weightDraft = it.filter(Char::isDigit) }, label = { Text(settings.weightUnit) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.9f), colors = fieldColors(accent.accent))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        AuraSecondaryButton("Units: ${settings.weightUnit.uppercase()}", onClick = { vm.setWeightUnit(if (settings.weightUnit == "kg") "lbs" else "kg") })
                        AuraPrimaryButton("Save Profile", onClick = {
                            vm.updateProfile(nameDraft, ageDraft.toIntOrNull() ?: 22, settings.userGender, weightDraft.toFloatOrNull() ?: 70f)
                        })
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = accent.accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.settingsRemindersTitle, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                        Switch(
                            checked = settings.notificationsEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                                    if (granted) vm.setReminderEnabledAndTime(true, hourDraft, minuteDraft)
                                    else notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    vm.setReminderEnabledAndTime(enable, hourDraft, minuteDraft)
                                }
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = accent.accent, checkedThumbColor = TextOnAccent),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf(7 to 0, 8 to 0, 18 to 0, 20 to 30).forEach { (h, m) ->
                            val selected = hourDraft == h && minuteDraft == m
                            Surface(
                                onClick = {
                                    hourDraft = h
                                    minuteDraft = m
                                    if (settings.notificationsEnabled) {
                                        vm.setReminderEnabledAndTime(true, h, m)
                                    } else {
                                        vm.setReminderEnabledAndTime(false, h, m)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) accent.accent else ObsidianElevated,
                                border = BorderStroke(1.dp, if (selected) accent.accent else ObsidianBorder),
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                            ) {
                                Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        String.format(Locale.US, "%02d:%02d", h, m),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) TextOnAccent else TextSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // App Updates (GitHub Releases)
            item {
                AuraCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = accent.accent, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.settingsUpdatesTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        AuraPill("v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE})", StatusMint)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Reads the latest public GitHub Release, checks versionCode, and downloads aura-prime-<versionCode>.apk for in-place update.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = repoDraft,
                        onValueChange = {
                            repoDraft = it
                            vm.setGithubRepo(it)
                        },
                        label = { Text("GitHub repo (owner/repo)") },
                        placeholder = { Text("username/aura-prime") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("settings_github_repo_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors(accent.accent),
                    )
                    Spacer(Modifier.height(10.dp))
                    AuraPrimaryButton(
                        text = strings.settingsCheckUpdate,
                        icon = Icons.Default.SystemUpdate,
                        onClick = { vm.checkForUpdate(repoDraft) },
                        enabled = updateState !is UpdateCheckState.Checking && updateState !is UpdateCheckState.Downloading,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "check_update_button",
                    )
                    Spacer(Modifier.height(8.dp))
                    when (updateState) {
                        UpdateCheckState.Idle -> Unit
                        UpdateCheckState.Checking -> {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = accent.accent)
                                Text("Checking latest GitHub Release…", style = MaterialTheme.typography.bodySmall, color = accent.accent)
                            }
                        }
                        is UpdateCheckState.UpToDate -> {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Up to date", tint = StatusMint, modifier = Modifier.size(18.dp))
                                Text("Up to date · v${updateState.currentVersion} (code ${updateState.currentCode})", style = MaterialTheme.typography.bodySmall, color = StatusMint)
                            }
                        }
                        is UpdateCheckState.UpdateAvailable -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianElevated)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text("New release: ${updateState.latestVersionName} (code ${updateState.latestVersionCode})", style = MaterialTheme.typography.titleSmall, color = StatusMint)
                                Text("Asset: ${updateState.assetName}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                if (updateState.releaseNotes.isNotBlank()) {
                                    Text(updateState.releaseNotes, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                AuraPrimaryButton(
                                    text = "Download APK",
                                    icon = Icons.Default.Download,
                                    onClick = { vm.downloadUpdate(updateState) },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "download_update_button",
                                )
                            }
                        }
                        is UpdateCheckState.Downloading -> {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${strings.settingsDownloading} ${updateState.percent}%", style = MaterialTheme.typography.bodySmall, color = accent.accent)
                                LinearProgressIndicator(
                                    progress = { updateState.percent / 100f },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                                    color = accent.accent,
                                    trackColor = ObsidianBorder,
                                )
                            }
                        }
                        is UpdateCheckState.ReadyToInstall -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Ready: ${updateState.assetName}", style = MaterialTheme.typography.bodySmall, color = StatusMint)
                                AuraPrimaryButton(
                                    text = strings.settingsInstallUpdate,
                                    onClick = { vm.installUpdate(updateState.apkFile) },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "install_update_button",
                                )
                                Text("Note: In-place updates require the APK to be signed with the same key as the installed app.", style = MaterialTheme.typography.labelSmall, color = StatusAmber)
                            }
                        }
                        is UpdateCheckState.Error -> {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Error, contentDescription = "Update error", tint = StatusRose, modifier = Modifier.size(18.dp))
                                Text(updateState.message, style = MaterialTheme.typography.bodySmall, color = StatusRose)
                            }
                        }
                    }
                }
            }

            // Data Export + Reset + About
            item {
                AuraCard {
                    Text(strings.settingsDataBackupTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        AuraSecondaryButton(strings.settingsExportJson, icon = Icons.Default.Download, onClick = { vm.exportAllDataJson() }, modifier = Modifier.weight(1f))
                        AuraSecondaryButton(strings.settingsResetApp, icon = Icons.Default.DeleteForever, onClick = { showResetDialog = true }, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("${settings.brandName} v${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE}) · \"${AppBrand.fromName(settings.brandName).tagline}\"\nNo login, zero cloud lock-in. API key excluded from cloud backup.", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = ObsidianElevated,
            title = { Text("Reset Entire App?", style = MaterialTheme.typography.titleLarge, color = StatusRose) },
            text = { Text("Saare photos, chats, tasks, scores aur API key delete ho jayenge.", style = MaterialTheme.typography.bodySmall, color = TextSecondary) },
            confirmButton = {
                AuraPrimaryButton("Yes, Reset", onClick = {
                    vm.resetEntireApp()
                    showResetDialog = false
                    onBack()
                })
            },
            dismissButton = { AuraSecondaryButton("Cancel", onClick = { showResetDialog = false }) },
        )
    }
}

@Composable
private fun fieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accent,
    unfocusedBorderColor = ObsidianBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = accent,
    unfocusedLabelColor = TextMuted,
    focusedContainerColor = ObsidianElevated,
    unfocusedContainerColor = ObsidianElevated,
)
