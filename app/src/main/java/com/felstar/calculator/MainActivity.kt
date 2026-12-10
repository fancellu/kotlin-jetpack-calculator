package com.felstar.calculator

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.felstar.calculator.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val engine = CalculatorEngine()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarInsets(binding.root, binding.appBarLayout)

        with(binding) {
            listOf(btnZero, btnOne, btnTwo, btnThree, btnFour, btnFive, btnSix, btnSeven, btnEight, btnNine)
                .forEachIndexed { digit, button ->
                    button.setOnClickListener { update { engine.digit('0' + digit) } }
                }
            btnDot.setOnClickListener { update { engine.dot() } }
            btnAC.setOnClickListener { update { engine.clear() } }
            btnDEL.setOnClickListener { update { engine.del() } }
            btnPlus.setOnClickListener { update { engine.operator("+") } }
            btnMinus.setOnClickListener { update { engine.operator("-") } }
            btnMulti.setOnClickListener { update { engine.operator("*") } }
            btnDivide.setOnClickListener { update { engine.operator("/") } }
            btnEqual.setOnClickListener { update { engine.operator("=") } }

            toolbar.setOnMenuItemClickListener { item ->
                if (item.itemId == R.id.settings_item) {
                    startActivity(Intent(this@MainActivity, ChangeThemeActivity::class.java))
                    true
                } else {
                    false
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val prefs = getSharedPreferences(PREFS_CALC, MODE_PRIVATE)
        engine.restore(
            CalculatorEngine.State(
                accumulator = prefs.getString(KEY_ACCUMULATOR, null)?.toDoubleOrNull() ?: 0.0,
                display = prefs.getString(KEY_DISPLAY, null) ?: "0",
                history = prefs.getString(KEY_HISTORY, null) ?: "",
                pendingOp = prefs.getString(KEY_PENDING_OP, null),
                entering = prefs.getBoolean(KEY_ENTERING, false),
                error = prefs.getBoolean(KEY_ERROR, false),
            )
        )
        render()
    }

    override fun onPause() {
        super.onPause()
        val s = engine.toState()
        getSharedPreferences(PREFS_CALC, MODE_PRIVATE).edit {
            putString(KEY_ACCUMULATOR, s.accumulator.toString())
            putString(KEY_DISPLAY, s.display)
            putString(KEY_HISTORY, s.history)
            putString(KEY_PENDING_OP, s.pendingOp)
            putBoolean(KEY_ENTERING, s.entering)
            putBoolean(KEY_ERROR, s.error)
        }
    }

    private inline fun update(action: () -> Unit) {
        action()
        render()
    }

    private fun render() {
        binding.textViewResult.text =
            if (engine.isError) getString(R.string.error) else engine.display
        binding.textViewHistory.text = engine.history
    }

    private companion object {
        // New file name: the old "calculations" prefs used an incompatible layout.
        const val PREFS_CALC = "calculator_state"
        const val KEY_ACCUMULATOR = "accumulator"
        const val KEY_DISPLAY = "display"
        const val KEY_HISTORY = "history"
        const val KEY_PENDING_OP = "pendingOp"
        const val KEY_ENTERING = "entering"
        const val KEY_ERROR = "error"
    }
}
