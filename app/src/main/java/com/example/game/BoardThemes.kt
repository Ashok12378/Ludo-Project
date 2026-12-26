package com.example.game

import androidx.compose.ui.graphics.Color

enum class PlayerColor(
    val displayName: String,
    val startTrackIndex: Int,
) {
    RED("Ruby", 0),
    GREEN("Emerald", 13),
    YELLOW("Amber", 26),
    BLUE("Cobalt", 39);

    companion object {
        fun fromKey(key: String): PlayerColor =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: RED

        fun seatsForPlayerCount(count: Int): List<PlayerColor> = when (count.coerceIn(2, 4)) {
            2 -> listOf(RED, YELLOW)
            3 -> listOf(RED, GREEN, YELLOW)
            else -> listOf(RED, GREEN, YELLOW, BLUE)
        }
    }
}

data class TokenPalette(
    val main: Color,
    val deep: Color,
    val light: Color,
    val tint: Color,
    val rimHighlight: Color,
)

data class BoardTheme(
    val id: String,
    val name: String,
    val subtitle: String,
    val frameOuter: Color,
    val frameInner: Color,
    val frameGrain: Color,
    val frameAccent: Color,
    val boardBase: Color,
    val cellBg: Color,
    val cellAltBg: Color,
    val cellBorder: Color,
    val yardInnerBg: Color,
    val starColor: Color,
    val starOutline: Color,
    val centerBg: Color,
    val arrowColor: Color,
    val dieBg: Color,
    val dieBorder: Color,
    val diePip: Color,
    val red: TokenPalette,
    val green: TokenPalette,
    val yellow: TokenPalette,
    val blue: TokenPalette,
) {
    fun paletteFor(color: PlayerColor): TokenPalette = when (color) {
        PlayerColor.RED -> red
        PlayerColor.GREEN -> green
        PlayerColor.YELLOW -> yellow
        PlayerColor.BLUE -> blue
    }
}

object BoardThemes {
    val ClassicWood = BoardTheme(
        id = "classic_wood",
        name = "Classic Wood",
        subtitle = "Heirloom walnut & warm maple",
        frameOuter = Color(0xFF3E2414),
        frameInner = Color(0xFF6B4126),
        frameGrain = Color(0xFF53301A),
        frameAccent = Color(0xFFDDA137),
        boardBase = Color(0xFFF6E9D2),
        cellBg = Color(0xFFFFFBF0),
        cellAltBg = Color(0xFFF8EED9),
        cellBorder = Color(0xFFCBB18B),
        yardInnerBg = Color(0xFFFFFCF5),
        starColor = Color(0xFFD99A2B),
        starOutline = Color(0xFF8C5A0C),
        centerBg = Color(0xFFFAF0DC),
        arrowColor = Color(0xFF7D5D3C),
        dieBg = Color(0xFFFFF8E8),
        dieBorder = Color(0xFFD6B98D),
        diePip = Color(0xFF2B180E),
        red = TokenPalette(
            main = Color(0xFFD9383A),
            deep = Color(0xFF8E191B),
            light = Color(0xFFFF7A7A),
            tint = Color(0xFFFBE1DF),
            rimHighlight = Color(0xFFFFC1C1),
        ),
        green = TokenPalette(
            main = Color(0xFF1F9A55),
            deep = Color(0xFF115B31),
            light = Color(0xFF61D491),
            tint = Color(0xFFD8F3E2),
            rimHighlight = Color(0xFFA9F0C6),
        ),
        yellow = TokenPalette(
            main = Color(0xFFE6A114),
            deep = Color(0xFF996600),
            light = Color(0xFFFFD566),
            tint = Color(0xFFFFF2CB),
            rimHighlight = Color(0xFFFFEAB0),
        ),
        blue = TokenPalette(
            main = Color(0xFF256BCE),
            deep = Color(0xFF123E82),
            light = Color(0xFF6EA6FF),
            tint = Color(0xFFD9E9FF),
            rimHighlight = Color(0xFFB5D2FF),
        ),
    )

    val RoyalVelvet = BoardTheme(
        id = "royal_velvet",
        name = "Royal Velvet",
        subtitle = "Midnight inlay & antique gold",
        frameOuter = Color(0xFF181C32),
        frameInner = Color(0xFF283052),
        frameGrain = Color(0xFF202744),
        frameAccent = Color(0xFFE8BC5C),
        boardBase = Color(0xFFF1ECE0),
        cellBg = Color(0xFFFAF7F0),
        cellAltBg = Color(0xFFECE6D8),
        cellBorder = Color(0xFFB9A882),
        yardInnerBg = Color(0xFFFDFBF7),
        starColor = Color(0xFFCFA038),
        starOutline = Color(0xFF6C4F10),
        centerBg = Color(0xFF222845),
        arrowColor = Color(0xFF565B7A),
        dieBg = Color(0xFFFFF8E8),
        dieBorder = Color(0xFFC7A455),
        diePip = Color(0xFF1D223A),
        red = TokenPalette(
            main = Color(0xFFC72B52),
            deep = Color(0xFF7D112C),
            light = Color(0xFFFF6D8F),
            tint = Color(0xFFF9DFE6),
            rimHighlight = Color(0xFFFFB5C7),
        ),
        green = TokenPalette(
            main = Color(0xFF168C79),
            deep = Color(0xFF0A5247),
            light = Color(0xFF52CBB7),
            tint = Color(0xFFD4F1EC),
            rimHighlight = Color(0xFFA0E6DA),
        ),
        yellow = TokenPalette(
            main = Color(0xFFDFA324),
            deep = Color(0xFF8C6007),
            light = Color(0xFFFFD873),
            tint = Color(0xFFFFF2D1),
            rimHighlight = Color(0xFFFFEAB3),
        ),
        blue = TokenPalette(
            main = Color(0xFF345BC7),
            deep = Color(0xFF1A337A),
            light = Color(0xFF769CFF),
            tint = Color(0xFFDCE5FF),
            rimHighlight = Color(0xFFBAD0FF),
        ),
    )

