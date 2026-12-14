package com.j2assistant.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.j2assistant.app.tools.ToolRegistry
import com.j2assistant.app.tools.ToolResult
import com.j2assistant.app.ui.theme.J2DarkBackground
import com.j2assistant.app.ui.theme.J2GlowBlue
import com.j2assistant.app.ui.theme.J2PrimaryCyan
import com.j2assistant.app.ui.theme.J2Surface
import com.j2assistant.app.ui.theme.J2SurfaceVariant
import com.j2assistant.app.ui.theme.J2TextPrimary
import com.j2assistant.app.ui.theme.J2TextSecondary
import kotlinx.coroutines.launch

@Composable
fun ToolsScreen() {
    val tools by ToolRegistry.toolsFlow.collectAsState()
    val scope = rememberCoroutineScope()
    var executionOutput by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(J2DarkBackground)
            .padding(16.dp)
    ) {
        Text(
            text = "MODULAR TOOLS & INTEGRATIONS",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = J2PrimaryCyan
        )
        Text(
            text = "Dynamic plug-and-play capability registry. Integrations execute autonomously without rebuilding the core app.",
            fontSize = 12.sp,
            color = J2TextSecondary,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        executionOutput?.let { out ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(J2SurfaceVariant)
                    .border(1.dp, J2PrimaryCyan, RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Text(text = out, color = J2PrimaryCyan, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(tools) { tool ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(J2Surface)
                        .border(1.dp, J2GlowBlue.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = tool.name, color = J2TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = tool.description, color = J2TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                            if (tool.requiredPermissions.isNotEmpty()) {
                                Text(
                                    text = "Permissions: ${tool.requiredPermissions.joinToString { it.substringAfterLast('.') }}",
                                    color = J2GlowBlue,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                scope.launch {
                                    val res = tool.execute()
                                    executionOutput = when (res) {
                                        is ToolResult.Success -> "[${tool.name}]: ${res.message}"
                                        is ToolResult.Failure -> "[ERROR]: ${res.error}"
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = J2SurfaceVariant)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Test", tint = J2PrimaryCyan)
                        }
                    }
                }
            }
        }
    }
}
