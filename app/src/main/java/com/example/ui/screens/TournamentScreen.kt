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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.local.TournamentRecordEntity
import com.example.game.BoardThemes
import com.example.game.TournamentCodec
import com.example.ui.components.AvatarView
import com.example.ui.components.TactileButton
import com.example.ui.components.WarmCard
import com.example.ui.components.WoodenHeaderBar
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassLight
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardCream
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutLight
import com.example.ui.theme.WalnutMedium

@Composable
fun TournamentScreen(
    tournaments: List<TournamentRecordEntity>,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onCreateTournament: () -> Unit,
    onResumeTournament: (TournamentRecordEntity) -> Unit,
    onDeleteTournament: (Long) -> Unit,
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ParchmentBg, ParchmentWarm)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        WoodenHeaderBar(
            title = "Tournament Cups",
            onBack = onBack,
            soundEnabled = soundEnabled,
            onToggleSound = onToggleSound,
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
            item {
                Spacer(Modifier.height(4.dp))
                TactileButton(
                    text = "New Tournament Cup",
                    icon = Icons.Rounded.Add,
                    onClick = onCreateTournament,
                    containerColor = WalnutMedium,
                    highlightColor = WalnutLight,
                    edgeColor = WalnutDark,
                    contentColor = BrassLight,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "new_tournament_button",
                )
            }

            if (tournaments.isEmpty()) {
                item {
                    WarmCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFFF2CC)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.EmojiEvents,
                                    null,
                                    tint = BrassGold,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                            Text(
                                text = "No Cups Yet",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkEspresso,
                            )
                            Text(
                                text = "Start a multi-round local tournament to crown the ultimate wooden Ludo champion!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(tournaments, key = { it.id }) { cup ->
                    TournamentCupCard(
                        cup = cup,
                        onResume = { onResumeTournament(cup) },
                        onDelete = { onDeleteTournament(cup.id) },
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun TournamentCupCard(
    cup: TournamentRecordEntity,
    onResume: () -> Unit,
    onDelete: () -> Unit,
) {
    val theme = BoardThemes.byId(cup.themeId)
    val participants = TournamentCodec.decodeParticipants(cup.participantsEncoded)
        .sortedWith(compareByDescending { it.points })
    val roundWinners = cup.roundWinnersCsv.split(",").filter { it.isNotBlank() }

    WarmCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (cup.isCompleted) Color(0xFFFFF0C2) else ParchmentWarm),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.EmojiEvents,
                        null,
                        tint = if (cup.isCompleted) BrassDark else WalnutMedium,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cup.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = InkEspresso,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (cup.isCompleted) {
                            "Completed • ${cup.totalRounds} rounds • ${theme.name}"
                        } else {
                            "Round ${cup.completedRounds}/${cup.totalRounds} done • ${theme.name}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete tournament",
                        tint = InkMuted,
                    )
                }
            }

            if (cup.isCompleted && cup.championName.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFF3CC))
                        .border(1.dp, BrassGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AvatarView(cup.championAvatarId, size = 34.dp, borderColor = BrassGold, borderWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Champion: ${cup.championName}",
                        style = MaterialTheme.typography.titleSmall,
                        color = WalnutDark,
                    )
                }
            }

            // Ranked players
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                participants.forEachIndexed { idx, p ->
                    val pal = theme.paletteFor(p.seatColor)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ParchmentWarm.copy(alpha = 0.55f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "#${idx + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (idx == 0) BrassDark else InkMuted,
                            modifier = Modifier.width(28.dp),
                        )
                        AvatarView(p.avatarId, size = 28.dp, borderColor = pal.main, borderWidth = 1.5.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = p.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = InkEspresso,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                        )
                        Text(
                            text = "${p.roundWins}W • ${p.points} pts",
                            style = MaterialTheme.typography.labelMedium,
                            color = pal.deep,
                        )
                    }
                }
            }

            if (roundWinners.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    roundWinners.forEachIndexed { rIdx, wName ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(CardCream)
                                .border(1.dp, CardBorder, RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "R${rIdx + 1}: $wName",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            if (!cup.isCompleted) {
                TactileButton(
                    text = "Play Round ${cup.completedRounds + 1}",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onResume,
                    containerColor = LudoGreen,
                    highlightColor = Color(0xFF33B86A),
                    edgeColor = Color(0xFF105E31),
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "play_round_${cup.id}",
                )
            }
        }
    }
}
