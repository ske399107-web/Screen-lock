package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NocturnalDarkColorScheme =
  darkColorScheme(
    primary = MoonlitIndigo,
    onPrimary = DeepIndigoText,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = OnIndigoContainer,
    secondary = WarmSleepAmber,
    onSecondary = DeepAmberText,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = OnAmberContainer,
    tertiary = ZeroDrainEmerald,
    onTertiary = DeepEmeraldText,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = MidnightBackground,
    onBackground = SlateTextPrimary,
    surface = MidnightSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = SlateTextSecondary,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = MidnightSurfaceVariant,
    surfaceContainerHigh = MidnightSurfaceHigh,
    outline = MidnightOutline,
    outlineVariant = MidnightOutline.copy(alpha = 0.5f),
    error = NocturnalError,
    errorContainer = NocturnalErrorContainer,
    onErrorContainer = OnNocturnalErrorContainer,
  )

private val TwilightLightColorScheme =
  lightColorScheme(
    primary = TwilightIndigo,
    onPrimary = TwilightSurface,
    primaryContainer = OnIndigoContainer,
    onPrimaryContainer = DeepIndigoText,
    secondary = WarmSleepAmber,
    onSecondary = DeepAmberText,
    tertiary = ZeroDrainEmerald,
    onTertiary = DeepEmeraldText,
    background = TwilightBackground,
    onBackground = TwilightTextPrimary,
    surface = TwilightSurface,
    onSurface = TwilightTextPrimary,
    surfaceVariant = TwilightSurfaceVariant,
    onSurfaceVariant = TwilightTextSecondary,
    outline = TwilightOutline,
  )

val SleepLockShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun SleepLockTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) NocturnalDarkColorScheme else TwilightLightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = SleepLockShapes,
    content = content,
  )
}
