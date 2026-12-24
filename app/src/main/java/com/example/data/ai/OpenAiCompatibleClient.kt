package com.example.data.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

/**
 * Client générique compatible OpenAI (OpenAI, Groq, Mistral, OpenRouter, DeepSeek, etc.).
 * La clé API n'est jamais journalisée ni retournée dans les messages d'erreur ou de chat.
 */
class OpenAiCompatibleClient {
    private val testClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val streamClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun testConnection(
        baseUrl: String,
        model: String,
        apiKey: String
    ): TestConnectionResult = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext TestConnectionResult(
                success = false,
                message = "Clé API manquante",
                detail = "Saisissez et enregistrez votre clé API dans les paramètres pour tester la connexion."
            )
        }
        val normalized = normalizeBaseUrl(baseUrl)
        val modelsRequest = try {
            Request.Builder()
                .url("$normalized/models")
                .addHeader("Authorization", "Bearer ${apiKey.trim()}")
                .get()
                .build()
        } catch (e: IllegalArgumentException) {
            return@withContext TestConnectionResult(
                success = false,
                message = "Adresse API invalide",
                detail = "Utilisez une URL complète commençant par https:// (ex: https://api.openai.com/v1)."
            )
        }

        try {
            testClient.newCall(modelsRequest).execute().use { response ->
                when (response.code) {
                    in 200..299 -> {
                        val body = response.body?.string().orEmpty()
                        val ids = parseModelIds(body)
                        val detail = if (ids.isEmpty()) {
                            "Authentification réussie pour « $model »."
                        } else if (ids.any { it.equals(model, ignoreCase = true) }) {
                            "Authentification réussie. Modèle « $model » trouvé."
                        } else {
                            "Clé valide (${ids.size} modèles détectés). Vérifiez l'orthographe de « $model »."
                        }
                        TestConnectionResult(
                            success = true,
                            message = "Connexion API réussie",
                            detail = detail,
                            availableModels = ids.take(20)
                        )
                    }
                    401, 403 -> TestConnectionResult(
                        success = false,
                        message = "Clé API refusée (HTTP ${response.code})",
                        detail = "Vérifiez que la clé est active, complète et autorisée pour ce fournisseur."
                    )
                    else -> TestConnectionResult(
                        success = false,
                        message = "Erreur fournisseur (HTTP ${response.code})",
                        detail = sanitizeServerError(response.body?.string().orEmpty(), apiKey)
                            .ifBlank { "Vérifiez l'adresse du service ($normalized) et le nom du modèle." }
                    )
                }
            }
        } catch (e: Exception) {
            val reason = when (e) {
                is SocketTimeoutException -> "Délai d'attente dépassé vers le fournisseur."
                is UnknownHostException -> "Nom de domaine introuvable. Vérifiez votre connexion Internet et l'URL."
                else -> "Impossible de joindre le service API."
            }
            TestConnectionResult(success = false, message = "Échec du test API", detail = reason)
        }
    }

    fun streamChat(
        baseUrl: String,
        model: String,
        apiKey: String,
        messages: List<ChatMessageDto>
    ): Flow<String> = flow {
        if (apiKey.isBlank()) {
            throw IOException("Aucune clé API configurée. Ajoutez-la dans les paramètres ou basculez en mode Ollama / Démonstration.")
        }
        val normalized = normalizeBaseUrl(baseUrl)
        val payload = JSONObject().apply {
            put("model", model.trim())
            put("stream", true)
            put("temperature", 0.8)
            put("messages", JSONArray().apply {
                messages.forEach { msg ->
                    put(JSONObject().apply {
                        put("role", msg.role)
                        put("content", msg.content)
                    })
                }
            })
        }

        val request = try {
            Request.Builder()
                .url("$normalized/chat/completions")
                .addHeader("Authorization", "Bearer ${apiKey.trim()}")
                .addHeader("Accept", "text/event-stream")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()
        } catch (e: IllegalArgumentException) {
            throw IOException("Adresse du service API invalide.")
        }

        val response = try {
            streamClient.newCall(request).execute()
        } catch (e: Exception) {
            throw IOException("Impossible de contacter le service IA en ligne. Vérifiez votre connexion Internet.")
        }

        response.use { res ->
            if (!res.isSuccessful) {
                val safeErr = sanitizeServerError(res.body?.string().orEmpty(), apiKey)
                val msg = when (res.code) {
                    401, 403 -> "Clé API invalide ou non autorisée (HTTP ${res.code})."
                    404 -> "Modèle ou endpoint introuvable (HTTP 404). Vérifiez l'URL et le nom du modèle."
                    429 -> "Quota ou limite de requêtes dépassée (HTTP 429). Réessayez plus tard."
                    else -> "Erreur API HTTP ${res.code}${if (safeErr.isNotBlank()) " : $safeErr" else ""}"
                }
                throw IOException(msg)
            }

            val inputStream = res.body?.byteStream()
                ?: throw IOException("Réponse vide reçue du service IA.")

            BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val trimmed = line!!.trim()
                    if (!trimmed.startsWith("data:")) continue
                    val data = trimmed.removePrefix("data:").trim()
                    if (data == "[DONE]") break
                    if (data.isEmpty()) continue
                    val obj = runCatching { JSONObject(data) }.getOrNull() ?: continue
                    val choices = obj.optJSONArray("choices") ?: continue
                    if (choices.length() == 0) continue
                    val first = choices.optJSONObject(0) ?: continue
                    val delta = first.optJSONObject("delta")
                    val chunk = delta?.optString("content")
                        ?.takeIf { it.isNotEmpty() }
                        ?: first.optJSONObject("message")?.optString("content").orEmpty()
                    if (chunk.isNotEmpty()) {
                        emit(chunk)
                    }
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    private fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim().trimEnd('/')
        return trimmed.removeSuffix("/chat/completions")
    }

    private fun parseModelIds(body: String): List<String> {
        return runCatching {
            val data = JSONObject(body).optJSONArray("data") ?: return emptyList()
            buildList {
                for (i in 0 until data.length()) {
                    val id = data.optJSONObject(i)?.optString("id").orEmpty()
                    if (id.isNotBlank()) add(id)
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun sanitizeServerError(rawBody: String, apiKey: String): String {
        val parsed = runCatching {
            JSONObject(rawBody).optJSONObject("error")?.optString("message").orEmpty()
        }.getOrDefault("").ifBlank { rawBody.take(180) }
        return if (apiKey.isNotBlank()) {
            parsed.replace(apiKey.trim(), "***")
        } else {
            parsed
        }.trim()
    }
}
