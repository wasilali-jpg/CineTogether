package com.example.data.model

data class DailyWatchTime(
  val dayLabel: String, // e.g. "Mon", "Tue"
  val minutes: Int
)

data class GenreWatchStat(
  val genreName: String,
  val percentage: Float, // 0f to 1f
  val colorHex: Long
)

data class AnalyticsDashboardData(
  val totalHoursWatched: Float = 42.5f,
  val moviesCompleted: Int = 19,
  val watchPartySessionsCount: Int = 11,
  val currentStreakDays: Int = 7,
  val savedOfflineStorageMb: Float = 3450f,
  val dailyWatch: List<DailyWatchTime> = listOf(
    DailyWatchTime("Mon", 65),
    DailyWatchTime("Tue", 110),
    DailyWatchTime("Wed", 45),
    DailyWatchTime("Thu", 90),
    DailyWatchTime("Fri", 145),
    DailyWatchTime("Sat", 210),
    DailyWatchTime("Sun", 180)
  ),
  val genreStats: List<GenreWatchStat> = listOf(
    GenreWatchStat("Sci-Fi", 0.32f, 0xFF00E5FF),
    GenreWatchStat("Bollywood", 0.24f, 0xFFFFB800),
    GenreWatchStat("Horror", 0.18f, 0xFFE50914),
    GenreWatchStat("Comedy", 0.14f, 0xFF00E676),
    GenreWatchStat("Cartoons", 0.12f, 0xFFBA68C8)
  ),
  val showGenreWidget: Boolean = true,
  val showStreakWidget: Boolean = true,
  val showStorageWidget: Boolean = true,
  val showActivityLogWidget: Boolean = true
)
