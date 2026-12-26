package com.example.data

import com.example.data.local.LudoDao
import com.example.data.local.MatchRecordEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.TournamentRecordEntity
import kotlinx.coroutines.flow.Flow

class LudoRepository(private val dao: LudoDao) {

    val profiles: Flow<List<PlayerProfileEntity>> = dao.observeAllProfiles()
    val recentMatches: Flow<List<MatchRecordEntity>> = dao.observeRecentMatches()
    val tournaments: Flow<List<TournamentRecordEntity>> = dao.observeAllTournaments()
    val activeTournament: Flow<TournamentRecordEntity?> = dao.observeActiveTournament()

    suspend fun ensureDefaultProfiles() {
        if (dao.getProfileCount() == 0) {
            dao.insertProfiles(
                listOf(
                    PlayerProfileEntity(
                        name = "Foxy",
                        avatarId = "fox",
                        preferredColor = "RED",
                    ),
                    PlayerProfileEntity(
                        name = "Mochi",
                        avatarId = "panda",
                        preferredColor = "GREEN",
                    ),
                    PlayerProfileEntity(
                        name = "Pip",
                        avatarId = "duck",
                        preferredColor = "YELLOW",
                    ),
                    PlayerProfileEntity(
                        name = "Waddle",
                        avatarId = "penguin",
                        preferredColor = "BLUE",
                    ),
                )
            )
        }
    }

    suspend fun saveProfile(profile: PlayerProfileEntity): Long {
        return if (profile.id == 0L) {
            dao.insertProfile(profile.copy(updatedAt = System.currentTimeMillis()))
        } else {
            dao.updateProfile(profile.copy(updatedAt = System.currentTimeMillis()))
            profile.id
        }
    }

    suspend fun deleteProfile(id: Long) {
        dao.deleteProfileById(id)
    }

    suspend fun recordMatchResult(
        match: MatchRecordEntity,
        playerStatsUpdates: List<PlayerMatchStats>,
    ) {
        dao.insertMatch(match)
        for (update in playerStatsUpdates) {
            val existing = dao.getProfileById(update.profileId) ?: continue
            dao.updateProfile(
                existing.copy(
                    wins = existing.wins + if (update.isWinner) 1 else 0,
                    losses = existing.losses + if (!update.isWinner) 1 else 0,
                    gamesPlayed = existing.gamesPlayed + 1,
                    capturesMade = existing.capturesMade + update.captures,
                    sixesRolled = existing.sixesRolled + update.sixes,
                    tokensFinished = existing.tokensFinished + update.tokensHome,
                    tournamentWins = existing.tournamentWins + if (update.wonTournament) 1 else 0,
                    updatedAt = System.currentTimeMillis(),
                )
            )
        }
    }

    suspend fun awardTournamentChampion(profileId: Long) {
        val existing = dao.getProfileById(profileId) ?: return
        dao.updateProfile(
            existing.copy(
                tournamentWins = existing.tournamentWins + 1,
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun clearMatchHistory() = dao.clearMatchHistory()

    suspend fun createTournament(tournament: TournamentRecordEntity): Long =
        dao.insertTournament(tournament)

    suspend fun updateTournament(tournament: TournamentRecordEntity) =
        dao.updateTournament(tournament)

    suspend fun deleteTournament(id: Long) = dao.deleteTournamentById(id)

    suspend fun getTournamentById(id: Long): TournamentRecordEntity? =
        dao.getTournamentById(id)
}

data class PlayerMatchStats(
    val profileId: Long,
    val isWinner: Boolean,
    val captures: Int,
    val sixes: Int,
    val tokensHome: Int,
    val wonTournament: Boolean = false,
)
