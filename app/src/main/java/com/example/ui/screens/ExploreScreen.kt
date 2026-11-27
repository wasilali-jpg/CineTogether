package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Industry
import com.example.data.model.Movie
import com.example.data.model.MovieGenre
import com.example.data.repository.MovieRepository
import com.example.ui.components.FilterChipRow
import com.example.ui.components.MovieCard
import com.example.ui.strings.AppText
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CrimsonPrimary

@Composable
fun ExploreScreen(
  strings: AppText,
  watchlist: Set<String>,
  favorites: Set<String>,
  onMovieClick: (Movie) -> Unit,
  onToggleWatchlist: (Movie) -> Unit,
  onToggleFavorite: (Movie) -> Unit,
  modifier: Modifier = Modifier
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedIndustryLabel by remember { mutableStateOf("All") }
  var selectedGenreLabel by remember { mutableStateOf("All") }
  var hindiUrduOnly by remember { mutableStateOf(false) }
  var minRating by remember { mutableFloatStateOf(0f) }
  var showAdvancedFilters by remember { mutableStateOf(false) }

  val industryOptions = listOf("All", "Hollywood", "Bollywood", "Cartoons & Anime")
  val genreOptions = listOf("All", "Sci-Fi", "Horror", "Comedy", "Action", "Drama", "Animation")

  val selectedIndustry: Industry? = when (selectedIndustryLabel) {
    "Hollywood" -> Industry.HOLLYWOOD
    "Bollywood" -> Industry.BOLLYWOOD
    "Cartoons & Anime" -> Industry.ANIMATION
    else -> null
  }

  val selectedGenre: MovieGenre? = when (selectedGenreLabel) {
    "Sci-Fi" -> MovieGenre.SCI_FI
    "Horror" -> MovieGenre.HORROR
    "Comedy" -> MovieGenre.COMEDY
    "Action" -> MovieGenre.ACTION
    "Drama" -> MovieGenre.DRAMA
    "Animation" -> MovieGenre.ANIMATION
    else -> null
  }

  val filteredMovies = remember(searchQuery, selectedIndustry, selectedGenre, hindiUrduOnly, minRating) {
    MovieRepository.filterMovies(
      query = searchQuery,
      selectedIndustry = selectedIndustry,
      selectedGenre = selectedGenre,
      hindiUrduOnly = hindiUrduOnly,
      minRating = minRating
    )
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(top = 10.dp)
      .testTag("explore_screen")
  ) {
    // Search Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text(strings.searchPlaceholder, fontSize = 13.sp) },
        leadingIcon = {
          Icon(Icons.Default.Search, contentDescription = "Search", tint = CrimsonPrimary)
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Default.Clear, contentDescription = "Clear")
            }
          }
        },
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
          unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
          focusedBorderColor = CrimsonPrimary
        ),
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        modifier = Modifier
          .weight(1f)
          .height(52.dp)
          .testTag("search_input")
      )

      Spacer(modifier = Modifier.width(8.dp))

      // Advanced Filter Toggle Button
      IconButton(
        onClick = { showAdvancedFilters = !showAdvancedFilters },
        modifier = Modifier
          .size(52.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(
            if (showAdvancedFilters || hindiUrduOnly || minRating > 0f) CrimsonPrimary else MaterialTheme.colorScheme.surfaceVariant
          )
      ) {
        Icon(
          imageVector = Icons.Default.FilterList,
          contentDescription = "Filters",
          tint = if (showAdvancedFilters || hindiUrduOnly || minRating > 0f) Color.White else MaterialTheme.colorScheme.onSurface
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Industry Filter Chips
    FilterChipRow(
      items = industryOptions,
      selectedItem = selectedIndustryLabel,
      onItemSelected = { selectedIndustryLabel = it }
    )

    // Genre Filter Chips
    FilterChipRow(
      items = genreOptions,
      selectedItem = selectedGenreLabel,
      onItemSelected = { selectedGenreLabel = it }
    )

    // Optional Collapsible Filter Panel
    if (showAdvancedFilters) {
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 6.dp)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          // Dubbing Switch
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "Hindi / Urdu Dubbed Only",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "Show titles with localized audio tracks",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Switch(
              checked = hindiUrduOnly,
              onCheckedChange = { hindiUrduOnly = it },
              colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CrimsonPrimary
              )
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Min Rating Filter
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text("Rating:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            listOf(0f to "All", 8.0f to "8.0+ ⭐", 8.5f to "8.5+ ⭐").forEach { (ratingVal, label) ->
              FilterChip(
                selected = minRating == ratingVal,
                onClick = { minRating = ratingVal },
                label = { Text(label, fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = AmberAccent,
                  selectedLabelColor = Color.Black
                )
              )
            }
          }
        }
      }
    }

    // Results Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "${filteredMovies.size} titles found",
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold
      )

      if (searchQuery.isNotBlank() || selectedIndustryLabel != "All" || selectedGenreLabel != "All" || hindiUrduOnly || minRating > 0f) {
        Text(
          text = "Reset All",
          fontSize = 12.sp,
          color = CrimsonPrimary,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.clickable {
            searchQuery = ""
            selectedIndustryLabel = "All"
            selectedGenreLabel = "All"
            hindiUrduOnly = false
            minRating = 0f
          }
        )
      }
    }

    // Adaptive Movies Grid (Mobile: 2 cols, Tablet: 4-5 cols)
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val columns = when {
        maxWidth > 840.dp -> 5
        maxWidth > 600.dp -> 3
        else -> 2
      }

      if (filteredMovies.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Default.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "No matching movies found",
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Try adjusting your search or clearing filters.",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      } else {
        LazyVerticalGrid(
          columns = GridCells.Fixed(columns),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 90.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.fillMaxSize()
        ) {
          items(filteredMovies) { movie ->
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
