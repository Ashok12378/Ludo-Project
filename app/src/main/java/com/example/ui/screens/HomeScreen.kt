package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.TournamentRecordEntity
import com.example.game.BoardThemes
import com.example.ui.components.AvatarView
import com.example.ui.components.MiniBoardThemePreview
import com.example.ui.components.TactileButton
import com.example.ui.components.WarmCard
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassLight
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardCream
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoYellow
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutLight
import com.example.ui.theme.WalnutMedium

@Composable
fun HomeScreen(
    soundEnabled: Boolean,
    selectedThemeId: String,
    profiles: List<PlayerProfileEntity>,
    activeTournament: TournamentRecordEntity?,
    onToggleSound: () -> Unit,
    onPlayClassic: () -> Unit,
    onStartTournament: () -> Unit,
    onOpenTournamentHub: () -> Unit,
    onOpenProfiles: () -> Unit,
    onOpenStats: () -> Unit,
    onResumeTournament: (TournamentRecordEntity) -> Unit,
) {
    val activeTheme = BoardThemes.byId(selectedThemeId)
    val inf = rememberInfiniteTransition(label = "home_float")
    val floatY by inf.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "floatY",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ParchmentBg, ParchmentWarm, Color(0xFFEDD8B8))
                )
            )
    ) {
        // Subtle sunlit tabletop dots & wood warmth accent
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(BrassLight.copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.16f),
                    radius = size.width * 0.72f,
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.5f, size.height * 0.16f),
            )
            // Soft corner decorative token discs
            drawCircle(LudoRed.copy(alpha = 0.08f), size.width * 0.24f, Offset(-size.width * 0.04f, size.height * 0.08f))
            drawCircle(LudoGreen.copy(alpha = 0.08f), size.width * 0.20f, Offset(size.width * 1.04f, size.height * 0.18f))
            drawCircle(LudoBlue.copy(alpha = 0.08f), size.width * 0.22f, Offset(-size.width * 0.05f, size.height * 0.88f))
            drawCircle(LudoYellow.copy(alpha = 0.12f), size.width * 0.26f, Offset(size.width * 1.05f, size.height * 0.90f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 540.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top Bar with offline badge & sound toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(CardCream.copy(alpha = 0.85f))
                            .border(1.dp, CardBorder, RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(LudoGreen)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "Offline • 2–4 Players",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkEspresso,
                        )
                    }

                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CardCream.copy(alpha = 0.9f))
                            .border(1.dp, CardBorder, CircleShape)
                            .testTag("home_sound_toggle"),
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = if (soundEnabled) "Mute sound" else "Enable sound",
                            tint = InkEspresso,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Hero wooden medallion crest
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.offset(y = floatY.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(144.dp)
                            .shadow(16.dp, CircleShape, ambientColor = WalnutDark, spotColor = WalnutDark)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(BrassLight, BrassGold, BrassDark)
                                )
                            )
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF301E10))
                    ) {
                        val preview = if (LocalInspectionMode.current) {
                            painterResource(R.drawable.img_ludo_icon)
                        } else null
                        AsyncImage(
                            model = R.drawable.img_ludo_icon,
                            contentDescription = "Royal Ludo wooden die and tokens",
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Royal Ludo",
                    style = MaterialTheme.typography.displayLarge,
                    color = WalnutDark,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Classic wooden tabletop fun, pass & play",
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkMuted,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(16.dp))

                // Overlapping player avatar strip
                if (profiles.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy((-10).dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenProfiles)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        val ringColors = listOf(LudoRed, LudoGreen, LudoYellow, LudoBlue)
                        profiles.sortedBy { it.id }.take(4).forEachIndexed { idx, prof ->
                            AvatarView(
                                avatarId = prof.avatarId,
                                size = 40.dp,
                                borderColor = ringColors[idx % ringColors.size],
                                borderWidth = 2.5.dp,
                            )
                        }
                        Spacer(Modifier.width(18.dp))
                        Text(
                            text = "${profiles.size} Players",
                            style = MaterialTheme.typography.labelLarge,
                            color = WalnutMedium,
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Active Tournament Resume Banner (if one exists)
                if (activeTournament != null) {
                    WarmCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("resume_tournament_card"),
                        onClick = { onResumeTournament(activeTournament) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFFFF4D1), Color(0xFFFFE59E))
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BrassGold),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = WalnutDark,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Active Cup • ${activeTournament.name}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = WalnutDark,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "Round ${activeTournament.completedRounds + 1} of ${activeTournament.totalRounds} ready",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Resume",
                                tint = WalnutDark,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }

                // Primary Play Classic Button
                TactileButton(
                    text = "Play Classic",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onPlayClassic,
                    containerColor = LudoRed,
                    highlightColor = Color(0xFFEF5350),
                    edgeColor = Color(0xFF8C181A),
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "play_classic_button",
                )

                Spacer(Modifier.height(12.dp))

                // Tournament Mode CTA
                TactileButton(
                    text = "Tournament Cup",
                    icon = Icons.Rounded.EmojiEvents,
                    onClick = onStartTournament,
                    containerColor = WalnutMedium,
                    highlightColor = WalnutLight,
                    edgeColor = WalnutDark,
                    contentColor = BrassLight,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "tournament_button",
                )

                Spacer(Modifier.height(16.dp))

                // Dual Feature Cards: Profiles & Statistics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    WarmCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profiles_card"),
                        onClick = onOpenProfiles,
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(LudoBlue.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Groups,
                                    contentDescription = null,
                                    tint = LudoBlue,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Text(
                                text = "Profiles",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkEspresso,
                            )
                            Text(
                                text = "Avatars & names",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                            )
                        }
                    }

                    WarmCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stats_card"),
                        onClick = onOpenStats,
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(LudoGreen.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BarChart,
                                    contentDescription = null,
                                    tint = LudoGreen,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Text(
                                text = "Stats",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkEspresso,
                            )
                            Text(
                                text = "Wins & history",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Board Theme & Cups quick link strip
                WarmCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("theme_preview_card"),
                    onClick = onPlayClassic,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MiniBoardThemePreview(
                            theme = activeTheme,
                            modifier = Modifier.size(56.dp),
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = null,
                                    tint = BrassDark,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Board Theme",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrassDark,
                                )
                            }
                            Text(
                                text = activeTheme.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkEspresso,
                            )
                            Text(
                                text = "${BoardThemes.all.size} selectable wooden styles",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                            )
                        }
                        IconButton(
                            onClick = onOpenTournamentHub,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(ParchmentWarm)
                                .testTag("tournament_hub_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Tournament Cups",
                                tint = WalnutMedium,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
