package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalPlannerStrings
import com.example.ui.i18n.LocalStudioStrings
import com.example.ui.i18n.PlannerStrings
import com.example.ui.i18n.StudioStrings
import com.example.ui.i18n.plannerStringsForLanguage
import com.example.ui.i18n.stringsForLanguage

private val DarkColorScheme = darkColorScheme(
    primary = BrandIndigoBright,
    onPrimary = Color(0xFF0A0D20),
    primaryContainer = Color(0xFF23295E),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = BrandBlueBright,
    onSecondary = Color(0xFF071A38),
    secondaryContainer = Color(0xFF172C54),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = BrandCyanBright,
    onTertiary = Color(0xFF04262F),
    tertiaryContainer = Color(0xFF0E3A47),
    onTertiaryContainer = Color(0xFFCFFAFE),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkCardBorder,
    outlineVariant = DarkCardBorderSubtle,
    error = Color(0xFFF87171),
    onError = Color(0xFF3F0D12)
)

private val LightColorScheme = lightColorScheme(
    primary = BrandIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = BrandBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = Color(0xFF0891B2),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCFFAFE),
    onTertiaryContainer = Color(0xFF164E63),
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightCardBorder,
    outlineVariant = LightCardBorderSubtle,
    error = ErrorRoseDark,
    onError = Color.White
)

private val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(StudioRadius.xs),
    small = RoundedCornerShape(StudioRadius.sm),
    medium = RoundedCornerShape(StudioRadius.md),
    large = RoundedCornerShape(StudioRadius.lg),
    extraLarge = RoundedCornerShape(StudioRadius.xl)
)

object StudioTheme {
    val colors: StudioSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalStudioColors.current

    val strings: StudioStrings
        @Composable
        @ReadOnlyComposable
        get() = LocalStudioStrings.current

    val plannerStrings: PlannerStrings
        @Composable
        @ReadOnlyComposable
        get() = LocalPlannerStrings.current
}

@Composable
fun CreatorStudioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    language: AppLanguage = AppLanguage.DEFAULT,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val studioColors = if (darkTheme) DarkStudioColors else LightStudioColors
    val studioStrings = stringsForLanguage(language)
    val plannerStrings = plannerStringsForLanguage(language)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalStudioColors provides studioColors,
        LocalStudioStrings provides studioStrings,
        LocalPlannerStrings provides plannerStrings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = StudioShapes,
            content = content
        )
    }
}

@Composable
fun CreatorNotesStudioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    language: AppLanguage = AppLanguage.DEFAULT,
    content: @Composable () -> Unit
) = CreatorStudioTheme(
    darkTheme = darkTheme,
    dynamicColor = dynamicColor,
    language = language,
    content = content
)
