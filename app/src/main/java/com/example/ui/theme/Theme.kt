package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppThemeMode {
  CINEMA_DARK,
  OLED_BLACK,
  LIGHT
}

private val CinemaDarkColorScheme = darkColorScheme(
  primary = CrimsonPrimary,
  onPrimary = TextWhitePrimary,
  primaryContainer = CrimsonVariant,
  onPrimaryContainer = TextWhitePrimary,
  secondary = AmberAccent,
  onSecondary = Color.Black,
  tertiary = NeonCyan,
  onTertiary = Color.Black,
  background = DeepCinemaBg,
  onBackground = TextWhitePrimary,
  surface = DeepSurface,
  onSurface = TextWhitePrimary,
  surfaceVariant = DeepSurfaceCard,
  onSurfaceVariant = TextMuted,
  outline = BorderSubtle
)

private val OledBlackColorScheme = darkColorScheme(
  primary = CrimsonPrimary,
  onPrimary = TextWhitePrimary,
  primaryContainer = CrimsonVariant,
  onPrimaryContainer = TextWhitePrimary,
  secondary = AmberAccent,
  onSecondary = Color.Black,
  tertiary = NeonCyan,
  onTertiary = Color.Black,
  background = PureBlackBg,
  onBackground = TextWhitePrimary,
  surface = PureBlackSurface,
  onSurface = TextWhitePrimary,
  surfaceVariant = PureBlackCard,
  onSurfaceVariant = TextMuted,
  outline = PureBlackBorder
)

private val LightColorScheme = lightColorScheme(
  primary = CrimsonPrimary,
  onPrimary = TextWhitePrimary,
  primaryContainer = Color(0xFFFFD9DC),
  onPrimaryContainer = CrimsonPrimary,
  secondary = AmberAccent,
  onSecondary = Color.Black,
  tertiary = Color(0xFF00838F),
  onTertiary = Color.White,
  background = LightBg,
  onBackground = TextDarkPrimary,
  surface = LightSurface,
  onSurface = TextDarkPrimary,
  surfaceVariant = LightCard,
  onSurfaceVariant = TextDarkMuted,
  outline = LightBorder
)

@Composable
fun CineTogetherTheme(
  themeMode: AppThemeMode = AppThemeMode.CINEMA_DARK,
  content: @Composable () -> Unit
) {
  val colorScheme = when (themeMode) {
    AppThemeMode.CINEMA_DARK -> CinemaDarkColorScheme
    AppThemeMode.OLED_BLACK -> OledBlackColorScheme
    AppThemeMode.LIGHT -> LightColorScheme
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
