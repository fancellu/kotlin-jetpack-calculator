package com.felstar.calculator

import android.content.Context
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

/** Stores the dark-mode choice. With no saved choice the app follows the system theme. */
object ThemePrefs {
    private const val PREFS = "Dark Theme"
    private const val KEY_DARK = "switch"

    /** Saved choice, or null when the app should follow the system setting. */
    fun savedDarkMode(context: Context): Boolean? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return if (prefs.contains(KEY_DARK)) prefs.getBoolean(KEY_DARK, false) else null
    }

    fun setDarkMode(context: Context, dark: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit { putBoolean(KEY_DARK, dark) }
        apply(dark)
    }

    fun applySaved(context: Context) = apply(savedDarkMode(context))

    private fun apply(dark: Boolean?) {
        AppCompatDelegate.setDefaultNightMode(
            when (dark) {
                true -> AppCompatDelegate.MODE_NIGHT_YES
                false -> AppCompatDelegate.MODE_NIGHT_NO
                null -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        )
    }
}

/**
 * Edge-to-edge insets: the app bar takes the status bar inset (so its colour shows behind the
 * status bar) and the root takes the navigation bar / cutout insets on the other sides.
 */
fun applySystemBarInsets(root: View, appBar: View) {
    ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
        v.updatePadding(left = bars.left, right = bars.right, bottom = bars.bottom)
        appBar.updatePadding(top = bars.top)
        insets
    }
}
