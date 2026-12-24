package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.ai.AiEngineMode
import com.example.data.ai.ApiProviderPreset
import com.example.data.ai.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lutinDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lutin_connect_prefs"
)

class SettingsRepository(
    private val context: Context,
    private val secureKeyStore: SecureKeyStore
) {
    private object Keys {
        val ENGINE_MODE = stringPreferencesKey("engine_mode")
        val OLLAMA_URL = stringPreferencesKey("ollama_url")
        val OLLAMA_MODEL = stringPreferencesKey("ollama_model")
        val API_PROVIDER = stringPreferencesKey("api_provider")
        val API_BASE_URL = stringPreferencesKey("api_base_url")
        val API_MODEL = stringPreferencesKey("api_model")
        val API_KEY_VERSION = stringPreferencesKey("api_key_version")
        val VISITOR_NAME = stringPreferencesKey("visitor_name")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val TTS_VOICE_NAME = stringPreferencesKey("tts_voice_name")
        val TTS_VOLUME = floatPreferencesKey("tts_volume")
        val SNOW_ENABLED = booleanPreferencesKey("snow_enabled")
        val FULLSCREEN_ENABLED = booleanPreferencesKey("fullscreen_enabled")
        val COMPLETED_MISSIONS = stringSetPreferencesKey("completed_missions")
        val LEARNED_ELF_WORDS = stringSetPreferencesKey("learned_elf_words")
    }

    val settingsFlow: Flow<AppSettings> = context.lutinDataStore.data.map { prefs ->
        val provider = ApiProviderPreset.fromId(prefs[Keys.API_PROVIDER])
        AppSettings(
            engineMode = AiEngineMode.fromId(prefs[Keys.ENGINE_MODE]),
            ollamaUrl = prefs[Keys.OLLAMA_URL]?.takeIf { it.isNotBlank() }
                ?: AppSettings.DEFAULT_OLLAMA_URL,
            ollamaModel = prefs[Keys.OLLAMA_MODEL]?.takeIf { it.isNotBlank() }
                ?: AppSettings.DEFAULT_OLLAMA_MODEL,
            apiProvider = provider,
            apiBaseUrl = prefs[Keys.API_BASE_URL]?.takeIf { it.isNotBlank() }
                ?: provider.defaultBaseUrl,
            apiModel = prefs[Keys.API_MODEL]?.takeIf { it.isNotBlank() }
                ?: provider.defaultModel,
            hasApiKey = secureKeyStore.hasApiKey(),
            visitorName = prefs[Keys.VISITOR_NAME].orEmpty(),
            ttsEnabled = prefs[Keys.TTS_ENABLED] ?: true,
            ttsVoiceName = prefs[Keys.TTS_VOICE_NAME].orEmpty(),
            ttsVolume = (prefs[Keys.TTS_VOLUME] ?: 0.9f).coerceIn(0f, 1f),
            snowEnabled = prefs[Keys.SNOW_ENABLED] ?: true,
            fullscreenEnabled = prefs[Keys.FULLSCREEN_ENABLED] ?: false,
            completedMissionIds = prefs[Keys.COMPLETED_MISSIONS] ?: emptySet(),
            learnedElfWords = prefs[Keys.LEARNED_ELF_WORDS] ?: emptySet()
        )
    }

    fun getDecryptedApiKey(): String = secureKeyStore.getApiKey()

    suspend fun setEngineMode(mode: AiEngineMode) {
        context.lutinDataStore.edit { it[Keys.ENGINE_MODE] = mode.id }
    }

    suspend fun saveOllamaConfig(url: String, model: String) {
        val cleanedUrl = url.trim().trimEnd('/').ifEmpty { AppSettings.DEFAULT_OLLAMA_URL }
        val cleanedModel = model.trim().ifEmpty { AppSettings.DEFAULT_OLLAMA_MODEL }
        context.lutinDataStore.edit {
            it[Keys.OLLAMA_URL] = cleanedUrl
            it[Keys.OLLAMA_MODEL] = cleanedModel
        }
    }

    suspend fun saveApiConfig(
        provider: ApiProviderPreset,
        baseUrl: String,
        model: String,
        apiKey: String? // null = keep existing key
    ) {
        val cleanedUrl = baseUrl.trim().trimEnd('/').ifEmpty { provider.defaultBaseUrl }
        val cleanedModel = model.trim().ifEmpty { provider.defaultModel }
        if (apiKey != null) {
            secureKeyStore.saveApiKey(apiKey)
        }
        context.lutinDataStore.edit {
            it[Keys.API_PROVIDER] = provider.id
            it[Keys.API_BASE_URL] = cleanedUrl
            it[Keys.API_MODEL] = cleanedModel
            it[Keys.API_KEY_VERSION] = System.currentTimeMillis().toString()
        }
    }

    suspend fun clearApiKey() {
        secureKeyStore.clearApiKey()
        context.lutinDataStore.edit {
            it[Keys.API_KEY_VERSION] = System.currentTimeMillis().toString()
        }
    }

    suspend fun setVisitorName(name: String) {
        context.lutinDataStore.edit { it[Keys.VISITOR_NAME] = name.trim().take(40) }
    }

    suspend fun setTtsEnabled(enabled: Boolean) {
        context.lutinDataStore.edit { it[Keys.TTS_ENABLED] = enabled }
    }

    suspend fun setTtsVoiceName(voiceName: String) {
        context.lutinDataStore.edit { it[Keys.TTS_VOICE_NAME] = voiceName }
    }

    suspend fun setTtsVolume(volume: Float) {
        context.lutinDataStore.edit { it[Keys.TTS_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setSnowEnabled(enabled: Boolean) {
        context.lutinDataStore.edit { it[Keys.SNOW_ENABLED] = enabled }
    }

    suspend fun setFullscreenEnabled(enabled: Boolean) {
        context.lutinDataStore.edit { it[Keys.FULLSCREEN_ENABLED] = enabled }
    }

    suspend fun toggleMissionCompleted(missionId: String) {
        context.lutinDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_MISSIONS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(missionId)) current.remove(missionId)
            prefs[Keys.COMPLETED_MISSIONS] = current
        }
    }

    suspend fun toggleElfWordLearned(wordId: String) {
        context.lutinDataStore.edit { prefs ->
            val current = prefs[Keys.LEARNED_ELF_WORDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(wordId)) current.remove(wordId)
            prefs[Keys.LEARNED_ELF_WORDS] = current
        }
    }
}
