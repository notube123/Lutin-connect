package com.example.data.repository

import com.example.data.ai.AiEngineMode
import com.example.data.ai.AppSettings
import com.example.data.ai.ChatMessageDto
import com.example.data.ai.DemoLumiEngine
import com.example.data.ai.OllamaClient
import com.example.data.ai.OpenAiCompatibleClient
import com.example.data.ai.TestConnectionResult
import com.example.data.local.ChatDao
import com.example.data.local.ConversationEntity
import com.example.data.local.MessageEntity
import com.example.data.local.SettingsRepository
import com.example.data.lore.LumiUniverseData
import kotlinx.coroutines.flow.Flow

class ChatRepository(
    private val chatDao: ChatDao,
    private val settingsRepository: SettingsRepository,
    private val ollamaClient: OllamaClient = OllamaClient(),
    private val openAiClient: OpenAiCompatibleClient = OpenAiCompatibleClient(),
    private val demoEngine: DemoLumiEngine = DemoLumiEngine()
) {
    val conversations: Flow<List<ConversationEntity>> = chatDao.observeConversations()

    fun observeMessages(conversationId: Long): Flow<List<MessageEntity>> =
        chatDao.observeMessages(conversationId)

    suspend fun createConversation(title: String = "Discussion avec LUMI"): Long {
        val now = System.currentTimeMillis()
        return chatDao.insertConversation(
            ConversationEntity(title = title, createdAt = now, updatedAt = now)
        )
    }

    suspend fun ensureConversationExists(currentId: Long?): Long {
        if (currentId != null && chatDao.getConversationById(currentId) != null) {
            return currentId
        }
        return createConversation()
    }

    suspend fun deleteConversation(conversationId: Long) {
        chatDao.deleteConversation(conversationId)
    }

    suspend fun clearAllConversations() {
        chatDao.deleteAllConversations()
    }

    suspend fun addUserMessage(conversationId: Long, text: String): Long {
        val now = System.currentTimeMillis()
        val countBefore = chatDao.getMessageCount(conversationId)
        val msgId = chatDao.insertMessage(
            MessageEntity(
                conversationId = conversationId,
                isFromLumi = false,
                content = text.trim(),
                engineBadge = "USER",
                timestamp = now
            )
        )
        if (countBefore == 0) {
            val autoTitle = text.trim()
                .replace(Regex("\\s+"), " ")
                .take(36)
                .ifBlank { "Discussion avec LUMI" }
            chatDao.updateConversationMeta(conversationId, autoTitle, now)
        } else {
            chatDao.touchConversation(conversationId, now)
        }
        return msgId
    }

    suspend fun insertLumiPlaceholder(conversationId: Long, badge: String): Long {
        return chatDao.insertMessage(
            MessageEntity(
                conversationId = conversationId,
                isFromLumi = true,
                content = "",
                engineBadge = badge,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateMessage(messageId: Long, content: String, isError: Boolean = false) {
        chatDao.updateMessageContent(messageId, content, isError)
    }

    suspend fun buildConversationHistory(
        conversationId: Long,
        visitorName: String,
        limit: Int = 18
    ): List<ChatMessageDto> {
        val recent = chatDao.getMessagesSnapshot(conversationId)
            .filter { !it.isError && it.content.isNotBlank() }
            .takeLast(limit)
        val system = ChatMessageDto(
            role = "system",
            content = LumiUniverseData.buildSystemPrompt(visitorName)
        )
        val history = recent.map {
            ChatMessageDto(
                role = if (it.isFromLumi) "assistant" else "user",
                content = it.content
            )
        }
        return listOf(system) + history
    }

    fun streamReply(
        settings: AppSettings,
        conversationHistory: List<ChatMessageDto>,
        latestUserText: String
    ): Flow<String> {
        return when (settings.engineMode) {
            AiEngineMode.LOCAL_OLLAMA -> ollamaClient.streamChat(
                baseUrl = settings.ollamaUrl,
                model = settings.ollamaModel,
                messages = conversationHistory
            )
            AiEngineMode.ONLINE_API -> openAiClient.streamChat(
                baseUrl = settings.apiBaseUrl,
                model = settings.apiModel,
                apiKey = settingsRepository.getDecryptedApiKey(),
                messages = conversationHistory
            )
            AiEngineMode.DEMO -> demoEngine.streamReply(
                userMessage = latestUserText,
                visitorName = settings.visitorName
            )
        }
    }

    fun extractPossibleVisitorName(text: String): String? = demoEngine.extractPossibleName(text)

    suspend fun testConnection(settings: AppSettings, overrideApiKey: String? = null): TestConnectionResult {
        return when (settings.engineMode) {
            AiEngineMode.LOCAL_OLLAMA -> ollamaClient.testConnection(
                baseUrl = settings.ollamaUrl,
                configuredModel = settings.ollamaModel
            )
            AiEngineMode.ONLINE_API -> openAiClient.testConnection(
                baseUrl = settings.apiBaseUrl,
                model = settings.apiModel,
                apiKey = overrideApiKey ?: settingsRepository.getDecryptedApiKey()
            )
            AiEngineMode.DEMO -> TestConnectionResult(
                success = true,
                message = "Mode démonstration prêt",
                detail = "Ce mode utilise des réponses préprogrammées locales sans IA externe."
            )
        }
    }

    suspend fun testOllama(url: String, model: String): TestConnectionResult =
        ollamaClient.testConnection(url, model)

    suspend fun testApi(url: String, model: String, key: String): TestConnectionResult =
        openAiClient.testConnection(url, model, key)
}
