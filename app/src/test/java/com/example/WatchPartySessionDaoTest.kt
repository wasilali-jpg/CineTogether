package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.WatchPartySession
import com.example.data.local.WatchPartySessionDao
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
class WatchPartySessionDaoTest {

  private lateinit var database: AppDatabase
  private lateinit var dao: WatchPartySessionDao

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    dao = database.watchPartySessionDao()
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun testInsertAndRetrieveSessionWithParticipants() = runBlocking {
    val session = WatchPartySession(
      roomId = "room_101",
      roomCode = "SYNC-1001",
      movieId = "mov_01",
      movieTitle = "Interstellar Horizon",
      currentMovieTimestampMs = 15400L,
      isPlaying = false,
      participantIds = listOf("usr_host_1", "usr_guest_2"),
      hostParticipantId = "usr_host_1",
      guestParticipantId = "usr_guest_2"
    )

    dao.upsertSession(session)

    val fetched = dao.getSessionById("room_101")
    assertNotNull(fetched)
    assertEquals("room_101", fetched!!.roomId)
    assertEquals("SYNC-1001", fetched.roomCode)
    assertEquals(15400L, fetched.currentMovieTimestampMs)
    assertFalse(fetched.isPlaying)
    assertEquals(2, fetched.participantIds.size)
    assertTrue(fetched.hasParticipant("usr_host_1"))
    assertTrue(fetched.hasParticipant("usr_guest_2"))
    assertFalse(fetched.hasParticipant("usr_intruder"))
  }

  @Test
  fun testObserveSessionFlow() = runBlocking {
    val session = WatchPartySession(
      roomId = "room_202",
      roomCode = "SYNC-2002",
      movieId = "mov_02",
      movieTitle = "Jawan",
      currentMovieTimestampMs = 45000L,
      isPlaying = true,
      participantIds = listOf("usr_alice")
    )

    dao.upsertSession(session)

    val flowVal = dao.observeSessionByRoomCode("SYNC-2002").first()
    assertNotNull(flowVal)
    assertEquals("room_202", flowVal!!.roomId)
    assertTrue(flowVal.isPlaying)
    assertEquals(45000L, flowVal.currentMovieTimestampMs)
  }

  @Test
  fun testUpdatePlaybackAndPlayPause() = runBlocking {
    val session = WatchPartySession(
      roomId = "room_303",
      roomCode = "SYNC-3003",
      movieId = "mov_03",
      currentMovieTimestampMs = 1000L,
      isPlaying = false,
      participantIds = listOf("usr_bob")
    )

    dao.upsertSession(session)

    // Update play state
    dao.updatePlayPause("room_303", isPlaying = true)
    var updated = dao.getSessionById("room_303")
    assertNotNull(updated)
    assertTrue(updated!!.isPlaying)

    // Update timestamp
    dao.updateTimestamp("room_303", timestampMs = 50000L)
    updated = dao.getSessionById("room_303")
    assertNotNull(updated)
    assertEquals(50000L, updated!!.currentMovieTimestampMs)

    // Update combined playback
    dao.updatePlayback("room_303", timestampMs = 75000L, isPlaying = false)
    updated = dao.getSessionById("room_303")
    assertNotNull(updated)
    assertEquals(75000L, updated!!.currentMovieTimestampMs)
    assertFalse(updated.isPlaying)
  }

  @Test
  fun testUpdateParticipants() = runBlocking {
    val session = WatchPartySession(
      roomId = "room_404",
      roomCode = "SYNC-4004",
      movieId = "mov_04",
      participantIds = listOf("usr_host_solo"),
      hostParticipantId = "usr_host_solo",
      guestParticipantId = null
    )

    dao.upsertSession(session)

    // Add guest participant
    dao.updateParticipants(
      roomId = "room_404",
      participantIds = listOf("usr_host_solo", "usr_guest_remote"),
      guestParticipantId = "usr_guest_remote"
    )

    val updated = dao.getSessionById("room_404")
    assertNotNull(updated)
    assertEquals(2, updated!!.participantIds.size)
    assertEquals("usr_guest_remote", updated.guestParticipantId)
    assertTrue(updated.hasParticipant("usr_guest_remote"))
  }

  @Test
  fun testProjectedTimestamp() {
    val baseTime = 1000000L
    val session = WatchPartySession(
      roomId = "room_505",
      roomCode = "SYNC-5005",
      movieId = "mov_05",
      currentMovieTimestampMs = 10000L,
      isPlaying = true,
      playbackSpeed = 1.0f,
      lastSyncTimestamp = baseTime,
      syncLatencyMs = 30
    )

    // 4000ms elapsed
    val projected = session.getProjectedTimestamp(nowMs = baseTime + 4000L)
    // 10000 + 4000 + 15 (half of 30ms latency) = 14015L
    assertEquals(14015L, projected)
  }

  @Test
  fun testDeleteSession() = runBlocking {
    val session = WatchPartySession(
      roomId = "room_606",
      roomCode = "SYNC-6006",
      movieId = "mov_06"
    )

    dao.upsertSession(session)
    assertNotNull(dao.getSessionById("room_606"))

    dao.deleteSessionById("room_606")
    assertNull(dao.getSessionById("room_606"))
  }
}
