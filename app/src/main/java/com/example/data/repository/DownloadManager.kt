package com.example.data.repository

import com.example.data.model.DownloadItem
import com.example.data.model.DownloadStatus
import com.example.data.model.Movie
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

object DownloadManager {

  private val scope = CoroutineScope(Dispatchers.Default)
  private var downloadLoopJob: Job? = null

  private val _downloads = MutableStateFlow<List<DownloadItem>>(
    listOf(
      DownloadItem(
        id = "dl_pre_1",
        movieId = "mov_02",
        movieTitle = "Jawan: The Last Stand",
        posterUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=600&auto=format&fit=crop&q=80",
        resolution = "1080p Full HD",
        audioTrackName = "Hindi (Dolby 5.1)",
        subtitleTrackName = "Urdu [CC]",
        totalSizeBytes = 1850L * 1024L * 1024L,
        downloadedBytes = 1850L * 1024L * 1024L,
        speedBytesPerSec = 0L,
        status = DownloadStatus.COMPLETED,
        localFilePath = "/storage/emulated/0/Android/data/com.aistudio.cinetogether.vpwkmx/files/jawan_1080p.mp4"
      )
    )
  )
  val downloads: StateFlow<List<DownloadItem>> = _downloads.asStateFlow()

  private val _appCacheMb = MutableStateFlow(420f)
  val appCacheMb: StateFlow<Float> = _appCacheMb.asStateFlow()

  init {
    startDownloadLoop()
  }

  fun startDownload(
    movie: Movie,
    resolution: String = "1080p Full HD",
    audioTrackName: String = "Hindi Dubbed",
    subtitleTrackName: String = "English [CC]"
  ): DownloadItem {
    val totalBytes = when {
      resolution.contains("1080") -> 1800L * 1024L * 1024L
      resolution.contains("720") -> 850L * 1024L * 1024L
      else -> 420L * 1024L * 1024L
    }

    val item = DownloadItem(
      id = "dl_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
      movieId = movie.id,
      movieTitle = movie.title,
      posterUrl = movie.posterUrl,
      resolution = resolution,
      audioTrackName = audioTrackName,
      subtitleTrackName = subtitleTrackName,
      totalSizeBytes = totalBytes,
      downloadedBytes = 0L,
      speedBytesPerSec = 14L * 1024L * 1024L,
      status = DownloadStatus.DOWNLOADING,
      localFilePath = "/storage/emulated/0/Movies/${movie.id}_$resolution.mp4"
    )

    _downloads.update { listOf(item) + it.filter { existing -> existing.movieId != movie.id } }
    startDownloadLoop()
    return item
  }

  fun pauseDownload(id: String) {
    _downloads.update { list ->
      list.map { if (it.id == id) it.copy(status = DownloadStatus.PAUSED, speedBytesPerSec = 0L) else it }
    }
  }

  fun resumeDownload(id: String) {
    _downloads.update { list ->
      list.map {
        if (it.id == id) it.copy(
          status = DownloadStatus.DOWNLOADING,
          speedBytesPerSec = Random.nextLong(10, 22) * 1024L * 1024L
        ) else it
      }
    }
    startDownloadLoop()
  }

  fun removeDownload(id: String) {
    _downloads.update { list -> list.filter { it.id != id } }
  }

  fun clearAllCache() {
    _appCacheMb.value = 8.5f // Cleared down to minimal essential metadata
  }

  fun isMovieDownloaded(movieId: String): Boolean {
    return _downloads.value.any { it.movieId == movieId && it.status == DownloadStatus.COMPLETED }
  }

  private fun startDownloadLoop() {
    if (downloadLoopJob?.isActive == true) return
    downloadLoopJob = scope.launch {
      while (isActive) {
        delay(1000)
        var anyActive = false
        _downloads.update { list ->
          list.map { item ->
            if (item.status == DownloadStatus.DOWNLOADING) {
              anyActive = true
              val currentSpeed = Random.nextLong(12, 24) * 1024L * 1024L
              val nextDownloaded = item.downloadedBytes + currentSpeed
              if (nextDownloaded >= item.totalSizeBytes) {
                item.copy(
                  downloadedBytes = item.totalSizeBytes,
                  speedBytesPerSec = 0L,
                  status = DownloadStatus.COMPLETED
                )
              } else {
                item.copy(
                  downloadedBytes = nextDownloaded,
                  speedBytesPerSec = currentSpeed
                )
              }
            } else {
              item
            }
          }
        }
        if (!anyActive) {
          break
        }
      }
    }
  }
}
