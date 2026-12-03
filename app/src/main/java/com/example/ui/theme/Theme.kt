package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import com.example.model.ArenaTheme

val LocalArenaPalette = staticCompositionLocalOf { paletteForTheme(ArenaTheme.RETRO_NEON) }

val CrossfireShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
  )

@Composable
fun CrossfireDuelTheme(
  arenaTheme: ArenaTheme = ArenaTheme.RETRO_NEON,
  content: @Composable () -> Unit,
) {
  val palette = paletteForTheme(arenaTheme)
  val colorScheme =
    darkColorScheme(
      primary = palette.p1Accent,
      onPrimary = palette.background,
      primaryContainer = palette.surfaceElevated,
      onPrimaryContainer = palette.p1Glow,
      secondary = palette.p2Accent,
      onSecondary = palette.background,
      secondaryContainer = palette.surfaceElevated,
      onSecondaryContainer = palette.p2Glow,
      tertiary = palette.starPuckFill,
      onTertiary = palette.background,
      background = palette.background,
      onBackground = palette.textPrimary,
      surface = palette.surface,
      onSurface = palette.textPrimary,
      surfaceVariant = palette.surfaceElevated,
      onSurfaceVariant = palette.textSecondary,
      outline = palette.surfaceBorder,
    )

  CompositionLocalProvider(LocalArenaPalette provides palette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = CrossfireTypography,
      shapes = CrossfireShapes,
      content = content,
    )
  }
}
