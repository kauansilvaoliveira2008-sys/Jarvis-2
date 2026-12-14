package com.j2assistant.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.j2assistant.app.personality.PersonalityConfig
import com.j2assistant.app.personality.PersonalityModule
import com.j2assistant.app.ui.theme.J2DarkBackground
import com.j2assistant.app.ui.theme.J2GlowBlue
import com.j2assistant.app.ui.theme.J2PrimaryCyan
import com.j2assistant.app.ui.theme.J2Surface
import com.j2assistant.app.ui.theme.J2SurfaceVariant
import com.j2assistant.app.ui.theme.J2TextPrimary
import com.j2assistant.app.ui.theme.J2TextSecondary

@Composable
fun PersonalitySettingsScreen(onDismiss: () -> Unit) {
    val currentConfig by PersonalityModule.configFlow.collectAsState()

    var customInstructions by remember(currentConfig) {
        mutableStateOf(currentConfig.customSystemInstruction)
    }
    var title by remember(currentConfig) { mutableStateOf(currentConfig.title) }
    var voicePitch by remember(currentConfig) { mutableFloatStateOf(currentConfig.voicePitch) }
    var voiceSpeed by remember(currentConfig) { mutableFloatStateOf(currentConfig.voiceSpeed) }
    var savedMessage by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(J2DarkBackground)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "PERSONALITY & SYSTEM INSTRUCTIONS",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = J2PrimaryCyan
        )
        Text(
            text = "Insert your customized instructions here. They are preserved exactly and injected into every conversation turn.",
            fontSize = 12.sp,
            color = J2TextSecondary,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        // Title Field
        Text(text = "USER ADDRESS TITLE", color = J2TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = { Text("e.g. Sir, Commander, Boss") },
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp),
            shape = RoundedCornerShape(10.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = J2Surface,
                unfocusedContainerColor = J2Surface,
                focusedTextColor = J2TextPrimary,
                unfocusedTextColor = J2TextPrimary
            )
        )

        // Custom System Instruction Input
        Text(
            text = "CUSTOM SYSTEM PROMPT (EXACT INSTRUCTIONS)",
            color = J2PrimaryCyan,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        OutlinedTextField(
            value = customInstructions,
            onValueChange = {
                customInstructions = it
                savedMessage = false
            },
            placeholder = {
                Text(
                    text = "Paste your original instructions here... E.g. 'You are my loyal assistant... Always provide detailed step-by-step reasoning.'",
                    color = J2TextSecondary,
                    fontSize = 12.sp
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .padding(top = 6.dp, bottom = 16.dp),
            shape = RoundedCornerShape(10.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = J2Surface,
                unfocusedContainerColor = J2Surface,
                focusedTextColor = J2TextPrimary,
                unfocusedTextColor = J2TextPrimary,
                focusedIndicatorColor = J2PrimaryCyan,
                unfocusedIndicatorColor = J2SurfaceVariant
            )
        )

        // Voice Controls
        Text(text = "VOICE PITCH: ${String.format("%.1f", voicePitch)}x", color = J2TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        Slider(
            value = voicePitch,
            onValueChange = { voicePitch = it },
            valueRange = 0.5f..1.5f,
            colors = SliderDefaults.colors(thumbColor = J2PrimaryCyan, activeTrackColor = J2PrimaryCyan)
        )

        Text(text = "VOICE SPEED: ${String.format("%.1f", voiceSpeed)}x", color = J2TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        Slider(
            value = voiceSpeed,
            onValueChange = { voiceSpeed = it },
            valueRange = 0.5f..1.5f,
            colors = SliderDefaults.colors(thumbColor = J2PrimaryCyan, activeTrackColor = J2PrimaryCyan)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Save & Reset Action Buttons
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    PersonalityModule.saveConfig(
                        PersonalityConfig(
                            title = title,
                            voicePitch = voicePitch,
                            voiceSpeed = voiceSpeed,
                            customSystemInstruction = customInstructions
                        )
                    )
                    savedMessage = true
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = J2PrimaryCyan)
            ) {
                Text("SAVE DIRECTIVES", color = J2DarkBackground, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.width(12.dp))

            OutlinedButton(
                onClick = {
                    PersonalityModule.resetToDefaults()
                    savedMessage = false
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("RESET", color = J2TextSecondary)
            }
        }

        if (savedMessage) {
            Text(
                text = "✓ Core personality directives stored permanently.",
                color = J2PrimaryCyan,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}
