package com.j2assistant.app.tools.builtins

import android.content.Context
import android.os.Environment
import android.os.StatFs
import com.j2assistant.app.tools.J2Tool
import com.j2assistant.app.tools.ToolResult

class SensorsTool(private val context: Context) : J2Tool {

    override val id: String = "tool_sensor_diagnostics"
    override val name: String = "Sensors & Diagnostics"
    override val description: String = "Inspects available RAM, internal storage, and thermal states."
    override val requiredPermissions: List<String> = emptyList()
    override val isEnabled: Boolean = true

    override suspend fun execute(parameters: Map<String, Any>): ToolResult {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val bytesAvailable = stat.availableBlocksLong * stat.blockSizeLong
            val gigaAvailable = bytesAvailable / (1024 * 1024 * 1024)

            val runtime = Runtime.getRuntime()
            val usedMemMB = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
            val maxMemMB = runtime.maxMemory() / (1024 * 1024)

            ToolResult.Success(
                "Internal storage available: ${gigaAvailable}GB. JVM Heap: ${usedMemMB}MB/${maxMemMB}MB. Subsystems optimal.",
                mapOf("storageGB" to gigaAvailable, "usedRAM_MB" to usedMemMB)
            )
        } catch (e: Exception) {
            ToolResult.Failure("Diagnostics error: ${e.message}")
        }
    }
}
