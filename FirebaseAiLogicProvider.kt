package com.j2assistant.app.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.vertexai.type.content
import com.google.firebase.vertexai.vertexAI
import com.j2assistant.app.memory.ChatMessage
import com.j2assistant.app.personality.PersonalityModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Connects directly to Gemini via Google Firebase Vertex AI SDK.
 * Secured by Firebase App Check (Play Integrity).
 * Does NOT require or store any Google Gemini API Key inside the Android client APK.
 */
class FirebaseAiLogicProvider : AiEngine {

    private val generativeModel by lazy {
        Firebase.vertexAI.generativeModel(
            modelName = "gemini-2.0-flash", // production-ready mobile alias
            systemInstruction = content {
                text(PersonalityModule.getResolvedSystemInstruction())
            }
        )
    }

    override suspend fun generateResponse(
        prompt: String,
        history: List<ChatMessage>,
        image: Bitmap?,
        telemetryContext: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val systemText = PersonalityModule.getResolvedSystemInstruction(telemetryContext)
            
            // Build multimodal or text request
            val response = if (image != null) {
                generativeModel.generateContent(
                    content {
                        image(image)
                        text(prompt)
                    }
                )
            } else {
                generativeModel.generateContent(
                    content {
                        text(prompt)
                    }
                )
            }

            val reply = response.text ?: "Directive acknowledged. System ready."
            Result.success(reply)
        } catch (e: Exception) {
            Log.e(TAG, "Error generating response via Firebase Vertex AI", e)
            Result.failure(e)
        }
    }

    override suspend fun generateStream(
        prompt: String,
        history: List<ChatMessage>,
        image: Bitmap?,
        onChunk: (String) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val responseStream = generativeModel.generateContentStream(
                content {
                    if (image != null) image(image)
                    text(prompt)
                }
            )

            val fullText = StringBuilder()
            responseStream.collect { chunk ->
                chunk.text?.let { chunkText ->
                    fullText.append(chunkText)
                    onChunk(chunkText)
                }
            }

            Result.success(fullText.toString())
        } catch (e: Exception) {
            Log.e(TAG, "Streaming error", e)
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "FirebaseAiLogic"
    }
}
