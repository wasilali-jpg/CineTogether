package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Movie
import com.example.data.repository.MovieRepository
import com.example.ui.components.MovieCard
import com.example.ui.strings.AppText
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CrimsonPrimary

@Composable
fun WatchlistScreen(
  watchlist: Set<String>,
  favorites: Set<String>,
  strings: AppText,
  onMovieClick: (Movie) -> Unit,
  onToggleWatchlist: (Movie) -> Unit,
  onToggleFavorite: (Movie) -> Unit,
  modifier: Modifier = Modifier
) {
  var selectedTab by remember { mutableStateOf("Watchlist") } // "Watchlist" or "Favorites"

  val targetIds = if (selectedTab == "Watchlist") watchlist else favorites
  val displayedMovies = MovieRepository.allMovies.filter { targetIds.contains(it.id) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(top = 16.dp)
      .testTag("watchlist_screen")
  ) {
    // Header & Tabs
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      FilterChip(
        selected = selectedTab == "Watchlist",
        onClick = { selectedTab = "Watchlist" },
        leadingIcon = {
          Icon(Icons.Default.BookmarkBorder, contentDescription = null, modifier = Modifier.size(16.dp))
        },
        label = { Text("My Watchlist (${watchlist.size})", fontWeight = FontWeight.Bold) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = CrimsonPrimary,
          selectedLabelColor = Color.White,
          selectedLeadingIconColor = Color.White
        )
      )

      FilterChip(
        selected = selectedTab == "Favorites",
        onClick = { selectedTab = "Favorites" },
        leadingIcon = {
          Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
        },
        label = { Text("Favorites (${favorites.size})", fontWeight = FontWeight.Bold) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = AmberAccent,
          selectedLabelColor = Color.Black,
          selectedLeadingIconColor = Color.Black
        )
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    if (displayedMovies.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(32.dp),
        contentAlignment = Alignment.Center
      ) {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(
              imageVector = if (selectedTab == "Watchlist") Icons.Default.BookmarkBorder else Icons.Default.Favorite,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = if (selectedTab == "Watchlist") "Your Watchlist is empty" else "No favorites added yet",
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = strings.emptyWatchlist,
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
          }
        }
      }
    } else {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = when {
          maxWidth > 840.dp -> 5
          maxWidth > 600.dp -> 3
          else -> 2
        }

        LazyVerticalGrid(
          columns = GridCells.Fixed(columns),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.fillMaxSize()
        ) {
          items(displayedMovies) { movie ->
            MovieCard(
              movie = movie,
              isFavorite = favorites.contains(movie.id),
              isInWatchlist = watchlist.contains(movie.id),
              onMovieClick = onMovieClick,
              onToggleWatchlist = onToggleWatchlist,
              onToggleFavorite = onToggleFavorite,
              cardWidth = 180
            )
          }
        }
      }
    }
  }
}
