package dev.dart.calculator.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dev.dart.calculator.logic.AngleMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode { AUTO, LIGHT, DARK }
enum class Lang { EN, RU, UK }

val ACCENTS = listOf(
    0xFF6750A4.toInt(), 0xFF0B6E4F.toInt(), 0xFF1D6FB8.toInt(), 0xFFB3261E.toInt(),
    0xFFE07A00.toInt(), 0xFFC2185B.toInt(), 0xFF00838F.toInt(), 0xFF5D4037.toInt()
)

data class Settings(
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val dynamic: Boolean = true,
    val accent: Int = ACCENTS[0],
    val glass: Boolean = true,
    val nothingTheme: Boolean = false,
    val vibration: Boolean = true,
    val angleMode: AngleMode = AngleMode.DEG,
    val lang: Lang = Lang.RU
)

private val Context.store: DataStore<Preferences> by preferencesDataStore("calc_settings")

class SettingsRepo(context: Context) {
    private val ds = context.applicationContext.store

    private object K {
        val theme = stringPreferencesKey("theme")
        val dynamic = booleanPreferencesKey("dynamic")
        val accent = intPreferencesKey("accent")
        val glass = booleanPreferencesKey("glass")
        val nothingTheme = booleanPreferencesKey("nothing_theme")
        val vibration = booleanPreferencesKey("vibration")
        val angle = stringPreferencesKey("angle")
        val lang = stringPreferencesKey("lang")
    }

    val flow: Flow<Settings> = ds.data.map { p ->
        val d = Settings()
        Settings(
            themeMode = runCatching { ThemeMode.valueOf(p[K.theme]!!) }.getOrDefault(d.themeMode),
            dynamic = p[K.dynamic] ?: d.dynamic,
            accent = p[K.accent] ?: d.accent,
            glass = p[K.glass] ?: d.glass,
            nothingTheme = p[K.nothingTheme] ?: d.nothingTheme,
            vibration = p[K.vibration] ?: d.vibration,
            angleMode = runCatching { AngleMode.valueOf(p[K.angle]!!) }.getOrDefault(d.angleMode),
            lang = runCatching { Lang.valueOf(p[K.lang]!!) }.getOrDefault(d.lang)
        )
    }

    suspend fun save(s: Settings) {
        ds.edit {
            it[K.theme] = s.themeMode.name
            it[K.dynamic] = s.dynamic
            it[K.accent] = s.accent
            it[K.glass] = s.glass
            it[K.nothingTheme] = s.nothingTheme
            it[K.vibration] = s.vibration
            it[K.angle] = s.angleMode.name
            it[K.lang] = s.lang.name
        }
    }
}
