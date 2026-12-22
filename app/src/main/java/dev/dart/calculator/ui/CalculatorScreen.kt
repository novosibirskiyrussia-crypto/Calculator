package dev.dart.calculator.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skydoves.cloudy.cloudy
import com.skydoves.cloudy.rememberSky
import com.skydoves.cloudy.sky
import com.skydoves.cloudy.Sky
import dev.dart.calculator.CalcTab
import dev.dart.calculator.CalcViewModel
import dev.dart.calculator.UiState
import dev.dart.calculator.logic.AngleMode

private enum class Kind { NUM, OP, FN, EQ, DANGER }

private val basicRows = listOf(
    listOf("AC", "⌫", "%", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "−"),
    listOf("1", "2", "3", "+"),
    listOf("±", "0", ".", "=")
)

@Composable
fun CalculatorScreen(vm: CalcViewModel, st: UiState) {
    val cs = MaterialTheme.colorScheme
    val glass = st.settings.glass
    val sky = rememberSky()

    Box(Modifier.fillMaxSize().background(cs.background)) {
        if (glass) {
            GlassBackground(cs.primary, cs.tertiary, cs.secondary, Modifier.sky(sky))
        } else {
            Box(Modifier.fillMaxSize().sky(sky))
        }

        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            when (st.tab) {
                CalcTab.CALCULATOR -> CalculatorTab(vm, st, glass, sky, Modifier.weight(1f))
                CalcTab.SETTINGS -> SettingsTab(
                    st.settings, stringsFor(st.settings.lang),
                    onChange = { vm.setSettings(it) }, modifier = Modifier.weight(1f)
                )
                CalcTab.ABOUT -> AboutTab(st, stringsFor(st.settings.lang), Modifier.weight(1f))
            }
            CalcBottomBar(st, glass, sky) { vm.selectTab(it) }
        }
    }
}

