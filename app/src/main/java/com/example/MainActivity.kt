package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppScreen
import com.example.ui.LudoViewModel
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfilesScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TournamentScreen
import com.example.ui.theme.RoyalLudoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoyalLudoTheme {
                val vm: LudoViewModel = viewModel()
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                val profiles by vm.profiles.collectAsStateWithLifecycle()
                val recentMatches by vm.recentMatches.collectAsStateWithLifecycle()
                val tournaments by vm.tournaments.collectAsStateWithLifecycle()
                val activeTournament by vm.activeTournament.collectAsStateWithLifecycle()

                Crossfade(
                    targetState = uiState.currentScreen,
                    animationSpec = tween(220),
                    label = "screen_crossfade",
                ) { screen ->
                    when (screen) {
                        AppScreen.HOME -> HomeScreen(
                            soundEnabled = uiState.soundEnabled,
                            selectedThemeId = uiState.setup.themeId,
                            profiles = profiles,
                            activeTournament = activeTournament,
                            onToggleSound = vm::toggleSound,
                            onPlayClassic = { vm.openSetup(isTournament = false) },
                            onStartTournament = { vm.openSetup(isTournament = true) },
                            onOpenTournamentHub = { vm.navigateTo(AppScreen.TOURNAMENT) },
                            onOpenProfiles = { vm.navigateTo(AppScreen.PROFILES) },
                            onOpenStats = { vm.navigateTo(AppScreen.STATS) },
                            onResumeTournament = vm::resumeTournamentRound,
                        )

                        AppScreen.SETUP -> SetupScreen(
                            setup = uiState.setup,
                            profiles = profiles,
                            soundEnabled = uiState.soundEnabled,
                            hapticsEnabled = uiState.hapticsEnabled,
                            onBack = vm::goBack,
                            onToggleSound = vm::toggleSound,
                            onToggleHaptics = vm::toggleHaptics,
                            onPlayerCountChange = vm::updateSetupPlayerCount,
                            onThemeChange = vm::updateSetupTheme,
                            onTournamentRoundsChange = vm::updateSetupTournamentRounds,
                            onTournamentNameChange = vm::updateSetupTournamentName,
                            onAssignProfileToSeat = vm::assignProfileToSeat,
                            onUpdateRules = vm::updateSetupRules,
                            onStartGame = vm::startFromSetup,
                        )

                        AppScreen.GAME -> {
                            val gs = uiState.gameState
                            if (gs != null) {
                                GameScreen(
                                    gameState = gs,
                                    animatingDiceFace = uiState.animatingDiceFace,
                                    hoppingTokenKey = uiState.hoppingTokenKey,
                                    hopProgress = uiState.hopProgress,
                                    soundEnabled = uiState.soundEnabled,
                                    tournamentStandings = uiState.tournamentStandingsSnapshot,
                                    tournamentCompleted = uiState.lastRoundTournamentComplete,
                                    onToggleSound = vm::toggleSound,
                                    onRollDice = vm::rollDice,
                                    onTokenTap = vm::selectTokenToMove,
                                    onRematchOrNextRound = vm::rematchCurrentGame,
                                    onExitToHome = vm::goBack,
                                )
                            } else {
                                HomeScreen(
                                    soundEnabled = uiState.soundEnabled,
                                    selectedThemeId = uiState.setup.themeId,
                                    profiles = profiles,
                                    activeTournament = activeTournament,
                                    onToggleSound = vm::toggleSound,
                                    onPlayClassic = { vm.openSetup(false) },
                                    onStartTournament = { vm.openSetup(true) },
                                    onOpenTournamentHub = { vm.navigateTo(AppScreen.TOURNAMENT) },
                                    onOpenProfiles = { vm.navigateTo(AppScreen.PROFILES) },
                                    onOpenStats = { vm.navigateTo(AppScreen.STATS) },
                                    onResumeTournament = vm::resumeTournamentRound,
                                )
                            }
                        }

                        AppScreen.PROFILES -> ProfilesScreen(
                            profiles = profiles,
                            soundEnabled = uiState.soundEnabled,
                            onBack = vm::goBack,
                            onToggleSound = vm::toggleSound,
                            onSaveProfile = vm::saveProfile,
                            onDeleteProfile = vm::deleteProfile,
                        )

                        AppScreen.STATS -> StatsScreen(
                            profiles = profiles,
                            recentMatches = recentMatches,
                            soundEnabled = uiState.soundEnabled,
                            onBack = vm::goBack,
                            onToggleSound = vm::toggleSound,
                            onClearHistory = vm::clearHistory,
                        )

                        AppScreen.TOURNAMENT -> TournamentScreen(
                            tournaments = tournaments,
                            soundEnabled = uiState.soundEnabled,
                            onBack = vm::goBack,
                            onToggleSound = vm::toggleSound,
                            onCreateTournament = { vm.openSetup(isTournament = true) },
                            onResumeTournament = vm::resumeTournamentRound,
                            onDeleteTournament = vm::deleteTournament,
                        )
                    }
                }
            }
        }
    }
}
