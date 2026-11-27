package com.example

import com.example.data.model.Industry
import com.example.data.model.MovieGenre
import com.example.data.model.UserRole
import com.example.data.repository.DownloadManager
import com.example.data.repository.MovieRepository
import com.example.data.repository.UserPreferencesRepository
import com.example.data.repository.WatchPartyManager
import com.example.ui.strings.AppLanguage
import com.example.ui.strings.getAppStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun testMovieCatalogAndFiltering() {
    val all = MovieRepository.allMovies
    assertTrue("Movies catalog should not be empty", all.isNotEmpty())

    // Test Bollywood movies
    val bollywood = MovieRepository.filterMovies("", Industry.BOLLYWOOD, null, false)
    assertTrue("Should contain Bollywood movies", bollywood.any { it.industry == Industry.BOLLYWOOD })

    // Test Hindi/Urdu dubbing filter
    val dubbed = MovieRepository.filterMovies("", null, null, hindiUrduOnly = true)
    assertTrue("Dubbed movies must have isDubbedHindiUrdu = true", dubbed.all { it.isDubbedHindiUrdu })

    // Test search query
    val searchResults = MovieRepository.filterMovies("Interstellar", null, null, false)
    assertEquals(1, searchResults.size)
    assertEquals("Interstellar Horizon", searchResults[0].title)

    // Test Sci-Fi genre filter
    val sciFi = MovieRepository.filterMovies("", null, MovieGenre.SCI_FI, false)
    assertTrue("All should contain Sci-Fi", sciFi.all { it.genres.contains(MovieGenre.SCI_FI) })
  }

  @Test
  fun testWatchPartyRoomCreationAndChat() {
    val movie = MovieRepository.allMovies.first()
    val session = WatchPartyManager.createPartyRoom(movie, "TesterUser")

    assertNotNull(session)
    assertTrue("Room code should start with SYNC-", session.roomCode.startsWith("SYNC-"))
    assertEquals("TesterUser", session.hostName)
    assertTrue("Initial system messages should be present", session.chatMessages.isNotEmpty())

    // Test sending chat message
    WatchPartyManager.sendChatMessage("Great scene!", "TesterUser")
    val updatedSession = WatchPartyManager.activeSession.value
    assertNotNull(updatedSession)
    assertTrue(updatedSession!!.chatMessages.any { it.text == "Great scene!" })
  }

  @Test
  fun testOfflineDownloadsAndCacheManagement() {
    val movie = MovieRepository.allMovies[1]
    val item = DownloadManager.startDownload(movie, "1080p Full HD")

    assertEquals(movie.id, item.movieId)
    assertTrue("Downloaded bytes should be >= 0", item.downloadedBytes >= 0)

    // Test pause
    DownloadManager.pauseDownload(item.id)
    val pausedList = DownloadManager.downloads.value
    val pausedItem = pausedList.find { it.id == item.id }
    assertNotNull(pausedItem)
    assertEquals(0L, pausedItem!!.speedBytesPerSec)

    // Test cache clear
    DownloadManager.clearAllCache()
    assertTrue("Cache should be cleared to minimal", DownloadManager.appCacheMb.value <= 10f)
  }

  @Test
  fun testMultilingualSupport() {
    val en = getAppStrings(AppLanguage.ENGLISH)
    assertEquals("Home", en.home)
    assertEquals("Watch Together", en.watchTogether)

    val ur = getAppStrings(AppLanguage.URDU)
    assertEquals("ہوم", ur.home)
    assertEquals("ایک ساتھ دیکھیں", ur.watchTogether)

    val hi = getAppStrings(AppLanguage.HINDI)
    assertEquals("होम", hi.home)
    assertEquals("साथ में देखें", hi.watchTogether)

    val es = getAppStrings(AppLanguage.SPANISH)
    assertEquals("Inicio", es.home)
    assertEquals("Ver Juntos", es.watchTogether)
  }

  @Test
  fun testUserPreferencesAndRoleBasedAccess() {
    UserPreferencesRepository.setUserRole(UserRole.VIP)
    assertEquals(UserRole.VIP, UserPreferencesRepository.userProfile.value.role)

    // Test Watchlist toggle
    val testMovieId = "mov_03"
    val initialInWatchlist = UserPreferencesRepository.watchlist.value.contains(testMovieId)
    UserPreferencesRepository.toggleWatchlist(testMovieId)
    assertEquals(!initialInWatchlist, UserPreferencesRepository.watchlist.value.contains(testMovieId))

    // Toggle back
    UserPreferencesRepository.toggleWatchlist(testMovieId)
    assertEquals(initialInWatchlist, UserPreferencesRepository.watchlist.value.contains(testMovieId))
  }
}
