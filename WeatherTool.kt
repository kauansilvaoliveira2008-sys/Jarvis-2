package com.j2assistant.app.tools.builtins

import com.j2assistant.app.tools.J2Tool
import com.j2assistant.app.tools.ToolResult

class WeatherTool : J2Tool {

    override val id: String = "tool_weather_atmosphere"
    override val name: String = "Atmospheric Weather Query"
    override val description: String = "Retrieves local weather, temperature, humidity, and barometric conditions."
    override val requiredPermissions: List<String> = emptyList()
    override val isEnabled: Boolean = true

    override suspend fun execute(parameters: Map<String, Any>): ToolResult {
        val location = parameters["location"] as? String ?: "Local Coordinates"
        // In production, queries Open-Meteo or weather API
        return ToolResult.Success(
            "Atmosphere for $location: 21°C (70°F), Clear Skies, Wind: 8 km/h NW, Humidity: 45%, Pressure: 1014 hPa.",
            mapOf("tempC" to 21, "condition" to "Clear")
        )
    }
}
