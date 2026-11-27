package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.WatchPartySession
import com.example.data.local.WatchPartySessionDao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI state representing the real-time playback and participant synchronization
 * of an active watch party session.
 */
data class WatchPartyUiState(
  val session: WatchPartySession? = null,
  val roomId: String = "",
  val roomCode: String = "",
  val movieId: String = "",
  val movieTitle: String = "",
  val currentMovieTimestampMs: Long = 0L,
  val isPlaying: Boolean = false,
  val playbackSpeed: Float = 1.0f,
  val participantIds: List<String> = emptyList(),
  val hostParticipantId: String = "",
  val guestParticipantId: String? = null,
  val syncLatencyMs: Int = 24,
  val isLoading: Boolean = false,
  val errorMessage: String? = null
) {
  val isConnected: Boolean
    get() = session != null

  val participantCount: Int
    get() = participantIds.size.coerceAtLeast(if (session != null) 1 else 0)
}

/**
 * ViewModel managing the real-time playback state of a Watch Party session
 * using Room [WatchPartySessionDao] and exposing it to Jetpack Compose UI via [StateFlow].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class WatchPartyViewModel(
  private val watchPartySessionDao: WatchPartySessionDao
) : ViewModel() {

  // Selected session identifier to observe (roomId or roomCode)
  private val _activeRoomId = MutableStateFlow<String?>(null)
  val activeRoomId: StateFlow<String?> = _activeRoomId.asStateFlow()

  private val _isLoading = MutableStateFlow(false)
  val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

  private val _errorMessage = MutableStateFlow<String?>(null)
  val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

  /**
   * Real-time StateFlow stream of the active watch party session.
   * Re-emits automatically whenever the Room database record updates.
   */
  val sessionFlow: StateFlow<WatchPartySession?> = _activeRoomId
    .flatMapLatest { roomId ->
      if (roomId.isNullOrEmpty()) {
        watchPartySessionDao.observeAllSessions().flatMapLatest { list ->
          flowOf(list.firstOrNull())
        }
      } else {
        watchPartySessionDao.observeSessionById(roomId)
      }
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = null
    )

  /**
   * Main unified UI State combining the Room entity stream, loading state, and error handling.
   */
  val uiState: StateFlow<WatchPartyUiState> = combine(
    sessionFlow,
    _isLoading,
    _errorMessage
  ) { session, loading, error ->
    if (session != null) {
      WatchPartyUiState(
        session = session,
        roomId = session.roomId,
        roomCode = session.roomCode,
        movieId = session.movieId,
        movieTitle = session.movieTitle,
        currentMovieTimestampMs = session.currentMovieTimestampMs,
        isPlaying = session.isPlaying,
        playbackSpeed = session.playbackSpeed,
        participantIds = session.participantIds,
        hostParticipantId = session.hostParticipantId,
        guestParticipantId = session.guestParticipantId,
        syncLatencyMs = session.syncLatencyMs,
        isLoading = loading,
        errorMessage = error
      )
    } else {
      WatchPartyUiState(
        isLoading = loading,
        errorMessage = error
      )
    }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = WatchPartyUiState()
  )

  /**
   * Creates a new watch party session and persists it into the Room database.
   */
  fun createSession(
    roomId: String,
    roomCode: String,
    movieId: String,
    movieTitle: String,
    hostUserId: String
  ): Job = viewModelScope.launch {
    _isLoading.value = true
    _errorMessage.value = null
    try {
      val newSession = WatchPartySession(
        roomId = roomId,
        roomCode = roomCode,
        movieId = movieId,
        movieTitle = movieTitle,
        currentMovieTimestampMs = 0L,
        isPlaying = false,
        playbackSpeed = 1.0f,
        participantIds = listOf(hostUserId),
        hostParticipantId = hostUserId,
        guestParticipantId = null,
        lastSyncTimestamp = System.currentTimeMillis()
      )
      watchPartySessionDao.upsertSession(newSession)
      _activeRoomId.value = roomId
    } catch (e: Exception) {
      _errorMessage.value = "Failed to create watch party session: ${e.localizedMessage}"
    } finally {
      _isLoading.value = false
    }
  }

  /**
   * Joins an existing session by its 6-digit room code and adds the participant.
   */
  fun joinSessionByRoomCode(roomCode: String, guestUserId: String): Job = viewModelScope.launch {
    _isLoading.value = true
    _errorMessage.value = null
    try {
      val existingSession = watchPartySessionDao.getSessionByRoomCode(roomCode)
      if (existingSession != null) {
        val updatedParticipants = if (!existingSession.participantIds.contains(guestUserId)) {
          existingSession.participantIds + guestUserId
        } else {
          existingSession.participantIds
        }

        watchPartySessionDao.updateParticipants(
          roomId = existingSession.roomId,
          participantIds = updatedParticipants,
          guestParticipantId = guestUserId,
          syncTime = System.currentTimeMillis()
        )
        _activeRoomId.value = existingSession.roomId
      } else {
        _errorMessage.value = "Watch room with code '$roomCode' not found."
      }
    } catch (e: Exception) {
      _errorMessage.value = "Error joining room: ${e.localizedMessage}"
    } finally {
      _isLoading.value = false
    }
  }

  /**
   * Toggles playback between playing and paused, syncing to all watchers.
   */
  fun togglePlayPause(targetRoomId: String? = null): Job = viewModelScope.launch {
    val roomId = targetRoomId ?: _activeRoomId.value ?: uiState.value.roomId
    if (roomId.isNullOrEmpty()) return@launch
    val current = watchPartySessionDao.getSessionById(roomId) ?: return@launch
    val nextPlaying = !current.isPlaying
    watchPartySessionDao.updatePlayPause(
      roomId = roomId,
      isPlaying = nextPlaying,
      syncTime = System.currentTimeMillis()
    )
  }

  /**
   * Seeks the video playback position in milliseconds.
   */
  fun seekTo(timestampMs: Long, targetRoomId: String? = null): Job = viewModelScope.launch {
    val roomId = targetRoomId ?: _activeRoomId.value ?: uiState.value.roomId
    if (roomId.isNullOrEmpty()) return@launch
    watchPartySessionDao.updateTimestamp(
      roomId = roomId,
      timestampMs = timestampMs.coerceAtLeast(0L),
      syncTime = System.currentTimeMillis()
    )
  }

  /**
   * Updates both playback timestamp and play/pause state in a single atomic transaction.
   */
  fun updatePlaybackState(timestampMs: Long, isPlaying: Boolean, targetRoomId: String? = null): Job = viewModelScope.launch {
    val roomId = targetRoomId ?: _activeRoomId.value ?: uiState.value.roomId
    if (roomId.isNullOrEmpty()) return@launch
    watchPartySessionDao.updatePlayback(
      roomId = roomId,
      timestampMs = timestampMs.coerceAtLeast(0L),
      isPlaying = isPlaying,
      syncTime = System.currentTimeMillis()
    )
  }

  /**
   * Sets or switches the currently observed watch party session.
   */
  fun selectSession(roomId: String) {
    _activeRoomId.value = roomId
  }

  /**
   * Leaves or disconnects from the current watch party session.
   */
  fun leaveSession(deleteFromDatabase: Boolean = false, targetRoomId: String? = null): Job = viewModelScope.launch {
    val roomId = targetRoomId ?: _activeRoomId.value ?: uiState.value.roomId
    if (!roomId.isNullOrEmpty() && deleteFromDatabase) {
      watchPartySessionDao.deleteSessionById(roomId)
    }
    _activeRoomId.value = null
  }

  /**
   * Clears any active error message.
   */
  fun clearError() {
    _errorMessage.value = null
  }

  /**
   * Factory companion for instantiating [WatchPartyViewModel] with [WatchPartySessionDao].
   */
  class Factory(
    private val watchPartySessionDao: WatchPartySessionDao
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(WatchPartyViewModel::class.java)) {
        return WatchPartyViewModel(watchPartySessionDao) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
