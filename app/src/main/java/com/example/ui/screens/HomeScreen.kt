package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Industry
import com.example.data.model.Movie
import com.example.data.model.MovieGenre
import com.example.ui.components.HeroBanner
import com.example.ui.components.MovieCard
import com.example.ui.strings.AppText
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.NeonCyan

@Composable
fun HomeScreen(
  movies: List<Movie>,
  strings: AppText,
  watchlist: Set<String>,
  favorites: Set<String>,
  watchHistory: Map<String, Float>,
  onMovieClick: (Movie) -> Unit,
  onPlayClick: (Movie) -> Unit,
  onWatchPartyClick: (Movie) -> Unit,
  onToggleWatchlist: (Movie) -> Unit,
  onToggleFavorite: (Movie) -> Unit,
  onDownloadClick: (Movie) -> Unit,
  onNavigateToPartyTab: () -> Unit,
  modifier: Modifier = Modifier
) {
  val featuredMovie = movies.firstOrNull { it.isFeatured } ?: movies.first()
  val hollywoodMovies = movies.filter { it.industry == Industry.HOLLYWOOD }
  val bollywoodMovies = movies.filter { it.industry == Industry.BOLLYWOOD }
  val cartoonMovies = movies.filter { it.industry == Industry.ANIMATION }
  val sciFiHorrorMovies = movies.filter { it.genres.contains(MovieGenre.SCI_FI) || it.genres.contains(MovieGenre.HORROR) }
  val continueWatchingMovies = movies.filter { watchHistory.containsKey(it.id) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("home_screen"),
    contentPadding = PaddingValues(bottom = 90.dp)
  ) {
    // 1. Featured Hero Banner
    item {
      HeroBanner(
        movie = featuredMovie,
        strings = strings,
        isInWatchlist = watchlist.contains(featuredMovie.id),
        onPlayClick = onPlayClick,
        onWatchPartyClick = onWatchPartyClick,
        onToggleWatchlist = onToggleWatchlist,
        onDownloadClick = onDownloadClick
      )
    }

    // 2. Watch Party Callout Banner
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp)
          .border(
            width = 1.dp,
            brush = Brush.horizontalGradient(listOf(NeonCyan, AmberAccent)),
            shape = RoundedCornerShape(16.dp)
          )
          .clickable { onNavigateToPartyTab() }
          .testTag("home_watch_party_banner")
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(46.dp)
                .background(
                  Brush.linearGradient(listOf(NeonCyan, CrimsonPrimary)),
                  RoundedCornerShape(12.dp)
                ),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Groups,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
              )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = "Watch Together Anywhere",
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(NeonCyan.copy(alpha = 0.2f))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                  Text("SYNC", color = NeonCyan, fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
              }
              Text(
                text = "Watch simultaneously on 1 synced screen with code or URL",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 14.sp
              )
            }
          }

          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(NeonCyan)
              .padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Text(
              text = "HOST",
              color = Color.Black,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp
            )
          }
        }
      }
    }

    // 3. Continue Watching Section (if any history)
    if (continueWatchingMovies.isNotEmpty()) {
      item {
        SectionHeader(title = "Continue Watching", icon = Icons.Default.PlayCircleOutline)
      }
      item {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(continueWatchingMovies) { movie ->
            val progress = watchHistory[movie.id] ?: 0.5f
            Column(
              modifier = Modifier
                .width(150.dp)
                .clickable { onPlayClick(movie) }
            ) {
              MovieCard(
                movie = movie,
                isFavorite = favorites.contains(movie.id),
                isInWatchlist = watchlist.contains(movie.id),
                onMovieClick = onMovieClick,
                onToggleWatchlist = onToggleWatchlist,
                onToggleFavorite = onToggleFavorite,
                cardWidth = 150
              )
              Spacer(modifier = Modifier.height(4.dp))
              // Progress Bar
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(3.dp)
                  .background(Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(2.dp))
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(3.dp)
                    .background(CrimsonPrimary, RoundedCornerShape(2.dp))
                )
              }
            }
          }
        }
      }
    }

    // 4. Bollywood Blockbusters & Dubbed
    item {
      SectionHeader(
        title = "Bollywood Hits (Hindi & Urdu)",
        badge = "DUBBED",
        icon = Icons.Default.Translate
      )
    }
    item {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        items(bollywoodMovies) { movie ->
          MovieCard(
            movie = movie,
            isFavorite = favorites.contains(movie.id),
            isInWatchlist = watchlist.contains(movie.id),
            onMovieClick = onMovieClick,
            onToggleWatchlist = onToggleWatchlist,
            onToggleFavorite = onToggleFavorite
          )
        }
      }
    }

    // 5. Hollywood Blockbusters (4K UHD)
    item {
      SectionHeader(
        title = "Hollywood Blockbusters",
        badge = "4K UHD",
        icon = Icons.Default.Movie
      )
    }
    item {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        items(hollywoodMovies) { movie ->
          MovieCard(
            movie = movie,
            isFavorite = favorites.contains(movie.id),
            isInWatchlist = watchlist.contains(movie.id),
            onMovieClick = onMovieClick,
            onToggleWatchlist = onToggleWatchlist,
            onToggleFavorite = onToggleFavorite
          )
        }
      }
    }

    // 6. Sci-Fi & Horror Specials
    item {
      SectionHeader(
        title = "Sci-Fi & Horror Universe",
        badge = "HOT",
        icon = Icons.Default.LocalFireDepartment
      )
    }
    item {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        items(sciFiHorrorMovies) { movie ->
          MovieCard(
            movie = movie,
            isFavorite = favorites.contains(movie.id),
            isInWatchlist = watchlist.contains(movie.id),
            onMovieClick = onMovieClick,
            onToggleWatchlist = onToggleWatchlist,
            onToggleFavorite = onToggleFavorite
          )
        }
      }
    }

    // 7. Cartoons & Anime Family Time
    item {
      SectionHeader(
        title = "Cartoons & Animation (Kids & Family)",
        badge = "FAMILY",
        icon = Icons.Default.Star
      )
    }
    item {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        items(cartoonMovies) { movie ->
          MovieCard(
            movie = movie,
            isFavorite = favorites.contains(movie.id),
            isInWatchlist = watchlist.contains(movie.id),
            onMovieClick = onMovieClick,
            onToggleWatchlist = onToggleWatchlist,
            onToggleFavorite = onToggleFavorite
          )
        }
      }
    }
  }
}

@Composable
fun SectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  badge: String? = null,
  icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = CrimsonPrimary,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
      }
      Text(
        text = title,
        color = MaterialTheme.colorScheme.onBackground,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold
      )
    }

    if (badge != null) {
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(4.dp))
          .background(CrimsonPrimary.copy(alpha = 0.2f))
          .padding(horizontal = 6.dp, vertical = 2.dp)
      ) {
        Text(
          text = badge,
          color = CrimsonPrimary,
          fontSize = 9.sp,
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}
