package com.example.data.model

data class ChatMessage(
  val id: String,
  val senderName: String,
  val isHost: Boolean,
  val text: String,
  val timestamp: Long,
  val isReaction: Boolean = false
)

data class FloatingReaction(
  val id: Long,
  val emoji: String,
  val startFraction: Float // horizontal offset 0.1f - 0.9f
)

data class WatchPartySession(
  val roomId: String,
  val roomCode: String,
  val movie: Movie,
  val hostName: String,
  val guestName: String? = null,
  val isConnected: Boolean = true,
  val isPlaying: Boolean = true,
  val currentPositionMs: Long = 0L,
  val syncLatencyMs: Int = 24,
  val isHost: Boolean = true,
  val chatMessages: List<ChatMessage> = emptyList(),
  val activeReactions: List<FloatingReaction> = emptyList()
)
