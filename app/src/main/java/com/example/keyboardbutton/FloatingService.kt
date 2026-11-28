package com.example.keyboardbutton

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.*
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView

class FloatingService : Service() {

    private lateinit var wm: WindowManager
    private var button: TextView? = null
    private var inputBar: FrameLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        startAsForeground()
        addButton()
    }

    private fun startAsForeground() {
        val channelId = "kb_button"
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(channelId, "Keyboard button", NotificationManager.IMPORTANCE_MIN)
        )
        val n = Notification.Builder(this, channelId)
            .setContentTitle("Keyboard button is active")
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .build()
        startForeground(1, n)
    }

    private fun overlayType(): Int = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
    // ---- part 2 ----
    private fun addButton() {
        val size = (56 * resources.displayMetrics.density).toInt()
        val bg = GradientDrawable()
        bg.shape = GradientDrawable.OVAL
        bg.setColor(Color.parseColor("#CC1A73E8"))

        val btn = TextView(this)
        btn.text = "⌨"
        btn.textSize = 24f
        btn.setTextColor(Color.WHITE)
        btn.gravity = Gravity.CENTER
        btn.background = bg
        btn.elevation = 8f

        val flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        val params = WindowManager.LayoutParams(
            size, size, overlayType(), flags, PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = 24
        params.y = 400

        // Drag to move, tap to open keyboard
        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false
        val slop = ViewConfiguration.get(this).scaledTouchSlop

        btn.setOnTouchListener { _, e ->
            if (e.action == MotionEvent.ACTION_DOWN) {
                startX = params.x
                startY = params.y
                touchX = e.rawX
                touchY = e.rawY
                moved = false
            } else if (e.action == MotionEvent.ACTION_MOVE) {
                val dx = (e.rawX - touchX).toInt()
                val dy = (e.rawY - touchY).toInt()
                if (dx * dx + dy * dy > slop * slop) {
                    moved = true
                }
                params.x = startX + dx
                params.y = startY + dy
                wm.updateViewLayout(btn, params)
            } else if (e.action == MotionEvent.ACTION_UP) {
                if (!moved) {
                    showKeyboard()
                }
            }
            true
        }
        wm.addView(btn, params)
        button = btn
    }
    // ---- part 3 ----
    private fun showKeyboard() {
        if (inputBar != null) {
            hideKeyboard()
            return
        }

        val edit = EditText(this)
        edit.hint = "Type here…"
        edit.setTextColor(Color.BLACK)
        edit.setBackgroundColor(Color.WHITE)
        edit.setPadding(32, 24, 32, 24)
        edit.imeOptions = EditorInfo.IME_ACTION_DONE
        edit.setOnEditorActionListener { _, _, _ ->
            hideKeyboard()
            true
        }

        val root = FrameLayout(this)
        root.setBackgroundColor(Color.WHITE)
        root.addView(edit)

        val flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            flags,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.BOTTOM
        params.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        wm.addView(root, params)
        inputBar = root

        edit.requestFocus()
        edit.post {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(edit, InputMethodManager.SHOW_IMPLICIT)
        }
    }
    // ---- part 4 ----
    private fun hideKeyboard() {
        val bar = inputBar
        if (bar != null) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(bar.windowToken, 0)
            wm.removeView(bar)
        }
        inputBar = null
    }

    override fun onDestroy() {
        hideKeyboard()
        val btn = button
        if (btn != null) {
            wm.removeView(btn)
        }
        button = null
        super.onDestroy()
    }
}
    
