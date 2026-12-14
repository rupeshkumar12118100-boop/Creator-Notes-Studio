package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class StudioSemanticColors(
    val isDark: Boolean,
    val primary: Color,
    val secondary: Color,
    val violet: Color,
    val navy: Color,
    val cyan: Color,
    val background: Color,
    val surface: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val surfaceInput: Color,
    val border: Color,
    val borderSubtle: Color,
    val borderFocused: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val chartGrid: Color,
    val chartTrack: Color,
    val chartPalette: List<Color>,
    val gradientHeader: Brush,
    val gradientBorder: Brush,
    val gradientAccent: Brush
)

val DarkStudioColors = StudioSemanticColors(
    isDark = true,
    primary = BrandIndigoBright,
    secondary = BrandBlueBright,
    violet = BrandVioletSoft,
    navy = DarkSurface,
    cyan = BrandCyanBright,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceCard = DarkSurfaceVariant,
    surfaceElevated = DarkSurfaceElevated,
    surfaceInput = Color(0xFF10192B),
    border = DarkCardBorder,
    borderSubtle = DarkCardBorderSubtle,
    borderFocused = BrandIndigoBright,
    textPrimary = DarkOnBackground,
    textSecondary = DarkOnSurfaceVariant,
    textMuted = DarkTextMuted,
    success = Color(0xFF34D399),
    successContainer = Color(0xFF064E3B).copy(alpha = 0.45f),
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF78350F).copy(alpha = 0.45f),
    error = Color(0xFFF87171),
    errorContainer = Color(0xFF7F1D1D).copy(alpha = 0.45f),
    info = Color(0xFF38BDF8),
    infoContainer = Color(0xFF0C4A6E).copy(alpha = 0.45f),
    chartGrid = Color(0xFF23304A),
    chartTrack = Color(0xFF1E293B),
    chartPalette = ChartSeriesColors,
    gradientHeader = Brush.linearGradient(
        colors = listOf(
            Color(0xFF1B1F4B),
            Color(0xFF271D59),
            Color(0xFF12264D)
        )
    ),
    gradientBorder = Brush.linearGradient(
        colors = listOf(
            BrandIndigoBright.copy(alpha = 0.50f),
            BrandVioletSoft.copy(alpha = 0.35f),
            BrandCyanBright.copy(alpha = 0.40f)
        )
    ),
    gradientAccent = Brush.horizontalGradient(
        colors = listOf(BrandIndigo, BrandViolet, BrandBlue)
    )
)

val LightStudioColors = StudioSemanticColors(
    isDark = false,
    primary = BrandIndigo,
    secondary = BrandBlue,
    violet = BrandViolet,
    navy = Color(0xFF1E293B),
    cyan = Color(0xFF0891B2),
    background = LightBackground,
    surface = LightSurface,
    surfaceCard = LightSurface,
    surfaceElevated = LightSurfaceElevated,
    surfaceInput = Color(0xFFF8FAFE),
    border = LightCardBorder,
    borderSubtle = LightCardBorderSubtle,
    borderFocused = BrandIndigo,
    textPrimary = LightOnBackground,
    textSecondary = LightOnSurfaceVariant,
    textMuted = LightTextMuted,
    success = SuccessGreenDark,
    successContainer = Color(0xFFD1FAE5),
    warning = WarningAmberDark,
    warningContainer = Color(0xFFFEF3C7),
    error = ErrorRoseDark,
    errorContainer = Color(0xFFFEE2E2),
    info = InfoBlueDark,
    infoContainer = Color(0xFFE0F2FE),
    chartGrid = Color(0xFFE2E8F0),
    chartTrack = Color(0xFFE6ECF5),
    chartPalette = ChartSeriesColors,
    gradientHeader = Brush.linearGradient(
        colors = listOf(
            Color(0xFF312E81),
            Color(0xFF4C1D95),
            Color(0xFF1E40AF)
        )
    ),
    gradientBorder = Brush.linearGradient(
        colors = listOf(
            BrandIndigo.copy(alpha = 0.32f),
            BrandViolet.copy(alpha = 0.24f),
            BrandBlue.copy(alpha = 0.28f)
        )
    ),
    gradientAccent = Brush.horizontalGradient(
        colors = listOf(BrandIndigo, BrandViolet, BrandBlue)
    )
)

object StudioSpacing {
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp
}

object StudioRadius {
    val xs: Dp = 6.dp
    val sm: Dp = 10.dp
    val md: Dp = 14.dp
    val lg: Dp = 18.dp
    val xl: Dp = 22.dp
    val pill: Dp = 999.dp
}

object StudioBorders {
    val hairline: Dp = 1.dp
    val medium: Dp = 1.5.dp
    val accent: Dp = 2.dp
}

object StudioElevation {
    val none: Dp = 0.dp
    val subtle: Dp = 2.dp
    val card: Dp = 4.dp
    val modal: Dp = 10.dp
}

val LocalStudioColors = staticCompositionLocalOf { DarkStudioColors }
