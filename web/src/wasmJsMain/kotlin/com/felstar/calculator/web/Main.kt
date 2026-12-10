package com.felstar.calculator.web

import com.felstar.calculator.CalculatorEngine
import kotlinx.browser.document
import kotlinx.browser.localStorage
import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.KeyboardEvent

private const val STATE_KEY = "calculator.state"
private const val THEME_KEY = "calculator.theme"

private val engine = CalculatorEngine()

fun main() {
    restoreState()
    applyTheme(localStorage.getItem(THEME_KEY))

    val keys = document.querySelectorAll(".keys button[data-key]")
    for (i in 0 until keys.length) {
        val button = keys.item(i) as HTMLElement
        val key = button.getAttribute("data-key") ?: continue
        button.addEventListener("click", { press(key) })
    }

    document.addEventListener("keydown", { event ->
        val e = event as KeyboardEvent
        if (e.ctrlKey || e.metaKey || e.altKey) return@addEventListener
        val key = keyboardToKey(e.key) ?: return@addEventListener
        e.preventDefault()
        press(key)
    })

    document.getElementById("theme")?.addEventListener("click", { toggleTheme() })

    render()
}

/** Keys: digits, ".", operators, "D" = delete, "C" = clear (same as the engine tests). */
private fun press(key: String) {
    val c = key.single()
    when (c) {
        in '0'..'9' -> engine.digit(c)
        '.' -> engine.dot()
        'D' -> engine.del()
        'C' -> engine.clear()
        else -> engine.operator(key)
    }
    render()
    saveState()
}

private fun keyboardToKey(key: String): String? = when (key) {
    "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "+", "-", "*", "/" -> key
    ".", "," -> "."
    "x", "X" -> "*"
    "=", "Enter" -> "="
    "Backspace" -> "D"
    "Escape", "Delete" -> "C"
    else -> null
}

private fun render() {
    document.getElementById("result")?.textContent = engine.display
    document.getElementById("history")?.textContent = engine.history
        .replace('*', '×')
        .replace('/', '÷')
        .replace('-', '−')
}

// --- Persistence (the web equivalent of the Android app's SharedPreferences) ---

private fun saveState() {
    val s = engine.toState()
    val fields = listOf(
        s.accumulator.toString(), s.display, s.history, s.pendingOp ?: "", s.entering.toString(), s.error.toString(),
    )
    localStorage.setItem(STATE_KEY, fields.joinToString("\n"))
}

private fun restoreState() {
    val f = localStorage.getItem(STATE_KEY)?.split("\n") ?: return
    if (f.size != 6) return
    engine.restore(
        CalculatorEngine.State(
            accumulator = f[0].toDoubleOrNull() ?: 0.0,
            display = f[1],
            history = f[2],
            pendingOp = f[3].takeIf { it in CalculatorEngine.OPERATORS },
            entering = f[4] == "true",
            error = f[5] == "true",
        )
    )
}

// --- Theme: follows the system until the user picks one, like the Android app ---

private fun applyTheme(theme: String?) {
    val root = document.documentElement ?: return
    if (theme == "dark" || theme == "light") root.setAttribute("data-theme", theme)
    else root.removeAttribute("data-theme")
}

private fun toggleTheme() {
    val current = document.documentElement?.getAttribute("data-theme")
        ?: if (window.matchMedia("(prefers-color-scheme: dark)").matches) "dark" else "light"
    val next = if (current == "dark") "light" else "dark"
    localStorage.setItem(THEME_KEY, next)
    applyTheme(next)
}
