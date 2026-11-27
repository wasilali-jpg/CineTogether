package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.WatchPartySession
import com.example.data.local.WatchPartySessionDao
import com.example.ui.viewmodel.WatchPartyViewModel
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WatchPartyViewModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private lateinit var database: AppDatabase
  private lateinit var dao: WatchPartySessionDao
  private lateinit var viewModel: WatchPartyViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    dao = database.watchPartySessionDao()
    viewModel = WatchPartyViewModel(dao)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
    database.close()
  }

  @Test
  fun testInitialState() {
    val state = viewModel.uiState.value
    assertNull(state.session)
    assertFalse(state.isPlaying)
    assertEquals(0L, state.currentMovieTimestampMs)
  }

  @Test
  fun testCreateSessionUpdatesDatabase() = runBlocking {
    val job = viewModel.createSession(
      roomId = "room_vm_101",
      roomCode = "SYNC-9988",
      movieId = "mov_01",
      movieTitle = "Interstellar Horizon",
      hostUserId = "usr_host_99"
    )
    job.join()

    val updatedSession = dao.getSessionById("room_vm_101")
    assertNotNull(updatedSession)
    assertEquals("SYNC-9988", updatedSession!!.roomCode)
    assertEquals("Interstellar Horizon", updatedSession.movieTitle)
    assertEquals(listOf("usr_host_99"), updatedSession.participantIds)
    assertFalse(updatedSession.isPlaying)
  }

  @Test
  fun testTogglePlayPauseAndSeek() = runBlocking {
    val session = WatchPartySession(
      roomId = "room_vm_202",
      roomCode = "SYNC-2020",
      movieId = "mov_02",
      movieTitle = "Jawan",
      currentMovieTimestampMs = 10000L,
      isPlaying = false,
      participantIds = listOf("usr_alice")
    )
    dao.upsertSession(session)
    viewModel.selectSession("room_vm_202")

    // Play
    val playJob = viewModel.togglePlayPause("room_vm_202")
    playJob.join()

    var fetched = dao.getSessionById("room_vm_202")
    assertNotNull(fetched)
    assertTrue(fetched!!.isPlaying)

    // Seek
    val seekJob = viewModel.seekTo(88000L, "room_vm_202")
    seekJob.join()

    fetched = dao.getSessionById("room_vm_202")
    assertNotNull(fetched)
    assertEquals(88000L, fetched!!.currentMovieTimestampMs)
  }

  @Test
  fun testJoinSessionByRoomCode() = runBlocking {
    val session = WatchPartySession(
      roomId = "room_vm_303",
      roomCode = "SYNC-3030",
      movieId = "mov_03",
      movieTitle = "Shadows in the Woods",
      currentMovieTimestampMs = 5000L,
      isPlaying = false,
      participantIds = listOf("usr_host")
    )
    dao.upsertSession(session)

    val joinJob = viewModel.joinSessionByRoomCode("SYNC-3030", "usr_guest_remote")
    joinJob.join()

    val updated = dao.getSessionById("room_vm_303")
    assertNotNull(updated)
    assertEquals(listOf("usr_host", "usr_guest_remote"), updated!!.participantIds)
    assertEquals("usr_guest_remote", updated.guestParticipantId)
    assertEquals("room_vm_303", viewModel.activeRoomId.value)
  }

  @Test
  fun testLeaveSession() = runBlocking {
    val session = WatchPartySession(
      roomId = "room_vm_404",
      roomCode = "SYNC-4040",
      movieId = "mov_04",
      participantIds = listOf("usr_host")
    )
    dao.upsertSession(session)
    viewModel.selectSession("room_vm_404")

    val leaveJob = viewModel.leaveSession(deleteFromDatabase = true, targetRoomId = "room_vm_404")
    leaveJob.join()

    assertNull(viewModel.activeRoomId.value)
    assertNull(dao.getSessionById("room_vm_404"))
  }
}