    val GardenMeadow = BoardTheme(
        id = "garden_meadow",
        name = "Garden Meadow",
        subtitle = "Sunlit birch & botanical tones",
        frameOuter = Color(0xFF3A5236),
        frameInner = Color(0xFF5E7C53),
        frameGrain = Color(0xFF4C6843),
        frameAccent = Color(0xFFF0CB75),
        boardBase = Color(0xFFF4F6EA),
        cellBg = Color(0xFFFCFEF6),
        cellAltBg = Color(0xFFEAF1DD),
        cellBorder = Color(0xFFACC09C),
        yardInnerBg = Color(0xFFFDFFF9),
        starColor = Color(0xFFDD982B),
        starOutline = Color(0xFF7A5212),
        centerBg = Color(0xFFEDF3E2),
        arrowColor = Color(0xFF5B7351),
        dieBg = Color(0xFFFFFCF3),
        dieBorder = Color(0xFFB5C4A1),
        diePip = Color(0xFF2B3B27),
        red = TokenPalette(
            main = Color(0xFFE05D44),
            deep = Color(0xFF99321F),
            light = Color(0xFFFF9680),
            tint = Color(0xFFFFE5DF),
            rimHighlight = Color(0xFFFFC5B8),
        ),
        green = TokenPalette(
            main = Color(0xFF3C9D5B),
            deep = Color(0xFF216337),
            light = Color(0xFF7CD394),
            tint = Color(0xFFDEF4E4),
            rimHighlight = Color(0xFFB6EBC4),
        ),
        yellow = TokenPalette(
            main = Color(0xFFECAC24),
            deep = Color(0xFF9B6B05),
            light = Color(0xFFFFD970),
            tint = Color(0xFFFFF4D1),
            rimHighlight = Color(0xFFFFEBB0),
        ),
        blue = TokenPalette(
            main = Color(0xFF3682BE),
            deep = Color(0xFF1D4F7A),
            light = Color(0xFF77B7EB),
            tint = Color(0xFFDAECFA),
            rimHighlight = Color(0xFFB8DAF5),
        ),
    )

    val SunsetArcade = BoardTheme(
        id = "sunset_arcade",
        name = "Sunset Coral",
        subtitle = "Cedar wood & vivid coastal hues",
        frameOuter = Color(0xFF5A2A27),
        frameInner = Color(0xFF8C453E),
        frameGrain = Color(0xFF733731),
        frameAccent = Color(0xFFFFCE6B),
        boardBase = Color(0xFFFDF2E9),
        cellBg = Color(0xFFFFFAF5),
        cellAltBg = Color(0xFFF7E5D8),
        cellBorder = Color(0xFFD9B29A),
        yardInnerBg = Color(0xFFFFFCFA),
        starColor = Color(0xFFF09622),
        starOutline = Color(0xFF945107),
        centerBg = Color(0xFFFFEDE1),
        arrowColor = Color(0xFF8F574A),
        dieBg = Color(0xFFFFF7F0),
        dieBorder = Color(0xFFDCAFA0),
        diePip = Color(0xFF3D1A18),
        red = TokenPalette(
            main = Color(0xFFE63E56),
            deep = Color(0xFF9B1C2F),
            light = Color(0xFFFF8294),
            tint = Color(0xFFFFE1E6),
            rimHighlight = Color(0xFFFFBAC4),
        ),
        green = TokenPalette(
            main = Color(0xFF18A69A),
            deep = Color(0xFF0B665E),
            light = Color(0xFF5DD8CE),
            tint = Color(0xFFD6F5F2),
            rimHighlight = Color(0xFFA2EAE4),
        ),
        yellow = TokenPalette(
            main = Color(0xFFF29B18),
            deep = Color(0xFFA35D00),
            light = Color(0xFFFFCC66),
            tint = Color(0xFFFFF0D4),
            rimHighlight = Color(0xFFFFE2AB),
        ),
        blue = TokenPalette(
            main = Color(0xFF4F5BD5),
            deep = Color(0xFF2B348E),
            light = Color(0xFF8C97FF),
            tint = Color(0xFFE0E3FF),
            rimHighlight = Color(0xFFBEC4FF),
        ),
    )

    val all: List<BoardTheme> = listOf(ClassicWood, RoyalVelvet, GardenMeadow, SunsetArcade)

    fun byId(id: String): BoardTheme = all.firstOrNull { it.id == id } ?: ClassicWood
}
