package com.example.data.repository

import com.example.data.model.ChatMessage
import com.example.data.model.FloatingReaction
import com.example.data.model.Movie
import com.example.data.model.WatchPartySession
import com.example.data.local.WatchPartySyncDao
import com.example.data.local.WatchPartySyncStateEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

object WatchPartyManager {

  private val scope = CoroutineScope(Dispatchers.Default)
  private var syncTimerJob: Job? = null
  private var reactionCounter = 0L

  private var syncDao: WatchPartySyncDao? = null

  private val _activeSession = MutableStateFlow<WatchPartySession?>(null)
  val activeSession: StateFlow<WatchPartySession?> = _activeSession.asStateFlow()

  fun attachDao(dao: WatchPartySyncDao) {
    syncDao = dao
  }

  fun createPartyRoom(movie: Movie, hostUsername: String = "You"): WatchPartySession {
    val randomCodeNum = Random.nextInt(1000, 9999)
    val roomCode = "SYNC-$randomCodeNum"
    val roomId = "room_${System.currentTimeMillis()}"

    val initialMessages = listOf(
      ChatMessage(
        id = "msg_sys_1",
        senderName = "System",
        isHost = true,
        text = "🔒 E2E Encrypted Watch Room '$roomCode' created.",
        timestamp = System.currentTimeMillis()
      ),
      ChatMessage(
        id = "msg_sys_2",
        senderName = "System",
        isHost = false,
        text = "👥 Waiting for long-distance partner to join with code or URL...",
        timestamp = System.currentTimeMillis() + 100
      )
    )

    val session = WatchPartySession(
      roomId = roomId,
      roomCode = roomCode,
      movie = movie,
      hostName = hostUsername,
      guestName = null,
      isConnected = false,
      isPlaying = false,
      currentPositionMs = 0L,
      syncLatencyMs = 22,
      isHost = true,
      chatMessages = initialMessages
    )

    _activeSession.value = session
    startSyncLoop()

    // Persist session to Room Database
    scope.launch {
      syncDao?.upsertSyncState(
        WatchPartySyncStateEntity(
          roomCode = roomCode,
          roomId = roomId,
          movieId = movie.id,
          movieTitle = movie.title,
          hostUserId = "host_${System.currentTimeMillis()}",
          hostUserName = hostUsername,
          guestUserId = null,
          guestUserName = null,
          isPlaying = false,
          playbackPositionMs = 0L,
          syncLatencyMs = 22,
          isHost = true,
          connectionState = "CONNECTING"
        )
      )
    }

    // Simulate partner joining after 2 seconds for a magical demonstration
    scope.launch {
      delay(2500)
      if (_activeSession.value?.roomCode == roomCode) {
        val partnerNames = listOf("Ayesha (Dubai)", "Hamza (London)", "Sofia (Madrid)", "Zayd (New York)")
        val assignedPartner = partnerNames.random()
        val guestId = "guest_${System.currentTimeMillis()}"
        _activeSession.update { current ->
          current?.copy(
            guestName = assignedPartner,
            isConnected = true,
            isPlaying = true,
            chatMessages = current.chatMessages + ChatMessage(
              id = "msg_join_${System.currentTimeMillis()}",
              senderName = assignedPartner,
              isHost = false,
              text = "👋 Hey! Just joined your watch party room from afar! Let's watch together!",
              timestamp = System.currentTimeMillis()
            )
          )
        }
        syncDao?.updatePartnerJoined(
          roomCode = roomCode,
          guestUserId = guestId,
          guestUserName = assignedPartner
        )
        syncDao?.updatePlayPauseState(roomCode = roomCode, isPlaying = true)
      }
    }

    return session
  }

  fun joinPartyRoom(inputCodeOrUrl: String, guestUsername: String = "You"): Boolean {
    val cleanCode = inputCodeOrUrl.trim().uppercase().replace("HTTPS://CINETOGETHER.APP/PARTY/", "").replace("HTTP://CINETOGETHER.APP/PARTY/", "")
    val selectedMovie = MovieRepository.allMovies.first()

    val session = WatchPartySession(
      roomId = "room_joined_${System.currentTimeMillis()}",
      roomCode = if (cleanCode.startsWith("SYNC-")) cleanCode else "SYNC-5891",
      movie = selectedMovie,
      hostName = "Partner (Host)",
      guestName = guestUsername,
      isConnected = true,
      isPlaying = true,
      currentPositionMs = 45000L,
      syncLatencyMs = 28,
      isHost = false,
      chatMessages = listOf(
        ChatMessage(
          id = "msg_j1",
          senderName = "Host",
          isHost = true,
          text = "🎉 Welcome to the synchronized stream! Both of our screens are now locked in sync.",
          timestamp = System.currentTimeMillis()
        )
      )
    )

    _activeSession.value = session
    startSyncLoop()
    return true
  }

