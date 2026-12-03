package dev.dart.calculator.logic

import java.math.BigDecimal
import java.math.MathContext
import java.util.Locale
import kotlin.math.*

enum class AngleMode { DEG, RAD }
enum class CalcError { SYNTAX, DIV_ZERO, DOMAIN, OVERFLOW, EMPTY }
class CalcException(val error: CalcError) : Exception()

object CalculatorEngine {

    fun evaluate(raw: String, mode: AngleMode): Double {
        val src = raw.replace(" ", "")
            .replace('×', '*').replace('÷', '/').replace('−', '-').replace(',', '.')
        if (src.isEmpty()) throw CalcException(CalcError.EMPTY)
        val p = Parser(src, mode)
        val v = p.expression()
        if (!p.atEnd()) throw CalcException(CalcError.SYNTAX)
        if (v.isNaN() || v.isInfinite()) throw CalcException(CalcError.OVERFLOW)
        return v
    }

    /** Красивый вывод: 0.1+0.2 -> 0.3, а не 0.30000000000000004 */
    fun format(v: Double): String {
        if (v == 0.0) return "0"
        val a = abs(v)
        if (a >= 1e12 || a < 1e-9) {
            val s = String.format(Locale.US, "%.6e", v)
            val parts = s.split("e")
            val mantissa = parts[0].trimEnd('0').trimEnd('.')
            return mantissa + "e" + parts[1]
        }
        return BigDecimal(v).round(MathContext(12)).stripTrailingZeros().toPlainString()
    }

    private class Parser(val s: String, val mode: AngleMode) {
        var i = 0
        fun atEnd() = i >= s.length
        fun peek(): Char? = s.getOrNull(i)
        fun eat(c: Char): Boolean { if (peek() == c) { i++; return true }; return false }

        fun expression(): Double {
            var left = term()
            while (true) {
                when (peek()) {
                    '+' -> { i++; left += term() }
                    '-' -> { i++; left -= term() }
                    else -> return left
                }
            }
        }

        fun term(): Double {
            var left = unary()
            while (true) {
                val c = peek()
                when {
                    c == '*' -> { i++; left *= unary() }
                    c == '/' -> {
                        i++
                        val r = unary()
                        if (r == 0.0) throw CalcException(CalcError.DIV_ZERO)
                        left /= r
                    }
                    c != null && startsAtom(c) -> left *= unary() // 2π, 3(4+1)
                    else -> return left
                }
            }
        }

        fun unary(): Double {
            if (eat('-')) return -unary()
            if (eat('+')) return unary()
            return power()
        }

        fun power(): Double {
            val base = postfix()
            if (eat('^')) {
                val r = base.pow(unary())
                if (r.isNaN()) throw CalcException(CalcError.DOMAIN)
                return r
            }
            return base
        }

        fun postfix(): Double {
            var v = atom()
            while (true) {
                when {
                    eat('!') -> v = factorial(v)
                    eat('²') -> v *= v
                    eat('%') -> v /= 100.0
                    else -> return v
                }
            }
        }

        fun atom(): Double {
            val c = peek() ?: throw CalcException(CalcError.SYNTAX)
            return when {
                c == '(' -> {
                    i++
                    val v = expression()
                    if (!eat(')')) throw CalcException(CalcError.SYNTAX)
                    v
                }
                c == '√' -> {
                    i++
                    val v = unary()
                    if (v < 0) throw CalcException(CalcError.DOMAIN)
                    sqrt(v)
                }
                c == 'π' -> { i++; PI }
                c.isDigit() || c == '.' -> number()
                c.isLetter() -> function()
                else -> throw CalcException(CalcError.SYNTAX)
            }
        }

        private fun startsAtom(c: Char) = c.isDigit() || c == '.' || c == '(' || c == 'π' || c == '√' || c.isLetter()

        private fun number(): Double {
            val start = i
            while (peek()?.isDigit() == true) i++
            if (eat('.')) while (peek()?.isDigit() == true) i++
            // научная нотация: 1.5e+12
            if (peek() == 'e') {
                val save = i
                i++
                if (peek() == '+' || peek() == '-') i++
                if (peek()?.isDigit() == true) { while (peek()?.isDigit() == true) i++ }
                else i = save
            }
            val txt = s.substring(start, i)
            return txt.toDoubleOrNull() ?: throw CalcException(CalcError.SYNTAX)
        }

        private fun function(): Double {
            val start = i
            while (peek()?.isLetter() == true) i++
            val name = s.substring(start, i)
            if (name == "e") return E
            if (!eat('(')) throw CalcException(CalcError.SYNTAX)
            val x = expression()
            if (!eat(')')) throw CalcException(CalcError.SYNTAX)
            val k = if (mode == AngleMode.DEG) PI / 180.0 else 1.0
            return when (name) {
                "sin" -> sin(x * k)
                "cos" -> cos(x * k)
                "tan" -> {
                    if (mode == AngleMode.DEG && (x - 90) % 180 == 0.0) throw CalcException(CalcError.DOMAIN)
                    tan(x * k)
                }
                "asin" -> { if (abs(x) > 1) throw CalcException(CalcError.DOMAIN); asin(x) / k }
                "acos" -> { if (abs(x) > 1) throw CalcException(CalcError.DOMAIN); acos(x) / k }
                "atan" -> atan(x) / k
                "ln" -> { if (x <= 0) throw CalcException(CalcError.DOMAIN); ln(x) }
                "log" -> { if (x <= 0) throw CalcException(CalcError.DOMAIN); log10(x) }
                "sqrt" -> { if (x < 0) throw CalcException(CalcError.DOMAIN); sqrt(x) }
                "abs" -> abs(x)
                else -> throw CalcException(CalcError.SYNTAX)
            }
        }

        private fun factorial(v: Double): Double {
            if (v < 0 || v != floor(v)) throw CalcException(CalcError.DOMAIN)
            if (v > 170) throw CalcException(CalcError.OVERFLOW)
            var r = 1.0
            for (k in 2..v.toInt()) r *= k
            return r
        }
    }
}