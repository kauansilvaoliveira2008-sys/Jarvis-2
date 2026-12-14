package com.j2assistant.app.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.j2assistant.app.ai.BackendProxyProvider
import com.j2assistant.app.ai.FirebaseAiLogicProvider
import com.j2assistant.app.audio.TextToSpeechEngine
import com.j2assistant.app.audio.VoiceInputManager
import com.j2assistant.app.memory.ChatMessage
import com.j2assistant.app.memory.ConversationMemory
import com.j2assistant.app.memory.MessageRole
import com.j2assistant.app.ui.components.HolographicMessageBubble
import com.j2assistant.app.ui.components.QuantumCoreVisualizer
import com.j2assistant.app.ui.theme.J2DarkBackground
import com.j2assistant.app.ui.theme.J2GlowBlue
import com.j2assistant.app.ui.theme.J2PrimaryCyan
import com.j2assistant.app.ui.theme.J2Surface
import com.j2assistant.app.ui.theme.J2SurfaceVariant
import com.j2assistant.app.ui.theme.J2TextPrimary
import com.j2assistant.app.ui.theme.J2TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAssistantScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val messages by ConversationMemory.messages.collectAsState()
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }
    var showPersonalitySheet by remember { mutableStateOf(false) }
    var showToolsSheet by remember { mutableStateOf(false) }

    val voiceManager = remember { VoiceInputManager(context) }
    val isListening by voiceManager.isListening.collectAsState()
    val amplitude by voiceManager.rmsAmplitude.collectAsState()

    val ttsEngine = remember { TextToSpeechEngine(context) }
    val aiEngine = remember { FirebaseAiLogicProvider() } // Uses Firebase App Check + Vertex AI

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "J-2 ASSISTANT",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = J2PrimaryCyan
                        )
                        Text(
                            text = if (isThinking) "NEURAL PROCESSING..." else "SYSTEM ONLINE",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = if (isThinking) J2GlowBlue else J2TextSecondary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showToolsSheet = true }) {
                        Icon(Icons.Default.Tune, contentDescription = "Tools", tint = J2PrimaryCyan)
                    }
                    IconButton(onClick = { showPersonalitySheet = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Personality", tint = J2TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = J2DarkBackground)
            )
        },
        containerColor = J2DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Quantum Core Pulsing Visualizer Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                QuantumCoreVisualizer(
                    amplitude = if (isListening) amplitude else 0f,
                    isThinking = isThinking
                )
            }

            // Chat Message Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(messages, key = { it.id }) { msg ->
                    HolographicMessageBubble(message = msg)
                }
            }

            // Input Control Console
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(J2Surface)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Voice Recognition Mic
                IconButton(
                    onClick = {
                        if (isListening) {
                            voiceManager.stopListening()
                        } else {
                            voiceManager.startListening { voiceText ->
                                inputText = voiceText
                            }
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isListening) J2PrimaryCyan else J2SurfaceVariant)
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Voice Input",
                        tint = if (isListening) J2DarkBackground else J2PrimaryCyan
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Text Input Field
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = if (isListening) "Listening..." else "Enter directive...",
                            color = J2TextSecondary,
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = J2DarkBackground,
                        unfocusedContainerColor = J2DarkBackground,
                        focusedTextColor = J2TextPrimary,
                        unfocusedTextColor = J2TextPrimary,
                        focusedIndicatorColor = J2PrimaryCyan,
                        unfocusedIndicatorColor = J2SurfaceVariant
                    ),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Send Button
                IconButton(
                    onClick = {
                        val query = inputText.trim()
                        if (query.isNotBlank() && !isThinking) {
                            inputText = ""
                            val userMsg = ChatMessage(role = MessageRole.USER, content = query)
                            ConversationMemory.addMessage(userMsg)

                            isThinking = true
                            scope.launch {
                                val result = aiEngine.generateResponse(prompt = query, history = messages)
                                isThinking = false
                                result.onSuccess { responseText ->
                                    ConversationMemory.addMessage(
                                        ChatMessage(role = MessageRole.ASSISTANT, content = responseText)
                                    )
                                    ttsEngine.speak(responseText)
                                }.onFailure { error ->
                                    ConversationMemory.addMessage(
                                        ChatMessage(role = MessageRole.ASSISTANT, content = "Subsystem error: ${error.localizedMessage}")
                                    )
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(J2PrimaryCyan)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = J2DarkBackground)
                }
            }
        }
    }
}
