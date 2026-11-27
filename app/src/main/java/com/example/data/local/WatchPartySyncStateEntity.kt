package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room Database entity representing the real-time synchronization state
 * between long-distance users participating in a Watch Party session.
 *
 * Tracks playback timestamps, play/pause synchronization, peer latency,
 * audio/subtitle configuration, and end-to-end security parameters.
 */
@Entity(
  tableName = "watch_party_sync_state",
  indices = [
    Index(value = ["roomCode"], unique = true),
    Index(value = ["roomId"]),
    Index(value = ["movieId"])
  ]
)
data class WatchPartySyncStateEntity(
  @PrimaryKey
  @ColumnInfo(name = "roomCode")
  val roomCode: String,

  @ColumnInfo(name = "roomId")
  val roomId: String,

  @ColumnInfo(name = "movieId")
  val movieId: String,

  @ColumnInfo(name = "movieTitle")
  val movieTitle: String,

  @ColumnInfo(name = "hostUserId")
  val hostUserId: String,

  @ColumnInfo(name = "hostUserName")
  val hostUserName: String,

  @ColumnInfo(name = "guestUserId")
  val guestUserId: String? = null,

  @ColumnInfo(name = "guestUserName")
  val guestUserName: String? = null,

  @ColumnInfo(name = "isPlaying")
  val isPlaying: Boolean = false,

  @ColumnInfo(name = "playbackPositionMs")
  val playbackPositionMs: Long = 0L,

  @ColumnInfo(name = "playbackSpeed")
  val playbackSpeed: Float = 1.0f,

  @ColumnInfo(name = "lastSyncTimestamp")
  val lastSyncTimestamp: Long = System.currentTimeMillis(),

  @ColumnInfo(name = "serverTimestampOffsetMs")
  val serverTimestampOffsetMs: Long = 0L,

  @ColumnInfo(name = "syncLatencyMs")
  val syncLatencyMs: Int = 24,

  @ColumnInfo(name = "connectionState")
  val connectionState: String = "CONNECTED", // "CONNECTING", "CONNECTED", "SYNCED", "DISCONNECTED"

  @ColumnInfo(name = "isHost")
  val isHost: Boolean = true,

  @ColumnInfo(name = "activeAudioTrack")
  val activeAudioTrack: String = "Original",

  @ColumnInfo(name = "activeSubtitleTrack")
  val activeSubtitleTrack: String = "English [CC]",

  @ColumnInfo(name = "selectedQuality")
  val selectedQuality: String = "1080p Full HD",

  @ColumnInfo(name = "e2eKeyFingerprint")
  val e2eKeyFingerprint: String? = "SHA256:8f9b:4c12:ee39:910d:c741:a820"
) {
  /**
   * Calculates the projected playback position accounting for elapsed time since last sync
   * when playing, compensating for network latency and clock drift.
   */
  fun calculateCurrentProjectedPosition(currentTimeMs: Long = System.currentTimeMillis()): Long {
    if (!isPlaying) return playbackPositionMs
    val elapsedSinceSync = (currentTimeMs - lastSyncTimestamp).coerceAtLeast(0L)
    val latencyCompensation = (syncLatencyMs / 2).toLong()
    return playbackPositionMs + (elapsedSinceSync * playbackSpeed).toLong() + latencyCompensation + serverTimestampOffsetMs
  }
}
