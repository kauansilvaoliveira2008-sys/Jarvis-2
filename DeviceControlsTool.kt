package com.j2assistant.app.tools.builtins

import android.Manifest
import android.content.Context
import android.hardware.camera2.CameraManager
import android.os.BatteryManager
import android.os.VibrationEffect
import android.os.Vibrator
import com.j2assistant.app.tools.J2Tool
import com.j2assistant.app.tools.ToolResult

class DeviceControlsTool(private val context: Context) : J2Tool {

    override val id: String = "tool_device_controls"
    override val name: String = "Device Hardware Controls"
    override val description: String = "Controls device flashlight, battery telemetry, and haptic feedback."
    override val requiredPermissions: List<String> = listOf(
        Manifest.permission.CAMERA,
        Manifest.permission.VIBRATE
    )
    override val isEnabled: Boolean = true

    private var isTorchOn: Boolean = false

    override suspend fun execute(parameters: Map<String, Any>): ToolResult {
        val action = parameters["action"] as? String ?: "battery"
        return when (action.lowercase()) {
            "torch_toggle", "flashlight" -> toggleTorch()
            "vibrate", "haptic" -> triggerHaptic()
            "battery" -> queryBattery()
            else -> ToolResult.Failure("Unknown device action: $action")
        }
    }

    private fun toggleTorch(): ToolResult {
        return try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cameraManager.cameraIdList.firstOrNull() ?: return ToolResult.Failure("No camera flash found")
            isTorchOn = !isTorchOn
            cameraManager.setTorchMode(cameraId, isTorchOn)
            ToolResult.Success(if (isTorchOn) "Flashlight illuminated." else "Flashlight extinguished.")
        } catch (e: Exception) {
            ToolResult.Failure("Torch control failed: ${e.message}")
        }
    }

    private fun triggerHaptic(): ToolResult {
        return try {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            vibrator.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE))
            ToolResult.Success("Haptic pulse transmitted.")
        } catch (e: Exception) {
            ToolResult.Failure("Vibration error: ${e.message}")
        }
    }

    private fun queryBattery(): ToolResult {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val isCharging = bm.isCharging
        return ToolResult.Success(
            "Battery at $level% - ${if (isCharging) "Power charging" else "On internal power"}.",
            mapOf("level" to level, "charging" to isCharging)
        )
    }
}
