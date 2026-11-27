package com.example.data.model

import com.example.ui.strings.AppLanguage
import com.example.ui.theme.AppThemeMode

enum class UserRole(val label: String, val badgeColorHex: Long) {
  GUEST("Guest", 0xFF9E9E9E),
  MEMBER("CinePass Member", 0xFF00E5FF),
  VIP("VIP Studio Host", 0xFFFFB800)
}

data class UserProfile(
  val id: String = "usr_9921",
  val username: String = "CineWatcher",
  val email: String = "watcher@cinetogether.app",
  val role: UserRole = UserRole.VIP,
  val avatarSeed: String = "Alex",
  val appLanguage: AppLanguage = AppLanguage.ENGLISH,
  val themeMode: AppThemeMode = AppThemeMode.CINEMA_DARK,
  val notificationsEnabled: Boolean = true,
  val isE2eEncrypted: Boolean = true,
  val e2eKeyFingerprint: String = "SHA256:8f9b:4c12:ee39:910d:c741:a820"
)

data class ActivityLog(
  val id: String,
  val title: String,
  val description: String,
  val timestamp: Long,
  val ipOrDevice: String = "Pixel 8 Pro (Android 14)",
  val securityTier: String = "E2E 256-bit"
)

data class AppNotification(
  val id: String,
  val title: String,
  val message: String,
  val timestamp: Long,
  val type: String, // "release", "party", "download", "system"
  val isRead: Boolean = false,
  val targetMovieId: String? = null,
  val targetRoomCode: String? = null
)
