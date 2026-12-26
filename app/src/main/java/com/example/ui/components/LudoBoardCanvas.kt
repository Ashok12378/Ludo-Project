package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import com.example.game.BoardTheme
import com.example.game.GameState
import com.example.game.LudoBoardGeometry
import com.example.game.PlayerColor
import com.example.game.TokenPalette
import com.example.game.TurnPhase
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class RenderedToken(
    val seatIndex: Int,
    val color: PlayerColor,
    val tokenId: Int,
    val progress: Int,
    val gridX: Float,
    val gridY: Float,
    val stackCount: Int,
    val isMovable: Boolean,
    val isHopping: Boolean,
)

@Composable
fun LudoBoardCanvas(
    gameState: GameState,
    theme: BoardTheme,
    hoppingTokenKey: String?,
    hopProgress: Float,
    onTokenTap: (tokenId: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val latestState by rememberUpdatedState(gameState)
    val latestOnTap by rememberUpdatedState(onTokenTap)
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val pulseTransition = rememberInfiniteTransition(label = "movable_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .onSizeChanged { canvasSize = it }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val gs = latestState
                    if (gs.phase != TurnPhase.WAITING_FOR_MOVE) return@detectTapGestures
                    val w = canvasSize.width.toFloat()
                    if (w <= 0f) return@detectTapGestures
                    val framePad = w * 0.042f
                    val inner = w - framePad * 2f
                    val cell = inner / LudoBoardGeometry.GRID_SIZE

                    val tapGx = (offset.x - framePad) / cell
                    val tapGy = (offset.y - framePad) / cell

                    val currentPlayer = gs.currentPlayer
                    val candidates = currentPlayer.tokens
                        .filter { it.id in gs.movableTokenIds }
                        .map { t ->
                            val (tx, ty) = LudoBoardGeometry.tokenCenter(currentPlayer.color, t.progress, t.id)
                            t.id to hypot(tapGx - tx, tapGy - ty)
                        }
                        .filter { it.second <= 1.15f }
                        .minByOrNull { it.second }

                    if (candidates != null) {
                        latestOnTap(candidates.first)
                    }
                }
            }
            .testTag("ludo_board_canvas"),
    ) {
        val boardFull = size.minDimension
        val framePad = boardFull * 0.042f
        val innerSize = boardFull - framePad * 2f
        val cell = innerSize / LudoBoardGeometry.GRID_SIZE

        // 1. Carved wooden frame with subtle wood grain lines & brass corner rivets
        drawWoodenFrame(boardFull, framePad, theme)

        // 2. Inner board base & subtle grid cells
        drawRoundRect(
            color = theme.boardBase,
            topLeft = Offset(framePad, framePad),
            size = Size(innerSize, innerSize),
            cornerRadius = CornerRadius(cell * 0.45f, cell * 0.45f),
        )

        drawOuterTrackCells(framePad, cell, theme, gameState.rules.safeStarsEnabled)
        drawHomeColumns(framePad, cell, theme)
        drawHomeYards(framePad, cell, theme)
        drawCenterHomeTriangles(framePad, cell, theme)

        // Brass inlay border around playable grid
        drawRoundRect(
            color = theme.frameAccent.copy(alpha = 0.72f),
            topLeft = Offset(framePad, framePad),
            size = Size(innerSize, innerSize),
            cornerRadius = CornerRadius(cell * 0.3f, cell * 0.3f),
            style = Stroke(width = 1.6f),
        )

        // 3. Collect and group tokens cleanly so overlapping tokens fan neatly & show stack badges
        val activeColor = gameState.currentPlayer.color
        val rendered = buildRenderedTokens(
            gameState = gameState,
            hoppingTokenKey = hoppingTokenKey,
        )

        // Draw non-movable tokens first, then movable tokens on top, then hopping token very top!
        val sorted = rendered.sortedWith(
            compareBy<RenderedToken> { it.isHopping }
                .thenBy { it.isMovable }
                .thenBy { it.color == activeColor }
                .thenBy { it.gridY }
        )

        for (rt in sorted) {
            val palette = theme.paletteFor(rt.color)
            val cx = framePad + rt.gridX * cell
            val cy = framePad + rt.gridY * cell
            val hopLift = if (rt.isHopping) hopProgress * cell * 0.55f else 0f
            val movableLift = if (rt.isMovable && !rt.isHopping) pulse * cell * 0.14f else 0f
            drawWoodenToken(
                center = Offset(cx, cy),
                cell = cell,
                palette = palette,
                isMovable = rt.isMovable,
                pulse = pulse,
                liftPx = hopLift + movableLift,
                stackCount = rt.stackCount,
                isFinished = rt.progress == LudoBoardGeometry.FINISH_PROGRESS,
            )
        }
    }
}

