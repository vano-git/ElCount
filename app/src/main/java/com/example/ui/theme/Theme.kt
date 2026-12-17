package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val EmtiazDarkColorScheme =
  darkColorScheme(
    primary = TeamOneAccent,
    onPrimary = ObsidianBackground,
    primaryContainer = TeamOneSoft,
    onPrimaryContainer = TeamOneAccent,
    secondary = TeamTwoAccent,
    onSecondary = ObsidianBackground,
    secondaryContainer = TeamTwoSoft,
    onSecondaryContainer = TeamTwoAccent,
    tertiary = VictoryGold,
    onTertiary = ObsidianBackground,
    tertiaryContainer = VictoryGoldSoft,
    onTertiaryContainer = VictoryGold,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorder,
    error = ErrorRose,
    onError = ObsidianBackground,
    errorContainer = ErrorRoseSoft,
    onErrorContainer = ErrorRose,
  )

private val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
  )

@Composable
fun EmtiazShomarTheme(content: @Composable () -> Unit) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    MaterialTheme(
      colorScheme = EmtiazDarkColorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
