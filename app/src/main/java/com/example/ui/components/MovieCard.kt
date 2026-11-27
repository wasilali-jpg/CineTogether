package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CrimsonPrimary

@Composable
fun MovieCard(
  movie: Movie,
  isFavorite: Boolean,
  isInWatchlist: Boolean,
  onMovieClick: (Movie) -> Unit,
  onToggleWatchlist: (Movie) -> Unit,
  onToggleFavorite: (Movie) -> Unit,
  modifier: Modifier = Modifier,
  cardWidth: Int = 145
) {
  Column(
    modifier = modifier
      .width(cardWidth.dp)
      .clickable { onMovieClick(movie) }
      .testTag("movie_card_${movie.id}")
  ) {
    Card(
      shape = RoundedCornerShape(12.dp),
      colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant
      ),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(2f / 3f)
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
          model = movie.posterUrl,
          contentDescription = movie.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )

        // Gradient overlay
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  Color.Black.copy(alpha = 0.4f),
                  Color.Transparent,
                  Color.Black.copy(alpha = 0.85f)
                )
              )
            )
        )

        // Top Badges
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top
        ) {
          // Dubbed / Quality badge
          if (movie.isDubbedHindiUrdu) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(CrimsonPrimary.copy(alpha = 0.9f))
                .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
              Text(
                text = "HIN/URD",
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
              )
            }
          } else {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black.copy(alpha = 0.7f))
                .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
              Text(
                text = "4K UHD",
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }

          // Favorite Heart Button
          IconButton(
            onClick = { onToggleFavorite(movie) },
            modifier = Modifier
              .size(28.dp)
              .background(Color.Black.copy(alpha = 0.5f), CircleShape)
              .testTag("fav_btn_${movie.id}")
          ) {
            Icon(
              imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
              contentDescription = "Favorite",
              tint = if (isFavorite) CrimsonPrimary else Color.White,
              modifier = Modifier.size(16.dp)
            )
          }
        }

        // Bottom Rating & Watchlist row
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter)
            .padding(horizontal = 6.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Star,
              contentDescription = "Rating",
              tint = AmberAccent,
              modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = "${movie.rating}",
              color = Color.White,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold
            )
          }

          IconButton(
            onClick = { onToggleWatchlist(movie) },
            modifier = Modifier.size(24.dp)
          ) {
            Icon(
              imageVector = if (isInWatchlist) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = "Watchlist",
              tint = if (isInWatchlist) AmberAccent else Color.White.copy(alpha = 0.8f),
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    Text(
      text = movie.title,
      color = MaterialTheme.colorScheme.onBackground,
      fontSize = 13.sp,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )

    Text(
      text = "${movie.year} • ${movie.genres.firstOrNull()?.title ?: ""}",
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      fontSize = 11.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}
