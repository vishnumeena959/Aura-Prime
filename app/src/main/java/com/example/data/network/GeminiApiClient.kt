package com.example.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.model.UserSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

sealed class GeminiResult<out T> {
    data class Success<T>(val data: T, val modelUsed: String) : GeminiResult<T>()
    data class Error(
        val message: String,
        val errorType: GeminiErrorType,
        val httpCode: Int? = null,
    ) : GeminiResult<Nothing>()
}

enum class GeminiErrorType {
    MISSING_KEY,
    INVALID_KEY,
    MODEL_NOT_FOUND,
    QUOTA_EXCEEDED,
    OFFLINE,
    PHOTO_ISSUE,
    SERVER_ERROR,
}

class GeminiApiClient(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun testConnection(apiKey: String, modelId: String): GeminiResult<String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext GeminiResult.Error("API key daalo pehle.", GeminiErrorType.MISSING_KEY)
        }
        if (!isOnline()) {
            return@withContext GeminiResult.Error("Internet off hai. Offline mode active.", GeminiErrorType.OFFLINE)
        }
        val body = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().put(JSONObject().put("text", "Reply with only: OK")))
                })
            })
            put("generationConfig", JSONObject().apply {
                put("maxOutputTokens", 16)
                put("temperature", 0.0)
            })
        }
        executeRequest(apiKey.trim(), modelId.trim(), body)
    }

    suspend fun generateStructuredAnalysis(
        settings: UserSettings,
        moduleKey: String,
        systemInstruction: String,
        userPrompt: String,
        imageBase64List: List<String> = emptyList(),
        forceJson: Boolean = settings.structuredJsonMode,
    ): GeminiResult<String> = withContext(Dispatchers.IO) {
        val apiKey = settings.apiKey.trim()
        if (apiKey.isBlank()) {
            return@withContext GeminiResult.Error(
                "API key add karo — Settings → AI Engine me jaake apni Gemini key daalo.",
                GeminiErrorType.MISSING_KEY
            )
        }
        if (!isOnline()) {
            return@withContext GeminiResult.Error(
                "Offline ho bhai. Last cached result dikh raha hai.",
                GeminiErrorType.OFFLINE
            )
        }
        val modelId = settings.effectiveModelFor(moduleKey)
        val parts = JSONArray().apply {
            put(JSONObject().put("text", userPrompt))
            imageBase64List.forEach { b64 ->
                put(JSONObject().apply {
                    put("inline_data", JSONObject().apply {
                        put("mime_type", "image/jpeg")
                        put("data", b64)
                    })
                })
            }
        }
        val payload = JSONObject().apply {
            put("system_instruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
            })
            put("contents", JSONArray().put(JSONObject().apply {
                put("role", "user")
                put("parts", parts)
            }))
            put("generationConfig", JSONObject().apply {
                put("temperature", settings.temperature.toDouble())
                put("maxOutputTokens", settings.maxOutputTokens)
                if (forceJson) {
                    put("responseMimeType", "application/json")
                }
            })
        }
        when (val res = executeRequest(apiKey, modelId, payload)) {
            is GeminiResult.Success -> {
                val cleaned = cleanJsonEnvelope(res.data)
                GeminiResult.Success(cleaned, res.modelUsed)
            }
            is GeminiResult.Error -> res
        }
    }

    suspend fun sendMultiTurnChat(
        settings: UserSettings,
        moduleKey: String,
        systemInstruction: String,
        contextSummary: String,
        history: List<Pair<String, String>>,
        newMessage: String,
        photoBase64: String? = null,
        attachedImages: List<Pair<String, String>> = emptyList(),
    ): GeminiResult<String> = withContext(Dispatchers.IO) {
        val apiKey = settings.apiKey.trim()
        if (apiKey.isBlank()) {
            return@withContext GeminiResult.Error("API key add karo Settings me.", GeminiErrorType.MISSING_KEY)
        }
        if (!isOnline()) {
            return@withContext GeminiResult.Error("Offline ho. Net on karke dobara poochho.", GeminiErrorType.OFFLINE)
        }
        val modelId = settings.effectiveModelFor(moduleKey)
        val contents = JSONArray()

        // Attach memory + module context + optional module scan photo on first turn
        val firstParts = JSONArray().apply {
            put(JSONObject().put("text", contextSummary))
            if (!photoBase64.isNullOrBlank()) {
                put(JSONObject().put("text", "Saved module baseline photo:"))
                put(JSONObject().apply {
                    put("inline_data", JSONObject().apply {
                        put("mime_type", "image/jpeg")
                        put("data", photoBase64)
                    })
                })
            }
        }
        contents.put(JSONObject().apply {
            put("role", "user")
            put("parts", firstParts)
        })
        contents.put(JSONObject().apply {
            put("role", "model")
            put("parts", JSONArray().put(JSONObject().put("text", "Understood. I will use only the provided chat memory, context, and attached images without inventing anything.")))
        })

        history.takeLast(10).forEach { (role, text) ->
            contents.put(JSONObject().apply {
                put("role", if (role == "model") "model" else "user")
                put("parts", JSONArray().put(JSONObject().put("text", text)))
            })
        }

        val latestParts = JSONArray().apply {
            put(JSONObject().put("text", newMessage))
            attachedImages.forEach { (label, b64) ->
                if (b64.isNotBlank()) {
                    put(JSONObject().put("text", "Attached image — $label:"))
                    put(JSONObject().apply {
                        put("inline_data", JSONObject().apply {
                            put("mime_type", "image/jpeg")
                            put("data", b64)
                        })
                    })
                }
            }
        }
        contents.put(JSONObject().apply {
            put("role", "user")
            put("parts", latestParts)
        })

        val payload = JSONObject().apply {
            put("system_instruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
            })
            put("contents", contents)
            put("generationConfig", JSONObject().apply {
                put("temperature", settings.temperature.toDouble())
                put("maxOutputTokens", settings.maxOutputTokens.coerceAtMost(1024))
            })
        }
        executeRequest(apiKey, modelId, payload)
    }

    suspend fun summarizeChatMemory(
        settings: UserSettings,
        moduleKey: String,
        prompt: String,
    ): GeminiResult<String> = withContext(Dispatchers.IO) {
        val apiKey = settings.apiKey.trim()
        if (apiKey.isBlank()) {
            return@withContext GeminiResult.Error("API key missing.", GeminiErrorType.MISSING_KEY)
        }
        if (!isOnline()) {
            return@withContext GeminiResult.Error("Offline.", GeminiErrorType.OFFLINE)
        }
        val modelId = settings.effectiveModelFor(moduleKey)
        val payload = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            }))
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.2)
                put("maxOutputTokens", 260)
            })
        }
        executeRequest(apiKey, modelId, payload)
    }

    suspend fun generateImagePreview(
        settings: UserSettings,
        imageBase64: String,
        editPrompt: String,
    ): GeminiResult<String> = withContext(Dispatchers.IO) {
        val apiKey = settings.apiKey.trim()
        if (apiKey.isBlank()) {
            return@withContext GeminiResult.Error("API key add karo Settings me.", GeminiErrorType.MISSING_KEY)
        }
        if (!isOnline()) {
            return@withContext GeminiResult.Error("Offline ho bhai, preview generate nahi hoga.", GeminiErrorType.OFFLINE)
        }
        val modelId = "gemini-2.0-flash-exp-image-generation"
        val payload = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().apply {
                    put(JSONObject().put("text", editPrompt))
                    put(JSONObject().apply {
                        put("inline_data", JSONObject().apply {
                            put("mime_type", "image/jpeg")
                            put("data", imageBase64)
                        })
                    })
                })
            }))
            put("generationConfig", JSONObject().apply {
                put("responseModalities", JSONArray().put("TEXT").put("IMAGE"))
            })
        }
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent"
        val request = Request.Builder()
            .url(url)
            .addHeader("x-goog-api-key", apiKey)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        try {
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext mapHttpError(response.code, raw, modelId)
                }
                val root = JSONObject(raw)
                val parts = root.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                if (parts != null) {
                    for (i in 0 until parts.length()) {
                        val part = parts.optJSONObject(i) ?: continue
                        val inline = part.optJSONObject("inlineData") ?: part.optJSONObject("inline_data")
                        val data = inline?.optString("data").orEmpty()
                        if (data.isNotBlank()) {
                            return@withContext GeminiResult.Success(data, modelId)
                        }
                    }
                }
                GeminiResult.Error(
                    "Is model se preview image nahi bani. Text target description check karo ya alag model try karo.",
                    GeminiErrorType.MODEL_NOT_FOUND
                )
            }
        } catch (e: SocketTimeoutException) {
            GeminiResult.Error("Preview timeout ho gaya. Dobara try karo.", GeminiErrorType.SERVER_ERROR)
        } catch (e: IOException) {
            GeminiResult.Error("Network issue aaya: ${e.localizedMessage ?: "retry karo"}", GeminiErrorType.OFFLINE)
        } catch (e: Exception) {
            GeminiResult.Error(e.localizedMessage ?: "Preview error.", GeminiErrorType.SERVER_ERROR)
        }
    }

    private fun executeRequest(apiKey: String, modelId: String, payload: JSONObject): GeminiResult<String> {
        val safeModel = modelId.trim().removePrefix("models/")
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$safeModel:generateContent"
        val request = Request.Builder()
            .url(url)
            .addHeader("x-goog-api-key", apiKey)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return mapHttpError(response.code, raw, safeModel)
                }
                val root = JSONObject(raw)
                val candidates = root.optJSONArray("candidates")
                val parts = candidates?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
                val sb = StringBuilder()
                if (parts != null) {
                    for (i in 0 until parts.length()) {
                        val t = parts.optJSONObject(i)?.optString("text").orEmpty()
                        if (t.isNotEmpty()) sb.append(t)
                    }
                }
                val text = sb.toString().trim()
                if (text.isEmpty()) {
                    GeminiResult.Error("Gemini ne empty response bheja. Clear photo ke saath retry karo.", GeminiErrorType.SERVER_ERROR)
                } else {
                    GeminiResult.Success(text, safeModel)
                }
            }
        } catch (_: UnknownHostException) {
            GeminiResult.Error("Internet connection nahi mil raha. Offline mode.", GeminiErrorType.OFFLINE)
        } catch (_: SocketTimeoutException) {
            GeminiResult.Error("Request timeout ho gaya. Fast model (2.5 Flash) try karo.", GeminiErrorType.SERVER_ERROR)
        } catch (e: IOException) {
            GeminiResult.Error("Network error: ${e.localizedMessage ?: "connection toot gaya"}", GeminiErrorType.OFFLINE)
        } catch (e: Exception) {
            GeminiResult.Error("Error: ${e.localizedMessage ?: "unknown issue"}", GeminiErrorType.SERVER_ERROR)
        }
    }

    private fun mapHttpError(code: Int, rawBody: String, modelId: String): GeminiResult.Error {
        val detail = runCatching {
            JSONObject(rawBody).optJSONObject("error")?.optString("message").orEmpty()
        }.getOrDefault("")
        val lower = detail.lowercase()
        return when {
            code == 404 || "not found" in lower || "does not exist" in lower ->
                GeminiResult.Error(
                    "Ye model available nahi ($modelId), dusra try karo.",
                    GeminiErrorType.MODEL_NOT_FOUND,
                    code
                )
            code == 401 || code == 403 || "api key" in lower || "permission" in lower ->
                GeminiResult.Error(
                    "Invalid key — Settings me key check karo. ${detail.take(80)}",
                    GeminiErrorType.INVALID_KEY,
                    code
                )
            code == 429 || "quota" in lower || "rate limit" in lower ->
                GeminiResult.Error(
                    "Quota/429 hit hua. Thodi der ruko ya 2.5 Flash-Lite switch karo.",
                    GeminiErrorType.QUOTA_EXCEEDED,
                    code
                )
            else ->
                GeminiResult.Error(
                    "HTTP $code: ${detail.ifBlank { "Server error, retry karo." }.take(120)}",
                    GeminiErrorType.SERVER_ERROR,
                    code
                )
        }
    }

    private fun cleanJsonEnvelope(raw: String): String {
        val trimmed = raw.trim()
        val unwrapped = when {
            trimmed.startsWith("```json") -> trimmed.removePrefix("```json").removeSuffix("```").trim()
            trimmed.startsWith("```") -> trimmed.removePrefix("```").removeSuffix("```").trim()
            else -> trimmed
        }
        val firstBrace = unwrapped.indexOf('{')
        val lastBrace = unwrapped.lastIndexOf('}')
        return if (firstBrace >= 0 && lastBrace > firstBrace) {
            unwrapped.substring(firstBrace, lastBrace + 1)
        } else {
            unwrapped
        }
    }
}
