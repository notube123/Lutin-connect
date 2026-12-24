package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

data class FrenchVoiceOption(
    val name: String,
    val displayLabel: String,
    val isOffline: Boolean
)

class LumiVoiceManager(
    context: Context,
    private val onSpeechRecognized: (String) -> Unit
) {
    private val appContext = context.applicationContext

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel.asStateFlow()

    private val _voiceError = MutableStateFlow<String?>(null)
    val voiceError: StateFlow<String?> = _voiceError.asStateFlow()

    private val _availableFrenchVoices = MutableStateFlow<List<FrenchVoiceOption>>(emptyList())
    val availableFrenchVoices: StateFlow<List<FrenchVoiceOption>> = _availableFrenchVoices.asStateFlow()

    private val _ttsReady = MutableStateFlow(false)
    val ttsReady: StateFlow<Boolean> = _ttsReady.asStateFlow()

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var cachedVoices: List<Voice> = emptyList()

    private var currentVoiceName: String = ""
    private var currentVolume: Float = 0.9f
    private var currentEnabled: Boolean = true

    init {
        initTts()
    }

    private fun initTts() {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val localeResult = engine.setLanguage(Locale.FRANCE)
                if (localeResult == TextToSpeech.LANG_MISSING_DATA ||
                    localeResult == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    engine.setLanguage(Locale.FRENCH)
                }
                engine.setPitch(1.08f)
                engine.setSpeechRate(1.02f)

                val frVoices = runCatching {
                    engine.voices
                        ?.filter { it.locale.language.equals("fr", ignoreCase = true) }
                        ?.sortedWith(compareBy<Voice> { it.isNetworkConnectionRequired }.thenBy { it.name })
                        .orEmpty()
                }.getOrDefault(emptyList())

                cachedVoices = frVoices
                _availableFrenchVoices.value = frVoices.mapIndexed { idx, voice ->
                    val region = when (voice.locale.country.uppercase()) {
                        "FR" -> "France"
                        "CA" -> "Canada"
                        "BE" -> "Belgique"
                        "CH" -> "Suisse"
                        else -> "Français"
                    }
                    val mode = if (voice.isNetworkConnectionRequired) "En ligne" else "Hors ligne"
                    FrenchVoiceOption(
                        name = voice.name,
                        displayLabel = "Voix ${idx + 1} · $region ($mode)",
                        isOffline = !voice.isNetworkConnectionRequired
                    )
                }

                if (currentVoiceName.isNotBlank()) {
                    applyVoice(currentVoiceName)
                }

                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _isSpeaking.value = false
                    }
                })
                _ttsReady.value = true
            }
        }
    }

    fun updateTtsSettings(enabled: Boolean, voiceName: String, volume: Float) {
        currentEnabled = enabled
        currentVolume = volume.coerceIn(0f, 1f)
        if (voiceName != currentVoiceName) {
            currentVoiceName = voiceName
            applyVoice(voiceName)
        }
        if (!enabled) {
            stopSpeaking()
        }
    }

    private fun applyVoice(voiceName: String) {
        if (voiceName.isBlank()) return
        val match = cachedVoices.firstOrNull { it.name == voiceName }
        if (match != null) {
            runCatching { tts?.voice = match }
        }
    }

    fun speak(text: String, force: Boolean = false) {
        if (!force && !currentEnabled) return
        val cleaned = cleanTextForSpeech(text)
        if (cleaned.isBlank()) return
        if (!_ttsReady.value) return

        stopListening()
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, currentVolume)
        }
        val id = UUID.randomUUID().toString()
        runCatching {
            tts?.speak(cleaned, TextToSpeech.QUEUE_FLUSH, params, id)
        }
    }

    fun stopSpeaking() {
        runCatching { tts?.stop() }
        _isSpeaking.value = false
    }

    fun clearError() {
        _voiceError.value = null
    }

    fun startListening() {
        _voiceError.value = null
        stopSpeaking()

        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            _voiceError.value =
                "La reconnaissance vocale n’est pas disponible sur cet appareil. Activez les services vocaux Google sur votre téléphone."
            return
        }

        destroyRecognizer()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _isListening.value = true
                    _partialTranscript.value = ""
                    _audioLevel.value = 0.1f
                }

                override fun onBeginningOfSpeech() {
                    _isListening.value = true
                }

                override fun onRmsChanged(rmsdB: Float) {
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    _audioLevel.value = normalized
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    _audioLevel.value = 0f
                }

                override fun onError(error: Int) {
                    _isListening.value = false
                    _audioLevel.value = 0f
                    _voiceError.value = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH ->
                            "Je n’ai pas bien entendu. Réessaie en parlant près du micro."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                            "Silence détecté. Appuie sur le micro pour reparler à LUMI."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                            "Autorisation du microphone requise dans les paramètres Android."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            "La dictée vocale a besoin d’Internet (ou d’un pack français hors ligne)."
                        SpeechRecognizer.ERROR_AUDIO ->
                            "Erreur audio du microphone. Vérifie qu’une autre appli ne l’utilise pas."
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                            "Micro déjà occupé, attends une seconde et réessaie."
                        else -> "Petite interférence vocale (code $error). Tu peux aussi écrire à LUMI !"
                    }
                }

                override fun onResults(results: Bundle?) {
                    _isListening.value = false
                    _audioLevel.value = 0f
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull()?.trim().orEmpty()
                    _partialTranscript.value = ""
                    if (best.isNotBlank()) {
                        onSpeechRecognized(best)
                    } else {
                        _voiceError.value = "Aucun mot détecté. Réessaie quand tu veux !"
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull().orEmpty()
                    if (text.isNotBlank()) _partialTranscript.value = text
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fr-FR")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "fr-FR")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Parle à LUMI…")
        }

        runCatching {
            speechRecognizer?.startListening(intent)
        }.onFailure {
            _isListening.value = false
            _voiceError.value = "Impossible de lancer le microphone sur cet appareil."
        }
    }

    fun stopListening() {
        runCatching { speechRecognizer?.stopListening() }
        _isListening.value = false
        _audioLevel.value = 0f
    }

    private fun destroyRecognizer() {
        runCatching {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
    }

    private fun cleanTextForSpeech(raw: String): String {
        return raw
            .replace(Regex("[*_`#~]+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun release() {
        destroyRecognizer()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
