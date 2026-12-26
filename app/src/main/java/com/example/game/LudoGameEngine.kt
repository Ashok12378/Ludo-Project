package com.example.game

/**
 * Pure Ludo rules engine calculating legal moves, blockade walls, captures,
 * bonus turns, triple-six penalties, and final standings.
 */
object LudoGameEngine {

    fun createInitialState(
        seats: List<PlayerSeat>,
        rules: GameRules,
        themeId: String,
        tournamentId: Long? = null,
        tournamentName: String = "",
        tournamentRound: Int = 1,
        tournamentTotalRounds: Int = 1,
    ): GameState {
        val players = seats.mapIndexed { idx, seat ->
            val tokens = (0 until rules.tokensPerPlayer).map { tokenId ->
                TokenState(id = tokenId, progress = -1)
            }
            PlayerState(
                seatIndex = idx,
                profileId = seat.profileId,
                name = seat.name,
                avatarId = seat.avatarId,
                color = seat.color,
                tokens = tokens,
            )
        }
        return GameState(
            players = players,
            rules = rules,
            themeId = themeId,
            currentPlayerIndex = 0,
            phase = TurnPhase.WAITING_FOR_ROLL,
            startedAtMs = System.currentTimeMillis(),
            tournamentId = tournamentId,
            tournamentName = tournamentName,
            tournamentRound = tournamentRound,
            tournamentTotalRounds = tournamentTotalRounds,
        )
    }

    /** Returns the list of track indices currently forming an enemy blockade (2+ same-color tokens). */
    private fun enemyBlockades(state: GameState, playerIndex: Int): Set<Int> {
        if (!state.rules.blockadeEnabled) return emptySet()
        val blocked = mutableSetOf<Int>()
        state.players.forEachIndexed { idx, other ->
            if (idx == playerIndex) return@forEachIndexed
            val counts = mutableMapOf<Int, Int>()
            other.tokens.forEach { t ->
                val trackIdx = LudoBoardGeometry.trackIndexFor(other.color, t.progress)
                if (trackIdx != null) {
                    counts[trackIdx] = (counts[trackIdx] ?: 0) + 1
                }
            }
            counts.forEach { (trackIdx, c) ->
                if (c >= 2) blocked.add(trackIdx)
            }
        }
        return blocked
    }

    fun computeTargetProgress(
        token: TokenState,
        diceValue: Int,
        rules: GameRules,
    ): Int? {
        if (token.isFinished) return null
        return if (token.isInYard) {
            if (!rules.needSixToExit || diceValue == 6) 0 else null
        } else {
            val raw = token.progress + diceValue
            if (raw <= LudoBoardGeometry.FINISH_PROGRESS) {
                raw
            } else if (!rules.exactRollToFinish) {
                LudoBoardGeometry.FINISH_PROGRESS
            } else {
                null
            }
        }
    }

    fun movableTokenIds(state: GameState, diceValue: Int): Set<Int> {
        val player = state.currentPlayer
        val rules = state.rules
        val blockedTracks = enemyBlockades(state, state.currentPlayerIndex)

        return player.tokens.mapNotNull { token ->
            val target = computeTargetProgress(token, diceValue, rules) ?: return@mapNotNull null

            // Check if path crosses or lands on an enemy blockade wall
            if (blockedTracks.isNotEmpty()) {
                val steps = if (token.isInYard) {
                    listOf(0)
                } else {
                    ((token.progress + 1)..target.coerceAtMost(50)).toList()
                }
                val hitsBlockade = steps.any { prog ->
                    val ti = LudoBoardGeometry.trackIndexFor(player.color, prog)
                    ti != null && ti in blockedTracks
                }
                if (hitsBlockade) return@mapNotNull null
            }

            token.id
        }.toSet()
    }

    data class MoveResolution(
        val updatedPlayers: List<PlayerState>,
        val capturedTokens: List<Pair<Int, Int>>, // (victimPlayerIdx, victimTokenId)
        val landedOnSafeStar: Boolean,
        val finishedToken: Boolean,
        val exitedYard: Boolean,
        val updatedFinishingOrder: List<Int>,
        val grantsExtraTurn: Boolean,
        val eventMessage: String?,
    )

