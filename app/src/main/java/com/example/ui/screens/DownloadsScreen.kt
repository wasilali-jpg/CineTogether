package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownloadOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.DownloadItem
import com.example.data.model.DownloadStatus
import com.example.data.model.Movie
import com.example.data.repository.MovieRepository
import com.example.ui.components.StorageBreakdownCard
import com.example.ui.strings.AppText
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldSuccess

@Composable
fun DownloadsScreen(
  downloads: List<DownloadItem>,
  cacheMb: Float,
  strings: AppText,
  onPlayMovie: (Movie) -> Unit,
  onPauseDownload: (String) -> Unit,
  onResumeDownload: (String) -> Unit,
  onDeleteDownload: (String) -> Unit,
  onClearCache: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val activeDownloads = downloads.filter { it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.PAUSED || it.status == DownloadStatus.QUEUED }
  val completedDownloads = downloads.filter { it.status == DownloadStatus.COMPLETED }

  val totalDownloadsMb = downloads.sumOf { it.downloadedBytes.toDouble() } / (1024.0 * 1024.0)

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
      .testTag("downloads_screen"),
    contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // 1. Offline Mode Banner
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .background(EmeraldSuccess.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.WifiOff, contentDescription = null, tint = EmeraldSuccess)
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column {
            Text(
              text = "Seamless Offline Access",
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Watch downloaded movies anytime, anywhere without an internet connection or cellular data.",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              lineHeight = 15.sp
            )
          }
        }
      }
    }

    // 2. Storage & Cache Card
    item {
      StorageBreakdownCard(
        downloadsMb = totalDownloadsMb.toFloat(),
        cacheMb = cacheMb,
        onClearCacheClick = {
          onClearCache()
          Toast.makeText(context, "App cache cleared successfully!", Toast.LENGTH_SHORT).show()
        }
      )
    }

    // 3. Active Downloads Queue
    if (activeDownloads.isNotEmpty()) {
      item {
        Text(
          text = "Active Downloads (${activeDownloads.size})",
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = MaterialTheme.colorScheme.onBackground
        )
      }

      items(activeDownloads, key = { it.id }) { item ->
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              AsyncImage(
                model = item.posterUrl,
                contentDescription = item.movieTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(48.dp, 68.dp)
                  .clip(RoundedCornerShape(6.dp))
              )

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = item.movieTitle,
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "${item.resolution} • ${item.audioTrackName}",
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(
                    text = "${item.downloadedSizeMb.toInt()} / ${item.totalSizeMb.toInt()} MB (${(item.progressFraction * 100).toInt()}%)",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                  )
                  if (item.status == DownloadStatus.DOWNLOADING) {
                    Text(
                      text = String.format("%.1f MB/s", item.speedMbps / 8f),
                      fontSize = 11.sp,
                      color = CrimsonPrimary,
                      fontWeight = FontWeight.Bold
                    )
                  } else {
                    Text(
                      text = "Paused",
                      fontSize = 11.sp,
                      color = AmberAccent,
                      fontWeight = FontWeight.Bold
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.width(8.dp))

              IconButton(
                onClick = {
                  if (item.status == DownloadStatus.DOWNLOADING) {
                    onPauseDownload(item.id)
                  } else {
                    onResumeDownload(item.id)
                  }
                }
              ) {
                Icon(
                  imageVector = if (item.status == DownloadStatus.DOWNLOADING) Icons.Default.Pause else Icons.Default.PlayArrow,
                  contentDescription = if (item.status == DownloadStatus.DOWNLOADING) "Pause" else "Resume",
                  tint = CrimsonPrimary
                )
              }

              IconButton(onClick = { onDeleteDownload(item.id) }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
              progress = { item.progressFraction },
              modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
              color = CrimsonPrimary,
              trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
          }
        }
      }
    }

    // 4. Downloaded Library
    item {
      Text(
        text = "Downloaded Library (${completedDownloads.size})",
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = MaterialTheme.colorScheme.onBackground
      )
    }

    if (completedDownloads.isEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(
              imageVector = Icons.Default.FileDownloadOff,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = strings.noDownloads,
              fontSize = 14.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Tap the download icon on any movie to save it for offline playback.",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    } else {
      items(completedDownloads, key = { it.id }) { item ->
        val movie = MovieRepository.getMovieById(item.movieId)
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            AsyncImage(
              model = item.posterUrl,
              contentDescription = item.movieTitle,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(54.dp, 76.dp)
                .clip(RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = item.movieTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "${item.resolution} • ${item.audioTrackName}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.height(4.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "Ready to Play Offline (${item.totalSizeMb.toInt()} MB)",
                  fontSize = 11.sp,
                  color = EmeraldSuccess,
                  fontWeight = FontWeight.Bold
                )
              }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
              onClick = {
                if (movie != null) onPlayMovie(movie)
              },
              colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.height(38.dp)
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Play", fontSize = 12.sp, color = Color.White)
            }

            IconButton(onClick = { onDeleteDownload(item.id) }) {
              Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }
    }
  }
}