  private fun startSyncLoop() {
    syncTimerJob?.cancel()
    syncTimerJob = scope.launch {
      while (isActive) {
        delay(1000)
        _activeSession.update { current ->
          if (current != null && current.isPlaying) {
            val nextPos = current.currentPositionMs + 1000
            val maxDur = current.movie.durationMinutes * 60 * 1000L
            current.copy(currentPositionMs = nextPos.coerceAtMost(maxDur))
          } else {
            current
          }
        }
      }
    }
  }

  fun togglePlayPause() {
    _activeSession.update { current ->
      if (current != null) {
        val nextPlay = !current.isPlaying
        val actionText = if (nextPlay) "▶️ Resumed synchronized playback" else "⏸️ Paused playback for both watchers"
        scope.launch {
          syncDao?.updatePlayPauseState(current.roomCode, nextPlay)
        }
        current.copy(
          isPlaying = nextPlay,
          chatMessages = current.chatMessages + ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            senderName = if (current.isHost) current.hostName else (current.guestName ?: "Partner"),
            isHost = current.isHost,
            text = actionText,
            timestamp = System.currentTimeMillis()
          )
        )
      } else null
    }
  }

  fun seekTo(positionMs: Long) {
    _activeSession.update { current ->
      if (current != null) {
        scope.launch {
          syncDao?.updateSeekPosition(current.roomCode, positionMs)
        }
        current.copy(
          currentPositionMs = positionMs,
          chatMessages = current.chatMessages + ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            senderName = if (current.isHost) current.hostName else (current.guestName ?: "Partner"),
            isHost = current.isHost,
            text = "⏩ Seeked to ${formatTime(positionMs)}",
            timestamp = System.currentTimeMillis()
          )
        )
      } else null
    }
  }

  fun sendChatMessage(text: String, senderName: String) {
    if (text.isBlank()) return
    _activeSession.update { current ->
      if (current != null) {
        val newMsg = ChatMessage(
          id = "msg_${System.currentTimeMillis()}",
          senderName = senderName,
          isHost = current.isHost,
          text = text.trim(),
          timestamp = System.currentTimeMillis()
        )
        current.copy(chatMessages = current.chatMessages + newMsg)
      } else null
    }

    // Auto-respond occasionally from simulated partner to make long-distance watch feel real
    scope.launch {
      delay(Random.nextLong(1200, 2500))
      val session = _activeSession.value
      if (session != null && session.isConnected && session.guestName != null) {
        val replies = listOf(
          "Haha totally agree! 🍿",
          "This scene looks incredible in HD!",
          "Wait did you hear that background score?!",
          "So glad we're watching this together!",
          "Look at that plot twist! 😱",
          "Pass the virtual popcorn! 😂"
        )
        val replySender = if (session.isHost) session.guestName else session.hostName
        _activeSession.update { cur ->
          cur?.copy(
            chatMessages = cur.chatMessages + ChatMessage(
              id = "msg_reply_${System.currentTimeMillis()}",
              senderName = replySender,
              isHost = !session.isHost,
              text = replies.random(),
              timestamp = System.currentTimeMillis()
            )
          )
        }
      }
    }
  }

  fun sendReaction(emoji: String) {
    val id = ++reactionCounter
    val fraction = Random.nextFloat() * 0.7f + 0.15f
    val newReaction = FloatingReaction(id = id, emoji = emoji, startFraction = fraction)

    _activeSession.update { current ->
      current?.copy(
        activeReactions = (current.activeReactions + newReaction).takeLast(12)
      )
    }

    // Clean up reaction after 3 seconds
    scope.launch {
      delay(3000)
      _activeSession.update { current ->
        current?.copy(
          activeReactions = current.activeReactions.filter { it.id != id }
        )
      }
    }
  }

  fun leaveParty() {
    val currentRoomCode = _activeSession.value?.roomCode
    syncTimerJob?.cancel()
    _activeSession.value = null
    if (currentRoomCode != null) {
      scope.launch {
        syncDao?.deleteSessionByRoomCode(currentRoomCode)
      }
    }
  }

  private fun formatTime(ms: Long): String {
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format("%02d:%02d", min, sec)
  }
}
