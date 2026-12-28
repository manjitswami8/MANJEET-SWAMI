package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val EduSphereLightColors = lightColorScheme(
    primary = RoyalNavy,
    onPrimary = Color.White,
    primaryContainer = SkyMist,
    onPrimaryContainer = RoyalNavyDark,
    secondary = ScholarTeal,
    onSecondary = Color.White,
    secondaryContainer = TealTint,
    onSecondaryContainer = TealDeep,
    tertiary = SaffronAmber,
    onTertiary = Color.White,
    tertiaryContainer = SaffronSoft,
    onTertiaryContainer = SaffronDeep,
    background = WarmCanvasLight,
    onBackground = InkPrimaryLight,
    surface = CardSurfaceLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = SurfaceMutedLight,
    onSurfaceVariant = InkSecondaryLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFCFBF8),
    surfaceContainer = SurfaceMutedLight,
    surfaceContainerHigh = SurfaceHighLight,
    surfaceContainerHighest = Color(0xFFDDDAD0),
    outline = BorderLight,
    outlineVariant = Color(0xFFE7E5DC),
    error = ErrorCoral,
    onError = Color.White,
    errorContainer = ErrorSoft,
    onErrorContainer = Color(0xFF7F1D1D),
)

private val EduSphereDarkColors = darkColorScheme(
    primary = Color(0xFF93C5FD),
    onPrimary = RoyalNavyDark,
    primaryContainer = RoyalNavyLight,
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = ScholarTealBright,
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = TealDeep,
    onSecondaryContainer = Color(0xFF99F6E4),
    tertiary = SaffronGold,
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF5C2D0C),
    onTertiaryContainer = SaffronSoft,
    background = MidnightCanvasDark,
    onBackground = InkPrimaryDark,
    surface = CardSurfaceDark,
    onSurface = InkPrimaryDark,
    surfaceVariant = SurfaceMutedDark,
    onSurfaceVariant = InkSecondaryDark,
    surfaceContainerLowest = Color(0xFF080F1A),
    surfaceContainerLow = Color(0xFF0E1727),
    surfaceContainer = SurfaceMutedDark,
    surfaceContainerHigh = SurfaceHighDark,
    surfaceContainerHighest = Color(0xFF2B4162),
    outline = BorderDark,
    outlineVariant = Color(0xFF1F2F46),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF7F1D1D),
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFEE2E2),
)

val EduSphereShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

enum class ThemePreference(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromStored(value: String?): ThemePreference =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

@Composable
fun EduSphereTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val colorScheme = if (darkTheme) EduSphereDarkColors else EduSphereLightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = EduSphereShapes,
        content = content
    )
}
