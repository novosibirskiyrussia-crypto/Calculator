package dev.dart.calculator.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.dart.calculator.data.*
import dev.dart.calculator.logic.AngleMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    s: Settings, l: Strings,
    onChange: (Settings) -> Unit, onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
        ) {
            Text(l.settings, style = MaterialTheme.typography.headlineSmall)

            Section(l.theme)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { m ->
                    val label = when (m) {
                        ThemeMode.AUTO -> l.auto; ThemeMode.LIGHT -> l.light; ThemeMode.DARK -> l.dark
                    }
                    FilterChip(s.themeMode == m, { onChange(s.copy(themeMode = m)) }, { Text(label) })
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ToggleRow(l.dynamic, s.dynamic) { onChange(s.copy(dynamic = it)) }
            }

            ToggleRow(l.nothingTheme, s.nothingTheme) { onChange(s.copy(nothingTheme = it)) }
            Text(
                l.nothingHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!s.nothingTheme) {
                Section(l.accent)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ACCENTS.forEach { col ->
                        val selected = !s.dynamic && s.accent == col
                        Box(
                            Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(col))
                                .border(
                                    if (selected) 3.dp else 0.dp,
                                    MaterialTheme.colorScheme.onSurface,
                                    CircleShape
                                )
                                .clickable { onChange(s.copy(accent = col, dynamic = false)) }
                        )
                    }
                }
            }

            Section(l.language)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Lang.entries.forEach { lang ->
                    FilterChip(s.lang == lang, { onChange(s.copy(lang = lang)) }, { Text(lang.name) })
                }
            }

            Section(l.angle)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(s.angleMode == AngleMode.DEG, { onChange(s.copy(angleMode = AngleMode.DEG)) }, { Text(l.deg) })
                FilterChip(s.angleMode == AngleMode.RAD, { onChange(s.copy(angleMode = AngleMode.RAD)) }, { Text(l.rad) })
            }

            Spacer(Modifier.height(12.dp))
            ToggleRow(l.glass, s.glass) { onChange(s.copy(glass = it)) }
            Text(
                l.glassHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(20.dp))
            Text(
                l.about,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun Section(title: String) {
    Spacer(Modifier.height(18.dp))
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun ToggleRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
