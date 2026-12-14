package com.j2assistant.app.ai

import android.graphics.Bitmap
import com.j2assistant.app.memory.ChatMessage

interface AiEngine {
    suspend fun generateResponse(
        prompt: String,
        history: List<ChatMessage> = emptyList(),
        image: Bitmap? = null,
        telemetryContext: String = ""
    ): Result<String>

    suspend fun generateStream(
        prompt: String,
        history: List<ChatMessage> = emptyList(),
        image: Bitmap? = null,
        onChunk: (String) -> Unit
    ): Result<String>
}