private fun DrawScope.drawWoodenFrame(full: Float, pad: Float, theme: BoardTheme) {
    // Drop shadow behind whole frame
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.22f),
        topLeft = Offset(2f, 5f),
        size = Size(full, full),
        cornerRadius = CornerRadius(full * 0.055f, full * 0.055f),
    )
    // Outer frame bevel
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(theme.frameInner, theme.frameOuter),
            start = Offset.Zero,
            end = Offset(full, full),
        ),
        size = Size(full, full),
        cornerRadius = CornerRadius(full * 0.052f, full * 0.052f),
    )
    // Subtle wood grain strokes on the frame border
    val strokeW = pad * 0.14f
    for (i in 0..3) {
        val inset = pad * (0.22f + i * 0.18f)
        drawRoundRect(
            color = theme.frameGrain.copy(alpha = 0.42f),
            topLeft = Offset(inset, inset),
            size = Size(full - inset * 2f, full - inset * 2f),
            cornerRadius = CornerRadius(full * 0.044f, full * 0.044f),
            style = Stroke(width = strokeW),
        )
    }
    // 4 tiny brass corner rivets
    val rivetOffset = pad * 0.52f
    val rivetR = pad * 0.16f
    listOf(
        Offset(rivetOffset, rivetOffset),
        Offset(full - rivetOffset, rivetOffset),
        Offset(full - rivetOffset, full - rivetOffset),
        Offset(rivetOffset, full - rivetOffset),
    ).forEach { pos ->
        drawCircle(theme.frameAccent, rivetR, pos)
        drawCircle(Color.White.copy(alpha = 0.5f), rivetR * 0.35f, Offset(pos.x - rivetR * 0.25f, pos.y - rivetR * 0.25f))
    }
}

private fun DrawScope.drawOuterTrackCells(
    framePad: Float,
    cell: Float,
    theme: BoardTheme,
    safeStarsEnabled: Boolean,
) {
    LudoBoardGeometry.outerTrack.forEachIndexed { idx, gridCell ->
        val left = framePad + gridCell.col * cell
        val top = framePad + gridCell.row * cell

        val startColor = when (idx) {
            0 -> theme.red
            13 -> theme.green
            26 -> theme.yellow
            39 -> theme.blue
            else -> null
        }

        val bg = when {
            startColor != null -> startColor.main.copy(alpha = 0.88f)
            (gridCell.row + gridCell.col) % 2 == 0 -> theme.cellBg
            else -> theme.cellAltBg
        }

        drawRect(color = bg, topLeft = Offset(left, top), size = Size(cell, cell))
        drawRect(
            color = theme.cellBorder.copy(alpha = 0.72f),
            topLeft = Offset(left, top),
            size = Size(cell, cell),
            style = Stroke(width = 1.0f),
        )

        val center = Offset(left + cell * 0.5f, top + cell * 0.5f)
        // Draw brass safe star on star squares
        val isSafe = LudoBoardGeometry.isSafeCell(idx, safeStarsEnabled)
        if (isSafe && startColor == null) {
            drawStar(center, cell * 0.30f, cell * 0.14f, theme.starColor, theme.starOutline)
        } else if (startColor != null) {
            drawStar(center, cell * 0.28f, cell * 0.13f, Color.White.copy(alpha = 0.92f), startColor.deep)
        }

        // Subtle home-entry directional chevrons on cells 50, 11, 24, 37
        when (idx) {
            50 -> drawEntryArrow(center, cell * 0.24f, 0f, theme.red.main)
            11 -> drawEntryArrow(center, cell * 0.24f, 90f, theme.green.main)
            24 -> drawEntryArrow(center, cell * 0.24f, 180f, theme.yellow.main)
            37 -> drawEntryArrow(center, cell * 0.24f, 270f, theme.blue.main)
        }
    }
}

