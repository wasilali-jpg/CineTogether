package com.example.data.repository

import com.example.data.local.WatchPartySyncDao
import com.example.data.local.WatchPartySyncStateEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository abstracting the Room database operations for Watch Party
 * synchronization state, following Clean Architecture and MVVM patterns.
 */
class WatchPartySyncRepository(
  private val watchPartySyncDao: WatchPartySyncDao
) {

  fun observeSession(roomCode: String): Flow<WatchPartySyncStateEntity?> {
    return watchPartySyncDao.observeSyncState(roomCode)
  }

  fun observeLatestActiveSession(): Flow<WatchPartySyncStateEntity?> {
    return watchPartySyncDao.observeLatestActiveSession()
  }

  suspend fun getSession(roomCode: String): WatchPartySyncStateEntity? {
    return watchPartySyncDao.getSyncStateByRoomCode(roomCode)
  }

  suspend fun saveSession(entity: WatchPartySyncStateEntity): Long {
    return watchPartySyncDao.upsertSyncState(entity)
  }

  suspend fun updatePlayback(
    roomCode: String,
    isPlaying: Boolean,
    positionMs: Long,
    speed: Float = 1.0f
  ): Int {
    return watchPartySyncDao.updatePlaybackSync(
      roomCode = roomCode,
      isPlaying = isPlaying,
      positionMs = positionMs,
      speed = speed
    )
  }

  suspend fun togglePlayPause(roomCode: String, isPlaying: Boolean): Int {
    return watchPartySyncDao.updatePlayPauseState(roomCode, isPlaying)
  }

  suspend fun seekTo(roomCode: String, positionMs: Long): Int {
    return watchPartySyncDao.updateSeekPosition(roomCode, positionMs)
  }

  suspend fun partnerConnected(
    roomCode: String,
    partnerId: String,
    partnerName: String
  ): Int {
    return watchPartySyncDao.updatePartnerJoined(roomCode, partnerId, partnerName)
  }

  suspend fun updateNetworkStats(
    roomCode: String,
    latencyMs: Int,
    driftMs: Long
  ): Int {
    return watchPartySyncDao.updateNetworkTelemetry(roomCode, latencyMs, driftMs)
  }

  suspend fun endSession(roomCode: String): Int {
    return watchPartySyncDao.deleteSessionByRoomCode(roomCode)
  }

  suspend fun clearAll(): Int {
    return watchPartySyncDao.clearAllSessions()
  }
}
