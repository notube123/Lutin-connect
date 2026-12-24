package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiEngineMode
import com.example.data.ai.ApiProviderPreset
import com.example.data.ai.AppSettings
import com.example.data.ai.ConnectionStatus
import com.example.data.ai.TestConnectionResult
import com.example.data.local.ConversationEntity
import com.example.data.local.LutinDatabase
import com.example.data.local.MessageEntity
import com.example.data.local.SecureKeyStore
import com.example.data.local.SettingsRepository
import com.example.data.lore.LumiUniverseData
import com.example.data.repository.ChatRepository
import com.example.voice.FrenchVoiceOption
import com.example.voice.LumiVoiceManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppDestination(val route: String) {
    HOME("home"),
    CHAT("chat"),
    VOICE("voice"),
    VILLAGE("village"),
    SETTINGS("settings")
}

class LutinViewModel(application: Application) : AndroidViewModel(application) {
    private val secureKeyStore = SecureKeyStore(application)
    private val settingsRepository = SettingsRepository(application, secureKeyStore)
    private val database = LutinDatabase.getInstance(application)
    private val chatRepository = ChatRepository(database.chatDao(), settingsRepository)

    val voiceManager = LumiVoiceManager(application) { transcript ->
        handleVoiceTranscript(transcript)
    }

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = AppSettings()
        )

    val conversations: StateFlow<List<ConversationEntity>> = chatRepository.conversations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _currentConversationId = MutableStateFlow<Long?>(null)
    val currentConversationId: StateFlow<Long?> = _currentConversationId.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val currentMessages: StateFlow<List<MessageEntity>> = _currentConversationId
        .flatMapLatest { convId ->
            if (convId == null) flowOf(emptyList()) else chatRepository.observeMessages(convId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _currentDestination = MutableStateFlow(AppDestination.HOME)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _backStack = mutableListOf<AppDestination>()

    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.DemoActive())
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _welcomeIndex = MutableStateFlow(0)
    val welcomeIndex: StateFlow<Int> = _welcomeIndex.asStateFlow()

    private val _lastTestResult = MutableStateFlow<TestConnectionResult?>(null)
    val lastTestResult: StateFlow<TestConnectionResult?> = _lastTestResult.asStateFlow()

    private val _isTestingConnection = MutableStateFlow(false)
    val isTestingConnection: StateFlow<Boolean> = _isTestingConnection.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val isListening: StateFlow<Boolean> = voiceManager.isListening
    val isSpeaking: StateFlow<Boolean> = voiceManager.isSpeaking
    val partialTranscript: StateFlow<String> = voiceManager.partialTranscript
    val audioLevel: StateFlow<Float> = voiceManager.audioLevel
    val voiceError: StateFlow<String?> = voiceManager.voiceError
    val availableFrenchVoices: StateFlow<List<FrenchVoiceOption>> = voiceManager.availableFrenchVoices

    private var generationJob: Job? = null
    private var lastVoiceReply: String = ""

    init {
        viewModelScope.launch {
            settings.collect { current ->
                voiceManager.updateTtsSettings(
                    enabled = current.ttsEnabled,
                    voiceName = current.ttsVoiceName,
                    volume = current.ttsVolume
                )
                refreshConnectionStatus(current, performNetworkProbe = false)
            }
        }
        viewModelScope.launch {
            conversations.collect { list ->
                if (_currentConversationId.value == null && list.isNotEmpty()) {
                    _currentConversationId.value = list.first().id
                }
            }
        }
    }

    fun navigateTo(destination: AppDestination, clearStack: Boolean = false) {
        if (destination == _currentDestination.value) return
        if (clearStack) {
            _backStack.clear()
        } else {
            _backStack.add(_currentDestination.value)
        }
        _currentDestination.value = destination
    }

    fun navigateBack(): Boolean {
        if (_backStack.isNotEmpty()) {
            val prev = _backStack.removeAt(_backStack.lastIndex)
            _currentDestination.value = prev
            return true
        }
        if (_currentDestination.value != AppDestination.HOME) {
            _currentDestination.value = AppDestination.HOME
            return true
        }
        return false
    }

    fun cycleWelcomeMessage() {
        val count = LumiUniverseData.getWelcomeMessages(settings.value.visitorName).size
        _welcomeIndex.value = (_welcomeIndex.value + 1) % count
    }

    fun openConversation(conversationId: Long) {
        _currentConversationId.value = conversationId
        navigateTo(AppDestination.CHAT)
    }

    fun startNewConversation(openChat: Boolean = true) {
        generationJob?.cancel()
        _isGenerating.value = false
        voiceManager.stopSpeaking()
        viewModelScope.launch {
            val newId = chatRepository.createConversation()
            _currentConversationId.value = newId
            if (openChat) {
                navigateTo(AppDestination.CHAT)
            }
        }
    }

    fun deleteConversation(conversationId: Long) {
        viewModelScope.launch {
            chatRepository.deleteConversation(conversationId)
            if (_currentConversationId.value == conversationId) {
                _currentConversationId.value = null
            }
            _snackbarMessage.value = "Conversation supprimée."
        }
    }

    fun clearAllConversations() {
        viewModelScope.launch {
            chatRepository.clearAllConversations()
            _currentConversationId.value = null
            _snackbarMessage.value = "Historique effacé."
        }
    }

    fun sendQuickPrompt(prompt: String, openVoice: Boolean = false) {
        if (openVoice) {
            navigateTo(AppDestination.VOICE)
        } else {
            navigateTo(AppDestination.CHAT)
        }
        sendMessage(prompt, speakReply = settings.value.ttsEnabled)
    }

    fun sendMessage(rawText: String, speakReply: Boolean = settings.value.ttsEnabled) {
        val text = rawText.trim()
        if (text.isEmpty() || _isGenerating.value) return

        generationJob?.cancel()
        voiceManager.stopSpeaking()

        generationJob = viewModelScope.launch {
            _isGenerating.value = true
            val currentSettings = settings.value

            // Mémorisation automatique du prénom si le visiteur se présente
            chatRepository.extractPossibleVisitorName(text)?.let { detectedName ->
                if (detectedName.isNotBlank() && !detectedName.equals(currentSettings.visitorName, ignoreCase = true)) {
                    settingsRepository.setVisitorName(detectedName)
                }
            }

            val convId = chatRepository.ensureConversationExists(_currentConversationId.value)
            _currentConversationId.value = convId

            chatRepository.addUserMessage(convId, text)

            val history = chatRepository.buildConversationHistory(
                conversationId = convId,
                visitorName = settings.value.visitorName
            )

            val badge = when (currentSettings.engineMode) {
                AiEngineMode.LOCAL_OLLAMA -> "LOCAL"
                AiEngineMode.ONLINE_API -> "API"
                AiEngineMode.DEMO -> "DEMO"
            }

            val placeholderId = chatRepository.insertLumiPlaceholder(convId, badge)
            val buffer = StringBuilder()

            chatRepository.streamReply(
                settings = settings.value,
                conversationHistory = history,
                latestUserText = text
            )
                .catch { error ->
                    val errText = error.message ?: "Impossible de contacter le moteur IA."
                    val finalText = if (buffer.isEmpty()) errText else "$buffer\n\n($errText)"
                    chatRepository.updateMessage(placeholderId, finalText, isError = true)
                    _connectionStatus.value = ConnectionStatus.Disconnected(
                        reason = when (currentSettings.engineMode) {
                            AiEngineMode.LOCAL_OLLAMA -> "Ollama injoignable"
                            AiEngineMode.ONLINE_API -> "Erreur API"
                            AiEngineMode.DEMO -> "Erreur locale"
                        },
                        helpSteps = errText
                    )
                }
                .collect { chunk ->
                    buffer.append(chunk)
                    chatRepository.updateMessage(placeholderId, buffer.toString(), isError = false)
                }

            val complete = buffer.toString().trim()
            if (complete.isNotEmpty()) {
                lastVoiceReply = complete
                if (currentSettings.engineMode == AiEngineMode.LOCAL_OLLAMA) {
                    _connectionStatus.value = ConnectionStatus.Connected(
                        label = "Ollama connecté",
                        detail = currentSettings.ollamaModel
                    )
                } else if (currentSettings.engineMode == AiEngineMode.ONLINE_API) {
                    _connectionStatus.value = ConnectionStatus.Connected(
                        label = "${currentSettings.apiProvider.displayName} connecté",
                        detail = currentSettings.apiModel
                    )
                }
                if (speakReply && settings.value.ttsEnabled) {
                    voiceManager.speak(complete)
                }
            }
            _isGenerating.value = false
        }
    }

    fun stopGeneration() {
        generationJob?.cancel()
        _isGenerating.value = false
    }

    private fun handleVoiceTranscript(transcript: String) {
        sendMessage(transcript, speakReply = true)
    }

    fun toggleListening() {
        if (voiceManager.isListening.value) {
            voiceManager.stopListening()
        } else {
            voiceManager.startListening()
        }
    }

    fun toggleTtsMute() {
        viewModelScope.launch {
            val next = !settings.value.ttsEnabled
            settingsRepository.setTtsEnabled(next)
            if (!next) voiceManager.stopSpeaking()
        }
    }

    fun replayLastVoiceReply() {
        if (lastVoiceReply.isNotBlank()) {
            voiceManager.speak(lastVoiceReply, force = true)
        }
    }

    fun speakMessage(text: String) {
        voiceManager.speak(text, force = true)
    }

    fun clearVoiceError() {
        voiceManager.clearError()
    }

    fun setEngineMode(mode: AiEngineMode) {
        viewModelScope.launch {
            settingsRepository.setEngineMode(mode)
            _lastTestResult.value = null
            if (mode == AiEngineMode.DEMO) {
                _connectionStatus.value = ConnectionStatus.DemoActive()
            } else {
                refreshConnectionStatus(settings.value.copy(engineMode = mode), performNetworkProbe = true)
            }
        }
    }

    fun saveOllamaConfig(url: String, model: String) {
        viewModelScope.launch {
            settingsRepository.saveOllamaConfig(url, model)
            _snackbarMessage.value = "Configuration Ollama enregistrée."
        }
    }

    fun saveApiConfig(
        provider: ApiProviderPreset,
        baseUrl: String,
        model: String,
        newApiKeyInput: String?
    ) {
        viewModelScope.launch {
            settingsRepository.saveApiConfig(
                provider = provider,
                baseUrl = baseUrl,
                model = model,
                apiKey = newApiKeyInput
            )
            _snackbarMessage.value = "Paramètres API sauvegardés en sécurité."
        }
    }

    fun clearApiKey() {
        viewModelScope.launch {
            settingsRepository.clearApiKey()
            _lastTestResult.value = null
            _snackbarMessage.value = "Clé API supprimée."
        }
    }

    fun testOllamaConnection(url: String, model: String) {
        viewModelScope.launch {
            _isTestingConnection.value = true
            _connectionStatus.value = ConnectionStatus.Checking
            val result = chatRepository.testOllama(url, model)
            _lastTestResult.value = result
            _connectionStatus.value = if (result.success) {
                ConnectionStatus.Connected("Ollama connecté", result.detail)
            } else {
                ConnectionStatus.Disconnected(result.message, result.detail)
            }
            _isTestingConnection.value = false
        }
    }

    fun testApiConnection(baseUrl: String, model: String, candidateKey: String) {
        viewModelScope.launch {
            _isTestingConnection.value = true
            _connectionStatus.value = ConnectionStatus.Checking
            val keyToUse = candidateKey.trim().ifEmpty { settingsRepository.getDecryptedApiKey() }
            val result = chatRepository.testApi(baseUrl, model, keyToUse)
            _lastTestResult.value = result
            _connectionStatus.value = if (result.success) {
                ConnectionStatus.Connected("API connectée", result.detail)
            } else {
                ConnectionStatus.Disconnected(result.message, result.detail)
            }
            _isTestingConnection.value = false
        }
    }

    fun probeCurrentEngine() {
        viewModelScope.launch {
            refreshConnectionStatus(settings.value, performNetworkProbe = true)
        }
    }

    private suspend fun refreshConnectionStatus(current: AppSettings, performNetworkProbe: Boolean) {
        when (current.engineMode) {
            AiEngineMode.DEMO -> {
                _connectionStatus.value = ConnectionStatus.DemoActive()
            }
            AiEngineMode.LOCAL_OLLAMA -> {
                if (performNetworkProbe) {
                    _connectionStatus.value = ConnectionStatus.Checking
                    val res = chatRepository.testOllama(current.ollamaUrl, current.ollamaModel)
                    _connectionStatus.value = if (res.success) {
                        ConnectionStatus.Connected("Ollama connecté", current.ollamaModel)
                    } else {
                        ConnectionStatus.Disconnected("Ollama non détecté", res.detail)
                    }
                } else if (_connectionStatus.value !is ConnectionStatus.Connected) {
                    _connectionStatus.value = ConnectionStatus.Disconnected(
                        reason = "Ollama configuré (à tester)",
                        helpSteps = current.ollamaUrl
                    )
                }
            }
            AiEngineMode.ONLINE_API -> {
                if (!current.hasApiKey) {
                    _connectionStatus.value = ConnectionStatus.Disconnected(
                        reason = "Clé API manquante",
                        helpSteps = "Ajoutez votre clé dans les Paramètres."
                    )
                } else if (performNetworkProbe) {
                    _connectionStatus.value = ConnectionStatus.Checking
                    val res = chatRepository.testConnection(current)
                    _connectionStatus.value = if (res.success) {
                        ConnectionStatus.Connected(
                            "${current.apiProvider.displayName} prêt",
                            current.apiModel
                        )
                    } else {
                        ConnectionStatus.Disconnected(res.message, res.detail)
                    }
                } else if (_connectionStatus.value !is ConnectionStatus.Connected) {
                    _connectionStatus.value = ConnectionStatus.Connected(
                        label = "${current.apiProvider.displayName} configuré",
                        detail = current.apiModel
                    )
                }
            }
        }
    }

    fun setVisitorName(name: String) {
        viewModelScope.launch {
            settingsRepository.setVisitorName(name)
            _snackbarMessage.value = if (name.isNotBlank()) {
                "LUMI se souviendra de $name !"
            } else {
                "Prénom oublié."
            }
        }
    }

    fun setTtsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setTtsEnabled(enabled) }
    }

    fun setTtsVoice(voiceName: String) {
        viewModelScope.launch {
            settingsRepository.setTtsVoiceName(voiceName)
            voiceManager.updateTtsSettings(settings.value.ttsEnabled, voiceName, settings.value.ttsVolume)
        }
    }

    fun setTtsVolume(volume: Float) {
        viewModelScope.launch { settingsRepository.setTtsVolume(volume) }
    }

    fun testSelectedVoice() {
        val name = settings.value.visitorName
        val sample = if (name.isNotBlank()) {
            "Flinka $name ! Voici ma voix pour t’accompagner dans l’atelier de Noël."
        } else {
            "Flinka ! Voici ma voix pour t’accompagner dans l’atelier de Noël."
        }
        voiceManager.speak(sample, force = true)
    }

    fun setSnowEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSnowEnabled(enabled) }
    }

    fun toggleFullscreen() {
        viewModelScope.launch { settingsRepository.setFullscreenEnabled(!settings.value.fullscreenEnabled) }
    }

    fun toggleMission(missionId: String) {
        viewModelScope.launch { settingsRepository.toggleMissionCompleted(missionId) }
    }

    fun toggleElfWord(wordId: String) {
        viewModelScope.launch { settingsRepository.toggleElfWordLearned(wordId) }
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun getCurrentStoredApiKeyPresent(): Boolean = secureKeyStore.hasApiKey()

    override fun onCleared() {
        super.onCleared()
        voiceManager.release()
    }
}
