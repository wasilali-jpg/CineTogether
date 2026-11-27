package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for managing the real-time synchronization state
 * between users in a Watch Party session.
 */
@Dao
interface WatchPartySyncDao {

  /**
   * Continuously observe the synchronization state of a specific watch party room.
   */
  @Query("SELECT * FROM watch_party_sync_state WHERE roomCode = :roomCode LIMIT 1")
  fun observeSyncState(roomCode: String): Flow<WatchPartySyncStateEntity?>

  /**
   * Continuously observe the latest active watch party session on the device.
   */
  @Query("SELECT * FROM watch_party_sync_state ORDER BY lastSyncTimestamp DESC LIMIT 1")
  fun observeLatestActiveSession(): Flow<WatchPartySyncStateEntity?>

  /**
   * Single-shot fetch of the synchronization state by room code.
   */
  @Query("SELECT * FROM watch_party_sync_state WHERE roomCode = :roomCode LIMIT 1")
  suspend fun getSyncStateByRoomCode(roomCode: String): WatchPartySyncStateEntity?

  /**
   * Single-shot fetch of the latest active watch party session.
   */
  @Query("SELECT * FROM watch_party_sync_state ORDER BY lastSyncTimestamp DESC LIMIT 1")
  suspend fun getLatestActiveSession(): WatchPartySyncStateEntity?

  /**
   * Insert or replace the complete synchronization state.
   */
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSyncState(state: WatchPartySyncStateEntity): Long

  /**
   * Update full synchronization parameters when play/pause or scrub occurs.
   */
  @Query(
    """
    UPDATE watch_party_sync_state 
    SET isPlaying = :isPlaying, 
        playbackPositionMs = :positionMs, 
        playbackSpeed = :speed, 
        lastSyncTimestamp = :timestamp 
    WHERE roomCode = :roomCode
    """
  )
  suspend fun updatePlaybackSync(
    roomCode: String,
    isPlaying: Boolean,
    positionMs: Long,
    speed: Float,
    timestamp: Long = System.currentTimeMillis()
  ): Int

  /**
   * Update play/pause state atomically across all participating clients.
   */
  @Query(
    """
    UPDATE watch_party_sync_state 
    SET isPlaying = :isPlaying, 
        lastSyncTimestamp = :timestamp 
    WHERE roomCode = :roomCode
    """
  )
  suspend fun updatePlayPauseState(
    roomCode: String,
    isPlaying: Boolean,
    timestamp: Long = System.currentTimeMillis()
  ): Int

  /**
   * Update playback scrubber position on seek.
   */
  @Query(
    """
    UPDATE watch_party_sync_state 
    SET playbackPositionMs = :positionMs, 
        lastSyncTimestamp = :timestamp 
    WHERE roomCode = :roomCode
    """
  )
  suspend fun updateSeekPosition(
    roomCode: String,
    positionMs: Long,
    timestamp: Long = System.currentTimeMillis()
  ): Int

  /**
   * Record when a guest/partner connects to the watch party.
   */
  @Query(
    """
    UPDATE watch_party_sync_state 
    SET guestUserId = :guestUserId, 
        guestUserName = :guestUserName, 
        connectionState = 'CONNECTED', 
        lastSyncTimestamp = :timestamp 
    WHERE roomCode = :roomCode
    """
  )
  suspend fun updatePartnerJoined(
    roomCode: String,
    guestUserId: String,
    guestUserName: String,
    timestamp: Long = System.currentTimeMillis()
  ): Int

  /**
   * Update measured ping latency and clock drift for sync correction.
   */
  @Query(
    """
    UPDATE watch_party_sync_state 
    SET syncLatencyMs = :latencyMs, 
        serverTimestampOffsetMs = :driftMs, 
        lastSyncTimestamp = :timestamp 
    WHERE roomCode = :roomCode
    """
  )
  suspend fun updateNetworkTelemetry(
    roomCode: String,
    latencyMs: Int,
    driftMs: Long,
    timestamp: Long = System.currentTimeMillis()
  ): Int

  /**
   * Update chosen audio and subtitle dubbing tracks for synchronized audio experience.
   */
  @Query(
    """
    UPDATE watch_party_sync_state 
    SET activeAudioTrack = :audioTrack, 
        activeSubtitleTrack = :subtitleTrack, 
        lastSyncTimestamp = :timestamp 
    WHERE roomCode = :roomCode
    """
  )
  suspend fun updateTracks(
    roomCode: String,
    audioTrack: String,
    subtitleTrack: String,
    timestamp: Long = System.currentTimeMillis()
  ): Int

  /**
   * Delete a session by room code when a user leaves the watch party.
   */
  @Query("DELETE FROM watch_party_sync_state WHERE roomCode = :roomCode")
  suspend fun deleteSessionByRoomCode(roomCode: String): Int

  /**
   * Clear all stored sync state records.
   */
  @Query("DELETE FROM watch_party_sync_state")
  suspend fun clearAllSessions(): Int
}
