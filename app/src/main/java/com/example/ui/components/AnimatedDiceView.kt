package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.BoardTheme
import com.example.game.TokenPalette

@Composable
fun AnimatedDiceView(
    faceValue: Int,
    isRolling: Boolean,
    isReadyToRoll: Boolean,
    theme: BoardTheme,
    accentPalette: TokenPalette,
    size: Dp = 76.dp,
    onRoll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inf = rememberInfiniteTransition(label = "dice_inf")
    val spinZ by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Restart),
        label = "dice_spin_z",
    )
    val tiltX by inf.animateFloat(
        initialValue = -28f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(tween(240, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dice_tilt_x",
    )
    val readyPulse by inf.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(720, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dice_ready",
    )
    val bounceScale by animateFloatAsState(
        targetValue = if (isRolling) 1.16f else if (isReadyToRoll) readyPulse else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
        label = "dice_scale",
    )

    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .size(size + 12.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                if (isReadyToRoll) accentPalette.main.copy(alpha = 0.20f)
                else Color.Transparent
            )
            .clickable(
                enabled = isReadyToRoll,
                interactionSource = remember { MutableInteractionSource() },
                indication = androidx.compose.material3.ripple(bounded = true, color = accentPalette.main),
                onClick = onRoll,
            )
            .padding(6.dp)
            .testTag("dice_roll_button"),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = bounceScale
                    scaleY = bounceScale
                    rotationZ = if (isRolling) spinZ else 0f
                    rotationX = if (isRolling) tiltX else 0f
                    rotationY = if (isRolling) -tiltX * 0.8f else 0f
                    cameraDistance = 12f * density
                }
                .shadow(
                    elevation = if (isRolling) 14.dp else 7.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.35f),
                    spotColor = Color.Black.copy(alpha = 0.35f),
                ),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                val cr = w * 0.24f

                // Bottom beveled wooden edge lip
                drawRoundRect(
                    color = theme.dieBorder,
                    topLeft = Offset(0f, h * 0.06f),
                    size = Size(w, h * 0.94f),
                    cornerRadius = CornerRadius(cr, cr),
                )
                // Main polished ivory face
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White, theme.dieBg),
                        start = Offset(0f, 0f),
                        end = Offset(w, h),
                    ),
                    topLeft = Offset(0f, 0f),
                    size = Size(w, h * 0.91f),
                    cornerRadius = CornerRadius(cr, cr),
                )
                // Accent border when ready to roll
                drawRoundRect(
                    color = if (isReadyToRoll) accentPalette.main else theme.dieBorder,
                    topLeft = Offset(1.5f, 1.5f),
                    size = Size(w - 3f, h * 0.91f - 3f),
                    cornerRadius = CornerRadius(cr, cr),
                    style = Stroke(width = if (isReadyToRoll) 5.5f else 2.5f),
                )

                // Recessed pips
                val pipR = w * 0.095f
                val faceH = h * 0.91f
                val l = w * 0.26f
                val m = w * 0.50f
                val r = w * 0.74f
                val t = faceH * 0.25f
                val cy = faceH * 0.50f
                val b = faceH * 0.75f

                val pipPositions = when (faceValue.coerceIn(1, 6)) {
                    1 -> listOf(Offset(m, cy))
                    2 -> listOf(Offset(l, t), Offset(r, b))
                    3 -> listOf(Offset(l, t), Offset(m, cy), Offset(r, b))
                    4 -> listOf(Offset(l, t), Offset(r, t), Offset(l, b), Offset(r, b))
                    5 -> listOf(Offset(l, t), Offset(r, t), Offset(m, cy), Offset(l, b), Offset(r, b))
                    else -> listOf(Offset(l, t), Offset(r, t), Offset(l, cy), Offset(r, cy), Offset(l, b), Offset(r, b))
                }
                val pipColor = when (faceValue) {
                    1 -> Color(0xFFD63638)
                    6 -> accentPalette.main
                    else -> theme.diePip
                }
                pipPositions.forEach { pos ->
                    drawCircle(
                        color = pipColor.copy(alpha = 0.22f),
                        radius = pipR * 1.15f,
                        center = Offset(pos.x, pos.y + 1.5f),
                    )
                    drawCircle(
                        color = pipColor,
                        radius = pipR,
                        center = pos,
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.28f),
                        radius = pipR * 0.28f,
                        center = Offset(pos.x - pipR * 0.28f, pos.y - pipR * 0.28f),
                    )
                }
            }
        }
    }
}
