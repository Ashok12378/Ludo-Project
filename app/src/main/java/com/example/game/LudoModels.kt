package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

/**
 * Cute avatar catalog combining 4 bespoke 3D clay-toy portraits with 6 custom
 * Canvas-illustrated wooden charm characters so players have 10 unique choices.
 */
data class AvatarOption(
    val id: String,
    val label: String,
    val bgColor: Color,
    @DrawableRes val drawableRes: Int? = null,
)

object AvatarCatalog {
    val all: List<AvatarOption> = listOf(
        AvatarOption("fox", "Foxy", Color(0xFFFFE5DC), R.drawable.img_avatar_fox),
        AvatarOption("panda", "Mochi", Color(0xFFDCF7EA), R.drawable.img_avatar_panda),
        AvatarOption("duck", "Pip", Color(0xFFFFF5CC), R.drawable.img_avatar_duck),
        AvatarOption("penguin", "Waddle", Color(0xFFDCEEFF), R.drawable.img_avatar_penguin),
        AvatarOption("bear", "Honey", Color(0xFFF3E2CE)),
        AvatarOption("bunny", "Clover", Color(0xFFFDE4EC)),
        AvatarOption("cat", "Marmalade", Color(0xFFFFEED6)),
        AvatarOption("owl", "Hoot", Color(0xFFE6E1FA)),
        AvatarOption("frog", "Sprout", Color(0xFFDDF5D9)),
        AvatarOption("lion", "Sunny", Color(0xFFFFEBB8)),
    )

    fun byId(id: String): AvatarOption = all.firstOrNull { it.id == id } ?: all.first()
}

data class GameRules(
    val needSixToExit: Boolean = true,
    val extraTurnOnSix: Boolean = true,
    val threeSixesPenalty: Boolean = true,
    val bonusTurnOnCapture: Boolean = true,
    val safeStarsEnabled: Boolean = true,
    val exactRollToFinish: Boolean = true,
    val blockadeEnabled: Boolean = true,
    val quickTwoTokens: Boolean = false,
) {
    val tokensPerPlayer: Int get() = if (quickTwoTokens) 2 else 4

    fun encode(): String = listOf(
        if (needSixToExit) 1 else 0,
        if (extraTurnOnSix) 1 else 0,
        if (threeSixesPenalty) 1 else 0,
        if (bonusTurnOnCapture) 1 else 0,
        if (safeStarsEnabled) 1 else 0,
        if (exactRollToFinish) 1 else 0,
        if (blockadeEnabled) 1 else 0,
        if (quickTwoTokens) 1 else 0,
    ).joinToString(",")

    companion object {
        fun decode(encoded: String): GameRules {
            val parts = encoded.split(",")
            if (parts.size < 8) return GameRules()
            return GameRules(
                needSixToExit = parts[0] == "1",
                extraTurnOnSix = parts[1] == "1",
                threeSixesPenalty = parts[2] == "1",
                bonusTurnOnCapture = parts[3] == "1",
                safeStarsEnabled = parts[4] == "1",
                exactRollToFinish = parts[5] == "1",
                blockadeEnabled = parts[6] == "1",
                quickTwoTokens = parts[7] == "1",
            )
        }
    }
}

data class TokenState(
    val id: Int, // 0..3 within player
    val progress: Int = -1, // -1 = yard, 0..50 = outer track, 51..55 = home column, 56 = finished
) {
    val isInYard: Boolean get() = progress == -1
    val isFinished: Boolean get() = progress == 56
    val isOnBoard: Boolean get() = progress in 0..55
    val isInHomeColumn: Boolean get() = progress in 51..55
}

data class PlayerSeat(
    val profileId: Long,
    val name: String,
    val avatarId: String,
    val color: PlayerColor,
)

data class PlayerState(
    val seatIndex: Int,
    val profileId: Long,
    val name: String,
    val avatarId: String,
    val color: PlayerColor,
    val tokens: List<TokenState>,
    val captures: Int = 0,
    val sixesRolled: Int = 0,
    val finishRank: Int? = null, // 1 = 1st place, etc.
) {
    val finishedCount: Int get() = tokens.count { it.isFinished }
    val allFinished: Boolean get() = tokens.all { it.isFinished }
}

enum class TurnPhase {
    WAITING_FOR_ROLL,
    ROLLING,
    WAITING_FOR_MOVE,
    MOVING,
    GAME_OVER,
}

data class DiceEvent(
    val id: Long = 0L,
    val message: String,
    val accentColor: PlayerColor? = null,
    val isPositive: Boolean = true,
)

data class GameState(
    val players: List<PlayerState>,
    val rules: GameRules,
    val themeId: String,
    val currentPlayerIndex: Int = 0,
    val diceValue: Int = 6,
    val lastRollToken: Long = 0L,
    val phase: TurnPhase = TurnPhase.WAITING_FOR_ROLL,
    val consecutiveSixes: Int = 0,
    val movableTokenIds: Set<Int> = emptySet(),
    val totalTurns: Int = 0,
    val startedAtMs: Long = System.currentTimeMillis(),
    val eventBanner: DiceEvent? = null,
    val finishingOrder: List<Int> = emptyList(), // seat indices in finish order
    val tournamentId: Long? = null,
    val tournamentName: String = "",
    val tournamentRound: Int = 1,
    val tournamentTotalRounds: Int = 1,
    val isVictoryCommitted: Boolean = false,
) {
    val currentPlayer: PlayerState get() = players[currentPlayerIndex]
    val winner: PlayerState? get() = finishingOrder.firstOrNull()?.let { players.getOrNull(it) }
    val isTournament: Boolean get() = tournamentId != null
}

data class TournamentParticipant(
    val profileId: Long,
    val seatColor: PlayerColor,
    val name: String,
    val avatarId: String,
    val points: Int = 0,
    val roundWins: Int = 0,
)

object TournamentCodec {
    fun encodeParticipants(list: List<TournamentParticipant>): String =
        list.joinToString("|") { p ->
            val safeName = p.name.replace("|", " ").replace(":", " ").trim().ifEmpty { "Player" }
            "${p.profileId}:${p.seatColor.name}:$safeName:${p.avatarId}:${p.points}:${p.roundWins}"
        }

    fun decodeParticipants(encoded: String): List<TournamentParticipant> {
        if (encoded.isBlank()) return emptyList()
        return encoded.split("|").mapNotNull { chunk ->
            val parts = chunk.split(":")
            if (parts.size < 6) return@mapNotNull null
            TournamentParticipant(
                profileId = parts[0].toLongOrNull() ?: 0L,
                seatColor = PlayerColor.fromKey(parts[1]),
                name = parts[2],
                avatarId = parts[3],
                points = parts[4].toIntOrNull() ?: 0,
                roundWins = parts[5].toIntOrNull() ?: 0,
            )
        }
    }
}
