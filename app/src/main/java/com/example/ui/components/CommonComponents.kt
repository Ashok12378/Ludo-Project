package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.BoardTheme
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardCream
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutMedium

@Composable
fun TactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = WalnutMedium,
    highlightColor: Color = Color(0xFF784B2F),
    edgeColor: Color = WalnutDark,
    contentColor: Color = Color.White,
    testTag: String = "",
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = 700f, dampingRatio = 0.6f),
        label = "btn_scale",
    )

    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.5f
            }
            .height(56.dp)
            .shadow(if (pressed) 2.dp else 7.dp, shape, ambientColor = edgeColor, spotColor = edgeColor)
            .clip(shape)
            .background(edgeColor)
            .padding(bottom = if (pressed) 1.dp else 4.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(highlightColor, containerColor)
                )
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White.copy(alpha = 0.25f)),
                onClick = onClick,
            )
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun WoodenHeaderBar(
    title: String,
    onBack: (() -> Unit)? = null,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    trailingContent: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(CardCream.copy(alpha = 0.9f))
                    .border(1.dp, CardBorder, CircleShape)
                    .testTag("back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = InkEspresso,
                )
            }
            Spacer(Modifier.width(10.dp))
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = InkEspresso,
            modifier = Modifier.weight(1f),
            maxLines = 1,
        )

        if (trailingContent != null) {
            trailingContent()
            Spacer(Modifier.width(6.dp))
        }

        IconButton(
            onClick = onToggleSound,
            modifier = Modifier
                .clip(CircleShape)
                .background(CardCream.copy(alpha = 0.9f))
                .border(1.dp, CardBorder, CircleShape)
                .testTag("sound_toggle_button"),
        ) {
            Icon(
                imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                contentDescription = if (soundEnabled) "Mute sound" else "Unmute sound",
                tint = InkEspresso,
            )
        }
    }
}

@Composable
fun WarmCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier
            .shadow(3.dp, shape, ambientColor = WalnutDark.copy(alpha = 0.14f), spotColor = WalnutDark.copy(alpha = 0.12f))
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = CardCream,
        border = androidx.compose.foundation.BorderStroke(1.2.dp, CardBorder),
    ) {
        content()
    }
}

/** Miniature live Canvas preview of a selectable board theme */
@Composable
fun MiniBoardThemePreview(
    theme: BoardTheme,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = w * 0.08f
        // Wood frame
        drawRoundRect(
            color = theme.frameOuter,
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
        )
        drawRoundRect(
            color = theme.frameInner,
            topLeft = Offset(pad * 0.35f, pad * 0.35f),
            size = Size(w - pad * 0.7f, h - pad * 0.7f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
        )
        val innerX = pad
        val innerY = pad
        val innerW = w - pad * 2f
        val innerH = h - pad * 2f
        drawRoundRect(
            color = theme.boardBase,
            topLeft = Offset(innerX, innerY),
            size = Size(innerW, innerH),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        )
        val cell = innerW / 15f
        val yard = cell * 6f
        // 4 yards
        drawRect(theme.red.main, Offset(innerX, innerY), Size(yard, yard))
        drawRect(theme.green.main, Offset(innerX + cell * 9f, innerY), Size(yard, yard))
        drawRect(theme.yellow.main, Offset(innerX + cell * 9f, innerY + cell * 9f), Size(yard, yard))
        drawRect(theme.blue.main, Offset(innerX, innerY + cell * 9f), Size(yard, yard))

        // Inner yard pads
        listOf(
            Offset(innerX + cell, innerY + cell),
            Offset(innerX + cell * 10f, innerY + cell),
            Offset(innerX + cell * 10f, innerY + cell * 10f),
            Offset(innerX + cell, innerY + cell * 10f),
        ).forEach { tl ->
            drawRoundRect(
                color = theme.yardInnerBg,
                topLeft = tl,
                size = Size(cell * 4f, cell * 4f),
                cornerRadius = CornerRadius(cell * 0.5f, cell * 0.5f),
            )
        }

        // Home strips
        drawRect(theme.red.main, Offset(innerX + cell, innerY + cell * 7f), Size(cell * 5f, cell))
        drawRect(theme.green.main, Offset(innerX + cell * 7f, innerY + cell), Size(cell, cell * 5f))
        drawRect(theme.yellow.main, Offset(innerX + cell * 9f, innerY + cell * 7f), Size(cell * 5f, cell))
        drawRect(theme.blue.main, Offset(innerX + cell * 7f, innerY + cell * 9f), Size(cell, cell * 5f))

        // Center triangles
        val cx = innerX + cell * 7.5f
        val cy = innerY + cell * 7.5f
        val l = innerX + cell * 6f
        val t = innerY + cell * 6f
        val r = innerX + cell * 9f
        val b = innerY + cell * 9f

        drawPath(Path().apply { moveTo(l, t); lineTo(cx, cy); lineTo(l, b); close() }, theme.red.main)
        drawPath(Path().apply { moveTo(l, t); lineTo(r, t); lineTo(cx, cy); close() }, theme.green.main)
        drawPath(Path().apply { moveTo(r, t); lineTo(r, b); lineTo(cx, cy); close() }, theme.yellow.main)
        drawPath(Path().apply { moveTo(l, b); lineTo(cx, cy); lineTo(r, b); close() }, theme.blue.main)

        // Tiny gold rim
        drawRoundRect(
            color = theme.frameAccent.copy(alpha = 0.7f),
            topLeft = Offset(innerX, innerY),
            size = Size(innerW, innerH),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6.dp.toPx()),
        )
    }
}
