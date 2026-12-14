package com.j2assistant.app.personality

data class PersonalityConfig(
    val title: String = "Sir",
    val tone: String = "Sophisticated & Analytical",
    val verbosity: String = "Concise & Precise",
    val voicePitch: Float = 1.0f,
    val voiceSpeed: Float = 1.0f,
    val customSystemInstruction: String = ""
) {
    val isCustomized: Boolean
        get() = customSystemInstruction.isNotBlank()
}
