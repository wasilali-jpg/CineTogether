package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Room Data Access Object (DAO) for [WatchPartySession] entity.
 * Handles database operations for real-time synchronization between participants.
 */
@Dao
interface WatchPartySessionDao {

  /**
   * Observe a session in real-time by roomId.
   */
  @Query("SELECT * FROM watch_party_sessions WHERE roomId = :roomId LIMIT 1")
  fun observeSessionById(roomId: String): Flow<WatchPartySession?>

  /**
   * Observe a session in real-time by 6-digit roomCode (e.g. "SYNC-4892").
   */
  @Query("SELECT * FROM watch_party_sessions WHERE roomCode = :roomCode LIMIT 1")
  fun observeSessionByRoomCode(roomCode: String): Flow<WatchPartySession?>

  /**
   * Observe all active watch party sessions.
   */
  @Query("SELECT * FROM watch_party_sessions ORDER BY lastSyncTimestamp DESC")
  fun observeAllSessions(): Flow<List<WatchPartySession>>

  /**
   * Single-shot fetch by roomId.
   */
  @Query("SELECT * FROM watch_party_sessions WHERE roomId = :roomId LIMIT 1")
  suspend fun getSessionById(roomId: String): WatchPartySession?

  /**
   * Single-shot fetch by roomCode.
   */
  @Query("SELECT * FROM watch_party_sessions WHERE roomCode = :roomCode LIMIT 1")
  suspend fun getSessionByRoomCode(roomCode: String): WatchPartySession?

  /**
   * Insert or update a session.
   */
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSession(session: WatchPartySession): Long

  /**
   * Update current playback position (seeking/scrubbing) and state (playing/paused).
   */
  @Query(
    """
    UPDATE watch_party_sessions 
    SET currentMovieTimestampMs = :timestampMs, 
        isPlaying = :isPlaying, 
        lastSyncTimestamp = :syncTime 
    WHERE roomId = :roomId
    """
  )
  suspend fun updatePlayback(
    roomId: String,
    timestampMs: Long,
    isPlaying: Boolean,
    syncTime: Long = System.currentTimeMillis()
  ): Int

  /**
   * Atomically update playback state (play/pause).
   */
  @Query(
    """
    UPDATE watch_party_sessions 
    SET isPlaying = :isPlaying, 
        lastSyncTimestamp = :syncTime 
    WHERE roomId = :roomId
    """
  )
  suspend fun updatePlayPause(
    roomId: String,
    isPlaying: Boolean,
    syncTime: Long = System.currentTimeMillis()
  ): Int

  /**
   * Atomically update the current movie timestamp position.
   */
  @Query(
    """
    UPDATE watch_party_sessions 
    SET currentMovieTimestampMs = :timestampMs, 
        lastSyncTimestamp = :syncTime 
    WHERE roomId = :roomId
    """
  )
  suspend fun updateTimestamp(
    roomId: String,
    timestampMs: Long,
    syncTime: Long = System.currentTimeMillis()
  ): Int

  /**
   * Update the participants list and guest participant ID.
   */
  @Query(
    """
    UPDATE watch_party_sessions 
    SET participantIds = :participantIds, 
        guestParticipantId = :guestParticipantId, 
        lastSyncTimestamp = :syncTime 
    WHERE roomId = :roomId
    """
  )
  suspend fun updateParticipants(
    roomId: String,
    participantIds: List<String>,
    guestParticipantId: String?,
    syncTime: Long = System.currentTimeMillis()
  ): Int

  /**
   * Delete session by roomId.
   */
  @Query("DELETE FROM watch_party_sessions WHERE roomId = :roomId")
  suspend fun deleteSessionById(roomId: String): Int

  /**
   * Delete session by roomCode.
   */
  @Query("DELETE FROM watch_party_sessions WHERE roomCode = :roomCode")
  suspend fun deleteSessionByRoomCode(roomCode: String): Int

  /**
   * Clear all sessions from the database.
   */
  @Query("DELETE FROM watch_party_sessions")
  suspend fun clearAllSessions(): Int
}
