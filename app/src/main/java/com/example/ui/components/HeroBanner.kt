package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Movie
import com.example.ui.strings.AppText
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.NeonCyan

@Composable
fun HeroBanner(
  movie: Movie,
  strings: AppText,
  isInWatchlist: Boolean,
  onPlayClick: (Movie) -> Unit,
  onWatchPartyClick: (Movie) -> Unit,
  onToggleWatchlist: (Movie) -> Unit,
  onDownloadClick: (Movie) -> Unit,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(380.dp)
      .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
      .clickable { onPlayClick(movie) }
      .testTag("hero_banner")
  ) {
    // Backdrop Image
    AsyncImage(
      model = movie.backdropUrl,
      contentDescription = movie.title,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize()
    )

    // Cinematic Vignette Gradients
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color.Black.copy(alpha = 0.5f),
              Color.Transparent,
              MaterialTheme.colorScheme.background.copy(alpha = 0.75f),
              MaterialTheme.colorScheme.background
            )
          )
        )
    )

    // Top Right Dubbed & Resolution Badges
    Row(
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(top = 16.dp, end = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      if (movie.isDubbedHindiUrdu) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(CrimsonPrimary)
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text(
            text = "HINDI / URDU DUB",
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(6.dp))
          .background(Color.Black.copy(alpha = 0.7f))
          .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
          .padding(horizontal = 8.dp, vertical = 4.dp)
      ) {
        Text(
          text = "4K HDR",
          color = NeonCyan,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold
        )
      }
    }

    // Content Overlay
    Column(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .padding(16.dp)
        .fillMaxWidth()
    ) {
      // Industry & Premiere Badge
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(AmberAccent)
            .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
          Text(
            text = movie.industry.title.uppercase(),
            color = Color.Black,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Star,
            contentDescription = "Rating",
            tint = AmberAccent,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(3.dp))
          Text(
            text = "${movie.rating}",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
        }

        Text(
          text = "•  ${movie.year}  •  ${movie.durationMinutes} min  •  ${movie.ageRating}",
          color = Color.White.copy(alpha = 0.8f),
          fontSize = 12.sp
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Movie Title
      Text(
        text = movie.title,
        color = Color.White,
        fontSize = 26.sp,
        fontWeight = FontWeight.Black,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )

      // Genres
      Text(
        text = movie.genres.joinToString(" • ") { it.title },
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = movie.synopsis,
        color = Color.White.copy(alpha = 0.85f),
        fontSize = 12.sp,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        lineHeight = 16.sp
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Action Buttons Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        // Play Button
        Button(
          onClick = { onPlayClick(movie) },
          colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .weight(1f)
            .height(44.dp)
            .testTag("hero_play_btn")
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
          Spacer(modifier = Modifier.width(6.dp))
          Text(strings.playNow, color = Color.White, fontWeight = FontWeight.Bold)
        }

        // Watch Together / Party Button
        OutlinedButton(
          onClick = { onWatchPartyClick(movie) },
          colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
          border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(NeonCyan, AmberAccent))),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .weight(1.2f)
            .height(44.dp)
            .testTag("hero_party_btn")
        ) {
          Icon(Icons.Default.Groups, contentDescription = null, tint = NeonCyan)
          Spacer(modifier = Modifier.width(6.dp))
          Text(strings.watchTogether, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
        }

        // Bookmark button
        IconButton(
          onClick = { onToggleWatchlist(movie) },
          modifier = Modifier
            .size(44.dp)
            .background(Color.White.copy(alpha = 0.15f), CircleShape)
        ) {
          Icon(
            imageVector = if (isInWatchlist) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            contentDescription = "Watchlist",
            tint = if (isInWatchlist) AmberAccent else Color.White
          )
        }

        // Download button
        IconButton(
          onClick = { onDownloadClick(movie) },
          modifier = Modifier
            .size(44.dp)
            .background(Color.White.copy(alpha = 0.15f), CircleShape)
            .testTag("hero_download_btn")
        ) {
          Icon(
            imageVector = Icons.Default.Download,
            contentDescription = "Download",
            tint = Color.White
          )
        }
      }
    }
  }
}
