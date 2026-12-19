package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GlassTokens(
  val isDark: Boolean,
  val canvasTop: Color,
  val canvasMid: Color,
  val canvasBottom: Color,
  val orbSky: Color,
  val orbAqua: Color,
  val orbPearl: Color,
  val orbWarm: Color,
  val glassFill: Color,
  val glassFillStrong: Color,
  val glassFillSubtle: Color,
  val glassBorder: Color,
  val glassBorderSoft: Color,
  val glassHighlight: Color,
  val accent: Color,
  val accentSoft: Color,
  val inkPrimary: Color,
  val inkSecondary: Color,
  val inkTertiary: Color,
  val successTeal: Color,
  val heartRose: Color,
)

private val LightGlassTokens = GlassTokens(
  isDark = false,
  canvasTop = CanvasTopLight,
  canvasMid = CanvasMidLight,
  canvasBottom = CanvasBottomLight,
  orbSky = OrbSkyLight,
  orbAqua = OrbAquaLight,
  orbPearl = OrbPearlLight,
  orbWarm = OrbWarmLight,
  glassFill = GlassFillLight,
  glassFillStrong = GlassFillStrongLight,
  glassFillSubtle = GlassFillSubtleLight,
  glassBorder = GlassBorderLight,
  glassBorderSoft = GlassBorderSoftLight,
  glassHighlight = GlassHighlightLight,
  accent = SkyPrimaryLight,
  accentSoft = SkySoftTintLight,
  inkPrimary = InkPrimaryLight,
  inkSecondary = InkSecondaryLight,
  inkTertiary = InkTertiaryLight,
  successTeal = SuccessTealLight,
  heartRose = HeartRoseLight,
)

private val DarkGlassTokens = GlassTokens(
  isDark = true,
  canvasTop = CanvasTopDark,
  canvasMid = CanvasMidDark,
  canvasBottom = CanvasBottomDark,
  orbSky = OrbSkyDark,
  orbAqua = OrbAquaDark,
  orbPearl = OrbPearlDark,
  orbWarm = OrbWarmDark,
  glassFill = GlassFillDark,
  glassFillStrong = GlassFillStrongDark,
  glassFillSubtle = GlassFillSubtleDark,
  glassBorder = GlassBorderDark,
  glassBorderSoft = GlassBorderSoftDark,
  glassHighlight = GlassHighlightDark,
  accent = SkyPrimaryDark,
  accentSoft = SkySoftTintDark,
  inkPrimary = InkPrimaryDark,
  inkSecondary = InkSecondaryDark,
  inkTertiary = InkTertiaryDark,
  successTeal = SuccessTealDark,
  heartRose = HeartRoseDark,
)

val LocalGlassTokens = staticCompositionLocalOf { LightGlassTokens }

object NoorGlass {
  val tokens: GlassTokens
    @Composable get() = LocalGlassTokens.current
}

private val LightColorScheme = lightColorScheme(
  primary = SkyPrimaryLight,
  onPrimary = Color.White,
  primaryContainer = SkySoftTintLight,
  onPrimaryContainer = InkPrimaryLight,
  secondary = SkySecondaryLight,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFEBF6FE),
  onSecondaryContainer = InkPrimaryLight,
  tertiary = SuccessTealLight,
  background = CanvasTopLight,
  onBackground = InkPrimaryLight,
  surface = Color(0xFFF6FAFD),
  onSurface = InkPrimaryLight,
  surfaceVariant = Color(0xFFE3EFF8),
  onSurfaceVariant = InkSecondaryLight,
  outline = Color(0xFFBED8EC),
  outlineVariant = Color(0xFFD9EAF6),
)

private val DarkColorScheme = darkColorScheme(
  primary = SkyPrimaryDark,
  onPrimary = Color(0xFF042235),
  primaryContainer = SkySoftTintDark,
  onPrimaryContainer = InkPrimaryDark,
  secondary = SkySecondaryDark,
  onSecondary = Color(0xFF042235),
  secondaryContainer = Color(0xFF122C42),
  onSecondaryContainer = InkPrimaryDark,
  tertiary = SuccessTealDark,
  background = CanvasTopDark,
  onBackground = InkPrimaryDark,
  surface = Color(0xFF0B1C2E),
  onSurface = InkPrimaryDark,
  surfaceVariant = Color(0xFF162D42),
  onSurfaceVariant = InkSecondaryDark,
  outline = Color(0xFF284B69),
  outlineVariant = Color(0xFF1C3850),
)

private val NoorShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(26.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun NoorGlassTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val glassTokens = if (darkTheme) DarkGlassTokens else LightGlassTokens

  CompositionLocalProvider(LocalGlassTokens provides glassTokens) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = NoorShapes,
      content = content,
    )
  }
}
