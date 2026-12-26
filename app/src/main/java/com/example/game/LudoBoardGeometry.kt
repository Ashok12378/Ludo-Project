package com.example.game

/**
 * Canonical 15x15 classic Ludo grid geometry.
 * Every outer track step, home column step, yard slot, and safe star square
 * is mapped symmetrically in (row, col) grid coordinates (0..14).
 */
data class GridCell(val row: Int, val col: Int)

object LudoBoardGeometry {
    const val GRID_SIZE = 15
    const val TRACK_LENGTH = 52
    const val HOME_COLUMN_LENGTH = 5
    const val FINISH_PROGRESS = 56

    val safeTrackIndices: Set<Int> = setOf(0, 8, 13, 21, 26, 34, 39, 47)
    val startTrackIndices: Map<PlayerColor, Int> = mapOf(
        PlayerColor.RED to 0,
        PlayerColor.GREEN to 13,
        PlayerColor.YELLOW to 26,
        PlayerColor.BLUE to 39,
    )

    val outerTrack: List<GridCell> = listOf(
        // Red start arm heading right (0..4)
        GridCell(6, 1), GridCell(6, 2), GridCell(6, 3), GridCell(6, 4), GridCell(6, 5),
        // Green left arm heading up (5..10)
        GridCell(5, 6), GridCell(4, 6), GridCell(3, 6), GridCell(2, 6), GridCell(1, 6), GridCell(0, 6),
        // Top corner (11..12)
        GridCell(0, 7), GridCell(0, 8),
        // Green right arm heading down (13..17)
        GridCell(1, 8), GridCell(2, 8), GridCell(3, 8), GridCell(4, 8), GridCell(5, 8),
        // Yellow top arm heading right (18..23)
        GridCell(6, 9), GridCell(6, 10), GridCell(6, 11), GridCell(6, 12), GridCell(6, 13), GridCell(6, 14),
        // Right corner (24..25)
        GridCell(7, 14), GridCell(8, 14),
        // Yellow bottom arm heading left (26..30)
        GridCell(8, 13), GridCell(8, 12), GridCell(8, 11), GridCell(8, 10), GridCell(8, 9),
        // Blue right arm heading down (31..36)
        GridCell(9, 8), GridCell(10, 8), GridCell(11, 8), GridCell(12, 8), GridCell(13, 8), GridCell(14, 8),
        // Bottom corner (37..38)
        GridCell(14, 7), GridCell(14, 6),
        // Blue left arm heading up (39..43)
        GridCell(13, 6), GridCell(12, 6), GridCell(11, 6), GridCell(10, 6), GridCell(9, 6),
        // Red bottom arm heading left (44..49)
        GridCell(8, 5), GridCell(8, 4), GridCell(8, 3), GridCell(8, 2), GridCell(8, 1), GridCell(8, 0),
        // Left corner (50..51)
        GridCell(7, 0), GridCell(6, 0),
    )

    val homeColumns: Map<PlayerColor, List<GridCell>> = mapOf(
        PlayerColor.RED to listOf(GridCell(7, 1), GridCell(7, 2), GridCell(7, 3), GridCell(7, 4), GridCell(7, 5)),
        PlayerColor.GREEN to listOf(GridCell(1, 7), GridCell(2, 7), GridCell(3, 7), GridCell(4, 7), GridCell(5, 7)),
        PlayerColor.YELLOW to listOf(GridCell(7, 13), GridCell(7, 12), GridCell(7, 11), GridCell(7, 10), GridCell(7, 9)),
        PlayerColor.BLUE to listOf(GridCell(13, 7), GridCell(12, 7), GridCell(11, 7), GridCell(10, 7), GridCell(9, 7)),
    )

    /**
     * Exact fractional cell centers inside each 6x6 home yard for the 4 wooden tokens.
     */
    fun yardSlotCenter(color: PlayerColor, tokenId: Int): Pair<Float, Float> {
        val (baseRow, baseCol) = when (color) {
            PlayerColor.RED -> 0f to 0f
            PlayerColor.GREEN -> 0f to 9f
            PlayerColor.YELLOW -> 9f to 9f
            PlayerColor.BLUE -> 9f to 0f
        }
        val (dr, dc) = when (tokenId % 4) {
            0 -> 2.15f to 2.15f
            1 -> 2.15f to 3.85f
            2 -> 3.85f to 2.15f
            else -> 3.85f to 3.85f
        }
        return (baseCol + dc) to (baseRow + dr) // (x, y) in grid cell units
    }

    /**
     * Fractional center inside the player's finished home triangle in grid cell units.
     */
    fun finishSlotCenter(color: PlayerColor, tokenId: Int): Pair<Float, Float> {
        val spread = ((tokenId % 4) - 1.5f) * 0.30f
        return when (color) {
            PlayerColor.RED -> (6.45f) to (7.5f + spread)
            PlayerColor.GREEN -> (7.5f + spread) to (6.45f)
            PlayerColor.YELLOW -> (8.55f) to (7.5f + spread)
            PlayerColor.BLUE -> (7.5f + spread) to (8.55f)
        }
    }

    /**
     * Converts a token's (color, progress, tokenId) to normalized grid center (x, y)
     * in 0..15 grid cell coordinates for seamless Canvas rendering & animation.
     */
    fun tokenCenter(color: PlayerColor, progress: Int, tokenId: Int): Pair<Float, Float> {
        return when {
            progress < 0 -> yardSlotCenter(color, tokenId)
            progress <= 50 -> {
                val trackIdx = (color.startTrackIndex + progress) % TRACK_LENGTH
                val cell = outerTrack[trackIdx]
                (cell.col + 0.5f) to (cell.row + 0.5f)
            }
            progress <= 55 -> {
                val cell = homeColumns.getValue(color)[progress - 51]
                (cell.col + 0.5f) to (cell.row + 0.5f)
            }
            else -> finishSlotCenter(color, tokenId)
        }
    }

    fun trackIndexFor(color: PlayerColor, progress: Int): Int? {
        if (progress !in 0..50) return null
        return (color.startTrackIndex + progress) % TRACK_LENGTH
    }

    fun isSafeCell(trackIndex: Int, safeStarsEnabled: Boolean): Boolean {
        return if (safeStarsEnabled) {
            trackIndex in safeTrackIndices
        } else {
            trackIndex in startTrackIndices.values
        }
    }
}
