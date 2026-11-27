package com.example.data.repository

import com.example.data.model.ActivityLog
import com.example.data.model.AnalyticsDashboardData
import com.example.data.model.AppNotification
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.strings.AppLanguage
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object UserPreferencesRepository {

  private val _watchlist = MutableStateFlow<Set<String>>(setOf("mov_01", "mov_08", "mov_04"))
  val watchlist: StateFlow<Set<String>> = _watchlist.asStateFlow()

  private val _favorites = MutableStateFlow<Set<String>>(setOf("mov_01", "mov_02"))
  val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

  private val _watchHistory = MutableStateFlow<Map<String, Float>>(
    mapOf("mov_02" to 0.85f, "mov_05" to 0.35f, "mov_07" to 1.0f)
  )
  val watchHistory: StateFlow<Map<String, Float>> = _watchHistory.asStateFlow()

  private val _userProfile = MutableStateFlow(
    UserProfile(
      id = "usr_7894",
      username = "CineLover99",
      email = "user@cinetogether.app",
      role = UserRole.VIP,
      avatarSeed = "Felix",
      appLanguage = AppLanguage.ENGLISH,
      themeMode = AppThemeMode.CINEMA_DARK,
      notificationsEnabled = true,
      isE2eEncrypted = true
    )
  )
  val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

  private val _activityLogs = MutableStateFlow<List<ActivityLog>>(
    listOf(
      ActivityLog("log_1", "Biometric / Google Login Successful", "Authenticated with E2E Token", System.currentTimeMillis() - 600000),
      ActivityLog("log_2", "Watch Party SYNC-7824 Initialized", "WebSocket P2P sync connection active", System.currentTimeMillis() - 400000),
      ActivityLog("log_3", "Offline Download Completed", "'Jawan: The Last Stand' saved to secure sandbox", System.currentTimeMillis() - 150000),
      ActivityLog("log_4", "E2EE Handshake Verified", "Diffie-Hellman Key Exchange validated", System.currentTimeMillis() - 30000)
    )
  )
  val activityLogs: StateFlow<List<ActivityLog>> = _activityLogs.asStateFlow()

  private val _notifications = MutableStateFlow<List<AppNotification>>(
    listOf(
      AppNotification(
        id = "notif_1",
        title = "🔥 New Bollywood Blockbuster!",
        message = "Jawan: The Last Stand is now streaming in 4K with Hindi & Urdu dubbing.",
        timestamp = System.currentTimeMillis() - 3600000,
        type = "release",
        isRead = false,
        targetMovieId = "mov_02"
      ),
      AppNotification(
        id = "notif_2",
        title = "👥 Watch Party Invitation",
        message = "Hamza invited you to watch 'Interstellar Horizon' in Room SYNC-4892.",
        timestamp = System.currentTimeMillis() - 7200000,
        type = "party",
        isRead = false,
        targetRoomCode = "SYNC-4892"
      ),
      AppNotification(
        id = "notif_3",
        title = "📥 Offline Download Ready",
        message = "Your high-speed 1080p download has finished. Enjoy offline viewing anytime!",
        timestamp = System.currentTimeMillis() - 18000000,
        type = "download",
        isRead = true
      )
    )
  )
  val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

  private val _analyticsData = MutableStateFlow(AnalyticsDashboardData())
  val analyticsData: StateFlow<AnalyticsDashboardData> = _analyticsData.asStateFlow()

  fun toggleWatchlist(movieId: String) {
    _watchlist.update { current ->
      if (current.contains(movieId)) current - movieId else current + movieId
    }
  }

  fun toggleFavorite(movieId: String) {
    _favorites.update { current ->
      if (current.contains(movieId)) current - movieId else current + movieId
    }
  }

  fun updateWatchProgress(movieId: String, progress: Float) {
    _watchHistory.update { it + (movieId to progress) }
  }

  fun setLanguage(language: AppLanguage) {
    _userProfile.update { it.copy(appLanguage = language) }
    logActivity("Language Changed", "App interface switched to ${language.displayName}")
  }

  fun setThemeMode(themeMode: AppThemeMode) {
    _userProfile.update { it.copy(themeMode = themeMode) }
    logActivity("Theme Updated", "Switched theme to $themeMode")
  }

  fun setUserRole(role: UserRole) {
    _userProfile.update { it.copy(role = role) }
    logActivity("Role Updated", "User assigned role: ${role.label}")
  }

  fun toggleNotifications(enabled: Boolean) {
    _userProfile.update { it.copy(notificationsEnabled = enabled) }
  }

  fun markAllNotificationsRead() {
    _notifications.update { list -> list.map { it.copy(isRead = true) } }
  }

  fun toggleAnalyticsWidget(widgetKey: String) {
    _analyticsData.update { current ->
      when (widgetKey) {
        "genre" -> current.copy(showGenreWidget = !current.showGenreWidget)
        "streak" -> current.copy(showStreakWidget = !current.showStreakWidget)
        "storage" -> current.copy(showStorageWidget = !current.showStorageWidget)
        "activity" -> current.copy(showActivityLogWidget = !current.showActivityLogWidget)
        else -> current
      }
    }
  }

  fun logActivity(title: String, description: String) {
    val newLog = ActivityLog(
      id = "log_${System.currentTimeMillis()}",
      title = title,
      description = description,
      timestamp = System.currentTimeMillis()
    )
    _activityLogs.update { listOf(newLog) + it.take(20) }
  }
}
