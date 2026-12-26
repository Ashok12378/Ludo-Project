package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LudoDao {
    // Profiles
    @Query("SELECT * FROM player_profiles ORDER BY wins DESC, name ASC")
    fun observeAllProfiles(): Flow<List<PlayerProfileEntity>>

    @Query("SELECT COUNT(*) FROM player_profiles")
    suspend fun getProfileCount(): Int

    @Query("SELECT * FROM player_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: Long): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: PlayerProfileEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProfiles(profiles: List<PlayerProfileEntity>)

    @Update
    suspend fun updateProfile(profile: PlayerProfileEntity)

    @Query("DELETE FROM player_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: Long)

    // Matches
    @Query("SELECT * FROM match_records ORDER BY timestamp DESC LIMIT 50")
    fun observeRecentMatches(): Flow<List<MatchRecordEntity>>

    @Insert
    suspend fun insertMatch(match: MatchRecordEntity): Long

    @Query("DELETE FROM match_records")
    suspend fun clearMatchHistory()

    // Tournaments
    @Query("SELECT * FROM tournaments ORDER BY isCompleted ASC, createdAt DESC")
    fun observeAllTournaments(): Flow<List<TournamentRecordEntity>>

    @Query("SELECT * FROM tournaments WHERE isCompleted = 0 ORDER BY createdAt DESC LIMIT 1")
    fun observeActiveTournament(): Flow<TournamentRecordEntity?>

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    suspend fun getTournamentById(id: Long): TournamentRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournament(tournament: TournamentRecordEntity): Long

    @Update
    suspend fun updateTournament(tournament: TournamentRecordEntity)

    @Query("DELETE FROM tournaments WHERE id = :id")
    suspend fun deleteTournamentById(id: Long)
}
