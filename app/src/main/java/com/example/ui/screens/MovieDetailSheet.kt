package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Movie
import com.example.ui.strings.AppText
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan

@Composable
fun MovieDetailSheet(
  movie: Movie,
  strings: AppText,
  isFavorite: Boolean,
  isInWatchlist: Boolean,
  isDownloaded: Boolean,
  onPlayClick: (Movie) -> Unit,
  onWatchPartyClick: (Movie) -> Unit,
  onToggleWatchlist: (Movie) -> Unit,
  onToggleFavorite: (Movie) -> Unit,
  onStartDownload: (Movie, String, String, String) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var showDownloadQualityDialog by remember { mutableStateOf(false) }
  var chosenResolution by remember { mutableStateOf("1080p Full HD (1.8 GB)") }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(bottom = 32.dp)
        .testTag("movie_detail_sheet")
    ) {
      // Backdrop & Close Button
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(240.dp)
      ) {
        AsyncImage(
          model = movie.backdropUrl,
          contentDescription = movie.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )

        // Gradient
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                listOf(
                  Color.Black.copy(alpha = 0.5f),
                  Color.Transparent,
                  MaterialTheme.colorScheme.surface
                )
              )
            )
        )

        // Close button
        IconButton(
          onClick = onClose,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(14.dp)
            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
        ) {
          Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
        }

        // Dubbed indicator
        if (movie.isDubbedHindiUrdu) {
          Box(
            modifier = Modifier
              .align(Alignment.TopStart)
              .padding(14.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(CrimsonPrimary)
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text("HINDI & URDU DUBBED", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
          }
        }
      }

      // Details Body
      Column(modifier = Modifier.padding(horizontal = 18.dp)) {
        // Industry & Rating
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(AmberAccent)
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(movie.industry.title.uppercase(), color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("${movie.year} • ${movie.durationMinutes} min • ${movie.ageRating}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Star, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("${movie.rating}", fontWeight = FontWeight.Black, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Title
        Text(
          text = movie.title,
          fontWeight = FontWeight.Black,
          fontSize = 24.sp,
          color = MaterialTheme.colorScheme.onSurface
        )

        if (!movie.originalTitle.isNullOrBlank() && movie.originalTitle != movie.title) {
          Text(
            text = movie.originalTitle,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Genres
        Text(
          text = movie.genres.joinToString(" • ") { it.title },
          color = CrimsonPrimary,
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Action Buttons Row (Play, Watch Party)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Button(
            onClick = { onPlayClick(movie) },
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("detail_play_btn")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.playNow, fontWeight = FontWeight.Bold, color = Color.White)
          }

          OutlinedButton(
            onClick = { onWatchPartyClick(movie) },
            border = androidx.compose.foundation.BorderStroke(1.5.dp, NeonCyan),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1.2f)
              .height(48.dp)
              .testTag("detail_party_btn")
          ) {
            Icon(Icons.Default.Groups, contentDescription = null, tint = NeonCyan)
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.watchTogether, fontWeight = FontWeight.Bold, color = NeonCyan)
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Secondary Icons Row (Watchlist, Favorite, Download, Share)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceAround,
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Watchlist
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable { onToggleWatchlist(movie) }
          ) {
            Icon(
              imageVector = if (isInWatchlist) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = "Watchlist",
              tint = if (isInWatchlist) AmberAccent else MaterialTheme.colorScheme.onSurface
            )
            Text(strings.watchlist, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }

          // Favorite
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable { onToggleFavorite(movie) }
          ) {
            Icon(
              imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
              contentDescription = "Favorite",
              tint = if (isFavorite) CrimsonPrimary else MaterialTheme.colorScheme.onSurface
            )
            Text("Favorite", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }

          // Download
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable { showDownloadQualityDialog = true }
          ) {
            Icon(
              imageVector = Icons.Default.Download,
              contentDescription = "Download",
              tint = if (isDownloaded) EmeraldSuccess else MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = if (isDownloaded) "Downloaded" else "Download",
              fontSize = 10.sp,
              color = if (isDownloaded) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          // Share
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable {
              val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, movie.title)
                putExtra(
                  Intent.EXTRA_TEXT,
                  "🍿 Stream '${movie.title}' (${movie.year}) on CineTogether! Watch alone or in synced watch party: https://cinetogether.app/movie/${movie.id}"
                )
              }
              context.startActivity(Intent.createChooser(shareIntent, "Share Movie"))
            }
          ) {
            Icon(Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.onSurface)
            Text("Share", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Synopsis
        Text(
          text = "Storyline",
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = movie.synopsis,
          fontSize = 13.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Audio & Dubbing Available
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Headphones, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Audio & Dubbing Tracks", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = movie.audioTracks.joinToString(", ") { it.name },
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Subtitles, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Subtitles / Captions (CC)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = movie.subtitleTracks.joinToString(", ") { it.name },
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Cast & Crew
        Text("Top Cast", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = movie.cast.joinToString(", "),
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Director: ${movie.director}",
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontWeight = FontWeight.Medium
        )
      }
    }
  }

  // DOWNLOAD QUALITY SELECTION DIALOG
  if (showDownloadQualityDialog) {
    AlertDialog(
      onDismissRequest = { showDownloadQualityDialog = false },
      title = { Text("Download for Offline Viewing", fontWeight = FontWeight.Bold) },
      text = {
        Column {
          listOf(
            "1080p Full HD (1.8 GB)",
            "720p HD (850 MB)",
            "480p Data Saver (420 MB)"
          ).forEach { opt ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { chosenResolution = opt }
                .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = chosenResolution == opt,
                onClick = { chosenResolution = opt },
                colors = RadioButtonDefaults.colors(selectedColor = CrimsonPrimary)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(opt, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onStartDownload(
              movie,
              chosenResolution,
              movie.audioTracks.firstOrNull()?.name ?: "Original",
              movie.subtitleTracks.firstOrNull()?.name ?: "English [CC]"
            )
            showDownloadQualityDialog = false
            Toast.makeText(context, "Download started in background!", Toast.LENGTH_SHORT).show()
          },
          colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
        ) {
          Text("Start Download")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDownloadQualityDialog = false }) { Text("Cancel") }
      }
    )
  }
}
