package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
  primary = UgandaGreenPrimary,
  onPrimary = Color.White,
  primaryContainer = UgandaGreenContainer,
  onPrimaryContainer = UgandaGreenOnContainer,
  secondary = UgandaGold,
  onSecondary = Color(0xFF1F1200),
  secondaryContainer = UgandaGoldContainer,
  onSecondaryContainer = UgandaGoldOnContainer,
  tertiary = AcademicNavy,
  onTertiary = Color.White,
  tertiaryContainer = AcademicNavyLight,
  onTertiaryContainer = Color(0xFF172554),
  error = UgandaCrimson,
  onError = Color.White,
  errorContainer = UgandaCrimsonLight,
  onErrorContainer = UgandaCrimsonDark,
  background = SurfaceLight,
  onBackground = TextPrimaryLight,
  surface = CardSurfaceLight,
  onSurface = TextPrimaryLight,
  surfaceVariant = SurfaceVariantLight,
  onSurfaceVariant = TextSecondaryLight,
  outline = BorderLight,
  outlineVariant = BorderSubtleLight
)

private val DarkColorScheme = darkColorScheme(
  primary = UgandaGreenPrimaryDark,
  onPrimary = Color(0xFF042F1E),
  primaryContainer = UgandaGreenContainerDark,
  onPrimaryContainer = Color(0xFFA7F3D0),
  secondary = UgandaGoldLight,
  onSecondary = Color(0xFF451A03),
  secondaryContainer = Color(0xFF78350F),
  onSecondaryContainer = Color(0xFFFEF3C7),
  tertiary = Color(0xFF93C5FD),
  onTertiary = Color(0xFF172554),
  tertiaryContainer = Color(0xFF1E3A8A),
  onTertiaryContainer = Color(0xFFDBEAFE),
  error = Color(0xFFFCA5A5),
  onError = Color(0xFF7F1D1D),
  errorContainer = Color(0xFF991B1B),
  onErrorContainer = Color(0xFFFEE2E2),
  background = SurfaceDark,
  onBackground = TextPrimaryDark,
  surface = CardSurfaceDark,
  onSurface = TextPrimaryDark,
  surfaceVariant = SurfaceVariantDark,
  onSurfaceVariant = TextSecondaryDark,
  outline = BorderDark,
  outlineVariant = Color(0xFF182821)
)

@Composable
fun EduTrackTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Keep scholastic branding consistent
  content: @Composable () -> Unit,
) {
  val colorScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val context = LocalContext.current
      if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    darkTheme -> DarkColorScheme
    else -> LightColorScheme
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
