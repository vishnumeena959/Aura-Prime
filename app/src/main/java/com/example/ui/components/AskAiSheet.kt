package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DecryptedChatPhoto
import com.example.ui.AskAiSheetState
import com.example.ui.theme.LocalAuraAccent
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusMint
import com.example.ui.theme.StatusRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AskAiBottomSheet(
    state: AskAiSheetState,
    messages: List<ChatMessageEntity>,
    chatPhotos: List<DecryptedChatPhoto>,
    photoBytesCache: Map<String, ByteArray>,
    aboutMe: String,
    runningSummary: String,
    activeModel: String,
    hasApiKey: Boolean,
    createCameraUri: () -> Uri,
    onLoadPhotoBytes: (photoId: String, encryptedPath: String) -> Unit,
    onSelectPendingPhoto: (Uri?) -> Unit,
    onSelectReferencedPhoto: (String?) -> Unit,
    onDismissPhotoNotice: () -> Unit,
    onSaveAboutMe: (String) -> Unit,
    onDeleteAboutMe: () -> Unit,
    onDeleteSinglePhoto: (String) -> Unit,
    onDismiss: () -> Unit,
    onSend: (String) -> Unit,
    onAddToTasks: (String) -> Unit,
    onClearChat: () -> Unit,
    onDeleteAllMemory: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    if (!state.isOpen) return
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = LocalAuraAccent.current
    var input by remember(state.module, state.quickQuestion) { mutableStateOf(state.quickQuestion) }
    val listState = rememberLazyListState()
    val dateFmt = remember { SimpleDateFormat("dd MMM", Locale.US) }

    var showPhotoMenu by remember { mutableStateOf(false) }
    var showDeleteMenu by remember { mutableStateOf(false) }
    var showDeleteAllConfirm by remember { mutableStateOf(false) }
    var showAboutMeDialog by remember { mutableStateOf(false) }
    var previewPhoto by remember { mutableStateOf<DecryptedChatPhoto?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onSelectPendingPhoto(uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingCameraUri?.let { onSelectPendingPhoto(it) }
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createCameraUri()
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        }
    }

    val photoMap = remember(chatPhotos) { chatPhotos.associateBy { it.id } }
    val referencedPhoto = state.referencedPhotoId?.let { photoMap[it] }

    LaunchedEffect(chatPhotos) {
        chatPhotos.forEach { p ->
            if (p.fileAvailable && !photoBytesCache.containsKey(p.id)) {
                onLoadPhotoBytes(p.id, p.encryptedFilePath)
            }
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    // About Me memory dialog (view, edit, delete)
    if (showAboutMeDialog) {
        var aboutDraft by remember(aboutMe) { mutableStateOf(aboutMe) }
        AlertDialog(
            onDismissRequest = { showAboutMeDialog = false },
            containerColor = ObsidianCard,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = accent.accent)
                    Text("About Me Memory", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Short note shared across chats (stored locally & encrypted). Gemini only uses what you save here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    OutlinedTextField(
                        value = aboutDraft,
                        onValueChange = { if (it.length <= 600) aboutDraft = it },
                        placeholder = { Text("e.g., Sensitive skin, oily T-zone, prefer budget routines...", color = TextMuted, style = MaterialTheme.typography.bodySmall) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 100.dp)
                            .testTag("ask_ai_about_me_input"),
                        maxLines = 5,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent.accent,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = ObsidianElevated,
                            unfocusedContainerColor = ObsidianElevated,
                        ),
                    )
                    Text("${aboutDraft.length}/600", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveAboutMe(aboutDraft)
                        showAboutMeDialog = false
                    },
                    modifier = Modifier.testTag("ask_ai_about_me_save"),
                ) {
                    Text("Save", color = accent.accent)
                }
            },
            dismissButton = {
                Row {
                    if (aboutMe.isNotBlank()) {
                        TextButton(
                            onClick = {
                                onDeleteAboutMe()
                                showAboutMeDialog = false
                            },
                            modifier = Modifier.testTag("ask_ai_about_me_delete"),
                        ) {
                            Text("Delete", color = StatusRose)
                        }
                    }
                    TextButton(onClick = { showAboutMeDialog = false }) {
                        Text("Close", color = TextSecondary)
                    }
                }
            },
        )
    }

    // Confirm Delete ALL Memory dialog
    if (showDeleteAllConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteAllConfirm = false },
            containerColor = ObsidianCard,
            title = {
                Text("Delete All Chat Memory?", style = MaterialTheme.typography.titleMedium, color = StatusRose)
            },
            text = {
                Text(
                    "This deletes every chat's messages, running summaries, your About me note, and all encrypted chat photos from this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteAllMemory()
                        showDeleteAllConfirm = false
                    },
                    modifier = Modifier.testTag("ask_ai_confirm_delete_all"),
                ) {
                    Text("Delete All", color = StatusRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    // Single saved photo preview & delete dialog
    previewPhoto?.let { photo ->
        val bytes = photoBytesCache[photo.id]
        AlertDialog(
            onDismissRequest = { previewPhoto = null },
            containerColor = ObsidianCard,
            title = {
                Text("${photo.label} · ${dateFmt.format(Date(photo.timestampMs))}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (bytes != null) {
                        AsyncImage(
                            model = bytes,
                            contentDescription = photo.label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianElevated),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.BrokenImage, contentDescription = null, tint = StatusRose)
                                Text("Photo file is unavailable on this device.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                        }
                    }
                    Text(photo.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("Stored locally & encrypted (AES-256-GCM).", style = MaterialTheme.typography.labelSmall, color = StatusMint)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSelectReferencedPhoto(photo.id)
                        previewPhoto = null
                    },
                    enabled = photo.fileAvailable,
                ) {
                    Icon(Icons.Default.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (photo.fileAvailable) accent.accent else TextMuted)
                    Spacer(Modifier.width(4.dp))
                    Text("Compare / Ask", color = if (photo.fileAvailable) accent.accent else TextMuted)
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            onDeleteSinglePhoto(photo.id)
                            previewPhoto = null
                        },
                        modifier = Modifier.testTag("ask_ai_delete_single_photo"),
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = StatusRose)
                        Spacer(Modifier.width(4.dp))
                        Text("Delete Photo", color = StatusRose)
                    }
                    TextButton(onClick = { previewPhoto = null }) {
                        Text("Close", color = TextSecondary)
                    }
                }
            },
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianCard,
        scrimColor = Color.Black.copy(alpha = 0.72f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 420.dp, max = 680.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 18.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent.accentDim),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = accent.accent, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Ask AI · ${state.module.title}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Lock, contentDescription = "Encrypted", tint = StatusMint, modifier = Modifier.size(11.dp))
                        Text(
                            activeModel.removePrefix("gemini-") + " · Encrypted",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusMint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(
                    onClick = { showAboutMeDialog = true },
                    modifier = Modifier.testTag("ask_ai_about_me_button"),
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "About me memory",
                        tint = if (aboutMe.isNotBlank()) accent.accent else TextMuted,
                    )
                }
                Box {
                    IconButton(
                        onClick = { showDeleteMenu = true },
                        modifier = Modifier.testTag("ask_ai_delete_menu_button"),
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Delete chat or memory", tint = TextMuted)
                    }
                    DropdownMenu(
                        expanded = showDeleteMenu,
                        onDismissRequest = { showDeleteMenu = false },
                        containerColor = ObsidianElevated,
                    ) {
                        DropdownMenuItem(
                            text = { Text("Clear this chat", color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = StatusAmber) },
                            onClick = {
                                showDeleteMenu = false
                                onClearChat()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Delete ALL memory", color = StatusRose) },
                            leadingIcon = { Icon(Icons.Default.DeleteForever, contentDescription = null, tint = StatusRose) },
                            onClick = {
                                showDeleteMenu = false
                                showDeleteAllConfirm = true
                            },
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            Spacer(Modifier.height(6.dp))

            // One-time notice that sent photos go to Gemini
            if (state.showPhotoNotice) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusAmber.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, StatusAmber.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = StatusAmber, modifier = Modifier.size(18.dp))
                        Text(
                            "Photos you send in chat go to Google Gemini using your API key, and are saved locally in encrypted storage.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = onDismissPhotoNotice,
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Text("Got it", color = StatusAmber, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            if (!hasApiKey) {
                ApiKeyMissingBanner(onOpenSettings = {
                    onDismiss()
                    onOpenSettings()
                })
                Spacer(Modifier.height(8.dp))
            }

            // Saved encrypted photos strip for THIS chat
            if (chatPhotos.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    chatPhotos.forEach { photo ->
                        val bytes = photoBytesCache[photo.id]
                        val isRef = state.referencedPhotoId == photo.id
                        Surface(
                            onClick = { previewPhoto = photo },
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, if (isRef) accent.accent else ObsidianBorder),
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Row(
                                modifier = Modifier.padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (bytes != null) {
                                    AsyncImage(
                                        model = bytes,
                                        contentDescription = photo.label,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop,
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ObsidianCard),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            if (photo.fileAvailable) Icons.Default.Photo else Icons.Default.BrokenImage,
                                            contentDescription = photo.label,
                                            tint = if (photo.fileAvailable) TextMuted else StatusRose,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                                Column {
                                    Text(photo.label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (isRef) accent.accent else TextPrimary)
                                    Text(dateFmt.format(Date(photo.timestampMs)), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                            }
                        }
                    }
                }
            }

            // Suggestions strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.module.suggestions.forEach { suggestion ->
                    Surface(
                        onClick = { if (hasApiKey && !state.isSending) onSend(suggestion) else input = suggestion },
                        shape = RoundedCornerShape(50),
                        color = ObsidianElevated,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Text(
                            text = suggestion,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Messages list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (runningSummary.isNotBlank()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianElevated)
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = accent.accent, modifier = Modifier.size(12.dp))
                            Text(
                                "Running summary saved: ${runningSummary.take(90)}${if (runningSummary.length > 90) "…" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (messages.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 26.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "This chat keeps its own encrypted history and photos. Ask anything or attach a photo to start.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted,
                            )
                        }
                    }
                }
                items(messages, key = { it.id }) { msg ->
                    val isUser = msg.role == "user"
                    val attachedPhoto = msg.photoId?.let { photoMap[it] }
                    val attachedBytes = msg.photoId?.let { photoBytesCache[it] }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
                    ) {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isUser) accent.accent else ObsidianElevated)
                                .border(
                                    1.dp,
                                    if (isUser) Color.Transparent else accent.borderGlow.copy(alpha = 0.25f),
                                    RoundedCornerShape(16.dp),
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .fillMaxWidth(0.86f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (msg.photoId != null) {
                                if (attachedBytes != null && attachedPhoto != null) {
                                    AsyncImage(
                                        model = attachedBytes,
                                        contentDescription = attachedPhoto.label,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { previewPhoto = attachedPhoto },
                                        contentScale = ContentScale.Crop,
                                    )
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            Icons.Default.BrokenImage,
                                            contentDescription = "Photo unavailable",
                                            tint = if (isUser) TextOnAccent else StatusRose,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            "Photo unavailable or deleted.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isUser) TextOnAccent else TextMuted,
                                        )
                                    }
                                }
                            }
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isUser) TextOnAccent else TextPrimary,
                            )
                        }
                        if (!isUser) {
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                onClick = { onAddToTasks(msg.text) },
                                shape = RoundedCornerShape(50),
                                color = StatusMint.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, StatusMint.copy(alpha = 0.35f)),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Default.AddTask, contentDescription = "Plan me add karo", tint = StatusMint, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Plan me add karo", style = MaterialTheme.typography.labelSmall, color = StatusMint)
                                }
                            }
                        }
                    }
                }
                if (state.isSending) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 6.dp),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = accent.accent)
                            Text("Soch raha hoon bhai…", style = MaterialTheme.typography.bodySmall, color = accent.accent)
                        }
                    }
                }
                if (!state.error.isNullOrBlank()) {
                    item {
                        Text(state.error, style = MaterialTheme.typography.bodySmall, color = StatusRose, modifier = Modifier.padding(6.dp))
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Referenced older photo chip
            if (referencedPhoto != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.accentDim,
                    border = BorderStroke(1.dp, accent.accent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Default.CompareArrows, contentDescription = null, tint = accent.accent, modifier = Modifier.size(16.dp))
                        Text(
                            "Will resend ${referencedPhoto.label} for comparison/reference",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { onSelectReferencedPhoto(null) }) {
                            Icon(Icons.Default.Close, contentDescription = "Remove reference", tint = TextSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Pending photo preview above composer
            state.pendingPhotoUri?.let { pendingUri ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, accent.borderGlow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AsyncImage(
                            model = pendingUri,
                            contentDescription = "Selected photo preview",
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Photo ready to send", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                            Text("Sent to Gemini & saved locally encrypted", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        IconButton(
                            onClick = { onSelectPendingPhoto(null) },
                            modifier = Modifier.testTag("ask_ai_pending_photo_remove"),
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Remove selected photo", tint = StatusRose)
                        }
                    }
                }
            }

            // Composer
            val canSend = hasApiKey && !state.isSending && (input.isNotBlank() || state.pendingPhotoUri != null)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box {
                    Surface(
                        onClick = { showPhotoMenu = true },
                        shape = CircleShape,
                        color = ObsidianElevated,
                        border = BorderStroke(1.dp, if (state.pendingPhotoUri != null) accent.accent else ObsidianBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ask_ai_photo_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.AddAPhoto,
                                contentDescription = "Attach photo",
                                tint = if (state.pendingPhotoUri != null) accent.accent else TextSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showPhotoMenu,
                        onDismissRequest = { showPhotoMenu = false },
                        containerColor = ObsidianElevated,
                    ) {
                        DropdownMenuItem(
                            text = { Text("Camera", color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Default.CameraAlt, contentDescription = null, tint = accent.accent) },
                            onClick = {
                                showPhotoMenu = false
                                val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    val uri = createCameraUri()
                                    pendingCameraUri = uri
                                    cameraLauncher.launch(uri)
                                } else {
                                    cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Gallery", color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = StatusMint) },
                            onClick = {
                                showPhotoMenu = false
                                galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        )
                    }
                }

                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask anything or compare photos…", color = TextMuted, style = MaterialTheme.typography.bodySmall) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ask_ai_input"),
                    shape = RoundedCornerShape(16.dp),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent.accent,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = ObsidianElevated,
                        unfocusedContainerColor = ObsidianElevated,
                    ),
                )
                Surface(
                    onClick = {
                        if (canSend) {
                            val toSend = input
                            input = ""
                            onSend(toSend)
                        }
                    },
                    shape = CircleShape,
                    color = if (canSend) accent.accent else ObsidianElevated,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ask_ai_send_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = if (canSend) TextOnAccent else TextMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
