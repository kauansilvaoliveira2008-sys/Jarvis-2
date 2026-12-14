package com.j2assistant.app.memory

import android.net.Uri
import java.util.UUID

enum class MessageRole {
    USER,
    ASSISTANT,
    SYSTEM
}

enum class MessageStatus {
    SENDING,
    DELIVERED,
    ERROR
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: MessageRole,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUri: Uri? = null,
    val status: MessageStatus = MessageStatus.DELIVERED,
    val executedToolName: String? = null
)
