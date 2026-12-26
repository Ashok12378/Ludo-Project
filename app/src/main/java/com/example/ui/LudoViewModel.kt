package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.LudoRepository
import com.example.data.PlayerMatchStats
import com.example.data.local.LudoDatabase
import com.example.data.local.MatchRecordEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.TournamentRecordEntity
import com.example.game.BoardThemes
import com.example.game.DiceEvent
import com.example.game.GameRules
import com.example.game.GameState
import com.example.game.LudoBoardGeometry
import com.example.game.LudoGameEngine
import com.example.game.PlayerColor
import com.example.game.PlayerSeat
import com.example.game.TournamentCodec
import com.example.game.TournamentParticipant
import com.example.game.TurnPhase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppScreen {
    HOME,
    SETUP,
    GAME,
    PROFILES,
    STATS,
    TOURNAMENT,
}

data class SetupState(
    val isTournament: Boolean = false,
    val tournamentName: String = "Royal Cup",
    val tournamentRounds: Int = 3,
    val playerCount: Int = 4,
    val themeId: String = BoardThemes.ClassicWood.id,
    val rules: GameRules = GameRules(),
    val assignedProfileIds: List<Long> = emptyList(),
)

data class AppUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val setup: SetupState = SetupState(),
    val gameState: GameState? = null,
    val animatingDiceFace: Int = 6,
    val hoppingTokenKey: String? = null, // "seatIdx:tokenId"
    val hopProgress: Float = 0f,
    val tournamentStandingsSnapshot: List<TournamentParticipant> = emptyList(),
    val lastRoundTournamentComplete: Boolean = false,
    val eventCounter: Long = 1L,
)

class LudoViewModel(application: Application) : AndroidViewModel(application) {
    private val db = LudoDatabase.getInstance(application)
    private val repository = LudoRepository(db.ludoDao())
    val soundManager = SoundManager(application)

