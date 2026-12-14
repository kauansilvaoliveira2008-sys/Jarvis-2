package com.j2assistant.app.tools

sealed class ToolResult {
    data class Success(val message: String, val payload: Map<String, Any> = emptyMap()) : ToolResult()
    data class Failure(val error: String) : ToolResult()
}

interface J2Tool {
    val id: String
    val name: String
    val description: String
    val requiredPermissions: List<String>
    val isEnabled: Boolean

    suspend fun execute(parameters: Map<String, Any> = emptyMap()): ToolResult
}
