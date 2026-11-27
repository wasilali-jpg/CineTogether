package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room database @Entity representing a synchronized Watch Party session.
 *
 * Stores:
 * - Room identification (roomId, roomCode)
 * - Current movie timestamp (currentMovieTimestampMs)
 * - Playback state (isPlaying - playing/paused)
 * - Participant IDs (participantIds, hostParticipantId, guestParticipantId)
 * for real-time synchronization between long-distance watchers.
 */
@Entity(
  tableName = "watch_party_sessions",
  indices = [
    Index(value = ["roomId"], unique = true),
    Index(value = ["roomCode"], unique = true),
    Index(value = ["movieId"])
  ]
)
data class WatchPartySession(
  @PrimaryKey
  @ColumnInfo(name = "roomId")
  val roomId: String,

  @ColumnInfo(name = "roomCode")
  val roomCode: String,

  @ColumnInfo(name = "movieId")
  val movieId: String,

  @ColumnInfo(name = "movieTitle")
  val movieTitle: String = "",

  @ColumnInfo(name = "currentMovieTimestampMs")
  val currentMovieTimestampMs: Long = 0L,

  @ColumnInfo(name = "isPlaying")
  val isPlaying: Boolean = false,

  @ColumnInfo(name = "playbackSpeed")
  val playbackSpeed: Float = 1.0f,

  @ColumnInfo(name = "participantIds")
  val participantIds: List<String> = emptyList(),

  @ColumnInfo(name = "hostParticipantId")
  val hostParticipantId: String = "",

  @ColumnInfo(name = "guestParticipantId")
  val guestParticipantId: String? = null,

  @ColumnInfo(name = "lastSyncTimestamp")
  val lastSyncTimestamp: Long = System.currentTimeMillis(),

  @ColumnInfo(name = "syncLatencyMs")
  val syncLatencyMs: Int = 24
) {
  /**
   * Helper method to compute real-time projected position compensating for
   * network latency and local playback elapsed time when session is playing.
   */
  fun getProjectedTimestamp(nowMs: Long = System.currentTimeMillis()): Long {
    if (!isPlaying) return currentMovieTimestampMs
    val elapsedMs = (nowMs - lastSyncTimestamp).coerceAtLeast(0L)
    val latencyCompensation = (syncLatencyMs / 2).toLong()
    return currentMovieTimestampMs + (elapsedMs * playbackSpeed).toLong() + latencyCompensation
  }

  /**
   * Helper to verify if a user ID is a participant in this watch party session.
   */
  fun hasParticipant(userId: String): Boolean {
    return participantIds.contains(userId) || hostParticipantId == userId || guestParticipantId == userId
  }
}
