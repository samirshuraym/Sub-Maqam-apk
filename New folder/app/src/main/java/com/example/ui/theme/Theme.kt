package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = GoldSecondary,
    onSecondary = OnGoldSecondary,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = OliveTertiary,
    onTertiary = OnOliveTertiary,
    tertiaryContainer = OliveContainer,
    onTertiaryContainer = OnOliveContainer,
    background = ParchmentBackground,
    onBackground = OnParchment,
    surface = ParchmentSurface,
    onSurface = OnParchment,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = OnParchmentVariant,
    surfaceContainerLowest = ParchmentSurfaceContainerLowest,
    surfaceContainerLow = ParchmentSurfaceContainerLow,
    surfaceContainer = ParchmentSurfaceContainer,
    surfaceContainerHigh = ParchmentSurfaceContainerHigh,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutlineVariant,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = MintPrimaryDark,
    onPrimary = OnMintPrimaryDark,
    primaryContainer = MintContainerDark,
    onPrimaryContainer = OnMintContainerDark,
    secondary = ChampagneSecondaryDark,
    onSecondary = OnChampagneSecondaryDark,
    secondaryContainer = ChampagneContainerDark,
    onSecondaryContainer = OnChampagneContainerDark,
    tertiary = SageTertiaryDark,
    onTertiary = OnSageTertiaryDark,
    tertiaryContainer = SageContainerDark,
    onTertiaryContainer = OnSageContainerDark,
    background = ObsidianBackgroundDark,
    onBackground = OnObsidianDark,
    surface = ObsidianSurfaceDark,
    onSurface = OnObsidianDark,
    surfaceVariant = ObsidianSurfaceVariantDark,
    onSurfaceVariant = OnObsidianVariantDark,
    surfaceContainerLowest = ObsidianContainerLowestDark,
    surfaceContainerLow = ObsidianContainerLowDark,
    surfaceContainer = ObsidianContainerDark,
    surfaceContainerHigh = ObsidianContainerHighDark,
    outline = ObsidianOutlineDark,
    outlineVariant = ObsidianOutlineVariantDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
  )

val MaqamatShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun MaqamatTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = MaqamatTypography,
      shapes = MaqamatShapes,
      content = content,
    )
  }
}
