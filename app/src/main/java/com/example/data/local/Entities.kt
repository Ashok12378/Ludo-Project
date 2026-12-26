package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profiles")
data class PlayerProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val avatarId: String,
    val preferredColor: String, // "RED", "GREEN", "YELLOW", "BLUE"
    val wins: Int = 0,
    val losses: Int = 0,
    val gamesPlayed: Int = 0,
    val capturesMade: Int = 0,
    val sixesRolled: Int = 0,
    val tokensFinished: Int = 0,
    val tournamentWins: Int = 0,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "match_records")
data class MatchRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val mode: String, // "CLASSIC" or "TOURNAMENT"
    val themeId: String,
    val winnerName: String,
    val winnerAvatarId: String,
    val winnerColor: String,
    val playerCount: Int,
    val totalTurns: Int,
    val durationSec: Int,
    val standingsSummary: String,
)

@Entity(tableName = "tournaments")
data class TournamentRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val totalRounds: Int,
    val completedRounds: Int = 0,
    val themeId: String,
    val rulesEncoded: String,
    /** Encoded as "profileId:seatColor:name:avatarId:points:roundWins|..." */
    val participantsEncoded: String,
    /** Comma-separated round winner display names */
    val roundWinnersCsv: String = "",
    val isCompleted: Boolean = false,
    val championName: String = "",
    val championAvatarId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
