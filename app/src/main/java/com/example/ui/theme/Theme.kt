package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SeniorDarkColorScheme =
  darkColorScheme(
    primary = SapphirePrimary,
    onPrimary = SapphireOnPrimary,
    primaryContainer = SapphireContainer,
    onPrimaryContainer = SapphireOnContainer,
    secondary = EmeraldVerified,
    onSecondary = DeepNavyBackground,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = EmeraldOnContainer,
    tertiary = AmberWarm,
    onTertiary = DeepNavyBackground,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberOnContainer,
    error = RoseError,
    errorContainer = RoseContainer,
    onErrorContainer = RoseOnContainer,
    background = DeepNavyBackground,
    onBackground = TextOffWhite,
    surface = DeepNavySurface,
    onSurface = TextOffWhite,
    surfaceVariant = DeepNavySurfaceVariant,
    onSurfaceVariant = TextMutedLight,
    outline = DeepNavyOutline,
  )

private val SeniorDaylightColorScheme =
  lightColorScheme(
    primary = DaylightPrimary,
    onPrimary = DaylightOnPrimary,
    primaryContainer = DaylightPrimaryContainer,
    onPrimaryContainer = DaylightOnPrimaryContainer,
    secondary = DaylightSecondary,
    onSecondary = DaylightOnPrimary,
    secondaryContainer = DaylightSecondaryContainer,
    onSecondaryContainer = DaylightOnSecondaryContainer,
    tertiary = DaylightTertiary,
    onTertiary = DaylightOnPrimary,
    tertiaryContainer = DaylightTertiaryContainer,
    onTertiaryContainer = DaylightOnTertiaryContainer,
    error = RoseError,
    errorContainer = RoseOnContainer,
    onErrorContainer = RoseContainer,
    background = DaylightBackground,
    onBackground = DaylightTextPrimary,
    surface = DaylightSurface,
    onSurface = DaylightTextPrimary,
    surfaceVariant = DaylightSurfaceVariant,
    onSurfaceVariant = DaylightTextSecondary,
    outline = DaylightOutline,
  )

private val SeniorShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun SeniorBiometricTheme(
  highContrastLight: Boolean = false,
  textScaleMultiplier: Float = 1.08f,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (highContrastLight) SeniorDaylightColorScheme else SeniorDarkColorScheme
  val typography = createSeniorTypography(textScaleMultiplier)

  MaterialTheme(
    colorScheme = colorScheme,
    typography = typography,
    shapes = SeniorShapes,
    content = content,
  )
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  SeniorBiometricTheme(
    highContrastLight = !darkTheme,
    textScaleMultiplier = 1.0f,
    content = content,
  )
}
