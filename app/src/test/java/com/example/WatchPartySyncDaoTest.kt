package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.WatchPartySyncDao
import com.example.data.local.WatchPartySyncStateEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WatchPartySyncDaoTest {

  private lateinit var database: AppDatabase
  private lateinit var dao: WatchPartySyncDao

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    dao = database.watchPartySyncDao()
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun testUpsertAndFetchSyncState() = runBlocking {
    val entity = WatchPartySyncStateEntity(
      roomCode = "SYNC-9921",
      roomId = "room_abc123",
      movieId = "mov_01",
      movieTitle = "Interstellar Horizon",
      hostUserId = "usr_host",
      hostUserName = "HostAlex",
      guestUserId = null,
      guestUserName = null,
      isPlaying = false,
      playbackPositionMs = 12000L,
      syncLatencyMs = 26,
      connectionState = "CONNECTING",
      isHost = true
    )

    dao.upsertSyncState(entity)

    val fetched = dao.getSyncStateByRoomCode("SYNC-9921")
    assertNotNull(fetched)
    assertEquals("SYNC-9921", fetched!!.roomCode)
    assertEquals("Interstellar Horizon", fetched.movieTitle)
    assertEquals(12000L, fetched.playbackPositionMs)
    assertFalse(fetched.isPlaying)
    assertNull(fetched.guestUserName)
  }

  @Test
  fun testObserveSyncStateFlow() = runBlocking {
    val entity = WatchPartySyncStateEntity(
      roomCode = "SYNC-7744",
      roomId = "room_xyz789",
      movieId = "mov_02",
      movieTitle = "Jawan: The Last Stand",
      hostUserId = "usr_host_2",
      hostUserName = "Hamza",
      isPlaying = true,
      playbackPositionMs = 45000L
    )

    dao.upsertSyncState(entity)

    val flowVal = dao.observeSyncState("SYNC-7744").first()
    assertNotNull(flowVal)
    assertEquals("SYNC-7744", flowVal!!.roomCode)
    assertTrue(flowVal.isPlaying)
    assertEquals(45000L, flowVal.playbackPositionMs)
  }

  @Test
  fun testPlaybackStateUpdates() = runBlocking {
    val entity = WatchPartySyncStateEntity(
      roomCode = "SYNC-3311",
      roomId = "room_3311",
      movieId = "mov_04",
      movieTitle = "Hera Pheri 3",
      hostUserId = "usr_h3",
      hostUserName = "Raju",
      isPlaying = false,
      playbackPositionMs = 0L
    )

    dao.upsertSyncState(entity)

    // Test Play/Pause update
    dao.updatePlayPauseState("SYNC-3311", isPlaying = true)
    var updated = dao.getSyncStateByRoomCode("SYNC-3311")
    assertNotNull(updated)
    assertTrue(updated!!.isPlaying)

    // Test Seek position update
    dao.updateSeekPosition("SYNC-3311", positionMs = 85000L)
    updated = dao.getSyncStateByRoomCode("SYNC-3311")
    assertNotNull(updated)
    assertEquals(85000L, updated!!.playbackPositionMs)

    // Test complete playback sync
    dao.updatePlaybackSync("SYNC-3311", isPlaying = false, positionMs = 120000L, speed = 1.25f)
    updated = dao.getSyncStateByRoomCode("SYNC-3311")
    assertNotNull(updated)
    assertFalse(updated!!.isPlaying)
    assertEquals(120000L, updated.playbackPositionMs)
    assertEquals(1.25f, updated.playbackSpeed)
  }

  @Test
  fun testPartnerJoinedAndNetworkTelemetry() = runBlocking {
    val entity = WatchPartySyncStateEntity(
      roomCode = "SYNC-5566",
      roomId = "room_5566",
      movieId = "mov_05",
      movieTitle = "Cyber City 2099",
      hostUserId = "usr_host",
      hostUserName = "Zayd",
      guestUserId = null,
      guestUserName = null,
      connectionState = "CONNECTING"
    )

    dao.upsertSyncState(entity)

    // Partner joins
    dao.updatePartnerJoined(
      roomCode = "SYNC-5566",
      guestUserId = "usr_guest_99",
      guestUserName = "Ayesha (Dubai)"
    )

    var updated = dao.getSyncStateByRoomCode("SYNC-5566")
    assertNotNull(updated)
    assertEquals("usr_guest_99", updated!!.guestUserId)
    assertEquals("Ayesha (Dubai)", updated.guestUserName)
    assertEquals("CONNECTED", updated.connectionState)

    // Network stats update
    dao.updateNetworkTelemetry("SYNC-5566", latencyMs = 18, driftMs = -4L)
    updated = dao.getSyncStateByRoomCode("SYNC-5566")
    assertNotNull(updated)
    assertEquals(18, updated!!.syncLatencyMs)
    assertEquals(-4L, updated.serverTimestampOffsetMs)
  }

  @Test
  fun testProjectedPositionCalculation() {
    val baseTime = 1000000L
    val entity = WatchPartySyncStateEntity(
      roomCode = "SYNC-9999",
      roomId = "room_9999",
      movieId = "mov_01",
      movieTitle = "Interstellar",
      hostUserId = "h",
      hostUserName = "Host",
      isPlaying = true,
      playbackPositionMs = 20000L,
      playbackSpeed = 1.0f,
      lastSyncTimestamp = baseTime,
      syncLatencyMs = 40,
      serverTimestampOffsetMs = 0L
    )

    // After 5000ms elapsed
    val projected = entity.calculateCurrentProjectedPosition(currentTimeMs = baseTime + 5000L)
    // 20000 + 5000 + 20 (half of 40ms latency) = 25020L
    assertEquals(25020L, projected)
  }

  @Test
  fun testDeleteSession() = runBlocking {
    val entity = WatchPartySyncStateEntity(
      roomCode = "SYNC-DEL-1",
      roomId = "room_del",
      movieId = "mov_01",
      movieTitle = "Interstellar",
      hostUserId = "h",
      hostUserName = "Host"
    )

    dao.upsertSyncState(entity)
    assertNotNull(dao.getSyncStateByRoomCode("SYNC-DEL-1"))

    dao.deleteSessionByRoomCode("SYNC-DEL-1")
    assertNull(dao.getSyncStateByRoomCode("SYNC-DEL-1"))
  }
}
