package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemeMode(val key: String, val label: String, val emoji: String) {
    LIGHT("light", "Sáng", "☀️"),
    WARM("warm", "Ấm dịu", "🌅"),
    DARK("dark", "Tối", "🌙");

    companion object {
        fun fromKey(key: String?, legacyDark: Boolean): AppThemeMode =
            entries.firstOrNull { it.key == key }
                ?: if (legacyDark) DARK else LIGHT
    }
}

private val KidsLightColorScheme = lightColorScheme(
    primary = SkyPrimary,
    onPrimary = CardWhite,
    primaryContainer = SkyContainer,
    onPrimaryContainer = SkyPrimaryDark,
    secondary = CoralAccent,
    onSecondary = CardWhite,
    secondaryContainer = CoralSoft,
    onSecondaryContainer = InkDark,
    tertiary = MintSuccess,
    onTertiary = CardWhite,
    tertiaryContainer = MintSoft,
    onTertiaryContainer = MintDark,
    background = CreamBackground,
    onBackground = InkDark,
    surface = CardWhite,
    onSurface = InkDark,
    surfaceVariant = CardCream,
    onSurfaceVariant = InkMedium,
    outline = BorderSoft,
    error = ErrorRed,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorRed,
)

// Warm amber evening theme to reduce blue light before bedtime
private val KidsWarmColorScheme = lightColorScheme(
    primary = Color(0xFFD97706),
    onPrimary = Color(0xFFFFFBF2),
    primaryContainer = Color(0xFFFDE6B8),
    onPrimaryContainer = Color(0xFF5C3304),
    secondary = Color(0xFFD9653B),
    onSecondary = Color(0xFFFFFBF2),
    secondaryContainer = Color(0xFFFCE0CE),
    onSecondaryContainer = Color(0xFF56230F),
    tertiary = Color(0xFF2E9A68),
    onTertiary = Color(0xFFFFFBF2),
    tertiaryContainer = Color(0xFFD6F0DD),
    onTertiaryContainer = Color(0xFF144B31),
    background = Color(0xFFF7E9CC),
    onBackground = Color(0xFF3A2918),
    surface = Color(0xFFFFF4DD),
    onSurface = Color(0xFF3A2918),
    surfaceVariant = Color(0xFFF3E2C0),
    onSurfaceVariant = Color(0xFF6B5135),
    outline = Color(0xFFDDC8A0),
    error = Color(0xFFD63B36),
    errorContainer = Color(0xFFFAD7CE),
    onErrorContainer = Color(0xFF681412),
)

private val KidsDarkColorScheme = darkColorScheme(
    primary = Color(0xFF64B5F6),
    onPrimary = Color(0xFF0A223A),
    primaryContainer = Color(0xFF1A3A5A),
    onPrimaryContainer = Color(0xFFD6EAFF),
    secondary = Color(0xFFFF8A65),
    onSecondary = Color(0xFF33150A),
    secondaryContainer = Color(0xFF4B271B),
    onSecondaryContainer = Color(0xFFFFDFD3),
    tertiary = Color(0xFF4AD996),
    onTertiary = Color(0xFF062E1B),
    tertiaryContainer = Color(0xFF174530),
    onTertiaryContainer = Color(0xFFC9FBE2),
    background = Color(0xFF101926),
    onBackground = Color(0xFFF0F4FA),
    surface = Color(0xFF182436),
    onSurface = Color(0xFFF0F4FA),
    surfaceVariant = Color(0xFF213047),
    onSurfaceVariant = Color(0xFFB5C3D6),
    outline = Color(0xFF324663),
    error = Color(0xFFFF6B6B),
    errorContainer = Color(0xFF4A1F23),
    onErrorContainer = Color(0xFFFFD8DB),
)

private val KidsShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

val LocalIsDarkTheme = staticCompositionLocalOf { false }
val LocalThemeMode = staticCompositionLocalOf { AppThemeMode.LIGHT }

@Composable
fun Toan1SieuThiTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit,
) {
    val scheme = when (themeMode) {
        AppThemeMode.LIGHT -> KidsLightColorScheme
        AppThemeMode.WARM -> KidsWarmColorScheme
        AppThemeMode.DARK -> KidsDarkColorScheme
    }
    CompositionLocalProvider(
        LocalIsDarkTheme provides (themeMode == AppThemeMode.DARK),
        LocalThemeMode provides themeMode,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AppTypography,
            shapes = KidsShapes,
            content = content,
        )
    }
}
