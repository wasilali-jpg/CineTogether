package com.example.data.model

enum class Industry(val title: String) {
  HOLLYWOOD("Hollywood"),
  BOLLYWOOD("Bollywood"),
  ANIMATION("Cartoons & Anime"),
  WORLD("World Cinema")
}

enum class MovieGenre(val title: String) {
  SCI_FI("Sci-Fi"),
  HORROR("Horror"),
  COMEDY("Comedy"),
  ACTION("Action"),
  DRAMA("Drama"),
  ROMANCE("Romance"),
  THRILLER("Thriller"),
  ANIMATION("Animation"),
  ADVENTURE("Adventure")
}

data class AudioTrack(
  val id: String,
  val name: String,
  val languageCode: String,
  val isDefault: Boolean = false
)

data class SubtitleTrack(
  val id: String,
  val name: String,
  val languageCode: String
)

data class CaptionCue(
  val startMs: Long,
  val endMs: Long,
  val text: String
)

data class Movie(
  val id: String,
  val title: String,
  val originalTitle: String? = null,
  val industry: Industry,
  val genres: List<MovieGenre>,
  val year: Int,
  val durationMinutes: Int,
  val rating: Float, // e.g. 8.8
  val ageRating: String, // e.g. PG-13, R, U/A
  val synopsis: String,
  val posterUrl: String,
  val backdropUrl: String,
  val videoStreamUrl: String,
  val audioTracks: List<AudioTrack>,
  val subtitleTracks: List<SubtitleTrack>,
  val captionCues: Map<String, List<CaptionCue>> = emptyMap(),
  val cast: List<String>,
  val director: String,
  val isFeatured: Boolean = false,
  val isTrending: Boolean = false,
  val isNewRelease: Boolean = false,
  val isDubbedHindiUrdu: Boolean = false
)
