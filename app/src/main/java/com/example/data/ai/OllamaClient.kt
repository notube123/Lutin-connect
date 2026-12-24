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
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

class OllamaClient {
    private val testClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    private val streamClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun testConnection(baseUrl: String, configuredModel: String): TestConnectionResult =
        withContext(Dispatchers.IO) {
            val normalized = normalizeUrl(baseUrl)
            val request = try {
                Request.Builder()
                    .url("$normalized/api/tags")
                    .get()
                    .build()
            } catch (e: IllegalArgumentException) {
                return@withContext TestConnectionResult(
                    success = false,
                    message = "Adresse Ollama invalide",
                    detail = "Utilisez le format http://192.168.1.25:11434 (avec http://)."
                )
            }

            try {
                testClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext TestConnectionResult(
                            success = false,
                            message = "Serveur joint, erreur HTTP ${response.code}",
                            detail = "Vérifiez qu'Ollama est bien démarré sur ce port."
                        )
                    }
                    val body = response.body?.string().orEmpty()
                    val json = JSONObject(body)
                    val modelsArray = json.optJSONArray("models") ?: JSONArray()
                    val modelNames = buildList {
                        for (i in 0 until modelsArray.length()) {
                            val name = modelsArray.optJSONObject(i)?.optString("name").orEmpty()
                            if (name.isNotBlank()) add(name)
                        }
                    }
                    val hasConfigured = modelNames.any {
                        it.equals(configuredModel, ignoreCase = true) ||
                            it.startsWith("$configuredModel:", ignoreCase = true)
                    }
                    val detail = when {
                        modelNames.isEmpty() -> "Aucun modèle installé. Lancez : ollama pull $configuredModel"
                        hasConfigured -> "Modèle « $configuredModel » prêt (${modelNames.size} disponible(s))."
                        else -> "Modèle « $configuredModel » introuvable. Disponibles : ${modelNames.take(4).joinToString(", ")}"
                    }
                    TestConnectionResult(
                        success = true,
                        message = if (hasConfigured) "Ollama connecté" else "Ollama joint (modèle à vérifier)",
                        detail = detail,
                        availableModels = modelNames
                    )
                }
            } catch (e: Exception) {
                TestConnectionResult(
                    success = false,
                    message = "Impossible de joindre Ollama",
                    detail = explainConnectionError(e, normalized)
                )
            }
        }

    fun streamChat(
        baseUrl: String,
        model: String,
        messages: List<ChatMessageDto>
    ): Flow<String> = flow {
        val normalized = normalizeUrl(baseUrl)
        val payload = JSONObject().apply {
            put("model", model.trim().ifEmpty { AppSettings.DEFAULT_OLLAMA_MODEL })
            put("stream", true)
            put("messages", JSONArray().apply {
                messages.forEach { msg ->
                    put(JSONObject().apply {
                        put("role", msg.role)
                        put("content", msg.content)
                    })
                }
            })
            put("options", JSONObject().apply {
                put("temperature", 0.8)
            })
        }

        val request = try {
            Request.Builder()
                .url("$normalized/api/chat")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()
        } catch (e: IllegalArgumentException) {
            throw IOException("Adresse Ollama invalide. Exemple : http://192.168.1.25:11434")
        }

        val response = try {
            streamClient.newCall(request).execute()
        } catch (e: Exception) {
            throw IOException(explainConnectionError(e, normalized), e)
        }

        response.use { res ->
            if (!res.isSuccessful) {
                val errBody = res.body?.string().orEmpty().take(240)
                val hint = if (res.code == 404) {
                    "Modèle « $model » introuvable. Installez-le sur le PC avec : ollama pull $model"
                } else {
                    "Erreur Ollama HTTP ${res.code} : ${errBody.ifBlank { res.message }}"
                }
                throw IOException(hint)
            }

            val inputStream = res.body?.byteStream()
                ?: throw IOException("Réponse vide reçue d'Ollama.")

            BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val trimmed = line!!.trim()
                    if (trimmed.isEmpty()) continue
                    val obj = runCatching { JSONObject(trimmed) }.getOrNull() ?: continue
                    val errText = obj.optString("error")
                    if (errText.isNotBlank()) {
                        throw IOException("Erreur Ollama : $errText")
                    }
                    val content = obj.optJSONObject("message")?.optString("content").orEmpty()
                    if (content.isNotEmpty()) {
                        emit(content)
                    }
                    if (obj.optBoolean("done", false)) break
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    private fun normalizeUrl(raw: String): String {
        val trimmed = raw.trim().trimEnd('/')
        if (trimmed.isEmpty()) return AppSettings.DEFAULT_OLLAMA_URL
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "http://$trimmed"
        }
    }

    private fun explainConnectionError(error: Exception, url: String): String {
        val localhostHint = if (url.contains("127.0.0.1") || url.contains("localhost")) {
            "\nAstuce Android : sur un téléphone Xiaomi, « 127.0.0.1 » désigne le téléphone lui-même. Utilisez l’IP locale du PC (ex: http://192.168.1.25:11434)."
        } else {
            ""
        }
        val base = when (error) {
            is ConnectException -> "Connexion refusée par $url."
            is SocketTimeoutException -> "Délai dépassé en contactant $url."
            is UnknownHostException -> "Adresse introuvable : $url."
            else -> error.message ?: "Erreur réseau inconnue."
        }
        return "$base$localhostHint\nVérifiez : 1) PC et téléphone sur le même Wi-Fi. 2) Variable Windows OLLAMA_HOST=0.0.0.0 puis relance d’Ollama. 3) Port 11434 autorisé dans le pare-feu Windows."
    }
}
