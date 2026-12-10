package com.felstar.calculator

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round

/**
 * Pure calculator state machine with no platform dependencies, shared by Android and the web (Wasm).
 *
 * Invariant: when [entering] is false and there is no error, [display] is the formatted
 * [accumulator], so displayed results are never parsed back (full precision is kept).
 */
class CalculatorEngine {

    data class State(
        val accumulator: Double = 0.0,
        val display: String = "0",
        val history: String = "",
        val pendingOp: String? = null,
        val entering: Boolean = false,
        val error: Boolean = false,
    )

    private var state = State()

    val display: String get() = state.display
    val history: String get() = state.history
    val isError: Boolean get() = state.error

    fun toState(): State = state

    fun restore(saved: State) {
        state = saved
    }

    fun digit(d: Char) {
        require(d in '0'..'9')
        clearErrorIfNeeded()
        val s = state
        state = when {
            !s.entering -> s.copy(display = d.toString(), entering = true)
            s.display.count { it.isDigit() } >= MAX_DIGITS -> s
            s.display == "0" -> s.copy(display = d.toString())
            else -> s.copy(display = s.display + d)
        }
    }

    fun dot() {
        clearErrorIfNeeded()
        val s = state
        state = when {
            !s.entering -> s.copy(display = "0.", entering = true)
            '.' in s.display -> s
            else -> s.copy(display = s.display + ".")
        }
    }

    fun del() {
        val s = state
        if (s.error) {
            clear()
            return
        }
        if (!s.entering) return
        state = s.copy(display = s.display.dropLast(1).ifEmpty { "0" })
    }

    fun clear() {
        state = State()
    }

    /** [op] is one of "+", "-", "*", "/", "=". */
    fun operator(op: String) {
        require(op in OPERATORS)
        clearErrorIfNeeded()
        val s = state
        val pending = s.pendingOp

        // Operator pressed again without a new number: just swap the operator.
        if (!s.entering && pending != null && pending != "=") {
            state = s.copy(history = s.history.dropLast(1) + op, pendingOp = op)
            return
        }
        // Repeated "=" does nothing.
        if (!s.entering && op == "=" && pending == "=") return

        val value = if (s.entering) parse(s.display) else s.accumulator

        if (pending == null || pending == "=") {
            state = State(
                accumulator = value,
                display = format(value),
                history = format(value) + op,
                pendingOp = op,
            )
            return
        }

        val result = apply(s.accumulator, pending, value)
        if (result == null || !result.isFinite()) {
            state = s.copy(
                display = ERROR,
                history = s.history + format(value),
                entering = false,
                error = true,
            )
            return
        }
        state = State(
            accumulator = result,
            display = format(result),
            history = s.history + format(value) + op,
            pendingOp = op,
        )
    }

    private fun clearErrorIfNeeded() {
        if (state.error) clear()
    }

    private fun apply(a: Double, op: String, b: Double): Double? = when (op) {
        "+" -> a + b
        "-" -> a - b
        "*" -> a * b
        "/" -> if (b == 0.0) null else a / b
        else -> error("Unknown operator $op")
    }

    companion object {
        const val ERROR = "Error"
        const val MAX_DIGITS = 15
        val OPERATORS = setOf("+", "-", "*", "/", "=")

        private const val DECIMALS = 6
        private const val SCALE = 1_000_000.0 // 10^DECIMALS

        fun parse(s: String): Double = s.toDoubleOrNull() ?: 0.0

        /**
         * Up to 6 decimal places with trailing zeros removed, always "." as the separator
         * (no locale). Very large or tiny values use scientific notation, e.g. 1.5E20.
         */
        fun format(d: Double): String {
            val a = abs(d)
            if (a == 0.0) return "0"
            val text = if (a >= 1e15 || a < 1e-6) scientific(a) else fixed(a)
            return if (d < 0 && text != "0") "-$text" else text
        }

        private fun fixed(a: Double): String {
            var whole = a.toLong()
            var frac = round((a - whole) * SCALE).toLong()
            if (frac >= SCALE.toLong()) {
                whole += 1
                frac = 0
            }
            if (frac == 0L) return whole.toString()
            val digits = frac.toString().padStart(DECIMALS, '0').trimEnd('0')
            return "$whole.$digits"
        }

        private fun scientific(a: Double): String {
            var exp = floor(log10(a)).toInt()
            var mantissa = a / 10.0.pow(exp)
            if (round(mantissa * SCALE) / SCALE >= 10.0) {
                mantissa /= 10.0
                exp += 1
            }
            return fixed(mantissa) + "E" + exp
        }
    }
}