private fun DrawScope.drawHomeColumns(framePad: Float, cell: Float, theme: BoardTheme) {
    LudoBoardGeometry.homeColumns.forEach { (color, cells) ->
        val pal = theme.paletteFor(color)
        cells.forEachIndexed { idx, gridCell ->
            val left = framePad + gridCell.col * cell
            val top = framePad + gridCell.row * cell
            drawRect(
                color = pal.main.copy(alpha = 0.76f + idx * 0.05f),
                topLeft = Offset(left, top),
                size = Size(cell, cell),
            )
            drawRect(
                color = Color.White.copy(alpha = 0.48f),
                topLeft = Offset(left, top),
                size = Size(cell, cell),
                style = Stroke(width = 1.0f),
            )
            // Subtle cream diamond inlay on each home tile
            val cx = left + cell * 0.5f
            val cy = top + cell * 0.5f
            val d = cell * 0.12f
            val diamond = Path().apply {
                moveTo(cx, cy - d)
                lineTo(cx + d, cy)
                lineTo(cx, cy + d)
                lineTo(cx - d, cy)
                close()
            }
            drawPath(diamond, Color.White.copy(alpha = 0.35f))
        }
    }
}

private fun DrawScope.drawHomeYards(framePad: Float, cell: Float, theme: BoardTheme) {
    val yardSpecs = listOf(
        Triple(PlayerColor.RED, 0, 0),
        Triple(PlayerColor.GREEN, 0, 9),
        Triple(PlayerColor.YELLOW, 9, 9),
        Triple(PlayerColor.BLUE, 9, 0),
    )
    yardSpecs.forEach { (color, row0, col0) ->
        val pal = theme.paletteFor(color)
        val x = framePad + col0 * cell
        val y = framePad + row0 * cell
        val s = cell * 6f

        // Outer rich colored yard surface
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(pal.light.copy(alpha = 0.32f), pal.main),
                start = Offset(x, y),
                end = Offset(x + s, y + s),
            ),
            topLeft = Offset(x, y),
            size = Size(s, s),
        )
        drawRect(
            color = pal.main,
            topLeft = Offset(x, y),
            size = Size(s, s),
        )
        // Subtle inner shine bevel
        drawRect(
            color = pal.deep.copy(alpha = 0.55f),
            topLeft = Offset(x, y),
            size = Size(s, s),
            style = Stroke(width = 2.0f),
        )

        // Cream recessed courtyard rounded panel
        val innerPad = cell * 0.85f
        val innerSize = s - innerPad * 2f
        drawRoundRect(
            color = pal.deep.copy(alpha = 0.25f),
            topLeft = Offset(x + innerPad + 2f, y + innerPad + 3f),
            size = Size(innerSize, innerSize),
            cornerRadius = CornerRadius(cell * 0.65f, cell * 0.65f),
        )
        drawRoundRect(
            color = theme.yardInnerBg,
            topLeft = Offset(x + innerPad, y + innerPad),
            size = Size(innerSize, innerSize),
            cornerRadius = CornerRadius(cell * 0.65f, cell * 0.65f),
        )
        drawRoundRect(
            color = theme.frameAccent.copy(alpha = 0.45f),
            topLeft = Offset(x + innerPad, y + innerPad),
            size = Size(innerSize, innerSize),
            cornerRadius = CornerRadius(cell * 0.65f, cell * 0.65f),
            style = Stroke(width = 1.5f),
        )

        // 4 turned-wood circular token wells inside the yard
        for (slot in 0..3) {
            val (gx, gy) = LudoBoardGeometry.yardSlotCenter(color, slot)
            val center = Offset(framePad + gx * cell, framePad + gy * cell)
            drawCircle(
                color = pal.tint,
                radius = cell * 0.56f,
                center = center,
            )
            drawCircle(
                color = pal.main.copy(alpha = 0.62f),
                radius = cell * 0.56f,
                center = center,
                style = Stroke(width = cell * 0.10f),
            )
            drawCircle(
                color = pal.deep.copy(alpha = 0.16f),
                radius = cell * 0.34f,
                center = center,
            )
        }
    }
}