    val profiles: StateFlow<List<PlayerProfileEntity>> = repository.profiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentMatches: StateFlow<List<MatchRecordEntity>> = repository.recentMatches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tournaments: StateFlow<List<TournamentRecordEntity>> = repository.tournaments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeTournament: StateFlow<TournamentRecordEntity?> = repository.activeTournament
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private var actionJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureDefaultProfiles()
            val loaded = repository.profiles.first { it.isNotEmpty() }
            syncDefaultSetupSeats(loaded)
        }
    }

    private fun syncDefaultSetupSeats(allProfiles: List<PlayerProfileEntity>) {
        _uiState.update { state ->
            if (state.setup.assignedProfileIds.isNotEmpty()) return@update state
            val ordered = allProfiles.sortedBy { it.id }.take(4).map { it.id }
            state.copy(setup = state.setup.copy(assignedProfileIds = ordered))
        }
    }

    fun navigateTo(screen: AppScreen) {
        soundManager.playTap()
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun goBack() {
        soundManager.playTap()
        actionJob?.cancel()
        _uiState.update { state ->
            when (state.currentScreen) {
                AppScreen.HOME -> state
                AppScreen.GAME -> state.copy(
                    currentScreen = if (state.gameState?.isTournament == true) AppScreen.TOURNAMENT else AppScreen.HOME,
                    gameState = null,
                    hoppingTokenKey = null,
                )
                else -> state.copy(currentScreen = AppScreen.HOME)
            }
        }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        soundManager.soundEnabled = next
        _uiState.update { it.copy(soundEnabled = next) }
        if (next) soundManager.playTap()
    }

    fun toggleHaptics() {
        val next = !_uiState.value.hapticsEnabled
        soundManager.hapticsEnabled = next
        _uiState.update { it.copy(hapticsEnabled = next) }
        soundManager.playTap()
    }

    fun openSetup(isTournament: Boolean) {
        soundManager.playTap()
        val available = profiles.value.sortedBy { it.id }
        _uiState.update { state ->
            val currentIds = state.setup.assignedProfileIds
                .filter { id -> available.any { it.id == id } }
                .toMutableList()
            while (currentIds.size < state.setup.playerCount && currentIds.size < available.size) {
                val nextCandidate = available.firstOrNull { it.id !in currentIds } ?: break
                currentIds.add(nextCandidate.id)
            }
            if (currentIds.size < 2 && available.size >= 2) {
                currentIds.clear()
                currentIds.addAll(available.take(4).map { it.id })
            }
            state.copy(
                currentScreen = AppScreen.SETUP,
                setup = state.setup.copy(
                    isTournament = isTournament,
                    assignedProfileIds = currentIds,
                ),
            )
        }
    }

    fun updateSetupPlayerCount(count: Int) {
        soundManager.playTap()
        val clamped = count.coerceIn(2, 4)
        val available = profiles.value.sortedBy { it.id }
        _uiState.update { state ->
            val ids = state.setup.assignedProfileIds.toMutableList()
            while (ids.size < clamped) {
                val next = available.firstOrNull { it.id !in ids } ?: available.firstOrNull() ?: break
                ids.add(next.id)
            }
            state.copy(setup = state.setup.copy(playerCount = clamped, assignedProfileIds = ids))
        }
    }

    fun updateSetupTheme(themeId: String) {
        soundManager.playTap()
        _uiState.update { it.copy(setup = it.setup.copy(themeId = themeId)) }
    }

    fun updateSetupTournamentRounds(rounds: Int) {
        soundManager.playTap()
        _uiState.update { it.copy(setup = it.setup.copy(tournamentRounds = rounds.coerceIn(2, 7))) }
    }

    fun updateSetupTournamentName(name: String) {
        _uiState.update { it.copy(setup = it.setup.copy(tournamentName = name.take(28))) }
    }

    fun updateSetupRules(transform: (GameRules) -> GameRules) {
        soundManager.playTap()
        _uiState.update { state ->
            state.copy(setup = state.setup.copy(rules = transform(state.setup.rules)))
        }
    }

    fun assignProfileToSeat(seatIndex: Int, profileId: Long) {
        soundManager.playTap()
        _uiState.update { state ->
            val ids = state.setup.assignedProfileIds.toMutableList()
            while (ids.size <= seatIndex) ids.add(profileId)
            val existingAtOther = ids.indexOf(profileId)
            if (existingAtOther >= 0 && existingAtOther != seatIndex) {
                val prev = ids[seatIndex]
                ids[existingAtOther] = prev
            }
            ids[seatIndex] = profileId
            state.copy(setup = state.setup.copy(assignedProfileIds = ids))
        }
    }

    fun saveProfile(
        id: Long,
        name: String,
        avatarId: String,
        preferredColor: PlayerColor,
    ) {
        soundManager.playTap()
        val trimmed = name.trim().ifEmpty { "Player" }.take(14)
        viewModelScope.launch {
            val existing = if (id != 0L) profiles.value.firstOrNull { it.id == id } else null
            val savedId = repository.saveProfile(
                existing?.copy(
                    name = trimmed,
                    avatarId = avatarId,
                    preferredColor = preferredColor.name,
                ) ?: PlayerProfileEntity(
                    name = trimmed,
                    avatarId = avatarId,
                    preferredColor = preferredColor.name,
                )
            )
            if (existing == null) {
                _uiState.update { state ->
                    if (state.setup.assignedProfileIds.size < 4) {
                        state.copy(
                            setup = state.setup.copy(
                                assignedProfileIds = state.setup.assignedProfileIds + savedId
                            )
                        )
                    } else state
                }
            }
        }
    }

    fun deleteProfile(id: Long) {
        soundManager.playTap()
        viewModelScope.launch {
            if (profiles.value.size > 2) {
                repository.deleteProfile(id)
                _uiState.update { state ->
                    state.copy(
                        setup = state.setup.copy(
                            assignedProfileIds = state.setup.assignedProfileIds.filterNot { it == id }
                        )
                    )
                }
            }
        }
    }

    fun clearHistory() {
        soundManager.playTap()
        viewModelScope.launch { repository.clearMatchHistory() }
    }

    fun startFromSetup() {
        soundManager.playTap()
        actionJob?.cancel()
        viewModelScope.launch {
            val allProfiles = repository.profiles.first { it.isNotEmpty() }
            val setup = _uiState.value.setup
            val seatColors = PlayerColor.seatsForPlayerCount(setup.playerCount)

            val seats = seatColors.mapIndexed { idx, color ->
                val targetId = setup.assignedProfileIds.getOrNull(idx)
                val profile = allProfiles.firstOrNull { it.id == targetId }
                    ?: allProfiles[idx % allProfiles.size]
                PlayerSeat(
                    profileId = profile.id,
                    name = profile.name,
                    avatarId = profile.avatarId,
                    color = color,
                )
            }

            if (setup.isTournament) {
                val participants = seats.map {
                    TournamentParticipant(
                        profileId = it.profileId,
                        seatColor = it.color,
                        name = it.name,
                        avatarId = it.avatarId,
                    )
                }
                val cleanName = setup.tournamentName.trim().ifEmpty { "Royal Cup" }
                val record = TournamentRecordEntity(
                    name = cleanName,
                    totalRounds = setup.tournamentRounds,
                    completedRounds = 0,
                    themeId = setup.themeId,
                    rulesEncoded = setup.rules.encode(),
                    participantsEncoded = TournamentCodec.encodeParticipants(participants),
                )
                val tournamentId = repository.createTournament(record)
                val gameState = LudoGameEngine.createInitialState(
                    seats = seats,
                    rules = setup.rules,
                    themeId = setup.themeId,
                    tournamentId = tournamentId,
                    tournamentName = cleanName,
                    tournamentRound = 1,
                    tournamentTotalRounds = setup.tournamentRounds,
                )
                _uiState.update {
                    it.copy(
                        currentScreen = AppScreen.GAME,
                        gameState = gameState,
                        animatingDiceFace = 6,
                        hoppingTokenKey = null,
                        tournamentStandingsSnapshot = participants,
                        lastRoundTournamentComplete = false,
                    )
                }
            } else {
                val gameState = LudoGameEngine.createInitialState(
                    seats = seats,
                    rules = setup.rules,
                    themeId = setup.themeId,
                )
                _uiState.update {
                    it.copy(
                        currentScreen = AppScreen.GAME,
                        gameState = gameState,
                        animatingDiceFace = 6,
                        hoppingTokenKey = null,
                        lastRoundTournamentComplete = false,
                    )
                }
            }
        }
    }

    fun resumeTournamentRound(tournament: TournamentRecordEntity) {
        soundManager.playTap()
        actionJob?.cancel()
        val participants = TournamentCodec.decodeParticipants(tournament.participantsEncoded)
        if (participants.isEmpty()) return
        val seats = participants.map {
            PlayerSeat(
                profileId = it.profileId,
                name = it.name,
                avatarId = it.avatarId,
                color = it.seatColor,
            )
        }
        val nextRound = (tournament.completedRounds + 1).coerceAtMost(tournament.totalRounds)
        val gameState = LudoGameEngine.createInitialState(
            seats = seats,
            rules = GameRules.decode(tournament.rulesEncoded),
            themeId = tournament.themeId,
            tournamentId = tournament.id,
            tournamentName = tournament.name,
            tournamentRound = nextRound,
            tournamentTotalRounds = tournament.totalRounds,
        )
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.GAME,
                gameState = gameState,
                animatingDiceFace = 6,
                hoppingTokenKey = null,
                tournamentStandingsSnapshot = participants,
                lastRoundTournamentComplete = false,
            )
        }
    }

    fun deleteTournament(id: Long) {
        soundManager.playTap()
        viewModelScope.launch { repository.deleteTournament(id) }
    }

    fun rematchCurrentGame() {
        soundManager.playTap()
        actionJob?.cancel()
        val current = _uiState.value.gameState ?: return
        val seats = current.players.map {
            PlayerSeat(it.profileId, it.name, it.avatarId, it.color)
        }
        if (current.isTournament && current.tournamentId != null && !_uiState.value.lastRoundTournamentComplete) {
            viewModelScope.launch {
                val t = repository.getTournamentById(current.tournamentId)
                if (t != null && !t.isCompleted) {
                    resumeTournamentRound(t)
                } else {
                    startFreshQuickMatch(seats, current.rules, current.themeId)
                }
            }
        } else {
            startFreshQuickMatch(seats, current.rules, current.themeId)
        }
    }

    private fun startFreshQuickMatch(seats: List<PlayerSeat>, rules: GameRules, themeId: String) {
        val fresh = LudoGameEngine.createInitialState(seats, rules, themeId)
        _uiState.update {
            it.copy(
                gameState = fresh,
                animatingDiceFace = 6,
                hoppingTokenKey = null,
                lastRoundTournamentComplete = false,
            )
        }
    }

    fun rollDice() {
        val current = _uiState.value.gameState ?: return
        if (current.phase != TurnPhase.WAITING_FOR_ROLL) return

        actionJob?.cancel()
        actionJob = viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    gameState = state.gameState?.copy(
                        phase = TurnPhase.ROLLING,
                        eventBanner = null,
                    )
                )
            }
            soundManager.playDiceRattle()

            // Tactile tumbling animation frames
            val frameDelays = listOf(45L, 50L, 55L, 60L, 68L, 76L, 88L, 102L, 120L)
            var lastFace = current.diceValue
            for (d in frameDelays) {
                var candidate = Random.nextInt(1, 7)
                if (candidate == lastFace) candidate = (candidate % 6) + 1
                lastFace = candidate
                _uiState.update { it.copy(animatingDiceFace = candidate) }
                delay(d)
            }

            val finalValue = Random.nextInt(1, 7)
            _uiState.update { it.copy(animatingDiceFace = finalValue) }
            soundManager.playDiceLand(finalValue)

            val stateAfterRoll = _uiState.value.gameState ?: return@launch
            val activePlayer = stateAfterRoll.currentPlayer
            val updatedSixes = if (finalValue == 6) stateAfterRoll.consecutiveSixes + 1 else 0
            val updatedPlayers = stateAfterRoll.players.map {
                if (it.seatIndex == activePlayer.seatIndex && finalValue == 6) {
                    it.copy(sixesRolled = it.sixesRolled + 1)
                } else it
            }

            // Three consecutive sixes penalty
            if (stateAfterRoll.rules.threeSixesPenalty && updatedSixes >= 3) {
                soundManager.playPenalty()
                val evtId = nextEventId()
                _uiState.update {
                    it.copy(
                        gameState = stateAfterRoll.copy(
                            players = updatedPlayers,
                            diceValue = finalValue,
                            lastRollToken = evtId,
                            consecutiveSixes = 0,
                            totalTurns = stateAfterRoll.totalTurns + 1,
                            movableTokenIds = emptySet(),
                            eventBanner = DiceEvent(
                                id = evtId,
                                message = "Three 6s! ${activePlayer.name} loses turn",
                                accentColor = activePlayer.color,
                                isPositive = false,
                            ),
                        )
                    )
                }
                delay(950L)
                advanceToNextPlayer()
                return@launch
            }

            val tempState = stateAfterRoll.copy(
                players = updatedPlayers,
                diceValue = finalValue,
                consecutiveSixes = updatedSixes,
                totalTurns = stateAfterRoll.totalTurns + 1,
            )
            val movable = LudoGameEngine.movableTokenIds(tempState, finalValue)

            if (movable.isEmpty()) {
                val evtId = nextEventId()
                val noMoveMsg = if (stateAfterRoll.rules.needSixToExit &&
                    activePlayer.tokens.all { it.isInYard || it.isFinished } &&
                    finalValue != 6
                ) {
                    "Need a 6 to leave home"
                } else {
                    "No valid moves"
                }
                _uiState.update {
                    it.copy(
                        gameState = tempState.copy(
                            lastRollToken = evtId,
                            movableTokenIds = emptySet(),
                            eventBanner = DiceEvent(
                                id = evtId,
                                message = noMoveMsg,
                                accentColor = activePlayer.color,
                                isPositive = false,
                            ),
                        )
                    )
                }
                delay(760L)
                if (stateAfterRoll.rules.extraTurnOnSix && finalValue == 6) {
                    grantBonusTurn(
                        message = "No move, roll again!",
                        isPositive = true,
                    )
                } else {
                    advanceToNextPlayer()
                }
            } else {
                val evtId = nextEventId()
                _uiState.update {
                    it.copy(
                        gameState = tempState.copy(
                            lastRollToken = evtId,
                            phase = TurnPhase.WAITING_FOR_MOVE,
                            movableTokenIds = movable,
                            eventBanner = DiceEvent(
                                id = evtId,
                                message = if (movable.size == 1) {
                                    "Tap your glowing piece!"
                                } else {
                                    "Choose a token to move $finalValue"
                                },
                                accentColor = activePlayer.color,
                                isPositive = true,
                            ),
                        )
                    )
                }
            }
        }
    }

    fun selectTokenToMove(tokenId: Int) {
        val current = _uiState.value.gameState ?: return
        if (current.phase != TurnPhase.WAITING_FOR_MOVE) return
        if (tokenId !in current.movableTokenIds) return

        val player = current.currentPlayer
        val token = player.tokens.firstOrNull { it.id == tokenId } ?: return
        val targetProgress = LudoGameEngine.computeTargetProgress(token, current.diceValue, current.rules)
            ?: return

        actionJob?.cancel()
        actionJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    gameState = it.gameState?.copy(
                        phase = TurnPhase.MOVING,
                        movableTokenIds = emptySet(),
                    )
                )
            }

            val hopKey = "${player.seatIndex}:$tokenId"
            // Animate step by step along track!
            if (token.isInYard) {
                soundManager.playTokenExit()
                animateSingleHop(player.seatIndex, tokenId, 0, hopKey, 165L)
            } else {
                var p = token.progress
                var stepCount = 0
                while (p < targetProgress) {
                    p++
                    stepCount++
                    soundManager.playTokenStep(stepCount)
                    animateSingleHop(player.seatIndex, tokenId, p, hopKey, 145L)
                }
            }

            _uiState.update { it.copy(hoppingTokenKey = null, hopProgress = 0f) }

            // Use original pre-move state for clean resolution
            val resolution = LudoGameEngine.resolveMove(
                state = current,
                tokenId = tokenId,
                diceValue = current.diceValue,
                targetProgress = targetProgress,
            )

            if (resolution.capturedTokens.isNotEmpty()) {
                soundManager.playCapture()
            } else if (resolution.finishedToken) {
                soundManager.playTokenHome()
            } else if (resolution.landedOnSafeStar) {
                soundManager.playSafeStar()
            }

            val evtId = nextEventId()
            val banner = resolution.eventMessage?.let { msg ->
                DiceEvent(
                    id = evtId,
                    message = msg,
                    accentColor = player.color,
                    isPositive = true,
                )
            }

            val postMoveState = current.copy(
                players = resolution.updatedPlayers,
                finishingOrder = resolution.updatedFinishingOrder,
                movableTokenIds = emptySet(),
                eventBanner = banner,
            )

            if (LudoGameEngine.isMatchComplete(resolution.updatedPlayers)) {
                soundManager.playVictory()
                val overState = postMoveState.copy(phase = TurnPhase.GAME_OVER)
                _uiState.update { it.copy(gameState = overState) }
                commitMatchAndTournament(overState)
                return@launch
            }

            _uiState.update { it.copy(gameState = postMoveState) }

            if (resolution.capturedTokens.isNotEmpty() || resolution.finishedToken) {
                delay(520L)
            } else {
                delay(180L)
            }

            if (resolution.grantsExtraTurn) {
                _uiState.update {
                    it.copy(
                        gameState = it.gameState?.copy(
                            phase = TurnPhase.WAITING_FOR_ROLL,
                            consecutiveSixes = if (current.diceValue == 6) current.consecutiveSixes else 0,
                        )
                    )
                }
            } else {
                advanceToNextPlayer()
            }
        }
    }

    private suspend fun animateSingleHop(
        seatIndex: Int,
        tokenId: Int,
        nextProgress: Int,
        hopKey: String,
        durationMs: Long,
    ) {
        _uiState.update { state ->
            val gs = state.gameState ?: return@update state
            val updatedPlayers = gs.players.map { p ->
                if (p.seatIndex != seatIndex) p
                else p.copy(
                    tokens = p.tokens.map { t ->
                        if (t.id == tokenId) t.copy(progress = nextProgress) else t
                    }
                )
            }
            state.copy(
                gameState = gs.copy(players = updatedPlayers),
                hoppingTokenKey = hopKey,
                hopProgress = 1f,
            )
        }
        delay(durationMs / 2)
        _uiState.update { it.copy(hopProgress = 0.25f) }
        delay(durationMs / 2)
    }

    private fun grantBonusTurn(message: String, isPositive: Boolean) {
        val evtId = nextEventId()
        _uiState.update { state ->
            val gs = state.gameState ?: return@update state
            state.copy(
                gameState = gs.copy(
                    phase = TurnPhase.WAITING_FOR_ROLL,
                    movableTokenIds = emptySet(),
                    eventBanner = DiceEvent(evtId, message, gs.currentPlayer.color, isPositive),
                )
            )
        }
    }

    private fun advanceToNextPlayer() {
        _uiState.update { state ->
            val gs = state.gameState ?: return@update state
            val nextIdx = LudoGameEngine.nextPlayerIndex(gs.players, gs.currentPlayerIndex)
            state.copy(
                gameState = gs.copy(
                    currentPlayerIndex = nextIdx,
                    phase = TurnPhase.WAITING_FOR_ROLL,
                    consecutiveSixes = 0,
                    movableTokenIds = emptySet(),
                )
            )
        }
    }

    private fun commitMatchAndTournament(finishedState: GameState) {
        if (finishedState.isVictoryCommitted) return
        _uiState.update {
            it.copy(gameState = it.gameState?.copy(isVictoryCommitted = true))
        }
        viewModelScope.launch {
            val standings = LudoGameEngine.computeStandings(finishedState)
            val winner = standings.firstOrNull() ?: return@launch
            val durationSec = ((System.currentTimeMillis() - finishedState.startedAtMs) / 1000L)
                .toInt()
                .coerceAtLeast(1)

            val matchRecord = MatchRecordEntity(
                mode = if (finishedState.isTournament) "TOURNAMENT" else "CLASSIC",
                themeId = finishedState.themeId,
                winnerName = winner.name,
                winnerAvatarId = winner.avatarId,
                winnerColor = winner.color.name,
                playerCount = finishedState.players.size,
                totalTurns = finishedState.totalTurns,
                durationSec = durationSec,
                standingsSummary = standings.joinToString(" • ") { it.name },
            )

            val statsUpdates = standings.mapIndexed { idx, player ->
                PlayerMatchStats(
                    profileId = player.profileId,
                    isWinner = idx == 0,
                    captures = player.captures,
                    sixes = player.sixesRolled,
                    tokensHome = player.finishedCount,
                )
            }
            repository.recordMatchResult(matchRecord, statsUpdates)

            val tid = finishedState.tournamentId
            if (tid != null) {
                val tournament = repository.getTournamentById(tid) ?: return@launch
                val currentParticipants = TournamentCodec.decodeParticipants(tournament.participantsEncoded)
                val updatedParticipants = currentParticipants.map { part ->
                    val rankIdx = standings.indexOfFirst {
                        it.profileId == part.profileId && it.color == part.seatColor
                    }
                    if (rankIdx >= 0) {
                        val pts = LudoGameEngine.tournamentPointsForRank(rankIdx + 1, standings.size)
                        part.copy(
                            points = part.points + pts,
                            roundWins = part.roundWins + if (rankIdx == 0) 1 else 0,
                        )
                    } else part
                }.sortedWith(compareByDescending<TournamentParticipant> { it.points }.thenByDescending { it.roundWins })

                val newCompleted = tournament.completedRounds + 1
                val isDone = newCompleted >= tournament.totalRounds
                val champion = updatedParticipants.firstOrNull()
                val updatedWinnersCsv = if (tournament.roundWinnersCsv.isBlank()) {
                    winner.name
                } else {
                    "${tournament.roundWinnersCsv},${winner.name}"
                }

                repository.updateTournament(
                    tournament.copy(
                        completedRounds = newCompleted,
                        participantsEncoded = TournamentCodec.encodeParticipants(updatedParticipants),
                        roundWinnersCsv = updatedWinnersCsv,
                        isCompleted = isDone,
                        championName = if (isDone) champion?.name.orEmpty() else "",
                        championAvatarId = if (isDone) champion?.avatarId.orEmpty() else "",
                    )
                )

                if (isDone && champion != null) {
                    repository.awardTournamentChampion(champion.profileId)
                }

                _uiState.update {
                    it.copy(
                        tournamentStandingsSnapshot = updatedParticipants,
                        lastRoundTournamentComplete = isDone,
                    )
                }
            }
        }
    }

    private fun nextEventId(): Long {
        var next = 0L
        _uiState.update {
            next = it.eventCounter + 1L
            it.copy(eventCounter = next)
        }
        return next
    }
}
