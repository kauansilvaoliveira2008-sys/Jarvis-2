package com.j2assistant.app.memory

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ConversationMemory {

    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                role = MessageRole.ASSISTANT,
                content = "Núcleo Neural do J-2 online. Quantum Core ativado e todas as sub-rotinas operacionais. Como posso ajudá-lo hoje, Senhor?"
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    fun addMessage(message: ChatMessage) {
        _messages.value = _messages.value + message
    }

    fun updateMessage(id: String, transform: (ChatMessage) -> ChatMessage) {
        _messages.value = _messages.value.map {
            if (it.id == id) transform(it) else it
        }
    }

    fun clearHistory() {
        _messages.value = listOf(
            ChatMessage(
                role = MessageRole.ASSISTANT,
                content = "Buffers de memória liberados. Aguardando diretrizes."
            )
        )
    }
}
