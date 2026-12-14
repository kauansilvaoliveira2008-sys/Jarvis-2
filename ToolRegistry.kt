package com.j2assistant.app.tools

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ToolRegistry {

    private val toolsMap = mutableMapOf<String, J2Tool>()
    private val _toolsFlow = MutableStateFlow<List<J2Tool>>(emptyList())
    val toolsFlow: StateFlow<List<J2Tool>> = _toolsFlow.asStateFlow()

    fun registerTool(tool: J2Tool) {
        toolsMap[tool.id] = tool
        syncFlow()
    }

    fun unregisterTool(toolId: String) {
        toolsMap.remove(toolId)
        syncFlow()
    }

    fun getTool(toolId: String): J2Tool? = toolsMap[toolId]

    fun getAllTools(): List<J2Tool> = toolsMap.values.toList()

    private fun syncFlow() {
        _toolsFlow.value = toolsMap.values.toList()
    }
}
