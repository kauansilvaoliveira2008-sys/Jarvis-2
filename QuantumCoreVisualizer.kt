package com.j2assistant.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.j2assistant.app.ui.theme.J2GlowBlue
import com.j2assistant.app.ui.theme.J2PrimaryCyan
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QuantumCoreVisualizer(
    modifier: Modifier = Modifier,
    amplitude: Float = 0f,
    isThinking: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "quantum_rotation")

    val outerRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isThinking) 4000 else 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_ring"
    )

    val innerRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isThinking) 3000 else 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_ring"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_pulse"
    )

    Box(
        modifier = modifier.size(160.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.width / 2.4f

            // Outer Orbit Ring (Segmented)
            drawCircle(
                color = J2GlowBlue.copy(alpha = 0.4f),
                radius = baseRadius,
                center = center,
                style = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(30f, 15f), outerRotation)
                )
            )

            // Middle Glowing Orbital Ring
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(J2PrimaryCyan, J2GlowBlue, J2PrimaryCyan.copy(alpha = 0.2f), J2PrimaryCyan),
                    center = center
                ),
                radius = baseRadius * 0.75f,
                center = center,
                style = Stroke(
                    width = 3.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(45f, 25f), innerRotation)
                )
            )

            // Inner Quantum Pulse Core
            val dynamicCoreRadius = (baseRadius * 0.4f) * (pulseScale + (amplitude * 0.5f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White,
                        J2PrimaryCyan,
                        J2GlowBlue.copy(alpha = 0.6f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = dynamicCoreRadius * 1.6f
                ),
                radius = dynamicCoreRadius,
                center = center
            )

            // 8 Radial Orbital Node Ticks
            val numNodes = 8
            for (i in 0 until numNodes) {
                val angle = Math.toRadians((outerRotation + (i * 360f / numNodes)).toDouble())
                val nodeX = center.x + (baseRadius * 0.9f * cos(angle)).toFloat()
                val nodeY = center.y + (baseRadius * 0.9f * sin(angle)).toFloat()
                drawCircle(
                    color = J2PrimaryCyan,
                    radius = 3.dp.toPx(),
                    center = Offset(nodeX, nodeY)
                )
            }
        }
    }
}
