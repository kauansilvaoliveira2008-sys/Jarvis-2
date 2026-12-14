package com.j2assistant.app.ai

import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.j2assistant.app.BuildConfig
import com.j2assistant.app.memory.ChatMessage
import com.j2assistant.app.personality.PersonalityModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

class BackendProxyProvider(
    private val proxyUrl: String = BuildConfig.SECURE_PROXY_URL
) : AiEngine {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    override suspend fun generateResponse(
        prompt: String,
        history: List<ChatMessage>,
        image: Bitmap?,
        telemetryContext: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val payload = JsonObject().apply {
                addProperty("message", prompt)
                addProperty("systemInstruction", PersonalityModule.getResolvedSystemInstruction(telemetryContext))

                if (image != null) {
                    val stream = ByteArrayOutputStream()
                    image.compress(Bitmap.CompressFormat.JPEG, 85, stream)
                    val base64Data = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
                    
                    val imageObj = JsonObject().apply {
                        addProperty("mimeType", "image/jpeg")
                        addProperty("data", base64Data)
                    }
                    add("image", imageObj)
                }
            }

            val request = Request.Builder()
                .url(proxyUrl)
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP error ${response.code}: ${response.message}"))
                }
                val body = response.body?.string() ?: ""
                val json = gson.fromJson(body, JsonObject::class.java)
                val reply = json.get("reply")?.asString ?: "Command executed."
                Result.success(reply)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Proxy error", e)
            Result.failure(e)
        }
    }

    override suspend fun generateStream(
        prompt: String,
        history: List<ChatMessage>,
        image: Bitmap?,
        onChunk: (String) -> Unit
    ): Result<String> {
        val result = generateResponse(prompt, history, image)
        result.onSuccess { onChunk(it) }
        return result
    }

    companion object {
        private const val TAG = "BackendProxy"
    }
}
