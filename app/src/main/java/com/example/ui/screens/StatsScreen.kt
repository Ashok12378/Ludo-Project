package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MatchRecordEntity
import com.example.data.local.PlayerProfileEntity
import com.example.game.BoardThemes
import com.example.game.PlayerColor
import com.example.ui.components.AvatarView
import com.example.ui.components.WarmCard
import com.example.ui.components.WoodenHeaderBar
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardCream
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoRed
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutMedium
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(
    profiles: List<PlayerProfileEntity>,
    recentMatches: List<MatchRecordEntity>,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onClearHistory: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var showClearConfirm by remember { mutableStateOf(false) }

    val totalGames = recentMatches.size
    val totalCaptures = profiles.sumOf { it.capturesMade }
    val totalSixes = profiles.sumOf { it.sixesRolled }
    val rankedProfiles = profiles.sortedWith(
        compareByDescending<PlayerProfileEntity> { it.wins }
            .thenByDescending { it.tournamentWins }
            .thenBy { it.losses }
    )
    val dateFormat = remember { SimpleDateFormat("MMM d • h:mm a", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ParchmentBg, ParchmentWarm)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        WoodenHeaderBar(
            title = "Stats & History",
            onBack = onBack,
            soundEnabled = soundEnabled,
            onToggleSound = onToggleSound,
            trailingContent = if (recentMatches.isNotEmpty()) {
                {
                    IconButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CardCream.copy(alpha = 0.9f))
                            .border(1.dp, CardBorder, CircleShape)
                            .testTag("clear_history_button"),
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear match history", tint = InkMuted)
                    }
                }
            } else null,
            modifier = Modifier.widthIn(max = 600.dp),
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Summary Metrics Row
            item {
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SummaryStatTile("Matches", "$totalGames", LudoBlue, Modifier.weight(1f))
                    SummaryStatTile("Captures", "$totalCaptures", LudoRed, Modifier.weight(1f))
                    SummaryStatTile("Sixes", "$totalSixes", BrassDark, Modifier.weight(1f))
                }
            }

            // Player Leaderboard
            item {
                Text(
                    text = "Player Leaderboard",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkEspresso,
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp),
                )
            }

            items(rankedProfiles, key = { it.id }) { prof ->
                val pColor = PlayerColor.fromKey(prof.preferredColor)
                val palette = BoardThemes.ClassicWood.paletteFor(pColor)
                val rank = rankedProfiles.indexOf(prof) + 1
                val winRate = if (prof.gamesPlayed > 0) {
                    (prof.wins.toFloat() / prof.gamesPlayed.toFloat())
                } else 0f

                WarmCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (rank == 1 && prof.wins > 0) Color(0xFFFFF0C2) else ParchmentWarm),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "$rank",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (rank == 1 && prof.wins > 0) BrassDark else InkMuted,
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            AvatarView(prof.avatarId, size = 44.dp, borderColor = palette.main, borderWidth = 2.5.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = prof.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = InkEspresso,
                                        maxLines = 1,
                                    )
                                    if (prof.tournamentWins > 0) {
                                        Spacer(Modifier.width(6.dp))
                                        Icon(Icons.Rounded.EmojiEvents, null, tint = BrassGold, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "${prof.tournamentWins}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrassDark,
                                        )
                                    }
                                }
                                Text(
                                    text = "${prof.wins}W • ${prof.losses}L • ${prof.capturesMade} captures • ${prof.sixesRolled} sixes",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                )
                            }
                            Text(
                                text = "${(winRate * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (winRate >= 0.5f && prof.gamesPlayed > 0) LudoGreen else InkMuted,
                            )
                        }

                        // Visual Win / Loss ratio bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(ParchmentWarm),
                        ) {
                            if (prof.gamesPlayed > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(winRate.coerceIn(0.03f, 1f))
                                        .clip(RoundedCornerShape(50))
                                        .background(palette.main)
                                )
                            }
                        }
                    }
                }
            }

            // Recent Match History
            item {
                Text(
                    text = "Recent Matches",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkEspresso,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp),
                )
            }

            if (recentMatches.isEmpty()) {
                item {
                    WarmCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.BarChart, null, tint = InkMuted, modifier = Modifier.size(34.dp))
                            Text(
                                text = "No matches recorded yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkEspresso,
                            )
                            Text(
                                text = "Finish a Classic match or Tournament round to start tracking wins and losses.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(recentMatches, key = { it.id }) { match ->
                    val theme = BoardThemes.byId(match.themeId)
                    val pColor = PlayerColor.fromKey(match.winnerColor)
                    val pal = theme.paletteFor(pColor)

                    WarmCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AvatarView(match.winnerAvatarId, size = 44.dp, borderColor = pal.main, borderWidth = 2.5.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${match.winnerName} won",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkEspresso,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (match.mode == "TOURNAMENT") Color(0xFFFFF0C2) else ParchmentWarm)
                                            .padding(horizontal = 7.dp, vertical = 2.dp),
                                    ) {
                                        Text(
                                            text = if (match.mode == "TOURNAMENT") "CUP" else "CLASSIC",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (match.mode == "TOURNAMENT") BrassDark else WalnutMedium,
                                        )
                                    }
                                }
                                Text(
                                    text = match.standingsSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${theme.name} • ${match.totalTurns} turns • ${dateFormat.format(Date(match.timestamp))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = CardCream,
            title = { Text("Clear Match History?", color = InkEspresso) },
            text = {
                Text(
                    "Recent match logs will be cleared. Player win/loss totals stay saved.",
                    color = InkMuted,
                )
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel", color = InkMuted) }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirm = false
                        onClearHistory()
                    }
                ) { Text("Clear", color = ErrorCrimson, fontWeight = FontWeight.Bold) }
            },
        )
    }
}

@Composable
private fun SummaryStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    WarmCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = accent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = InkMuted,
            )
        }
    }
}