private fun DrawScope.drawCenterHomeTriangles(framePad: Float, cell: Float, theme: BoardTheme) {
    val l = framePad + cell * 6f
    val t = framePad + cell * 6f
    val r = framePad + cell * 9f
    val b = framePad + cell * 9f
    val cx = framePad + cell * 7.5f
    val cy = framePad + cell * 7.5f

    drawRect(color = theme.centerBg, topLeft = Offset(l, t), size = Size(cell * 3f, cell * 3f))

    val redTri = Path().apply { moveTo(l, t); lineTo(cx, cy); lineTo(l, b); close() }
    val greenTri = Path().apply { moveTo(l, t); lineTo(r, t); lineTo(cx, cy); close() }
    val yellowTri = Path().apply { moveTo(r, t); lineTo(r, b); lineTo(cx, cy); close() }
    val blueTri = Path().apply { moveTo(l, b); lineTo(cx, cy); lineTo(r, b); close() }

    drawPath(redTri, theme.red.main)
    drawPath(greenTri, theme.green.main)
    drawPath(yellowTri, theme.yellow.main)
    drawPath(blueTri, theme.blue.main)

    val outline = Stroke(width = 1.6f)
    drawPath(redTri, Color.White.copy(alpha = 0.6f), style = outline)
    drawPath(greenTri, Color.White.copy(alpha = 0.6f), style = outline)
    drawPath(yellowTri, Color.White.copy(alpha = 0.6f), style = outline)
    drawPath(blueTri, Color.White.copy(alpha = 0.6f), style = outline)

    // Brass medallion in the dead center
    drawCircle(theme.frameAccent, cell * 0.42f, Offset(cx, cy))
    drawCircle(Color(0xFFFFF5D1), cell * 0.28f, Offset(cx, cy))
    drawStar(Offset(cx, cy), cell * 0.22f, cell * 0.10f, theme.frameAccent, theme.starOutline)
}

private fun DrawScope.drawStar(
    center: Offset,
    outerR: Float,
    innerR: Float,
    fill: Color,
    outline: Color,
) {
    val path = Path()
    val points = 5
    for (i in 0 until points * 2) {
        val radius = if (i % 2 == 0) outerR else innerR
        val angle = (i * PI / points) - PI / 2.0
        val px = center.x + cos(angle).toFloat() * radius
        val py = center.y + sin(angle).toFloat() * radius
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, fill)
    drawPath(path, outline.copy(alpha = 0.7f), style = Stroke(width = 1.0f))
}

private fun DrawScope.drawEntryArrow(
    center: Offset,
    r: Float,
    degrees: Float,
    color: Color,
) {
    val rad = degrees * PI / 180.0
    val cosA = cos(rad).toFloat()
    val sinA = sin(rad).toFloat()
    fun rot(x: Float, y: Float) = Offset(center.x + x * cosA - y * sinA, center.y + x * sinA + y * cosA)
    val path = Path().apply {
        moveTo(rot(r, 0f).x, rot(r, 0f).y)
        lineTo(rot(-r * 0.65f, -r * 0.7f).x, rot(-r * 0.65f, -r * 0.7f).y)
        lineTo(rot(-r * 0.35f, 0f).x, rot(-r * 0.35f, 0f).y)
        lineTo(rot(-r * 0.65f, r * 0.7f).x, rot(-r * 0.65f, r * 0.7f).y)
        close()
    }
    drawPath(path, color.copy(alpha = 0.85f))
}

