package dev.dart.calculator.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
        settings.dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        else -> seededScheme(Color(settings.accent), dark)
    }
    MaterialTheme(colorScheme = scheme, content = content)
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