package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppDestination
import com.example.ui.LutinViewModel
import com.example.ui.components.LutinBottomBar
import com.example.ui.components.LutinNavRail
import com.example.ui.components.SnowfallOverlay
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VillageScreen
import com.example.ui.screens.VoiceScreen
import com.example.ui.theme.LutinConnectTheme
import com.example.ui.theme.MidnightPine
import com.example.ui.theme.PineSurface

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            LutinConnectTheme {
                LutinConnectApp(
                    onApplyFullscreen = { fullscreen ->
                        applyImmersiveMode(fullscreen)
                    }
                )
            }
        }
    }

    private fun applyImmersiveMode(enabled: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (enabled) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}

@Composable
private fun LutinConnectApp(
    onApplyFullscreen: (Boolean) -> Unit,
    vm: LutinViewModel = viewModel()
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val destination by vm.currentDestination.collectAsStateWithLifecycle()
    val conversations by vm.conversations.collectAsStateWithLifecycle()
    val messages by vm.currentMessages.collectAsStateWithLifecycle()
    val connectionStatus by vm.connectionStatus.collectAsStateWithLifecycle()
    val isGenerating by vm.isGenerating.collectAsStateWithLifecycle()
    val isListening by vm.isListening.collectAsStateWithLifecycle()
    val isSpeaking by vm.isSpeaking.collectAsStateWithLifecycle()
    val partialTranscript by vm.partialTranscript.collectAsStateWithLifecycle()
    val audioLevel by vm.audioLevel.collectAsStateWithLifecycle()
    val voiceError by vm.voiceError.collectAsStateWithLifecycle()
    val welcomeIndex by vm.welcomeIndex.collectAsStateWithLifecycle()
    val availableVoices by vm.availableFrenchVoices.collectAsStateWithLifecycle()
    val isTesting by vm.isTestingConnection.collectAsStateWithLifecycle()
    val lastTestResult by vm.lastTestResult.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(settings.fullscreenEnabled) {
        onApplyFullscreen(settings.fullscreenEnabled)
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.consumeSnackbar()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MidnightPine, PineSurface, MidnightPine)
                )
            )
    ) {
        // Neige animée douce en toile de fond
        SnowfallOverlay(
            enabled = settings.snowEnabled,
            flakeCount = 34
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 680.dp

            if (isWideScreen) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    LutinNavRail(
                        currentDestination = destination,
                        onSelect = { vm.navigateTo(it, clearStack = it == AppDestination.HOME) }
                    )
                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = Color.Transparent,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets(0, 0, 0, 0)
                    ) { innerPadding ->
                        ScreenHost(
                            destination = destination,
                            vm = vm,
                            settings = settings,
                            conversations = conversations,
                            messages = messages,
                            connectionStatus = connectionStatus,
                            isGenerating = isGenerating,
                            isListening = isListening,
                            isSpeaking = isSpeaking,
                            partialTranscript = partialTranscript,
                            audioLevel = audioLevel,
                            voiceError = voiceError,
                            welcomeIndex = welcomeIndex,
                            availableVoices = availableVoices,
                            isTesting = isTesting,
                            lastTestResult = lastTestResult,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            } else {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        LutinBottomBar(
                            currentDestination = destination,
                            onSelect = { vm.navigateTo(it, clearStack = it == AppDestination.HOME) }
                        )
                    }
                ) { innerPadding ->
                    ScreenHost(
                        destination = destination,
                        vm = vm,
                        settings = settings,
                        conversations = conversations,
                        messages = messages,
                        connectionStatus = connectionStatus,
                        isGenerating = isGenerating,
                        isListening = isListening,
                        isSpeaking = isSpeaking,
                        partialTranscript = partialTranscript,
                        audioLevel = audioLevel,
                        voiceError = voiceError,
                        welcomeIndex = welcomeIndex,
                        availableVoices = availableVoices,
                        isTesting = isTesting,
                        lastTestResult = lastTestResult,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun ScreenHost(
    destination: AppDestination,
    vm: LutinViewModel,
    settings: com.example.data.ai.AppSettings,
    conversations: List<com.example.data.local.ConversationEntity>,
    messages: List<com.example.data.local.MessageEntity>,
    connectionStatus: com.example.data.ai.ConnectionStatus,
    isGenerating: Boolean,
    isListening: Boolean,
    isSpeaking: Boolean,
    partialTranscript: String,
    audioLevel: Float,
    voiceError: String?,
    welcomeIndex: Int,
    availableVoices: List<com.example.voice.FrenchVoiceOption>,
    isTesting: Boolean,
    lastTestResult: com.example.data.ai.TestConnectionResult?,
    modifier: Modifier = Modifier
) {
    Crossfade(
        targetState = destination,
        animationSpec = tween(durationMillis = 220),
        label = "screen_crossfade",
        modifier = modifier
    ) { target ->
        when (target) {
            AppDestination.HOME -> HomeScreen(
                settings = settings,
                connectionStatus = connectionStatus,
                conversations = conversations,
                welcomeIndex = welcomeIndex,
                onCycleWelcome = vm::cycleWelcomeMessage,
                onTalkClick = { vm.navigateTo(AppDestination.VOICE) },
                onWriteClick = { vm.navigateTo(AppDestination.CHAT) },
                onQuickPrompt = { prompt -> vm.sendQuickPrompt(prompt) },
                onOpenConversation = vm::openConversation,
                onDeleteConversation = vm::deleteConversation,
                onOpenVillage = { vm.navigateTo(AppDestination.VILLAGE) },
                onOpenSettings = { vm.navigateTo(AppDestination.SETTINGS) },
                onToggleFullscreen = vm::toggleFullscreen
            )

            AppDestination.CHAT -> ChatScreen(
                settings = settings,
                messages = messages,
                isGenerating = isGenerating,
                isListening = isListening,
                isSpeaking = isSpeaking,
                partialTranscript = partialTranscript,
                voiceError = voiceError,
                onBack = { vm.navigateBack() },
                onSendMessage = { text -> vm.sendMessage(text) },
                onStopGeneration = vm::stopGeneration,
                onNewChat = { vm.startNewConversation(openChat = true) },
                onToggleMute = vm::toggleTtsMute,
                onToggleMic = vm::toggleListening,
                onSpeakMessage = vm::speakMessage,
                onClearVoiceError = vm::clearVoiceError,
                onOpenSettings = { vm.navigateTo(AppDestination.SETTINGS) }
            )

            AppDestination.VOICE -> VoiceScreen(
                settings = settings,
                lastLumiMessage = messages.lastOrNull { it.isFromLumi },
                isListening = isListening,
                isSpeaking = isSpeaking,
                isGenerating = isGenerating,
                partialTranscript = partialTranscript,
                audioLevel = audioLevel,
                voiceError = voiceError,
                onBack = { vm.navigateBack() },
                onToggleMic = vm::toggleListening,
                onToggleMute = vm::toggleTtsMute,
                onReplayLast = vm::replayLastVoiceReply,
                onSwitchToChat = { vm.navigateTo(AppDestination.CHAT) },
                onClearVoiceError = vm::clearVoiceError
            )

            AppDestination.VILLAGE -> VillageScreen(
                settings = settings,
                onBack = { vm.navigateBack() },
                onToggleMission = vm::toggleMission,
                onToggleElfWord = vm::toggleElfWord,
                onSpeakWord = vm::speakMessage,
                onAskLumiAbout = { prompt -> vm.sendQuickPrompt(prompt) }
            )

            AppDestination.SETTINGS -> SettingsScreen(
                settings = settings,
                availableFrenchVoices = availableVoices,
                isTestingConnection = isTesting,
                lastTestResult = lastTestResult,
                conversationCount = conversations.size,
                onBack = { vm.navigateBack() },
                onSelectEngineMode = vm::setEngineMode,
                onSaveOllama = vm::saveOllamaConfig,
                onTestOllama = vm::testOllamaConnection,
                onSaveApi = vm::saveApiConfig,
                onTestApi = vm::testApiConnection,
                onClearApiKey = vm::clearApiKey,
                onSaveVisitorName = vm::setVisitorName,
                onSetTtsEnabled = vm::setTtsEnabled,
                onSelectVoice = vm::setTtsVoice,
                onSetVolume = vm::setTtsVolume,
                onTestVoice = vm::testSelectedVoice,
                onSetSnowEnabled = vm::setSnowEnabled,
                onToggleFullscreen = vm::toggleFullscreen,
                onClearAllConversations = vm::clearAllConversations
            )
        }
    }
}
