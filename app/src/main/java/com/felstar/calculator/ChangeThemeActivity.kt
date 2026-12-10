package com.felstar.calculator

import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.felstar.calculator.databinding.ActivityChangeThemeBinding

class ChangeThemeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChangeThemeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        binding = ActivityChangeThemeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarInsets(binding.root, binding.appBarLayout2)

        binding.toolbar2.setNavigationOnClickListener { finish() }

        // Set the initial state before attaching the listener so it doesn't fire on setup.
        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        binding.mySwitch.isChecked = ThemePrefs.savedDarkMode(this) ?: systemDark
        binding.mySwitch.setOnCheckedChangeListener { _, isChecked ->
            ThemePrefs.setDarkMode(this, isChecked)
        }
    }
}
