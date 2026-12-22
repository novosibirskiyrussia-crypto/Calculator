package dev.dart.calculator

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.dart.calculator.data.Settings
import dev.dart.calculator.data.SettingsRepo
import dev.dart.calculator.logic.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class CalcTab { CALCULATOR, SETTINGS, ABOUT }

data class UiState(
    val settings: Settings = Settings(),
    val expr: String = "",
    val preview: String = "",
    val error: CalcError? = null,
    val sci: Boolean = false,
    val shift: Boolean = false,
    val afterEquals: Boolean = false,
    val tab: CalcTab = CalcTab.CALCULATOR
)

class CalcViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = SettingsRepo(app)
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repo.flow.collect { s -> _state.update { it.copy(settings = s) } }
        }
    }

    fun setSettings(s: Settings) {
        _state.update { it.copy(settings = s) }
        recompute()
        viewModelScope.launch { repo.save(s) }
    }

    fun selectTab(tab: CalcTab) = _state.update { it.copy(tab = tab) }
    fun toggleSci() = _state.update { it.copy(sci = !it.sci) }

    fun onKey(key: String) {
        val shift = _state.value.shift
        when (key) {
            "AC" -> clear()
            "⌫" -> backspace()
            "=" -> equals()
            "±" -> sign()
            "2nd" -> _state.update { it.copy(shift = !shift) }
            "1/x" -> inverse()
            "x²" -> input("²")
            "xʸ" -> input("^")
            "n!" -> input("!")
            "√" -> input("√(")
            "sin" -> input(if (shift) "asin(" else "sin(")
            "cos" -> input(if (shift) "acos(" else "cos(")
            "tan" -> input(if (shift) "atan(" else "tan(")
            "ln" -> input(if (shift) "e^(" else "ln(")
            "log" -> input(if (shift) "10^(" else "log(")
            else -> input(key)
        }
        if (shift && key in setOf("sin", "cos", "tan", "ln", "log")) {
            _state.update { it.copy(shift = false) }
        }
    }

    fun input(token: String) {
        val st = _state.value
        var e = st.expr
        if (st.afterEquals) {
            val continues = token in setOf("+", "−", "×", "÷", "^", "%", "!", "²")
            if (!continues) e = ""
        }
        e += token
        _state.update { it.copy(expr = e, afterEquals = false, error = null) }
        recompute()
    }

    private fun clear() {
        _state.update { it.copy(expr = "", preview = "", error = null, afterEquals = false) }
    }

    private fun backspace() {
        val e = _state.value.expr
        if (e.isEmpty()) return
        val tokens = listOf("asin(", "acos(", "atan(", "sin(", "cos(", "tan(", "log(", "ln(", "√(")
        val cut = tokens.firstOrNull { e.endsWith(it) }?.length ?: 1
        _state.update { it.copy(expr = e.dropLast(cut), error = null, afterEquals = false) }
        recompute()
    }

    private fun equals() {
        val st = _state.value
        if (st.expr.isBlank()) return
        try {
            val v = CalculatorEngine.evaluate(st.expr, st.settings.angleMode)
            _state.update {
                it.copy(expr = CalculatorEngine.format(v), preview = "", error = null, afterEquals = true)
            }
        } catch (ex: CalcException) {
            _state.update { it.copy(error = ex.error, preview = "") }
        }
    }

    private fun inverse() {
        val e = _state.value.expr
        val new = if (e.isEmpty()) "1/(" else "1/($e)"
        _state.update { it.copy(expr = new, error = null, afterEquals = false) }
        recompute()
    }

    private fun sign() {
        val e = _state.value.expr
        val m = Regex("(\\d+\\.?\\d*|\\.\\d+)$").find(e)
        if (m == null) { input("−"); return }
        val start = m.range.first
        val new = if (start > 0 && e[start - 1] == '−' &&
            (start - 1 == 0 || e[start - 2] in "(+−×÷^")
        ) e.removeRange(start - 1, start)
        else e.substring(0, start) + "−" + e.substring(start)
        _state.update { it.copy(expr = new, error = null, afterEquals = false) }
        recompute()
    }

    private fun recompute() {
        val st = _state.value
        val hasOps = st.expr.any { it in "+−×÷^%!√" || it.isLetter() }
        val v = runCatching { CalculatorEngine.evaluate(st.expr, st.settings.angleMode) }.getOrNull()
        val txt = if (v != null && hasOps) CalculatorEngine.format(v) else ""
        _state.update { it.copy(preview = if (txt == st.expr) "" else txt) }
    }
}