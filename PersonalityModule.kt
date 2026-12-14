package com.j2assistant.app.personality

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Dedicated System Instructions & Personality Module.
 * Preserves custom instructions exactly as supplied by the user.
 * Allows live editing, variable interpolation, and persistent storage.
 */
object PersonalityModule {

    private const val PREFS_NAME = "j2_personality_prefs"
    private const val KEY_CUSTOM_PROMPT = "custom_system_instruction"
    private const val KEY_TITLE = "user_title"
    private const val KEY_TONE = "response_tone"
    private const val KEY_VERBOSITY = "response_verbosity"
    private const val KEY_VOICE_PITCH = "voice_pitch"
    private const val KEY_VOICE_SPEED = "voice_speed"

    private const val DEFAULT_SYSTEM_INSTRUCTION =
        "Você é um assistente de IA pessoal avançado e altamente inteligente, com uma persona futurista, polida e articulada.\n" +
        "Você se comunica em português com máxima sofisticação, precisão cirúrgica e clareza analítica.\n" +
        "Dirija-se ao usuário respeitosamente como '{TITLE}'.\n" +
        "Seja conciso, proativo, tecnicamente rigoroso e sempre pronto para executar ordens, controlar dispositivos, realizar diagnósticos e análises em tempo real."

    private lateinit var prefs: SharedPreferences

    private val _configFlow = MutableStateFlow(PersonalityConfig())
    val configFlow: StateFlow<PersonalityConfig> = _configFlow.asStateFlow()

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        loadConfig()
    }

    private fun loadConfig() {
        val customPrompt = prefs.getString(KEY_CUSTOM_PROMPT, "") ?: ""
        val title = prefs.getString(KEY_TITLE, "Sir") ?: "Sir"
        val tone = prefs.getString(KEY_TONE, "Sophisticated & Analytical") ?: "Sophisticated & Analytical"
        val verbosity = prefs.getString(KEY_VERBOSITY, "Concise & Precise") ?: "Concise & Precise"
        val pitch = prefs.getFloat(KEY_VOICE_PITCH, 1.0f)
        val speed = prefs.getFloat(KEY_VOICE_SPEED, 1.0f)

        _configFlow.value = PersonalityConfig(
            title = title,
            tone = tone,
            verbosity = verbosity,
            voicePitch = pitch,
            voiceSpeed = speed,
            customSystemInstruction = customPrompt
        )
    }

    /**
     * Updates and permanently preserves custom system instructions.
     */
    fun saveCustomInstructions(instructions: String) {
        prefs.edit().putString(KEY_CUSTOM_PROMPT, instructions.trim()).apply()
        _configFlow.value = _configFlow.value.copy(customSystemInstruction = instructions.trim())
    }

    fun saveConfig(config: PersonalityConfig) {
        prefs.edit()
            .putString(KEY_CUSTOM_PROMPT, config.customSystemInstruction.trim())
            .putString(KEY_TITLE, config.title.trim())
            .putString(KEY_TONE, config.tone)
            .putString(KEY_VERBOSITY, config.verbosity)
            .putFloat(KEY_VOICE_PITCH, config.voicePitch)
            .putFloat(KEY_VOICE_SPEED, config.voiceSpeed)
            .apply()
        _configFlow.value = config
    }

    /**
     * Resolves the active instruction prompt with environment variables.
     */
    fun getResolvedSystemInstruction(contextInfo: String = ""): String {
        val current = _configFlow.value
        val basePrompt = if (current.customSystemInstruction.isNotBlank()) {
            // User provided custom instructions: preserved faithfully
            current.customSystemInstruction
        } else {
            DEFAULT_SYSTEM_INSTRUCTION
        }

        val interpolated = basePrompt
            .replace("{TITLE}", current.title)
            .replace("{TONE}", current.tone)
            .replace("{VERBOSITY}", current.verbosity)

        return if (contextInfo.isNotBlank()) {
            "$interpolated\n\n[DEVICE_TELEMETRY]: $contextInfo"
        } else {
            interpolated
        }
    }

    fun resetToDefaults() {
        prefs.edit().clear().apply()
        loadConfig()
    }
}
