package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.BodySubTab
import com.example.data.model.FaceSubTab
import com.example.data.model.MainTab
import com.example.ui.AuraViewModel
import com.example.ui.components.AskAiBottomSheet
import com.example.ui.screens.BodyScreen
import com.example.ui.screens.FaceScreen
import com.example.ui.screens.GroomScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingFlow
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AccentOption
import com.example.ui.theme.AuraPrimeTheme
import com.example.ui.theme.LocalAuraAccent
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    private val viewModel: AuraViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val appStrings = remember(settings.appLanguage) { AppStrings.forLanguage(settings.language) }
            AuraPrimeTheme(accentOption = AccentOption.fromId(settings.accentId)) {
                CompositionLocalProvider(LocalAppStrings provides appStrings) {
                    AuraPrimeRoot(vm = viewModel)
                }
            }
        }
    }
}

@Composable
private fun AuraPrimeRoot(vm: AuraViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val visiblePhotos by vm.visiblePhotos.collectAsStateWithLifecycle()
    val analyses by vm.allAnalyses.collectAsStateWithLifecycle()
    val todayTasks by vm.todayTasks.collectAsStateWithLifecycle()
    val recentTasks by vm.recentTasks.collectAsStateWithLifecycle()
    val metrics by vm.allMetrics.collectAsStateWithLifecycle()
    val workoutLogs by vm.workoutLogs.collectAsStateWithLifecycle()
    val planExercises by vm.planExercises.collectAsStateWithLifecycle()
    val conditionScores by vm.conditionScores.collectAsStateWithLifecycle()
    val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
    val customHacks by vm.customHacks.collectAsStateWithLifecycle()
    val moduleStates by vm.moduleStates.collectAsStateWithLifecycle()
    val connectionState by vm.connectionState.collectAsStateWithLifecycle()
    val updateState by vm.updateState.collectAsStateWithLifecycle()
    val askAiState by vm.askAiState.collectAsStateWithLifecycle()
    val storageBytes by vm.storageBytes.collectAsStateWithLifecycle()
    val toastMsg by vm.toastMessage.collectAsStateWithLifecycle()

    val askAiMessages by remember(askAiState.module) {
        vm.observeChat(askAiState.module.key)
    }.collectAsState(initial = emptyList())
    val askAiPhotos by remember(askAiState.module) {
        vm.observeChatPhotos(askAiState.module.key)
    }.collectAsState(initial = emptyList())
    val askAiSummary by remember(askAiState.module) {
        vm.observeChatSummary(askAiState.module.key)
    }.collectAsState(initial = "")
    val aboutMeMemory by vm.aboutMeMemory.collectAsStateWithLifecycle()
    val chatPhotoBytes by vm.decryptedChatPhotoBytes.collectAsStateWithLifecycle()

    var showSplash by remember { mutableStateOf(true) }
    var showSettings by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var faceSubTab by remember { mutableIntStateOf(0) }
    var groomSubTab by remember { mutableIntStateOf(0) }
    var bodySubTab by remember { mutableIntStateOf(0) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMsg) {
        val m = toastMsg
        if (!m.isNullOrBlank()) {
            snackbarHostState.showSnackbar(m)
            vm.clearMessage()
        }
    }

    if (showSplash) {
        SplashScreen(brandName = settings.brandName, onFinished = { showSplash = false })
        return
    }

    if (!settings.onboardingCompleted) {
        OnboardingFlow(
            settings = settings,
            createCameraUri = { vm.createCameraCaptureUri().first },
            onSaveStep1And2 = vm::saveOnboardingStep1And2,
            onSavePhoto = vm::saveOnboardingPhoto,
            onFinish = vm::finishOnboarding,
        )
        return
    }

    val accent = LocalAuraAccent.current
    val strings = LocalAppStrings.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase),
        containerColor = ObsidianBase,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ObsidianElevated,
                    contentColor = TextPrimary,
                    shape = RoundedCornerShape(14.dp),
                )
            }
        },
        topBar = {
            if (!showSettings) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianBase)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = R.drawable.ic_aura_logo,
                            contentDescription = "App Logo",
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, accent.borderGlow, RoundedCornerShape(8.dp)),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = settings.brandName,
                                style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold),
                                color = accent.accent,
                            )
                            Text(
                                text = if (!vm.isOnline()) "OFFLINE · CACHED" else settings.activeGlobalModel.removePrefix("gemini-").uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!vm.isOnline()) Color(0xFFFBBF24) else TextMuted,
                            )
                        }
                    }
                    Surface(
                        onClick = { showSettings = true },
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.testTag("top_settings_button"),
                    ) {
                        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = accent.accent, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (!showSettings) {
                NavigationBar(
                    containerColor = ObsidianCard,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars,
                    modifier = Modifier.border(BorderStroke(1.dp, ObsidianBorder)),
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        val icon = when (tab) {
                            MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                            MainTab.FACE -> if (selected) Icons.Filled.Face else Icons.Outlined.Face
                            MainTab.GROOM -> if (selected) Icons.Filled.ContentCut else Icons.Outlined.ContentCut
                            MainTab.BODY -> if (selected) Icons.Filled.FitnessCenter else Icons.Outlined.FitnessCenter
                            MainTab.PROGRESS -> if (selected) Icons.Filled.ShowChart else Icons.Outlined.ShowChart
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = { Icon(icon, contentDescription = strings.tabLabel(tab), modifier = Modifier.size(22.dp)) },
                            label = {
                                Text(
                                    strings.tabLabel(tab),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = accent.accent,
                                selectedTextColor = accent.accent,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextMuted,
                                indicatorColor = accent.accentDim,
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.route}"),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (showSettings) {
                SettingsScreen(
                    settings = settings,
                    connectionState = connectionState,
                    updateState = updateState,
                    vm = vm,
                    onBack = { showSettings = false },
                )
            } else {
                when (currentTab) {
                    MainTab.HOME -> HomeScreen(
                        settings = settings,
                        tasks = todayTasks,
                        recentTasks = recentTasks,
                        tasksModuleState = moduleStates["tasks"] ?: com.example.ui.ModuleUiState(),
                        vm = vm,
                        onOpenSettings = { showSettings = true },
                        onJumpInstantFixes = {
                            bodySubTab = BodySubTab.INSTANT.ordinal
                            currentTab = MainTab.BODY
                        },
                        onJumpDebloat = {
                            faceSubTab = FaceSubTab.DEBLOAT.ordinal
                            currentTab = MainTab.FACE
                        },
                        onJumpTier = {
                            faceSubTab = FaceSubTab.TIER.ordinal
                            currentTab = MainTab.FACE
                        },
                    )
                    MainTab.FACE -> FaceScreen(
                        settings = settings,
                        analyses = analyses,
                        moduleStates = moduleStates,
                        conditionScores = conditionScores,
                        photos = visiblePhotos,
                        selectedSubTab = faceSubTab,
                        onSelectSubTab = { faceSubTab = it },
                        vm = vm,
                        onOpenSettings = { showSettings = true },
                    )
                    MainTab.GROOM -> GroomScreen(
                        settings = settings,
                        analyses = analyses,
                        moduleStates = moduleStates,
                        photos = visiblePhotos,
                        selectedSubTab = groomSubTab,
                        onSelectSubTab = { groomSubTab = it },
                        vm = vm,
                        onOpenSettings = { showSettings = true },
                    )
                    MainTab.BODY -> BodyScreen(
                        settings = settings,
                        analyses = analyses,
                        moduleStates = moduleStates,
                        workoutLogs = workoutLogs,
                        planExercises = planExercises,
                        bookmarks = bookmarks,
                        customHacks = customHacks,
                        selectedSubTab = bodySubTab,
                        onSelectSubTab = { bodySubTab = it },
                        vm = vm,
                        onOpenSettings = { showSettings = true },
                    )
                    MainTab.PROGRESS -> ProgressScreen(
                        photos = visiblePhotos,
                        metrics = metrics,
                        conditionScores = conditionScores,
                        storageBytes = storageBytes,
                        vm = vm,
                    )
                }
            }
        }
    }

    AskAiBottomSheet(
        state = askAiState,
        messages = askAiMessages,
        chatPhotos = askAiPhotos,
        photoBytesCache = chatPhotoBytes,
        aboutMe = aboutMeMemory,
        runningSummary = askAiSummary,
        activeModel = settings.effectiveModelFor(askAiState.module.key),
        hasApiKey = settings.hasApiKey,
        createCameraUri = { vm.createChatCameraUri().first },
        onLoadPhotoBytes = { id, path -> vm.loadChatPhotoBytes(id, path) },
        onSelectPendingPhoto = { vm.setAskAiPendingPhoto(it) },
        onSelectReferencedPhoto = { vm.setAskAiReferencedPhoto(it) },
        onDismissPhotoNotice = { vm.dismissPhotoNotice() },
        onSaveAboutMe = { vm.saveAboutMeMemory(it) },
        onDeleteAboutMe = { vm.deleteAboutMeMemory() },
        onDeleteSinglePhoto = { vm.deleteSingleChatPhoto(it) },
        onDismiss = { vm.closeAskAi() },
        onSend = { vm.sendAskAiMessage(it) },
        onAddToTasks = { reply -> vm.addReplyToDailyTasks(askAiState.module.title, reply) },
        onClearChat = { vm.clearModuleChat(askAiState.module.key) },
        onDeleteAllMemory = { vm.deleteAllChatMemory() },
        onOpenSettings = { showSettings = true },
    )
}
