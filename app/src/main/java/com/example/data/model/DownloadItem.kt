package com.example.data.model

enum class DownloadStatus {
  QUEUED,
  DOWNLOADING,
  PAUSED,
  COMPLETED,
  ERROR
}

data class DownloadItem(
  val id: String,
  val movieId: String,
  val movieTitle: String,
  val posterUrl: String,
  val resolution: String, // "1080p Full HD", "720p HD", "480p Data Saver"
  val audioTrackName: String,
  val subtitleTrackName: String,
  val totalSizeBytes: Long,
  val downloadedBytes: Long,
  val speedBytesPerSec: Long,
  val status: DownloadStatus,
  val localFilePath: String? = null,
  val timestamp: Long = System.currentTimeMillis()
) {
  val progressFraction: Float
    get() = if (totalSizeBytes > 0) (downloadedBytes.toFloat() / totalSizeBytes.toFloat()).coerceIn(0f, 1f) else 0f

  val totalSizeMb: Float
    get() = totalSizeBytes / (1024f * 1024f)

  val downloadedSizeMb: Float
    get() = downloadedBytes / (1024f * 1024f)

  val speedMbps: Float
    get() = (speedBytesPerSec * 8f) / (1024f * 1024f)
}