/**
 * Classic 3D-shaded lacquered wooden Ludo pawn with turned base,
 * specular wood gloss, soft board shadow, and optional pulsing brass halo.
 */
private fun DrawScope.drawWoodenToken(
    center: Offset,
    cell: Float,
    palette: TokenPalette,
    isMovable: Boolean,
    pulse: Float,
    liftPx: Float,
    stackCount: Int,
    isFinished: Boolean,
) {
    val scale = if (isFinished) 0.68f else 1.0f
    val r = cell * 0.36f * scale

    // Movable pulsing golden aura on board surface
    if (isMovable) {
        drawCircle(
            color = Color(0xFFFFD54F).copy(alpha = 0.35f + pulse * 0.35f),
            radius = r * (1.32f + pulse * 0.28f),
            center = center,
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.9f),
            radius = r * (1.18f + pulse * 0.16f),
            center = center,
            style = Stroke(width = 2.4f),
        )
    }

    // Contact shadow on board surface (shrinks subtly while hopping)
    val shadowScale = (1f - (liftPx / (cell * 1.4f))).coerceIn(0.6f, 1f)
    drawOval(
        color = Color.Black.copy(alpha = 0.28f * shadowScale),
        topLeft = Offset(center.x - r * 0.92f * shadowScale, center.y + r * 0.22f),
        size = Size(r * 1.84f * shadowScale, r * 0.92f * shadowScale),
    )

    val headY = center.y - liftPx - r * 0.28f

    // 1. Turned wooden base skirt
    val baseRectTop = center.y - liftPx - r * 0.24f
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(palette.main, palette.deep),
            startY = baseRectTop,
            endY = baseRectTop + r * 1.15f,
        ),
        topLeft = Offset(center.x - r * 0.88f, baseRectTop + r * 0.12f),
        size = Size(r * 1.76f, r * 1.05f),
    )
    drawOval(
        color = palette.deep.copy(alpha = 0.85f),
        topLeft = Offset(center.x - r * 0.88f, baseRectTop + r * 0.12f),
        size = Size(r * 1.76f, r * 1.05f),
        style = Stroke(width = 1.4f),
    )

    // 2. Classic tapered wooden neck collar
    val cone = Path().apply {
        moveTo(center.x - r * 0.68f, center.y - liftPx + r * 0.36f)
        lineTo(center.x - r * 0.36f, headY + r * 0.08f)
        lineTo(center.x + r * 0.36f, headY + r * 0.08f)
        lineTo(center.x + r * 0.68f, center.y - liftPx + r * 0.36f)
        close()
    }
    drawPath(
        path = cone,
        brush = Brush.horizontalGradient(
            colors = listOf(palette.deep, palette.main, palette.light, palette.deep),
            startX = center.x - r * 0.7f,
            endX = center.x + r * 0.7f,
        ),
    )

    // Cream brass-like wood collar ring
    drawLine(
        color = Color.White.copy(alpha = 0.7f),
        start = Offset(center.x - r * 0.42f, headY + r * 0.25f),
        end = Offset(center.x + r * 0.42f, headY + r * 0.25f),
        strokeWidth = 2.0f * scale,
        cap = StrokeCap.Round,
    )

    // 3. Glossy spherical wooden head cap
    val headCenter = Offset(center.x, headY - r * 0.18f)
    val headR = r * 0.66f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.light, palette.main, palette.deep),
            center = Offset(headCenter.x - headR * 0.3f, headCenter.y - headR * 0.3f),
            radius = headR * 1.4f,
        ),
        radius = headR,
        center = headCenter,
    )
    drawCircle(
        color = palette.deep.copy(alpha = 0.85f),
        radius = headR,
        center = headCenter,
        style = Stroke(width = 1.3f),
    )

    // Glossy specular lacquer dot
    drawCircle(
        color = Color.White.copy(alpha = 0.78f),
        radius = headR * 0.25f,
        center = Offset(headCenter.x - headR * 0.28f, headCenter.y - headR * 0.28f),
    )

    // Stack shield badge when 2+ friendly tokens occupy the same square (blockade!)
    if (stackCount >= 2) {
        val badgeCenter = Offset(center.x + r * 0.56f, headCenter.y - headR * 0.46f)
        val badgeR = r * 0.42f
        drawCircle(Color(0xFF2B180E), badgeR + 1.5f, badgeCenter)
        drawCircle(Color(0xFFF3C969), badgeR, badgeCenter)
        drawCircle(Color(0xFF2B180E), badgeR * 0.40f, badgeCenter)
    }
}

