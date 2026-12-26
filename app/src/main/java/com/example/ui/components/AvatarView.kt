package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.game.AvatarCatalog

@Composable
fun AvatarView(
    avatarId: String,
    size: Dp = 48.dp,
    borderColor: Color = Color.White,
    borderWidth: Dp = 2.dp,
    modifier: Modifier = Modifier,
) {
    val option = AvatarCatalog.byId(avatarId)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(option.bgColor)
            .border(borderWidth, borderColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (option.drawableRes != null) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(option.drawableRes)
            } else null
            AsyncImage(
                model = option.drawableRes,
                contentDescription = "${option.label} avatar",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(size * 0.12f)
            ) {
                drawCharmAvatar(option.id)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCharmAvatar(id: String) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val r = w * 0.37f
    val eyeInk = Color(0xFF2B1A12)
    val blush = Color(0xFFF79C96).copy(alpha = 0.6f)

    when (id) {
        "bear" -> {
            val fur = Color(0xFF8F5A34)
            val innerEar = Color(0xFFD9A982)
            val muzzle = Color(0xFFF2D3B1)
            // Ears
            drawCircle(fur, r * 0.36f, Offset(cx - r * 0.68f, cy - r * 0.68f))
            drawCircle(fur, r * 0.36f, Offset(cx + r * 0.68f, cy - r * 0.68f))
            drawCircle(innerEar, r * 0.2f, Offset(cx - r * 0.68f, cy - r * 0.68f))
            drawCircle(innerEar, r * 0.2f, Offset(cx + r * 0.68f, cy - r * 0.68f))
            // Face
            drawCircle(fur, r, Offset(cx, cy + r * 0.08f))
            // Muzzle
            drawOval(muzzle, Offset(cx - r * 0.42f, cy + r * 0.08f), Size(r * 0.84f, r * 0.56f))
            drawCuteFace(cx, cy + r * 0.08f, r, eyeInk, blush, Color(0xFF452414))
        }

        "bunny" -> {
            val fur = Color(0xFFFFFBF7)
            val earPink = Color(0xFFF6B5C6)
            // Ears
            drawOval(fur, Offset(cx - r * 0.64f, h * 0.01f), Size(r * 0.46f, r * 1.05f))
            drawOval(fur, Offset(cx + r * 0.18f, h * 0.01f), Size(r * 0.46f, r * 1.05f))
            drawOval(earPink, Offset(cx - r * 0.52f, h * 0.10f), Size(r * 0.22f, r * 0.72f))
            drawOval(earPink, Offset(cx + r * 0.30f, h * 0.10f), Size(r * 0.22f, r * 0.72f))
            // Face
            drawCircle(fur, r * 0.92f, Offset(cx, cy + r * 0.22f))
            drawCuteFace(cx, cy + r * 0.22f, r * 0.92f, eyeInk, blush, Color(0xFFE87E98))
        }

        "cat" -> {
            val fur = Color(0xFFF0984B)
            val stripe = Color(0xFFD67326)
            val earPink = Color(0xFFFFC2B4)
            // Triangle ears
            val leftEar = Path().apply {
                moveTo(cx - r * 0.85f, cy - r * 0.1f)
                lineTo(cx - r * 0.75f, cy - r * 1.0f)
                lineTo(cx - r * 0.15f, cy - r * 0.65f)
                close()
            }
            val rightEar = Path().apply {
                moveTo(cx + r * 0.85f, cy - r * 0.1f)
                lineTo(cx + r * 0.75f, cy - r * 1.0f)
                lineTo(cx + r * 0.15f, cy - r * 0.65f)
                close()
            }
            drawPath(leftEar, fur)
            drawPath(rightEar, fur)
            drawCircle(earPink, r * 0.17f, Offset(cx - r * 0.55f, cy - r * 0.58f))
            drawCircle(earPink, r * 0.17f, Offset(cx + r * 0.55f, cy - r * 0.58f))
            // Face
            drawCircle(fur, r, Offset(cx, cy + r * 0.12f))
            // Forehead stripes
            drawRoundRect(
                color = stripe,
                topLeft = Offset(cx - r * 0.08f, cy - r * 0.72f),
                size = Size(r * 0.16f, r * 0.36f),
                cornerRadius = CornerRadius(r * 0.08f, r * 0.08f),
            )
            // Whiskers
            drawLine(eyeInk, Offset(cx - r * 0.48f, cy + r * 0.25f), Offset(cx - r * 0.96f, cy + r * 0.18f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
            drawLine(eyeInk, Offset(cx + r * 0.48f, cy + r * 0.25f), Offset(cx + r * 0.96f, cy + r * 0.18f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
            drawCuteFace(cx, cy + r * 0.12f, r, eyeInk, blush, Color(0xFFD95B5B))
        }

        "owl" -> {
            val feather = Color(0xFF6B5B9E)
            val belly = Color(0xFFEBE4FA)
            val beak = Color(0xFFF2AA30)
            // Ear tufts
            val leftTuft = Path().apply {
                moveTo(cx - r * 0.85f, cy - r * 0.1f)
                lineTo(cx - r * 0.95f, cy - r * 0.95f)
                lineTo(cx - r * 0.25f, cy - r * 0.7f)
                close()
            }
            val rightTuft = Path().apply {
                moveTo(cx + r * 0.85f, cy - r * 0.1f)
                lineTo(cx + r * 0.95f, cy - r * 0.95f)
                lineTo(cx + r * 0.25f, cy - r * 0.7f)
                close()
            }
            drawPath(leftTuft, feather)
            drawPath(rightTuft, feather)
            // Body/head
            drawOval(feather, Offset(cx - r * 0.96f, cy - r * 0.76f), Size(r * 1.92f, r * 1.72f))
            // Eye masks
            drawCircle(belly, r * 0.42f, Offset(cx - r * 0.36f, cy - r * 0.04f))
            drawCircle(belly, r * 0.42f, Offset(cx + r * 0.36f, cy - r * 0.04f))
            // Eyes
            drawCircle(eyeInk, r * 0.17f, Offset(cx - r * 0.36f, cy - r * 0.04f))
            drawCircle(eyeInk, r * 0.17f, Offset(cx + r * 0.36f, cy - r * 0.04f))
            drawCircle(Color.White, r * 0.06f, Offset(cx - r * 0.41f, cy - r * 0.10f))
            drawCircle(Color.White, r * 0.06f, Offset(cx + r * 0.31f, cy - r * 0.10f))
            // Beak
            val beakPath = Path().apply {
                moveTo(cx, cy + r * 0.05f)
                lineTo(cx - r * 0.18f, cy + r * 0.28f)
                lineTo(cx, cy + r * 0.44f)
                lineTo(cx + r * 0.18f, cy + r * 0.28f)
                close()
            }
            drawPath(beakPath, beak)
        }

        "frog" -> {
            val green = Color(0xFF56B863)
            val belly = Color(0xFFC2F0C2)
            // Bulging top eyes
            drawCircle(green, r * 0.38f, Offset(cx - r * 0.50f, cy - r * 0.62f))
            drawCircle(green, r * 0.38f, Offset(cx + r * 0.50f, cy - r * 0.62f))
            drawCircle(Color.White, r * 0.25f, Offset(cx - r * 0.50f, cy - r * 0.62f))
            drawCircle(Color.White, r * 0.25f, Offset(cx + r * 0.50f, cy - r * 0.62f))
            drawCircle(eyeInk, r * 0.13f, Offset(cx - r * 0.48f, cy - r * 0.62f))
            drawCircle(eyeInk, r * 0.13f, Offset(cx + r * 0.48f, cy - r * 0.62f))
            // Head
            drawOval(green, Offset(cx - r * 1.0f, cy - r * 0.48f), Size(r * 2.0f, r * 1.48f))
            drawOval(belly, Offset(cx - r * 0.66f, cy + r * 0.25f), Size(r * 1.32f, r * 0.55f))
            // Blush
            drawCircle(blush, r * 0.17f, Offset(cx - r * 0.58f, cy + r * 0.15f))
            drawCircle(blush, r * 0.17f, Offset(cx + r * 0.58f, cy + r * 0.15f))
            // Happy smile
            drawArc(
                color = eyeInk,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.38f, cy - r * 0.05f),
                size = Size(r * 0.76f, r * 0.52f),
                style = Stroke(width = w * 0.045f, cap = StrokeCap.Round),
            )
        }

        else -> { // "lion"
            val mane = Color(0xFFD97D21)
            val face = Color(0xFFF6C868)
            val muzzle = Color(0xFFFFEBC2)
            // Scalloped mane
            for (i in 0 until 10) {
                val angle = (i * 36.0) * Math.PI / 180.0
                val mx = cx + kotlin.math.cos(angle).toFloat() * r * 0.84f
                val my = (cy + r * 0.04f) + kotlin.math.sin(angle).toFloat() * r * 0.84f
                drawCircle(mane, r * 0.34f, Offset(mx, my))
            }
            drawCircle(face, r * 0.84f, Offset(cx, cy + r * 0.06f))
            drawOval(muzzle, Offset(cx - r * 0.36f, cy + r * 0.12f), Size(r * 0.72f, r * 0.45f))
            drawCuteFace(cx, cy + r * 0.06f, r * 0.84f, eyeInk, blush, Color(0xFF703718))
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCuteFace(
    cx: Float,
    cy: Float,
    r: Float,
    eyeInk: Color,
    blush: Color,
    noseColor: Color,
) {
    // Eyes
    drawCircle(eyeInk, r * 0.11f, Offset(cx - r * 0.34f, cy - r * 0.06f))
    drawCircle(eyeInk, r * 0.11f, Offset(cx + r * 0.34f, cy - r * 0.06f))
    // Sparkles
    drawCircle(Color.White, r * 0.04f, Offset(cx - r * 0.38f, cy - r * 0.10f))
    drawCircle(Color.White, r * 0.04f, Offset(cx + r * 0.30f, cy - r * 0.10f))
    // Rosy cheeks
    drawCircle(blush, r * 0.15f, Offset(cx - r * 0.54f, cy + r * 0.16f))
    drawCircle(blush, r * 0.15f, Offset(cx + r * 0.54f, cy + r * 0.16f))
    // Nose
    drawOval(noseColor, Offset(cx - r * 0.12f, cy + r * 0.08f), Size(r * 0.24f, r * 0.16f))
    // Smile
    drawArc(
        color = eyeInk,
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.24f, cy + r * 0.15f),
        size = Size(r * 0.48f, r * 0.28f),
        style = Stroke(width = r * 0.075f, cap = StrokeCap.Round),
    )
}
