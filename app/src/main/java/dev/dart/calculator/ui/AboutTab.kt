package dev.dart.calculator.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.dart.calculator.BuildConfig
import dev.dart.calculator.UiState

private const val AUTHOR_URL = "https://t.me/narezzdev"
private const val CHANNEL_URL = "https://t.me/+w2KBmRpVao1hZjFi"
private const val SOURCE_URL = "https://github.com/novosibirskiyrussia-crypto/Calculator"

@Composable
fun AboutTab(st: UiState, l: Strings, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    var logoVisible by remember { mutableStateOf(false) }

    fun openLink(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(28.dp))
        Icon(
            Icons.Rounded.Calculate, null,
            modifier = Modifier.size(72.dp),
            tint = cs.primary
        )
        Spacer(Modifier.height(12.dp))
        Text("Material Calculator", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            l.about,
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurfaceVariant
        )

        Spacer(Modifier.height(28.dp))

        InfoRow(
            label = l.license,
            value = "GPL 3.0",
            onClick = { logoVisible = !logoVisible }
        )
        AnimatedVisibility(
            visible = logoVisible,
            enter = scaleIn(spring(dampingRatio = 0.5f, stiffness = 400f)) + fadeIn(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val scale by animateFloatAsState(
                    if (logoVisible) 1f else 0.3f,
                    spring(dampingRatio = 0.45f, stiffness = 380f), label = "logoScale"
                )
                Icon(
                    Icons.Rounded.AutoAwesome, l.licenseTapHint,
                    modifier = Modifier.size(36.dp).graphicsLayer { scaleX = scale; scaleY = scale },
                    tint = cs.tertiary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    l.licenseTapHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }

        InfoRow(label = l.author, value = "@narezzdev (Telegram)") { openLink(AUTHOR_URL) }
        InfoRow(label = l.channel, value = "t.me/+w2KBmRpVao1hZjFi") { openLink(CHANNEL_URL) }
        InfoRow(label = l.sourceCode, value = "GitHub · novosibirskiyrussia-crypto/Calculator") { openLink(SOURCE_URL) }

        Spacer(Modifier.height(24.dp))
        Text(
            "${l.version} ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun InfoRow(label: String, value: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = cs.primary)
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.bodyLarge, color = cs.onSurface)
        }
        Icon(Icons.Rounded.OpenInNew, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
}