private fun buildRenderedTokens(
    gameState: GameState,
    hoppingTokenKey: String?,
): List<RenderedToken> {
    val activeIdx = gameState.currentPlayerIndex
    val activeMovable = if (gameState.phase == TurnPhase.WAITING_FOR_MOVE) {
        gameState.movableTokenIds
    } else emptySet()

    // Group tokens sharing the exact same cell for subtle fanning & stack indicators
    data class RawEntry(
        val seatIndex: Int,
        val color: PlayerColor,
        val tokenId: Int,
        val progress: Int,
        val baseX: Float,
        val baseY: Float,
        val isMovable: Boolean,
        val isHopping: Boolean,
    )

    val raw = mutableListOf<RawEntry>()
    gameState.players.forEach { p ->
        p.tokens.forEach { t ->
            val (gx, gy) = LudoBoardGeometry.tokenCenter(p.color, t.progress, t.id)
            raw.add(
                RawEntry(
                    seatIndex = p.seatIndex,
                    color = p.color,
                    tokenId = t.id,
                    progress = t.progress,
                    baseX = gx,
                    baseY = gy,
                    isMovable = (p.seatIndex == activeIdx) && (t.id in activeMovable),
                    isHopping = hoppingTokenKey == "${p.seatIndex}:${t.id}",
                )
            )
        }
    }

    val grouped = raw.groupBy { entry ->
        if (entry.progress < 0 || entry.progress == LudoBoardGeometry.FINISH_PROGRESS) {
            "unique_${entry.seatIndex}_${entry.tokenId}"
        } else {
            val ti = LudoBoardGeometry.trackIndexFor(entry.color, entry.progress)
            if (ti != null) "track_$ti" else "home_${entry.color}_${entry.progress}"
        }
    }

    val result = mutableListOf<RenderedToken>()
    grouped.values.forEach { entries ->
        if (entries.size == 1) {
            val e = entries.first()
            result.add(
                RenderedToken(e.seatIndex, e.color, e.tokenId, e.progress, e.baseX, e.baseY, 1, e.isMovable, e.isHopping)
            )
        } else {
            // Check if all same player (blockade wall) or mixed players on safe star
            val samePlayerCounts = entries.groupBy { it.seatIndex }.mapValues { it.value.size }
            val distinctPlayers = entries.map { it.seatIndex }.distinct()
            if (distinctPlayers.size == 1) {
                val e = entries.maxBy { it.isMovable }
                result.add(
                    RenderedToken(e.seatIndex, e.color, e.tokenId, e.progress, e.baseX, e.baseY, entries.size, e.isMovable, e.isHopping)
                )
            } else {
                entries.forEachIndexed { idx, e ->
                    val angle = (idx * 2 * PI / entries.size)
                    val offset = 0.22f
                    result.add(
                        RenderedToken(
                            seatIndex = e.seatIndex,
                            color = e.color,
                            tokenId = e.tokenId,
                            progress = e.progress,
                            gridX = e.baseX + cos(angle).toFloat() * offset,
                            gridY = e.baseY + sin(angle).toFloat() * offset,
                            stackCount = samePlayerCounts[e.seatIndex] ?: 1,
                            isMovable = e.isMovable,
                            isHopping = e.isHopping,
                        )
                    )
                }
            }
        }
    }
    return result
}
