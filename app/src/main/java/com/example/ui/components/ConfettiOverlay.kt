package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val xFrac: Float,
    val startYFrac: Float,
    val speed: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val phase: Float,
    val sizeDp: Float,
    val spinSpeed: Float,
    val color: Color,
    val isCircle: Boolean,
)

@Composable
fun ConfettiOverlay(
    modifier: Modifier = Modifier,
) {
    val pieces = remember {
        val rng = Random(42L)
        val palette = listOf(
            Color(0xFFD9383A),
            Color(0xFF1F9A55),
            Color(0xFFF3C038),
            Color(0xFF256BCE),
            Color(0xFFFF7A59),
            Color(0xFFE0579B),
            Color(0xFFFFE599),
        )
        List(85) {
            ConfettiPiece(
                xFrac = rng.nextFloat(),
                startYFrac = -rng.nextFloat() * 1.1f,
                speed = 0.22f + rng.nextFloat() * 0.28f,
                swayAmp = 14f + rng.nextFloat() * 28f,
                swayFreq = 1.6f + rng.nextFloat() * 2.5f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                sizeDp = 7f + rng.nextFloat() * 7f,
                spinSpeed = (rng.nextFloat() - 0.5f) * 340f,
                color = palette[rng.nextInt(palette.size)],
                isCircle = rng.nextFloat() < 0.25f,
            )
        }
    }

    var startNanos by remember { mutableLongStateOf(0L) }
    var elapsedSec by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { frame ->
                if (startNanos == 0L) startNanos = frame
                elapsedSec = frame - startNanos
            }
        }
    }

    val t = elapsedSec / 1_000_000_000f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val density = this.density

        for (p in pieces) {
            val cycle = ((t * p.speed + (1f + p.startYFrac)) % 1.4f) - 0.2f
            val py = cycle * h
            val sway = sin(t * p.swayFreq + p.phase) * p.swayAmp * density
            val px = p.xFrac * w + sway
            val s = p.sizeDp * density
            val tilt = p.phase + t * p.spinSpeed

            if (p.isCircle) {
                drawCircle(p.color, s * 0.45f, Offset(px, py))
            } else {
                val flutterScaleY = (0.35f + 0.65f * kotlin.math.abs(cos(t * p.swayFreq * 1.4f + p.phase)))
                rotate(degrees = tilt, pivot = Offset(px, py)) {
                    drawRect(
                        color = p.color,
                        topLeft = Offset(px - s * 0.55f, py - s * 0.28f * flutterScaleY),
                        size = Size(s * 1.1f, s * 0.56f * flutterScaleY),
                    )
                }
            }
        }
    }
}
