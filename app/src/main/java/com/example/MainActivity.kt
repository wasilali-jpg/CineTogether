package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Movie
import com.example.data.repository.DownloadManager
import com.example.data.repository.MovieRepository
import com.example.data.repository.UserPreferencesRepository
import com.example.data.repository.WatchPartyManager
import com.example.ui.components.CustomVideoPlayer
import com.example.ui.components.NotificationsDialog
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MovieDetailSheet
import com.example.ui.screens.ProfileAnalyticsScreen
import com.example.ui.screens.WatchPartyScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.strings.getAppStrings
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CineTogetherTheme
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.NeonCyan

enum class NavScreen {
  HOME,
  EXPLORE,
  WATCH_PARTY,
  DOWNLOADS,
  WATCHLIST,
  PROFILE
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val database = com.example.data.local.AppDatabase.getDatabase(this)
    WatchPartyManager.attachDao(database.watchPartySyncDao())
    setContent {
      CineTogetherApp()
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CineTogetherApp() {
  val context = LocalContext.current

  // State collectors
  val userProfile by UserPreferencesRepository.userProfile.collectAsState()
  val watchlist by UserPreferencesRepository.watchlist.collectAsState()
  val favorites by UserPreferencesRepository.favorites.collectAsState()
  val watchHistory by UserPreferencesRepository.watchHistory.collectAsState()
  val activityLogs by UserPreferencesRepository.activityLogs.collectAsState()
  val notifications by UserPreferencesRepository.notifications.collectAsState()
  val analyticsData by UserPreferencesRepository.analyticsData.collectAsState()

  val activeWatchParty by WatchPartyManager.activeSession.collectAsState()
  val downloads by DownloadManager.downloads.collectAsState()
  val appCacheMb by DownloadManager.appCacheMb.collectAsState()

  val strings = remember(userProfile.appLanguage) { getAppStrings(userProfile.appLanguage) }

  // Navigation & UI state
  var currentScreen by remember { mutableStateOf(NavScreen.HOME) }
  var selectedMovieDetail by remember { mutableStateOf<Movie?>(null) }
  var playingMovie by remember { mutableStateOf<Movie?>(null) }
  var showNotificationsDialog by remember { mutableStateOf(false) }

  val unreadNotificationsCount = notifications.count { !it.isRead }
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  CineTogetherTheme(themeMode = userProfile.themeMode) {
    // 1. Full Screen Video Player
    if (playingMovie != null) {
      BackHandler {
        playingMovie = null
      }

      CustomVideoPlayer(
        movie = playingMovie!!,
        watchPartySession = activeWatchParty,
        onBackClick = { playingMovie = null },
        onSendReaction = { emoji -> WatchPartyManager.sendReaction(emoji) },
        onSendMessage = { text -> WatchPartyManager.sendChatMessage(text, userProfile.username) },
        onTogglePartyPlay = { WatchPartyManager.togglePlayPause() },
        onPartySeek = { pos -> WatchPartyManager.seekTo(pos) }
      )
      return@CineTogetherTheme
    }

    // BackHandler for secondary tabs
    if (currentScreen != NavScreen.HOME) {
      BackHandler {
        currentScreen = NavScreen.HOME
      }
    }

    // Responsive Container: Mobile vs Tablet/Landscape
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val isExpandedScreen = maxWidth >= 720.dp

      Scaffold(
        topBar = {
          TopAppBar(
            title = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(34.dp)
                    .background(
                      Brush.linearGradient(listOf(CrimsonPrimary, AmberAccent)),
                      CircleShape
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                  )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                  Text(
                    text = strings.appName,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground
                  )
                  Text(
                    text = when (currentScreen) {
                      NavScreen.HOME -> "Cinema Stream"
                      NavScreen.EXPLORE -> strings.explore
                      NavScreen.WATCH_PARTY -> strings.watchParty
                      NavScreen.DOWNLOADS -> strings.downloads
                      NavScreen.WATCHLIST -> strings.watchlist
                      NavScreen.PROFILE -> strings.profile
                    },
                    fontSize = 10.sp,
                    color = CrimsonPrimary,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            },
            actions = {
              // Search quick button if on Home
              if (currentScreen == NavScreen.HOME) {
                IconButton(onClick = { currentScreen = NavScreen.EXPLORE }) {
                  Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onSurface)
                }
              }

              // Theme Quick Switcher
              IconButton(
                onClick = {
                  val nextTheme = when (userProfile.themeMode) {
                    AppThemeMode.CINEMA_DARK -> AppThemeMode.OLED_BLACK
                    AppThemeMode.OLED_BLACK -> AppThemeMode.LIGHT
                    AppThemeMode.LIGHT -> AppThemeMode.CINEMA_DARK
                  }
                  UserPreferencesRepository.setThemeMode(nextTheme)
                }
              ) {
                Icon(
                  imageVector = if (userProfile.themeMode == AppThemeMode.LIGHT) Icons.Default.DarkMode else Icons.Default.LightMode,
                  contentDescription = "Theme",
                  tint = AmberAccent
                )
              }

              // Notifications Bell with Unread Badge
              IconButton(onClick = { showNotificationsDialog = true }) {
                BadgedBox(
                  badge = {
                    if (unreadNotificationsCount > 0) {
                      Badge(
                        containerColor = CrimsonPrimary,
                        contentColor = Color.White
                      ) {
                        Text("$unreadNotificationsCount")
                      }
                    }
                  }
                ) {
                  Icon(
                    Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = MaterialTheme.colorScheme.onSurface
                  )
                }
              }
            },
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
            )
          )
        },
        bottomBar = {
          if (!isExpandedScreen) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              modifier = Modifier
                .navigationBarsPadding()
                .testTag("bottom_nav_bar")
            ) {
              // Home
              NavigationBarItem(
                selected = currentScreen == NavScreen.HOME,
                onClick = { currentScreen = NavScreen.HOME },
                icon = {
                  Icon(
                    if (currentScreen == NavScreen.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = strings.home
                  )
                },
                label = { Text(strings.home, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = CrimsonPrimary,
                  selectedTextColor = CrimsonPrimary,
                  indicatorColor = CrimsonPrimary.copy(alpha = 0.15f)
                )
              )

              // Explore
              NavigationBarItem(
                selected = currentScreen == NavScreen.EXPLORE,
                onClick = { currentScreen = NavScreen.EXPLORE },
                icon = {
                  Icon(
                    if (currentScreen == NavScreen.EXPLORE) Icons.Filled.Explore else Icons.Outlined.Explore,
                    contentDescription = strings.explore
                  )
                },
                label = { Text(strings.explore, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = CrimsonPrimary,
                  selectedTextColor = CrimsonPrimary,
                  indicatorColor = CrimsonPrimary.copy(alpha = 0.15f)
                )
              )

              // Watch Party
              NavigationBarItem(
                selected = currentScreen == NavScreen.WATCH_PARTY,
                onClick = { currentScreen = NavScreen.WATCH_PARTY },
                icon = {
                  BadgedBox(
                    badge = {
                      if (activeWatchParty != null) {
                        Badge(containerColor = NeonCyan)
                      }
                    }
                  ) {
                    Icon(
                      if (currentScreen == NavScreen.WATCH_PARTY) Icons.Filled.Groups else Icons.Outlined.Groups,
                      contentDescription = strings.watchParty
                    )
                  }
                },
                label = { Text(strings.watchParty, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = NeonCyan,
                  selectedTextColor = NeonCyan,
                  indicatorColor = NeonCyan.copy(alpha = 0.15f)
                )
              )

              // Downloads
              NavigationBarItem(
                selected = currentScreen == NavScreen.DOWNLOADS,
                onClick = { currentScreen = NavScreen.DOWNLOADS },
                icon = {
                  Icon(
                    if (currentScreen == NavScreen.DOWNLOADS) Icons.Filled.Download else Icons.Outlined.Download,
                    contentDescription = strings.downloads
                  )
                },
                label = { Text(strings.downloads, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = CrimsonPrimary,
                  selectedTextColor = CrimsonPrimary,
                  indicatorColor = CrimsonPrimary.copy(alpha = 0.15f)
                )
              )

              // Watchlist
              NavigationBarItem(
                selected = currentScreen == NavScreen.WATCHLIST,
                onClick = { currentScreen = NavScreen.WATCHLIST },
                icon = {
                  Icon(
                    if (currentScreen == NavScreen.WATCHLIST) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = strings.watchlist
                  )
                },
                label = { Text(strings.watchlist, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = AmberAccent,
                  selectedTextColor = AmberAccent,
                  indicatorColor = AmberAccent.copy(alpha = 0.15f)
                )
              )

              // Profile / Analytics
              NavigationBarItem(
                selected = currentScreen == NavScreen.PROFILE,
                onClick = { currentScreen = NavScreen.PROFILE },
                icon = {
                  Icon(
                    if (currentScreen == NavScreen.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                    contentDescription = strings.profile
                  )
                },
                label = { Text(strings.profile, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = CrimsonPrimary,
                  selectedTextColor = CrimsonPrimary,
                  indicatorColor = CrimsonPrimary.copy(alpha = 0.15f)
                )
              )
            }
          }
        }
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        ) {
          // TABLET / DESKTOP / EXPANDED NAVIGATION RAIL
          if (isExpandedScreen) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surface,
              modifier = Modifier.fillMaxHeight()
            ) {
              Spacer(modifier = Modifier.height(16.dp))

              NavigationRailItem(
                selected = currentScreen == NavScreen.HOME,
                onClick = { currentScreen = NavScreen.HOME },
                icon = { Icon(Icons.Default.Home, contentDescription = strings.home) },
                label = { Text(strings.home) },
                colors = NavigationRailItemDefaults.colors(selectedIconColor = CrimsonPrimary, indicatorColor = CrimsonPrimary.copy(alpha = 0.15f))
              )

              NavigationRailItem(
                selected = currentScreen == NavScreen.EXPLORE,
                onClick = { currentScreen = NavScreen.EXPLORE },
                icon = { Icon(Icons.Default.Explore, contentDescription = strings.explore) },
                label = { Text(strings.explore) },
                colors = NavigationRailItemDefaults.colors(selectedIconColor = CrimsonPrimary, indicatorColor = CrimsonPrimary.copy(alpha = 0.15f))
              )

              NavigationRailItem(
                selected = currentScreen == NavScreen.WATCH_PARTY,
                onClick = { currentScreen = NavScreen.WATCH_PARTY },
                icon = { Icon(Icons.Default.Groups, contentDescription = strings.watchParty) },
                label = { Text(strings.watchParty) },
                colors = NavigationRailItemDefaults.colors(selectedIconColor = NeonCyan, indicatorColor = NeonCyan.copy(alpha = 0.15f))
              )

              NavigationRailItem(
                selected = currentScreen == NavScreen.DOWNLOADS,
                onClick = { currentScreen = NavScreen.DOWNLOADS },
                icon = { Icon(Icons.Default.Download, contentDescription = strings.downloads) },
                label = { Text(strings.downloads) },
                colors = NavigationRailItemDefaults.colors(selectedIconColor = CrimsonPrimary, indicatorColor = CrimsonPrimary.copy(alpha = 0.15f))
              )

              NavigationRailItem(
                selected = currentScreen == NavScreen.WATCHLIST,
                onClick = { currentScreen = NavScreen.WATCHLIST },
                icon = { Icon(Icons.Default.Bookmark, contentDescription = strings.watchlist) },
                label = { Text(strings.watchlist) },
                colors = NavigationRailItemDefaults.colors(selectedIconColor = AmberAccent, indicatorColor = AmberAccent.copy(alpha = 0.15f))
              )

              NavigationRailItem(
                selected = currentScreen == NavScreen.PROFILE,
                onClick = { currentScreen = NavScreen.PROFILE },
                icon = { Icon(Icons.Default.Person, contentDescription = strings.profile) },
                label = { Text(strings.profile) },
                colors = NavigationRailItemDefaults.colors(selectedIconColor = CrimsonPrimary, indicatorColor = CrimsonPrimary.copy(alpha = 0.15f))
              )
            }
          }

          // SCREEN CONTENT
          Box(modifier = Modifier.weight(1f)) {
            when (currentScreen) {
              NavScreen.HOME -> HomeScreen(
                movies = MovieRepository.allMovies,
                strings = strings,
                watchlist = watchlist,
                favorites = favorites,
                watchHistory = watchHistory,
                onMovieClick = { movie -> selectedMovieDetail = movie },
                onPlayClick = { movie ->
                  UserPreferencesRepository.updateWatchProgress(movie.id, 0.15f)
                  playingMovie = movie
                },
                onWatchPartyClick = { movie ->
                  WatchPartyManager.createPartyRoom(movie, userProfile.username)
                  currentScreen = NavScreen.WATCH_PARTY
                },
                onToggleWatchlist = { movie -> UserPreferencesRepository.toggleWatchlist(movie.id) },
                onToggleFavorite = { movie -> UserPreferencesRepository.toggleFavorite(movie.id) },
                onDownloadClick = { movie ->
                  DownloadManager.startDownload(movie)
                  Toast.makeText(context, "Downloading '${movie.title}' for offline viewing", Toast.LENGTH_SHORT).show()
                },
                onNavigateToPartyTab = { currentScreen = NavScreen.WATCH_PARTY }
              )

              NavScreen.EXPLORE -> ExploreScreen(
                strings = strings,
                watchlist = watchlist,
                favorites = favorites,
                onMovieClick = { movie -> selectedMovieDetail = movie },
                onToggleWatchlist = { movie -> UserPreferencesRepository.toggleWatchlist(movie.id) },
                onToggleFavorite = { movie -> UserPreferencesRepository.toggleFavorite(movie.id) }
              )

              NavScreen.WATCH_PARTY -> WatchPartyScreen(
                session = activeWatchParty,
                strings = strings,
                onCreateParty = { movie ->
                  WatchPartyManager.createPartyRoom(movie, userProfile.username)
                  UserPreferencesRepository.logActivity("Watch Party Created", "Room for '${movie.title}' initialized")
                },
                onJoinParty = { codeOrUrl ->
                  WatchPartyManager.joinPartyRoom(codeOrUrl, userProfile.username)
                  UserPreferencesRepository.logActivity("Joined Watch Party", "Connected to room $codeOrUrl")
                },
                onOpenPlayer = { movie -> playingMovie = movie },
                onLeaveParty = {
                  WatchPartyManager.leaveParty()
                  Toast.makeText(context, "Left watch party session", Toast.LENGTH_SHORT).show()
                }
              )

              NavScreen.DOWNLOADS -> DownloadsScreen(
                downloads = downloads,
                cacheMb = appCacheMb,
                strings = strings,
                onPlayMovie = { movie -> playingMovie = movie },
                onPauseDownload = { id -> DownloadManager.pauseDownload(id) },
                onResumeDownload = { id -> DownloadManager.resumeDownload(id) },
                onDeleteDownload = { id -> DownloadManager.removeDownload(id) },
                onClearCache = { DownloadManager.clearAllCache() }
              )

              NavScreen.WATCHLIST -> WatchlistScreen(
                watchlist = watchlist,
                favorites = favorites,
                strings = strings,
                onMovieClick = { movie -> selectedMovieDetail = movie },
                onToggleWatchlist = { movie -> UserPreferencesRepository.toggleWatchlist(movie.id) },
                onToggleFavorite = { movie -> UserPreferencesRepository.toggleFavorite(movie.id) }
              )

              NavScreen.PROFILE -> ProfileAnalyticsScreen(
                userProfile = userProfile,
                analyticsData = analyticsData,
                activityLogs = activityLogs,
                strings = strings,
                onLanguageSelected = { lang -> UserPreferencesRepository.setLanguage(lang) },
                onThemeModeSelected = { mode -> UserPreferencesRepository.setThemeMode(mode) },
                onUserRoleSelected = { role -> UserPreferencesRepository.setUserRole(role) },
                onToggleWidget = { key -> UserPreferencesRepository.toggleAnalyticsWidget(key) }
              )
            }
          }
        }
      }
    }

    // MOVIE DETAIL BOTTOM SHEET
    if (selectedMovieDetail != null) {
      ModalBottomSheet(
        onDismissRequest = { selectedMovieDetail = null },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
      ) {
        val movie = selectedMovieDetail!!
        MovieDetailSheet(
          movie = movie,
          strings = strings,
          isFavorite = favorites.contains(movie.id),
          isInWatchlist = watchlist.contains(movie.id),
          isDownloaded = DownloadManager.isMovieDownloaded(movie.id),
          onPlayClick = {
            selectedMovieDetail = null
            UserPreferencesRepository.updateWatchProgress(movie.id, 0.1f)
            playingMovie = movie
          },
          onWatchPartyClick = {
            selectedMovieDetail = null
            WatchPartyManager.createPartyRoom(movie, userProfile.username)
            currentScreen = NavScreen.WATCH_PARTY
          },
          onToggleWatchlist = { UserPreferencesRepository.toggleWatchlist(movie.id) },
          onToggleFavorite = { UserPreferencesRepository.toggleFavorite(movie.id) },
          onStartDownload = { mov, res, aud, sub ->
            DownloadManager.startDownload(mov, res, aud, sub)
          },
          onClose = { selectedMovieDetail = null }
        )
      }
    }

    // NOTIFICATIONS DIALOG
    if (showNotificationsDialog) {
      NotificationsDialog(
        notifications = notifications,
        onDismiss = { showNotificationsDialog = false },
        onMarkAllRead = { UserPreferencesRepository.markAllNotificationsRead() },
        onNotificationClick = { notif ->
          showNotificationsDialog = false
          if (notif.targetMovieId != null) {
            val mov = MovieRepository.getMovieById(notif.targetMovieId)
            if (mov != null) selectedMovieDetail = mov
          } else if (notif.targetRoomCode != null) {
            currentScreen = NavScreen.WATCH_PARTY
            WatchPartyManager.joinPartyRoom(notif.targetRoomCode, userProfile.username)
          }
        }
      )
    }
  }
}
