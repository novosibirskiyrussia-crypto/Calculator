package dev.dart.calculator.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import dev.dart.calculator.data.Settings
import dev.dart.calculator.data.ThemeMode
import android.graphics.Color as AColor

@Composable
fun CalcTheme(settings: Settings, content: @Composable () -> Unit) {
    val dark = when (settings.themeMode) {
        ThemeMode.AUTO -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val ctx = LocalContext.current
    val scheme = when {
        settings.nothingTheme -> nothingColorScheme(dark)
        settings.dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        else -> seededScheme(Color(settings.accent), dark)
    }
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
            content()
        }
    }
}

/** Nothing Phone inspired monochrome color scheme */
fun nothingColorScheme(dark: Boolean): ColorScheme {
    return if (dark) darkColorScheme(
        primary = Color(0xFFE8E8E8),
        onPrimary = Color(0xFF1A1A1A),
        primaryContainer = Color(0xFF2D2D2D),
        onPrimaryContainer = Color(0xFFE8E8E8),
        secondary = Color(0xFFB0B0B0),
        onSecondary = Color(0xFF1A1A1A),
        secondaryContainer = Color(0xFF2A2A2A),
        onSecondaryContainer = Color(0xFFE0E0E0),
        tertiary = Color(0xFFD0D0D0),
        onTertiary = Color(0xFF1A1A1A),
        tertiaryContainer = Color(0xFF333333),
        onTertiaryContainer = Color(0xFFE8E8E8),
        background = Color(0xFF0A0A0A),
        onBackground = Color(0xFFF0F0F0),
        surface = Color(0xFF0A0A0A),
        onSurface = Color(0xFFF0F0F0),
        surfaceVariant = Color(0xFF1E1E1E),
        onSurfaceVariant = Color(0xFFB0B0B0),
        surfaceContainerLowest = Color(0xFF050505),
        surfaceContainerLow = Color(0xFF0F0F0F),
        surfaceContainer = Color(0xFF141414),
        surfaceContainerHigh = Color(0xFF1A1A1A),
        surfaceContainerHighest = Color(0xFF222222),
        outline = Color(0xFF3D3D3D),
        outlineVariant = Color(0xFF2A2A2A),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6)
    ) else lightColorScheme(
        primary = Color(0xFF1A1A1A),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE0E0E0),
        onPrimaryContainer = Color(0xFF1A1A1A),
        secondary = Color(0xFF4A4A4A),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD0D0D0),
        onSecondaryContainer = Color(0xFF1A1A1A),
        tertiary = Color(0xFF2A2A2A),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFC8C8C8),
        onTertiaryContainer = Color(0xFF1A1A1A),
        background = Color(0xFFFAFAFA),
        onBackground = Color(0xFF1A1A1A),
        surface = Color(0xFFFAFAFA),
        onSurface = Color(0xFF1A1A1A),
        surfaceVariant = Color(0xFFE8E8E8),
        onSurfaceVariant = Color(0xFF4A4A4A),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF5F5F5),
        surfaceContainer = Color(0xFFF0F0F0),
        surfaceContainerHigh = Color(0xFFEAEAEA),
        surfaceContainerHighest = Color(0xFFE0E0E0),
        outline = Color(0xFFC0C0C0),
        outlineVariant = Color(0xFFD8D8D8),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002)
    )
}

/** Генерация палитры из акцентного цвета (без внешних зависимостей) */
fun seededScheme(seed: Color, dark: Boolean): ColorScheme {
    val hsv = FloatArray(3)
    AColor.colorToHSV(seed.toArgb(), hsv)
    val h = hsv[0]
    fun c(s: Float, v: Float, shift: Float = 0f): Color =
        Color(AColor.HSVToColor(floatArrayOf(((h + shift) % 360f + 360f) % 360f, s, v)))

    return if (dark) darkColorScheme(
        primary = c(0.35f, 0.95f), onPrimary = c(0.55f, 0.22f),
        primaryContainer = c(0.45f, 0.38f), onPrimaryContainer = c(0.25f, 0.96f),
        secondary = c(0.22f, 0.90f), onSecondary = c(0.35f, 0.20f),
        secondaryContainer = c(0.28f, 0.30f), onSecondaryContainer = c(0.18f, 0.95f),
        tertiary = c(0.30f, 0.92f, 60f), onTertiary = c(0.40f, 0.20f, 60f),
        tertiaryContainer = c(0.32f, 0.32f, 60f), onTertiaryContainer = c(0.18f, 0.95f, 60f),
        background = c(0.14f, 0.08f), onBackground = c(0.06f, 0.96f),
        surface = c(0.14f, 0.08f), onSurface = c(0.06f, 0.96f),
        surfaceVariant = c(0.16f, 0.18f), onSurfaceVariant = c(0.10f, 0.86f),
        surfaceContainerLowest = c(0.16f, 0.06f), surfaceContainerLow = c(0.15f, 0.10f),
        surfaceContainer = c(0.15f, 0.13f), surfaceContainerHigh = c(0.15f, 0.17f),
        surfaceContainerHighest = c(0.15f, 0.21f),
        outline = c(0.10f, 0.45f), outlineVariant = c(0.14f, 0.25f),
        error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6)
    ) else lightColorScheme(
        primary = c(0.65f, 0.62f), onPrimary = Color.White,
        primaryContainer = c(0.18f, 0.98f), onPrimaryContainer = c(0.75f, 0.25f),
        secondary = c(0.35f, 0.55f), onSecondary = Color.White,
        secondaryContainer = c(0.16f, 0.96f), onSecondaryContainer = c(0.45f, 0.25f),
        tertiary = c(0.40f, 0.55f, 60f), onTertiary = Color.White,
        tertiaryContainer = c(0.16f, 0.97f, 60f), onTertiaryContainer = c(0.45f, 0.25f, 60f),
        background = c(0.05f, 0.99f), onBackground = c(0.20f, 0.12f),
        surface = c(0.05f, 0.99f), onSurface = c(0.20f, 0.12f),
        surfaceVariant = c(0.10f, 0.94f), onSurfaceVariant = c(0.25f, 0.30f),
        surfaceContainerLowest = Color.White, surfaceContainerLow = c(0.06f, 0.98f),
        surfaceContainer = c(0.07f, 0.96f), surfaceContainerHigh = c(0.09f, 0.94f),
        surfaceContainerHighest = c(0.11f, 0.92f),
        outline = c(0.15f, 0.55f), outlineVariant = c(0.10f, 0.85f),
        error = Color(0xFFBA1A1A), onError = Color.White,
        errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002)
    )
}
