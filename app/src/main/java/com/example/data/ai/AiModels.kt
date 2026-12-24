package com.example.data.ai

enum class AiEngineMode(
    val id: String,
    val labelFr: String,
    val shortLabelFr: String,
    val descriptionFr: String
) {
    LOCAL_OLLAMA(
        id = "local_ollama",
        labelFr = "IA Locale (Ollama)",
        shortLabelFr = "Ollama",
        descriptionFr = "Exécutée sur votre PC Windows sans clé API ni abonnement."
    ),
    ONLINE_API(
        id = "online_api",
        labelFr = "IA en ligne (Clé API)",
        shortLabelFr = "API",
        descriptionFr = "Compatible OpenAI, Groq, Mistral, OpenRouter et autres."
    ),
    DEMO(
        id = "demo",
        labelFr = "Mode démonstration",
        shortLabelFr = "Démo",
        descriptionFr = "Réponses préprogrammées hors ligne (pas une vraie IA)."
    );

    companion object {
        fun fromId(id: String?): AiEngineMode =
            entries.firstOrNull { it.id == id } ?: DEMO
    }
}

enum class ApiProviderPreset(
    val id: String,
    val displayName: String,
    val defaultBaseUrl: String,
    val defaultModel: String
) {
    OPENAI("openai", "OpenAI", "https://api.openai.com/v1", "gpt-4o-mini"),
    GROQ("groq", "Groq", "https://api.groq.com/openai/v1", "llama-3.3-70b-versatile"),
    MISTRAL("mistral", "Mistral AI", "https://api.mistral.ai/v1", "mistral-small-latest"),
    OPENROUTER("openrouter", "OpenRouter", "https://openrouter.ai/api/v1", "openai/gpt-4o-mini"),
    DEEPSEEK("deepseek", "DeepSeek", "https://api.deepseek.com/v1", "deepseek-chat"),
    CUSTOM("custom", "Personnalisé", "https://api.openai.com/v1", "gpt-4o-mini");

    companion object {
        fun fromId(id: String?): ApiProviderPreset =
            entries.firstOrNull { it.id == id } ?: OPENAI
    }
}

sealed interface ConnectionStatus {
    data object Idle : ConnectionStatus
    data object Checking : ConnectionStatus
    data class Connected(val label: String, val detail: String = "") : ConnectionStatus
    data class DemoActive(val label: String = "Mode démonstration actif") : ConnectionStatus
    data class Disconnected(val reason: String, val helpSteps: String = "") : ConnectionStatus
}

data class TestConnectionResult(
    val success: Boolean,
    val message: String,
    val detail: String = "",
    val availableModels: List<String> = emptyList()
)

data class ChatMessageDto(
    val role: String, // "system", "user", "assistant"
    val content: String
)

data class AppSettings(
    val engineMode: AiEngineMode = AiEngineMode.DEMO,
    val ollamaUrl: String = DEFAULT_OLLAMA_URL,
    val ollamaModel: String = DEFAULT_OLLAMA_MODEL,
    val apiProvider: ApiProviderPreset = ApiProviderPreset.OPENAI,
    val apiBaseUrl: String = ApiProviderPreset.OPENAI.defaultBaseUrl,
    val apiModel: String = ApiProviderPreset.OPENAI.defaultModel,
    val hasApiKey: Boolean = false,
    val visitorName: String = "",
    val ttsEnabled: Boolean = true,
    val ttsVoiceName: String = "",
    val ttsVolume: Float = 0.9f,
    val snowEnabled: Boolean = true,
    val fullscreenEnabled: Boolean = false,
    val completedMissionIds: Set<String> = emptySet(),
    val learnedElfWords: Set<String> = emptySet()
) {
    companion object {
        const val DEFAULT_OLLAMA_URL = "http://127.0.0.1:11434"
        const val DEFAULT_OLLAMA_MODEL = "qwen2.5-coder:3b"
    }
}
