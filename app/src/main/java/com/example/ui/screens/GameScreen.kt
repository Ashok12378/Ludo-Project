package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.BoardTheme
import com.example.game.BoardThemes
import com.example.game.GameState
import com.example.game.LudoGameEngine
import com.example.game.PlayerColor
import com.example.game.PlayerState
import com.example.game.TournamentParticipant
import com.example.game.TurnPhase
import com.example.ui.components.AnimatedDiceView
import com.example.ui.components.AvatarView
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.LudoBoardCanvas
import com.example.ui.components.TactileButton
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassLight
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardCream
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoRed
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutLight
import com.example.ui.theme.WalnutMedium

@Composable
fun GameScreen(
    gameState: GameState,
    animatingDiceFace: Int,
    hoppingTokenKey: String?,
    hopProgress: Float,
    soundEnabled: Boolean,
    tournamentStandings: List<TournamentParticipant>,
    tournamentCompleted: Boolean,
    onToggleSound: () -> Unit,
    onRollDice: () -> Unit,
    onTokenTap: (Int) -> Unit,
    onRematchOrNextRound: () -> Unit,
    onExitToHome: () -> Unit,
) {
    var showLeaveDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (gameState.phase == TurnPhase.GAME_OVER) {
            onExitToHome()
        } else {
            showLeaveDialog = true
        }
    }

    val theme = BoardThemes.byId(gameState.themeId)
    val activePlayer = gameState.currentPlayer
    val activePalette = theme.paletteFor(activePlayer.color)
    val topPlayers = gameState.players.filter { it.color == PlayerColor.RED || it.color == PlayerColor.GREEN }
    val bottomPlayers = gameState.players.filter { it.color == PlayerColor.BLUE || it.color == PlayerColor.YELLOW }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ParchmentBg, ParchmentWarm, activePalette.tint.copy(alpha = 0.45f))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Compact Game Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(top = 4.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        if (gameState.phase == TurnPhase.GAME_OVER) onExitToHome()
                        else showLeaveDialog = true
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CardCream.copy(alpha = 0.92f))
                        .border(1.dp, CardBorder, CircleShape)
                        .testTag("game_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Leave match", tint = InkEspresso)
                }

                Spacer(Modifier.width(8.dp))

                // Center pill: Tournament Round or Theme Name
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(CardCream.copy(alpha = 0.92f))
                        .border(1.dp, CardBorder, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (gameState.isTournament) {
                        Icon(
                            Icons.Rounded.EmojiEvents,
                            null,
                            tint = BrassGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${gameState.tournamentName} • R${gameState.tournamentRound}/${gameState.tournamentTotalRounds}",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkEspresso,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(activePalette.main)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${activePlayer.name}'s Turn",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkEspresso,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CardCream.copy(alpha = 0.92f))
                        .border(1.dp, CardBorder, CircleShape)
                        .testTag("game_sound_toggle"),
                ) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = if (soundEnabled) "Mute sound" else "Unmute sound",
                        tint = InkEspresso,
                    )
                }
            }

            // Top Flanking Player HUD Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                topPlayers.sortedBy { if (it.color == PlayerColor.RED) 0 else 1 }.forEach { player ->
                    PlayerCornerBadge(
                        player = player,
                        isActive = player.seatIndex == gameState.currentPlayerIndex && gameState.phase != TurnPhase.GAME_OVER,
                        theme = theme,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Main 15x15 Wooden Ludo Board
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                contentAlignment = Alignment.Center,
            ) {
                LudoBoardCanvas(
                    gameState = gameState,
                    theme = theme,
                    hoppingTokenKey = hoppingTokenKey,
                    hopProgress = hopProgress,
                    onTokenTap = onTokenTap,
                )
            }

            Spacer(Modifier.height(8.dp))

            // Bottom Flanking Player HUD Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                bottomPlayers.sortedBy { if (it.color == PlayerColor.BLUE) 0 else 1 }.forEach { player ->
                    PlayerCornerBadge(
                        player = player,
                        isActive = player.seatIndex == gameState.currentPlayerIndex && gameState.phase != TurnPhase.GAME_OVER,
                        theme = theme,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Dynamic event status pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                contentAlignment = Alignment.Center,
            ) {
                val banner = gameState.eventBanner
                androidx.compose.animation.AnimatedVisibility(
                    visible = banner != null,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut(),
                ) {
                    if (banner != null) {
                        val bColor = banner.accentColor?.let { theme.paletteFor(it).main } ?: WalnutMedium
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (banner.isPositive) bColor else WalnutDark)
                                .padding(horizontal = 14.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = banner.message,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Tactile Dice Control Tray
            val isReadyToRoll = gameState.phase == TurnPhase.WAITING_FOR_ROLL
            val isRolling = gameState.phase == TurnPhase.ROLLING
            val statusLabel = when (gameState.phase) {
                TurnPhase.WAITING_FOR_ROLL -> "Tap to Roll"
                TurnPhase.ROLLING -> "Rolling…"
                TurnPhase.WAITING_FOR_MOVE -> "Tap a Glowing Token"
                TurnPhase.MOVING -> "Moving…"
                TurnPhase.GAME_OVER -> "Winner!"
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = WalnutDark.copy(alpha = 0.18f)),
                shape = RoundedCornerShape(24.dp),
                color = CardCream,
                border = androidx.compose.foundation.BorderStroke(2.dp, activePalette.main.copy(alpha = 0.6f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AvatarView(
                        avatarId = activePlayer.avatarId,
                        size = 54.dp,
                        borderColor = activePalette.main,
                        borderWidth = 3.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activePlayer.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = InkEspresso,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = activePalette.deep,
                            maxLines = 1,
                        )
                        if (gameState.consecutiveSixes > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(top = 2.dp),
                            ) {
                                repeat(gameState.consecutiveSixes) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(BrassGold)
                                    )
                                }
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${gameState.consecutiveSixes}× Six",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrassDark,
                                )
                            }
                        }
                    }

                    AnimatedDiceView(
                        faceValue = if (isRolling) animatingDiceFace else gameState.diceValue,
                        isRolling = isRolling,
                        isReadyToRoll = isReadyToRoll,
                        theme = theme,
                        accentPalette = activePalette,
                        size = 66.dp,
                        onRoll = onRollDice,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
        }

        // Victory Celebration + Confetti Overlay!
        AnimatedVisibility(
            visible = gameState.phase == TurnPhase.GAME_OVER,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            VictoryOverlay(
                gameState = gameState,
                theme = theme,
                tournamentStandings = tournamentStandings,
                tournamentCompleted = tournamentCompleted,
                onPrimaryAction = onRematchOrNextRound,
                onHome = onExitToHome,
            )
        }
    }

    if (showLeaveDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            containerColor = CardCream,
            title = {
                Text("Leave Match?", style = MaterialTheme.typography.titleLarge, color = InkEspresso)
            },
            text = {
                Text(
                    "Progress in this round will be lost.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                )
            },
            dismissButton = {
                TextButton(onClick = { showLeaveDialog = false }) {
                    Text("Keep Playing", color = WalnutMedium)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLeaveDialog = false
                        onExitToHome()
                    },
                    modifier = Modifier.testTag("confirm_leave_button"),
                ) {
                    Text("Leave", color = LudoRed, fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

@Composable
private fun PlayerCornerBadge(
    player: PlayerState,
    isActive: Boolean,
    theme: BoardTheme,
    modifier: Modifier = Modifier,
) {
    val pal = theme.paletteFor(player.color)
    Surface(
        modifier = modifier
            .shadow(if (isActive) 6.dp else 1.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = if (isActive) Color.White else CardCream.copy(alpha = 0.85f),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isActive) 2.5.dp else 1.dp,
            color = if (isActive) pal.main else CardBorder,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AvatarView(
                avatarId = player.avatarId,
                size = 34.dp,
                borderColor = pal.main,
                borderWidth = 2.dp,
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkEspresso,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                // Mini token home progress pips
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    player.tokens.forEach { t ->
                        val color = when {
                            t.isFinished -> pal.main
                            t.isOnBoard -> pal.light
                            else -> CardBorder
                        }
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(1.dp, pal.deep.copy(alpha = if (t.isFinished) 0.8f else 0.25f), CircleShape)
                        )
                    }
                    if (player.captures > 0) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "×${player.captures}",
                            style = MaterialTheme.typography.labelSmall,
                            color = pal.deep,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VictoryOverlay(
    gameState: GameState,
    theme: BoardTheme,
    tournamentStandings: List<TournamentParticipant>,
    tournamentCompleted: Boolean,
    onPrimaryAction: () -> Unit,
    onHome: () -> Unit,
) {
    val standings = remember(gameState) { LudoGameEngine.computeStandings(gameState) }
    val winner = standings.firstOrNull() ?: return
    val champion = if (tournamentCompleted) tournamentStandings.firstOrNull() else null
    val spotlightAvatar = champion?.avatarId ?: winner.avatarId
    val spotlightName = champion?.name ?: winner.name
    val headline = when {
        tournamentCompleted -> "Cup Champion!"
        gameState.isTournament -> "Round ${gameState.tournamentRound} Winner!"
        else -> "Victory!"
    }
    val winnerPal = theme.paletteFor(winner.color)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WalnutDark.copy(alpha = 0.62f)),
        contentAlignment = Alignment.Center,
    ) {
        // Confetti Shower!
        ConfettiOverlay(modifier = Modifier.fillMaxSize())

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            shape = RoundedCornerShape(28.dp),
            color = CardCream,
            border = androidx.compose.foundation.BorderStroke(3.dp, BrassGold),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.Star, null, tint = BrassGold, modifier = Modifier.size(22.dp))
                    Icon(Icons.Rounded.EmojiEvents, null, tint = BrassGold, modifier = Modifier.size(34.dp))
                    Icon(Icons.Rounded.Star, null, tint = BrassGold, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = headline,
                    style = MaterialTheme.typography.displayMedium,
                    color = WalnutDark,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))

                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(106.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(listOf(BrassLight, BrassGold, Color.Transparent))
                            )
                    )
                    AvatarView(
                        avatarId = spotlightAvatar,
                        size = 86.dp,
                        borderColor = winnerPal.main,
                        borderWidth = 4.dp,
                    )
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = spotlightName,
                    style = MaterialTheme.typography.headlineLarge,
                    color = winnerPal.deep,
                )
                Text(
                    text = "${gameState.totalTurns} turns • ${winner.captures} captures • ${winner.sixesRolled} sixes",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )

                Spacer(Modifier.height(16.dp))

                // Round or Tournament Standings Table
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(ParchmentWarm.copy(alpha = 0.7f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (gameState.isTournament) "Tournament Standings" else "Match Standings",
                        style = MaterialTheme.typography.titleSmall,
                        color = WalnutDark,
                    )
                    if (gameState.isTournament && tournamentStandings.isNotEmpty()) {
                        tournamentStandings.forEachIndexed { idx, part ->
                            val pal = theme.paletteFor(part.seatColor)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (idx == 0) Color(0xFFFFF0C2) else CardCream)
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (idx == 0) BrassDark else InkMuted,
                                    modifier = Modifier.width(28.dp),
                                )
                                AvatarView(part.avatarId, size = 30.dp, borderColor = pal.main, borderWidth = 1.5.dp)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = part.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkEspresso,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${part.points} pts",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = pal.deep,
                                )
                            }
                        }
                    } else {
                        standings.forEachIndexed { idx, p ->
                            val pal = theme.paletteFor(p.color)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (idx == 0) Color(0xFFFFF0C2) else CardCream)
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (idx == 0) BrassDark else InkMuted,
                                    modifier = Modifier.width(28.dp),
                                )
                                AvatarView(p.avatarId, size = 30.dp, borderColor = pal.main, borderWidth = 1.5.dp)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = p.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkEspresso,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${p.finishedCount}/${p.tokens.size} home",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                TactileButton(
                    text = if (gameState.isTournament && !tournamentCompleted) "Next Round" else "Rematch",
                    icon = Icons.Rounded.Refresh,
                    onClick = onPrimaryAction,
                    containerColor = LudoGreen,
                    highlightColor = Color(0xFF33B86A),
                    edgeColor = Color(0xFF105E31),
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "victory_primary_button",
                )
                Spacer(Modifier.height(10.dp))
                TactileButton(
                    text = "Home",
                    icon = Icons.Rounded.Home,
                    onClick = onHome,
                    containerColor = WalnutMedium,
                    highlightColor = WalnutLight,
                    edgeColor = WalnutDark,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "victory_home_button",
                )
            }
        }
    }
}
