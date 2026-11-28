package com.example.keyboardbutton

import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout

class CheatKeyboardService : InputMethodService() {

    private val rows = listOf("1234567890", "QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")

    override fun onEvaluateInputViewShown(): Boolean = true

    override fun onCreateInputView(): View {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#222222"))

        for (row in rows) {
            val line = LinearLayout(this)
            for (ch in row) {
                line.addView(makeKey(ch.toString(), 1f) { sendChar(ch) })
            }
            root.addView(line)
        }

        val bottom = LinearLayout(this)
        bottom.addView(makeKey("Switch", 1.5f) { showPicker() })
        bottom.addView(makeKey("Space", 3f) { sendKey(KeyEvent.KEYCODE_SPACE) })
        bottom.addView(makeKey("Del", 1.5f) { sendKey(KeyEvent.KEYCODE_DEL) })
        bottom.addView(makeKey("Enter", 1.5f) { sendKey(KeyEvent.KEYCODE_ENTER) })
        root.addView(bottom)
        return root
    }

    private fun makeKey(label: String, weight: Float, action: () -> Unit): Button {
        val b = Button(this)
        b.text = label
        b.isAllCaps = false
        b.setOnClickListener { action() }
        b.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight)
        return b
    }

    private fun sendChar(c: Char) {
        val code = if (c in '0'..'9') {
            KeyEvent.KEYCODE_0 + (c - '0')
        } else {
            KeyEvent.KEYCODE_A + (c - 'A')
        }
        sendKey(code)
    }

    private fun sendKey(code: Int) {
        val ic = currentInputConnection ?: return
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
    }

    private fun showPicker() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showInputMethodPicker()
    }
}
