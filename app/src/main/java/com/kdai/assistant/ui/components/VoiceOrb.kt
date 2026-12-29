package com.kdai.assistant.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kdai.assistant.ui.theme.ElectricBlue
import com.kdai.assistant.ui.theme.NeonPurple

enum class OrbState(val label: String, val periodMs: Int) {
    Idle("Idle", 3200),
    Listening("Listening", 1400),
    Thinking("Thinking", 900),
    Speaking("Speaking", 1100)
}

@Composable
fun VoiceOrb(
    modifier: Modifier = Modifier,
    orbSize: Dp = 220.dp,
    state: OrbState = OrbState.Idle
) {
    val t = rememberInfiniteTransition(label = "orb")
    val pulse by t.animateFloat(
        initialValue = 0.92f, targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            tween(state.periodMs, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val rot by t.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing)),
        label = "rot"
    )
    Box(
        modifier = modifier
            .size(orbSize)
            .semantics { contentDescription = "KD AI voice orb, ${state.label}" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        NeonPurple.copy(alpha = 0.5f),
                        ElectricBlue.copy(alpha = 0.22f),
                        Color.Transparent),
                    center = center, radius = r
                ),
                radius = r * pulse
            )
            val core = r * 0.52f * pulse
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFE9D5FF), NeonPurple, ElectricBlue, Color(0xFF0A1030)),
                    center = center, radius = core
                ),
                radius = core, center = center
            )
            val d = r * 2f * 0.78f
            rotate(rot, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(ElectricBlue, NeonPurple, ElectricBlue), center),
                    startAngle = 0f, sweepAngle = 300f, useCenter = false,
                    topLeft = Offset(center.x - d / 2f, center.y - d / 2f),
                    size = Size(d, d),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

/** Live audio waveform. [level] is 0..1 and comes from the microphone. */
@Composable
fun Waveform(level: Float, modifier: Modifier = Modifier) {
    val bars = remember { mutableStateListOf<Float>().apply { repeat(32) { add(0f) } } }
    LaunchedEffect(level) {
        bars.add(level)
        while (bars.size > 32) bars.removeAt(0)
    }
    Canvas(modifier) {
        val w = size.width / bars.size
        bars.forEachIndexed { i, v ->
            val h = (4.dp.toPx() + v * size.height).coerceAtMost(size.height)
            drawRoundRect(
                color = lerp(ElectricBlue, NeonPurple, i / bars.size.toFloat()),
                topLeft = Offset(i * w + w * 0.2f, (size.height - h) / 2f),
                size = Size(w * 0.6f, h),
                cornerRadius = CornerRadius(w * 0.3f)
            )
        }
    }
}
