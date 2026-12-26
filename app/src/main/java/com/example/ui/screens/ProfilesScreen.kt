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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PlayerProfileEntity
import com.example.game.AvatarCatalog
import com.example.game.BoardThemes
import com.example.game.PlayerColor
import com.example.ui.components.AvatarView
import com.example.ui.components.WarmCard
import com.example.ui.components.WoodenHeaderBar
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardCream
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.InkMuted
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.WalnutMedium

@Composable
fun ProfilesScreen(
    profiles: List<PlayerProfileEntity>,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onSaveProfile: (id: Long, name: String, avatarId: String, color: PlayerColor) -> Unit,
    onDeleteProfile: (Long) -> Unit,
) {
    BackHandler(onBack = onBack)

    var editingProfile by remember { mutableStateOf<PlayerProfileEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingProfile = null
                    showEditor = true
                },
                containerColor = WalnutMedium,
                contentColor = Color.White,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("add_profile_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create new profile")
            }
        },
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(ParchmentBg, ParchmentWarm)))
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            WoodenHeaderBar(
                title = "Player Profiles",
                onBack = onBack,
                soundEnabled = soundEnabled,
                onToggleSound = onToggleSound,
                modifier = Modifier.widthIn(max = 600.dp),
            )

            Text(
                text = "Tap any player to customize their name, cute avatar & color",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 158.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp),
            ) {
                items(profiles, key = { it.id }) { profile ->
                    val pColor = PlayerColor.fromKey(profile.preferredColor)
                    val palette = BoardThemes.ClassicWood.paletteFor(pColor)
                    WarmCard(
                        modifier = Modifier.testTag("profile_card_${profile.id}"),
                        onClick = {
                            editingProfile = profile
                            showEditor = true
                        },
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                AvatarView(
                                    avatarId = profile.avatarId,
                                    size = 74.dp,
                                    borderColor = palette.main,
                                    borderWidth = 3.dp,
                                )
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(WalnutMedium)
                                        .border(2.dp, CardCream, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit profile",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkEspresso,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(palette.tint)
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                ) {
                                    Text(
                                        text = "${profile.wins}W / ${profile.losses}L",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.deep,
                                    )
                                }
                                if (profile.tournamentWins > 0) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(Color(0xFFFFF0C2))
                                            .padding(horizontal = 6.dp, vertical = 3.dp),
                                    ) {
                                        Icon(
                                            Icons.Rounded.EmojiEvents,
                                            null,
                                            tint = Color(0xFFB57C07),
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Spacer(Modifier.width(2.dp))
                                        Text(
                                            text = "${profile.tournamentWins}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF7D5300),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        ProfileEditorDialog(
            initial = editingProfile,
            canDelete = editingProfile != null && profiles.size > 2,
            onDismiss = { showEditor = false },
            onSave = { name, avatarId, color ->
                onSaveProfile(editingProfile?.id ?: 0L, name, avatarId, color)
                showEditor = false
            },
            onDelete = {
                editingProfile?.let { onDeleteProfile(it.id) }
                showEditor = false
            },
        )
    }
}

@Composable
private fun ProfileEditorDialog(
    initial: PlayerProfileEntity?,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, PlayerColor) -> Unit,
    onDelete: () -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var selectedAvatar by remember { mutableStateOf(initial?.avatarId ?: AvatarCatalog.all.first().id) }
    var selectedColor by remember {
        mutableStateOf(PlayerColor.fromKey(initial?.preferredColor ?: PlayerColor.RED.name))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardCream,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (initial == null) "New Profile" else "Customize Profile",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkEspresso,
                )
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete profile",
                            tint = ErrorCrimson,
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val previewPalette = BoardThemes.ClassicWood.paletteFor(selectedColor)
                AvatarView(
                    avatarId = selectedAvatar,
                    size = 86.dp,
                    borderColor = previewPalette.main,
                    borderWidth = 4.dp,
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(14) },
                    label = { Text("Player Name") },
                    placeholder = { Text("e.g. Bella") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WalnutMedium,
                        unfocusedBorderColor = CardBorder,
                        focusedLabelColor = WalnutMedium,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input"),
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Choose Cute Avatar",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkEspresso,
                    )
                    // 2 clean rows of 5 avatars
                    val chunks = AvatarCatalog.all.chunked(5)
                    chunks.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            rowItems.forEach { option ->
                                val isSel = option.id == selectedAvatar
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { selectedAvatar = option.id }
                                        .testTag("avatar_pick_${option.id}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    AvatarView(
                                        avatarId = option.id,
                                        size = if (isSel) 46.dp else 40.dp,
                                        borderColor = if (isSel) BrassGold else CardBorder,
                                        borderWidth = if (isSel) 3.dp else 1.5.dp,
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Favorite Token Color",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkEspresso,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        PlayerColor.entries.forEach { pColor ->
                            val pal = BoardThemes.ClassicWood.paletteFor(pColor)
                            val isSel = pColor == selectedColor
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(pal.main)
                                    .border(
                                        width = if (isSel) 3.dp else 1.dp,
                                        color = if (isSel) WalnutMedium else Color.White,
                                        shape = CircleShape,
                                    )
                                    .clickable { selectedColor = pColor },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isSel) {
                                    Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = InkMuted)
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name.ifBlank { AvatarCatalog.byId(selectedAvatar).label }, selectedAvatar, selectedColor) },
                modifier = Modifier.testTag("save_profile_button"),
            ) {
                Text(
                    text = "Save",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = WalnutMedium,
                )
            }
        },
    )
}