@Composable
private fun CalculatorTab(vm: CalcViewModel, st: UiState, glass: Boolean, sky: Sky, modifier: Modifier) {
    val cs = MaterialTheme.colorScheme
    val l = stringsFor(st.settings.lang)
    val vibration = st.settings.vibration
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    Column(
        modifier
            .fillMaxSize()
            .focusRequester(focus)
            .focusable()
            .onPreviewKeyEvent { ev ->
                if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val ch = ev.utf16CodePoint.toChar()
                when {
                    ch in '0'..'9' -> vm.input(ch.toString())
                    ch == '.' || ch == ',' -> vm.input(".")
                    ch == '+' -> vm.input("+")
                    ch == '-' -> vm.input("−")
                    ch == '*' -> vm.input("×")
                    ch == '/' -> vm.input("÷")
                    ch == '^' || ch == '%' || ch == '(' || ch == ')' -> vm.input(ch.toString())
                    ev.key == Key.Enter || ev.key == Key.NumPadEnter -> vm.onKey("=")
                    ev.key == Key.Backspace -> vm.onKey("⌫")
                    ev.key == Key.Escape -> vm.onKey("AC")
                    else -> return@onPreviewKeyEvent false
                }
                true
            }
            .padding(horizontal = 14.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AssistChip(
                onClick = {
                    val next = if (st.settings.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
                    vm.setSettings(st.settings.copy(angleMode = next))
                },
                label = { Text(if (st.settings.angleMode == AngleMode.DEG) l.deg else l.rad) }
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { vm.toggleSci() }) {
                Icon(
                    Icons.Rounded.Functions, null,
                    tint = if (st.sci) cs.primary else cs.onSurfaceVariant
                )
            }
        }

        Display(st, l, Modifier.weight(1f))

        AnimatedVisibility(
            visible = st.sci,
            enter = expandVertically(spring(0.75f, 550f)) + fadeIn(),
            exit = shrinkVertically(spring(0.9f, 700f)) + fadeOut()
        ) {
            SciPad(st.shift, glass, vibration, sky) { vm.onKey(it) }
        }

        Keypad(glass, vibration, sky) { vm.onKey(it) }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun CalcBottomBar(st: UiState, glass: Boolean, sky: Sky, onSelect: (CalcTab) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val l = stringsFor(st.settings.lang)
    val items = listOf(CalcTab.CALCULATOR, CalcTab.SETTINGS, CalcTab.ABOUT)

    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .cloudy(
                sky = sky,
                radius = 24,
                tint = cs.surfaceContainer.copy(alpha = 0.55f),
                enabled = glass,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ),
        containerColor = if (glass) Color.Transparent else cs.surfaceContainer
    ) {
        items.forEach { tab ->
            val selected = st.tab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(tab) },
                icon = {
                    Icon(
                        when (tab) {
                            CalcTab.CALCULATOR -> Icons.Rounded.Calculate
                            CalcTab.SETTINGS -> Icons.Rounded.Settings
                            CalcTab.ABOUT -> Icons.Rounded.Info
                        },
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        when (tab) {
                            CalcTab.CALCULATOR -> l.tabCalculator
                            CalcTab.SETTINGS -> l.tabSettings
                            CalcTab.ABOUT -> l.tabAbout
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun Display(st: UiState, l: Strings, modifier: Modifier) {
    val cs = MaterialTheme.colorScheme
    val scroll = rememberScrollState()
    LaunchedEffect(st.expr) { scroll.animateScrollTo(scroll.maxValue) }
    val size = when {
        st.expr.length > 22 -> 30.sp
        st.expr.length > 16 -> 38.sp
        st.expr.length > 11 -> 46.sp
        else -> 56.sp
    }
    Column(
        modifier.fillMaxWidth().padding(bottom = 10.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End
    ) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(scroll),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                st.expr.ifEmpty { "0" },
                fontSize = size, fontWeight = FontWeight.Light,
                color = cs.onSurface, maxLines = 1, softWrap = false
            )
        }
        AnimatedVisibility(st.preview.isNotEmpty()) {
            Text(
                "= ${st.preview}",
                style = MaterialTheme.typography.headlineSmall,
                color = cs.primary, maxLines = 1
            )
        }
        st.error?.let {
            Text(errorText(it, l), color = cs.error, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Keypad(glass: Boolean, vibration: Boolean, sky: Sky, onKey: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        basicRows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                row.forEach { key ->
                    CalcButton(
                        key, kindOf(key), glass, vibration, sky,
                        Modifier.weight(1f).height(70.dp), 26.sp
                    ) { onKey(key) }
                }
            }
        }
    }
}

@Composable
private fun SciPad(shift: Boolean, glass: Boolean, vibration: Boolean, sky: Sky, onKey: (String) -> Unit) {
    val rows = listOf(
        listOf("2nd" to "2nd", "π" to "π", "e" to "e", "(" to "(", ")" to ")"),
        listOf(
            "sin" to if (shift) "sin⁻¹" else "sin",
            "cos" to if (shift) "cos⁻¹" else "cos",
            "tan" to if (shift) "tan⁻¹" else "tan",
            "√" to "√", "x²" to "x²"
        ),
        listOf(
            "ln" to if (shift) "eˣ" else "ln",
            "log" to if (shift) "10ˣ" else "log",
            "xʸ" to "xʸ", "n!" to "n!", "1/x" to "1/x"
        )
    )
    Column(
        Modifier.padding(bottom = 9.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (key, label) ->
                    CalcButton(
                        label, Kind.FN, glass, vibration, sky,
                        Modifier.weight(1f).height(50.dp), 16.sp
                    ) { onKey(key) }
                }
            }
        }
    }
}

private fun kindOf(key: String): Kind = when {
    key == "=" -> Kind.EQ
    key == "AC" -> Kind.DANGER
    key in listOf("⌫", "%", "÷", "×", "−", "+") -> Kind.OP
    key.first().isDigit() || key == "." || key == "±" -> Kind.NUM
    else -> Kind.FN
}

@Composable
private fun CalcButton(
    label: String, kind: Kind, glass: Boolean, vibration: Boolean, sky: Sky,
    modifier: Modifier, fontSize: androidx.compose.ui.unit.TextUnit,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val scale by animateFloatAsState(
        if (pressed) 0.90f else 1f,
        spring(dampingRatio = 0.42f, stiffness = 1300f), label = "scale"
    )
    val radius by animateDpAsState(
        if (pressed) 34.dp else 22.dp,
        spring(dampingRatio = 0.55f, stiffness = 700f), label = "radius"
    )

    val bg = when (kind) {
        Kind.NUM -> cs.surfaceContainerHigh
        Kind.OP -> cs.secondaryContainer
        Kind.FN -> cs.tertiaryContainer
        Kind.EQ -> cs.primary
        Kind.DANGER -> cs.errorContainer
    }
    val fg = when (kind) {
        Kind.NUM -> cs.onSurface
        Kind.OP -> cs.onSecondaryContainer
        Kind.FN -> cs.onTertiaryContainer
        Kind.EQ -> cs.onPrimary
        Kind.DANGER -> cs.onErrorContainer
    }

    val isGlass = glass && kind != Kind.EQ
    val shape = RoundedCornerShape(radius)

    Surface(
        shape = shape,
        color = if (isGlass) Color.Transparent else bg,
        contentColor = fg,
        border = if (glass) BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.45f)) else null,
        modifier = modifier
            .then(
                if (isGlass) {
                    Modifier.cloudy(
                        sky = sky,
                        radius = 14,
                        tint = bg.copy(alpha = 0.35f),
                        shape = shape
                    )
                } else Modifier
            )
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource = interaction, indication = null) {
                if (vibration) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(label, fontSize = fontSize, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    }
}

@Composable
private fun GlassBackground(a: Color, b: Color, c: Color, modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "bg")
    val t by tr.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(20000, easing = LinearEasing), RepeatMode.Reverse),
        label = "t"
    )
    val t2 by tr.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(15000, easing = LinearEasing), RepeatMode.Reverse),
        label = "t2"
    )
    val bg = MaterialTheme.colorScheme.background
    Canvas(modifier.fillMaxSize().blur(80.dp)) {
        drawRect(bg)
        drawCircle(
            a.copy(alpha = 0.60f),
            size.minDimension * 0.65f,
            Offset(size.width * (0.10f + 0.7f * t), size.height * 0.15f)
        )
        drawCircle(
            b.copy(alpha = 0.50f),
            size.minDimension * 0.55f,
            Offset(size.width * (0.90f - 0.6f * t2), size.height * 0.40f)
        )
        drawCircle(
            c.copy(alpha = 0.45f),
            size.minDimension * 0.50f,
            Offset(size.width * 0.25f, size.height * (0.80f + 0.15f * t))
        )
        drawCircle(
            a.copy(alpha = 0.30f),
            size.minDimension * 0.40f,
            Offset(size.width * 0.70f, size.height * (0.10f + 0.3f * t2))
        )
    }
}