    fun resolveMove(
        state: GameState,
        tokenId: Int,
        diceValue: Int,
        targetProgress: Int,
    ): MoveResolution {
        val moverIdx = state.currentPlayerIndex
        val mover = state.players[moverIdx]
        val tokenBefore = mover.tokens.first { it.id == tokenId }
        val exitedYard = tokenBefore.isInYard
        val finishedToken = targetProgress == LudoBoardGeometry.FINISH_PROGRESS

        val mutablePlayers = state.players.toMutableList()
        val updatedMoverTokens = mover.tokens.map {
            if (it.id == tokenId) it.copy(progress = targetProgress) else it
        }

        var landedOnSafeStar = false
        val capturedList = mutableListOf<Pair<Int, Int>>()

        // Check captures on outer track
        val landedTrackIdx = LudoBoardGeometry.trackIndexFor(mover.color, targetProgress)
        if (landedTrackIdx != null) {
            val isSafe = LudoBoardGeometry.isSafeCell(landedTrackIdx, state.rules.safeStarsEnabled)
            if (isSafe && targetProgress > 0) {
                landedOnSafeStar = true
            }
            if (!isSafe) {
                state.players.forEachIndexed { victimIdx, victim ->
                    if (victimIdx == moverIdx) return@forEachIndexed
                    val tokensAtCell = victim.tokens.filter { t ->
                        LudoBoardGeometry.trackIndexFor(victim.color, t.progress) == landedTrackIdx
                    }
                    // If blockadeEnabled, 2+ opponent tokens stacked are immune to single capture
                    val canCapture = tokensAtCell.isNotEmpty() &&
                        !(state.rules.blockadeEnabled && tokensAtCell.size >= 2)
                    if (canCapture) {
                        val updatedVictimTokens = victim.tokens.map { t ->
                            if (tokensAtCell.any { it.id == t.id }) {
                                capturedList.add(victimIdx to t.id)
                                t.copy(progress = -1)
                            } else {
                                t
                            }
                        }
                        mutablePlayers[victimIdx] = victim.copy(tokens = updatedVictimTokens)
                    }
                }
            }
        }

        var updatedOrder = state.finishingOrder
        var moverRank = mover.finishRank
        val allHome = updatedMoverTokens.all { it.isFinished }
        if (allHome && moverRank == null) {
            moverRank = updatedOrder.size + 1
            updatedOrder = updatedOrder + moverIdx
        }

        mutablePlayers[moverIdx] = mover.copy(
            tokens = updatedMoverTokens,
            captures = mover.captures + capturedList.size,
            finishRank = moverRank,
        )

        val bonusFromSix = state.rules.extraTurnOnSix && diceValue == 6
        val bonusFromCapture = state.rules.bonusTurnOnCapture && capturedList.isNotEmpty()
        val bonusFromHome = finishedToken
        val grantsExtraTurn = !allHome && (bonusFromSix || bonusFromCapture || bonusFromHome)

        val message = when {
            allHome && moverRank == 1 -> "${mover.name} wins!"
            allHome -> "${mover.name} finished #${moverRank}!"
            capturedList.isNotEmpty() -> {
                val victimName = state.players[capturedList.first().first].name
                if (state.rules.bonusTurnOnCapture) {
                    "${mover.name} captured $victimName! Bonus roll!"
                } else {
                    "${mover.name} sent $victimName home!"
                }
            }
            finishedToken -> "${mover.name} reached Home! Bonus roll!"
            landedOnSafeStar -> "${mover.name} is safe on a star!"
            bonusFromSix -> "${mover.name} rolled a 6 — roll again!"
            else -> null
        }

        return MoveResolution(
            updatedPlayers = mutablePlayers,
            capturedTokens = capturedList,
            landedOnSafeStar = landedOnSafeStar,
            finishedToken = finishedToken,
            exitedYard = exitedYard,
            updatedFinishingOrder = updatedOrder,
            grantsExtraTurn = grantsExtraTurn,
            eventMessage = message,
        )
    }

    /** Returns the next active seat index that hasn't finished yet. */
    fun nextPlayerIndex(players: List<PlayerState>, currentIndex: Int): Int {
        val count = players.size
        for (offset in 1..count) {
            val candidate = (currentIndex + offset) % count
            if (!players[candidate].allFinished) return candidate
        }
        return currentIndex
    }

    /** Checks whether the match should conclude (1st player finished when 2+ remain or only 1 unfinished). */
    fun isMatchComplete(players: List<PlayerState>): Boolean {
        val finishedCount = players.count { it.allFinished }
        return if (players.size <= 2) {
            finishedCount >= 1
        } else {
            // End as soon as 1 winner claims victory (keeps local multiplayer snappy & celebratory!)
            finishedCount >= 1
        }
    }

    /** Computes full ranked list of player indices for standings & tournament points. */
    fun computeStandings(state: GameState): List<PlayerState> {
        val finished = state.finishingOrder.mapNotNull { state.players.getOrNull(it) }
        val unfinished = state.players
            .filter { it.seatIndex !in state.finishingOrder }
            .sortedByDescending { p ->
                p.tokens.sumOf { t ->
                    when {
                        t.isFinished -> 65
                        t.isInYard -> 0
                        else -> t.progress + 1
                    }
                }
            }
        return finished + unfinished
    }

    fun tournamentPointsForRank(rank1Based: Int, playerCount: Int): Int =
        (playerCount - rank1Based + 1).coerceAtLeast(1)
}
