package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import com.example.data.local.PlayerProfileEntity
import com.example.game.BoardThemes
import com.example.game.GameRules
import com.example.game.PlayerColor
import com.example.ui.SetupState
import com.example.ui.components.AvatarView
import com.example.ui.components.MiniBoardThemePreview
import com.example.ui.components.TactileButton
import com.example.ui.components.WarmCard
import com.example.ui.components.WoodenHeaderBar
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
fun SetupScreen(
    setup: SetupState,
    profiles: List<PlayerProfileEntity>,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onPlayerCountChange: (Int) -> Unit,
    onThemeChange: (String) -> Unit,
    onTournamentRoundsChange: (Int) -> Unit,
    onTournamentNameChange: (String) -> Unit,
    onAssignProfileToSeat: (Int, Long) -> Unit,
    onUpdateRules: ((GameRules) -> GameRules) -> Unit,
    onStartGame: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var pickingSeatIndex by remember { mutableStateOf<Int?>(null) }
    val activeTheme = BoardThemes.byId(setup.themeId)
    val seatColors = PlayerColor.seatsForPlayerCount(setup.playerCount)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ParchmentBg, ParchmentWarm)))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        WoodenHeaderBar(
            title = if (setup.isTournament) "Tournament Setup" else "Match Setup",
            onBack = onBack,
            soundEnabled = soundEnabled,
            onToggleSound = onToggleSound,
            modifier = Modifier.widthIn(max = 600.dp),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Spacer(Modifier.height(2.dp))

            // Tournament Cup details
            if (setup.isTournament) {
                WarmCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.EmojiEvents, null, tint = BrassGold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Cup Details",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkEspresso,
                            )
                        }
                        OutlinedTextField(
                            value = setup.tournamentName,
                            onValueChange = onTournamentNameChange,
                            label = { Text("Cup Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = WalnutMedium,
                                unfocusedBorderColor = CardBorder,
                                focusedLabelColor = WalnutMedium,
                                cursorColor = WalnutMedium,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tournament_name_input"),
                        )
                        Text(
                            text = "Rounds to Play",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkMuted,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            listOf(2, 3, 5, 7).forEach { rounds ->
                                val selected = setup.tournamentRounds == rounds
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) WalnutMedium else ParchmentWarm)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) BrassGold else CardBorder,
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                        .clickable { onTournamentRoundsChange(rounds) }
                                        .testTag("rounds_chip_$rounds"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "$rounds",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) BrassLight else InkEspresso,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Selectable Board Theme Carousel
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Board Theme",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkEspresso,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                ) {
                    items(BoardThemes.all, key = { it.id }) { theme ->
                        val isSelected = theme.id == setup.themeId
                        Box(
                            modifier = Modifier
                                .width(136.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (isSelected) Color(0xFFFFF4D6) else CardCream)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.2.dp,
                                    color = if (isSelected) BrassGold else CardBorder,
                                    shape = RoundedCornerShape(18.dp),
                                )
                                .clickable { onThemeChange(theme.id) }
                                .padding(10.dp)
                                .testTag("theme_card_${theme.id}"),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(contentAlignment = Alignment.TopEnd) {
                                    MiniBoardThemePreview(
                                        theme = theme,
                                        modifier = Modifier.size(92.dp),
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected theme",
                                            tint = LudoGreen,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(Color.White),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = theme.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkEspresso,
                                    maxLines = 1,
                                )
                                Text(
                                    text = theme.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // Player Count + Seats
            WarmCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Players",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkEspresso,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        listOf(2, 3, 4).forEach { count ->
                            val selected = setup.playerCount == count
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) WalnutMedium else ParchmentWarm)
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) BrassGold else CardBorder,
                                        shape = RoundedCornerShape(14.dp),
                                    )
                                    .clickable { onPlayerCountChange(count) }
                                    .testTag("player_count_$count"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "$count Players",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) Color.White else InkEspresso,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = CardBorder.copy(alpha = 0.7f))

                    seatColors.forEachIndexed { seatIdx, seatColor ->
                        val palette = activeTheme.paletteFor(seatColor)
                        val assignedId = setup.assignedProfileIds.getOrNull(seatIdx)
                        val profile = profiles.firstOrNull { it.id == assignedId }
                            ?: profiles.getOrNull(seatIdx % profiles.size.coerceAtLeast(1))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.tint.copy(alpha = 0.55f))
                                .border(1.2.dp, palette.main.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .clickable { pickingSeatIndex = seatIdx }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("seat_row_$seatIdx"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AvatarView(
                                avatarId = profile?.avatarId ?: "fox",
                                size = 44.dp,
                                borderColor = palette.main,
                                borderWidth = 2.5.dp,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile?.name ?: "Player ${seatIdx + 1}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkEspresso,
                                )
                                Text(
                                    text = "${seatColor.displayName} tokens • ${profile?.wins ?: 0} wins",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.deep,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.85f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = "Change player",
                                    tint = palette.deep,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Customizable Local Multiplayer Rules
            WarmCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 6.dp),
                    ) {
                        Icon(Icons.Rounded.Tune, null, tint = WalnutMedium, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Custom Rules",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkEspresso,
                        )
                    }

                    RuleToggleRow(
                        title = "Need 6 to Leave Yard",
                        subtitle = "Classic start: roll a six to bring out a token",
                        checked = setup.rules.needSixToExit,
                        onCheckedChange = { v -> onUpdateRules { it.copy(needSixToExit = v) } },
                    )
                    RuleToggleRow(
                        title = "Bonus Roll on 6",
                        subtitle = "Roll again immediately after rolling a six",
                        checked = setup.rules.extraTurnOnSix,
                        onCheckedChange = { v -> onUpdateRules { it.copy(extraTurnOnSix = v) } },
                    )
                    RuleToggleRow(
                        title = "Triple-6 Penalty",
                        subtitle = "Three sixes in a row forfeits the turn",
                        checked = setup.rules.threeSixesPenalty,
                        onCheckedChange = { v -> onUpdateRules { it.copy(threeSixesPenalty = v) } },
                    )
                    RuleToggleRow(
                        title = "Bonus Roll on Capture",
                        subtitle = "Sending an opponent home earns another roll",
                        checked = setup.rules.bonusTurnOnCapture,
                        onCheckedChange = { v -> onUpdateRules { it.copy(bonusTurnOnCapture = v) } },
                    )
                    RuleToggleRow(
                        title = "Safe Star Squares",
                        subtitle = "Tokens on brass stars cannot be captured",
                        checked = setup.rules.safeStarsEnabled,
                        onCheckedChange = { v -> onUpdateRules { it.copy(safeStarsEnabled = v) } },
                    )
                    RuleToggleRow(
                        title = "Exact Roll to Finish",
                        subtitle = "Require the exact number to enter center home",
                        checked = setup.rules.exactRollToFinish,
                        onCheckedChange = { v -> onUpdateRules { it.copy(exactRollToFinish = v) } },
                    )
                    RuleToggleRow(
                        title = "Blockade Protection",
                        subtitle = "Two stacked friendly tokens block opponents",
                        checked = setup.rules.blockadeEnabled,
                        onCheckedChange = { v -> onUpdateRules { it.copy(blockadeEnabled = v) } },
                    )
                    RuleToggleRow(
                        title = "Quick Match (2 Tokens)",
                        subtitle = "Play snappy rounds with 2 tokens per player",
                        checked = setup.rules.quickTwoTokens,
                        onCheckedChange = { v -> onUpdateRules { it.copy(quickTwoTokens = v) } },
                    )
                    RuleToggleRow(
                        title = "Tactile Haptics",
                        subtitle = "Subtle vibration on dice roll, capture & win",
                        checked = hapticsEnabled,
                        onCheckedChange = { onToggleHaptics() },
                        showDivider = false,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }

        // Sticky Bottom CTA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(ParchmentWarm.copy(alpha = 0f), ParchmentWarm, ParchmentWarm)
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            TactileButton(
                text = if (setup.isTournament) "Start Tournament" else "Start Match",
                icon = if (setup.isTournament) Icons.Rounded.EmojiEvents else Icons.Rounded.PlayArrow,
                onClick = onStartGame,
                containerColor = if (setup.isTournament) WalnutMedium else LudoRed,
                highlightColor = if (setup.isTournament) WalnutLight else Color(0xFFEF5350),
                edgeColor = if (setup.isTournament) WalnutDark else Color(0xFF8C181A),
                contentColor = if (setup.isTournament) BrassLight else Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                testTag = "start_game_button",
            )
        }
    }

    // Seat Profile Picker Dialog
    val seatToEdit = pickingSeatIndex
    if (seatToEdit != null) {
        val seatColor = seatColors.getOrElse(seatToEdit) { PlayerColor.RED }
        AlertDialog(
            onDismissRequest = { pickingSeatIndex = null },
            containerColor = CardCream,
            title = {
                Text(
                    text = "Pick ${seatColor.displayName} Player",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkEspresso,
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    profiles.sortedBy { it.name }.forEach { prof ->
                        val isCurrent = setup.assignedProfileIds.getOrNull(seatToEdit) == prof.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isCurrent) ParchmentWarm else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (isCurrent) BrassGold else CardBorder,
                                    RoundedCornerShape(14.dp),
                                )
                                .clickable {
                                    onAssignProfileToSeat(seatToEdit, prof.id)
                                    pickingSeatIndex = null
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AvatarView(
                                avatarId = prof.avatarId,
                                size = 40.dp,
                                borderColor = if (isCurrent) BrassGold else CardBorder,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prof.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkEspresso,
                                )
                                Text(
                                    text = "${prof.wins}W • ${prof.losses}L",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                )
                            }
                            if (isCurrent) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = LudoGreen)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingSeatIndex = null }) {
                    Text("Close", color = WalnutMedium)
                }
            },
        )
    }
}

@Composable
private fun RuleToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    showDivider: Boolean = true,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkEspresso,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
            }
            Spacer(Modifier.width(10.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = LudoGreen,
                    uncheckedThumbColor = WalnutMedium,
                    uncheckedTrackColor = ParchmentWarm,
                ),
            )
        }
        if (showDivider) {
            HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))
        }
    }
}
