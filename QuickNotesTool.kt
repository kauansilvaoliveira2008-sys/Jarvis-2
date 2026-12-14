package com.j2assistant.app.tools.builtins

import android.content.Context
import com.j2assistant.app.tools.J2Tool
import com.j2assistant.app.tools.ToolResult

class QuickNotesTool(private val context: Context) : J2Tool {

    override val id: String = "tool_quick_notes"
    override val name: String = "Memory Scratchpad"
    override val description: String = "Records, saves, and retrieves directives or key notes."
    override val requiredPermissions: List<String> = emptyList()
    override val isEnabled: Boolean = true

    private val prefs = context.getSharedPreferences("j2_scratchpad", Context.MODE_PRIVATE)

    override suspend fun execute(parameters: Map<String, Any>): ToolResult {
        val action = parameters["action"] as? String ?: "read"
        return when (action.lowercase()) {
            "write", "save" -> {
                val text = parameters["text"] as? String ?: ""
                val existing = prefs.getString("notes", "") ?: ""
                val updated = if (existing.isBlank()) text else "$existing\n• $text"
                prefs.edit().putString("notes", updated).apply()
                ToolResult.Success("Directive stored in memory scratchpad: '$text'")
            }
            "read", "list" -> {
                val existing = prefs.getString("notes", "No active memos in scratchpad.") ?: ""
                ToolResult.Success(existing)
            }
            "clear" -> {
                prefs.edit().clear().apply()
                ToolResult.Success("Scratchpad memory flushed.")
            }
            else -> ToolResult.Failure("Unknown scratchpad action: $action")
        }
    }
}
