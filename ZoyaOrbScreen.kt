package com.example.zoyaassistant.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.zoyaassistant.ui.AssistantState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ZoyaOrbScreen(
    state: AssistantState,
    micAmplitude: Float,
    outputAmplitude: Float,
    isWakeWordArmed: Boolean,
    onOrbTap: () -> Unit,
    onToggleWakeWord: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "zoya_orb")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    val breathScale = remember { Animatable(1f) }
    LaunchedEffect(state, micAmplitude, outputAmplitude) {
        val target = when (state) {
            AssistantState.IDLE -> 1.04f
            AssistantState.LISTENING -> 1f + (micAmplitude * 0.35f)
            AssistantState.THINKING -> 1.12f
            AssistantState.SPEAKING -> 1f + (outputAmplitude * 0.42f)
        }
        breathScale.animateTo(
            targetValue = target,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF06070B))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Central Voice Presence Orb (zero text-chat UI)
        Canvas(
            modifier = Modifier
                .size(300.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onOrbTap
                )
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension * 0.28f * breathScale.value

            val primaryColor = when (state) {
                AssistantState.IDLE -> Color(0xFF38BDF8)
                AssistantState.LISTENING -> Color(0xFF22D3EE)
                AssistantState.THINKING -> Color(0xFFA78BFA)
                AssistantState.SPEAKING -> Color(0xFF818CF8)
            }

            // Ambient halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.28f), Color.Transparent),
                    center = center,
                    radius = baseRadius * 1.9f
                ),
                radius = baseRadius * 1.9f,
                center = center
            )

            // Thinking pulsing ring
            if (state == AssistantState.THINKING) {
                drawArc(
                    color = primaryColor,
                    startAngle = Math.toDegrees(phase.toDouble()).toFloat(),
                    sweepAngle = 220f,
                    useCenter = false,
                    style = Stroke(width = 4.dp.toPx())
                )
            }

            // Reactive harmonic contour for Listening / Speaking
            val waveIntensity = when (state) {
                AssistantState.LISTENING -> 6f + micAmplitude * 26f
                AssistantState.SPEAKING -> 8f + outputAmplitude * 32f
                else -> 3f
            }

            val path = Path()
            val points = 72
            for (i in 0..points) {
                val angle = (i.toFloat() / points) * (2f * PI).toFloat()
                val harmonic = sin(angle * 4f + phase * 2f) * waveIntensity
                val r = baseRadius + harmonic
                val x = center.x + cos(angle) * r
                val y = center.y + sin(angle) * r
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()

            drawPath(
                path = path,
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFE0F2FE), primaryColor, Color(0xFF1E1B4B)),
                    center = center,
                    radius = baseRadius * 1.2f
                )
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = when (state) {
                    AssistantState.IDLE -> if (isWakeWordArmed) "Say "Zoya" or tap the orb" else "Tap the orb to talk"
                    AssistantState.LISTENING -> "Listening"
                    AssistantState.THINKING -> "Executing"
                    AssistantState.SPEAKING -> "Zoya"
                },
                color = Color(0xFF94A3B8),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onToggleWakeWord) {
                Text(
                    text = if (isWakeWordArmed) "Wake-word standby active" else "Enable wake-word standby",
                    color = Color(0xFF38BDF8),
                    fontSize = 12.sp
                )
            }
        }
    }
}
