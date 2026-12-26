package com.miractv.mouse

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.TextView
import kotlin.math.abs
import kotlin.math.max

class ControllerAccessibilityService : AccessibilityService() {
    private lateinit var windowManager: WindowManager
    private var cursorView: CursorView? = null
    private var debugView: TextView? = null
    private var cursorX = 500f
    private var cursorY = 350f
    private var lastMotionTime = 0L
    private var lastDeviceName = "Kol bekleniyor"
    private var lastAxisX = 0f
    private var lastAxisY = 0f
    private val mainHandler = Handler(Looper.getMainLooper())
    private val hideHint = Runnable {
        cursorView?.alpha = 0.72f
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceInfo = serviceInfo.apply {
            flags = flags or AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
            if (Build.VERSION.SDK_INT >= 34) {
                flags = flags or AccessibilityServiceInfo.FLAG_SEND_MOTION_EVENTS
            }
        }
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showCursor()
        showDebugPanel()
    }

    private fun showCursor() {
        if (cursorView != null) return
        val metrics = resources.displayMetrics
        cursorX = metrics.widthPixels / 2f
        cursorY = metrics.heightPixels / 2f
        val view = CursorView()
        val params = WindowManager.LayoutParams(
            dp(46), dp(46),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = cursorX.toInt() - dp(23)
            y = cursorY.toInt() - dp(23)
        }
        try {
            windowManager.addView(view, params)
            cursorView = view
        } catch (_: Exception) {
            cursorView = null
        }
    }

    private fun showDebugPanel() {
        if (debugView != null) return
        val panel = TextView(this).apply {
            text = "MIRAÇ MOUSE  •  KOL BEKLENİYOR"
            setTextColor(Color.WHITE)
            textSize = 12f
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(0xCC101820.toInt())
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(8)
            y = dp(8)
        }
        try {
            windowManager.addView(panel, params)
            debugView = panel
        } catch (_: Exception) {
            debugView = null
        }
    }

    override fun onMotionEvent(event: MotionEvent) {
        // Some controllers report their sticks as joystick events, others expose
        // the same axes with a combined gamepad source. Do not reject them using
        // isFromSource(), which is too strict for several Bluetooth pads.
        if (event.action != MotionEvent.ACTION_MOVE) return
        val device = event.device ?: return
        val hasStickAxes = device.motionRanges.any {
            it.axis == MotionEvent.AXIS_X || it.axis == MotionEvent.AXIS_Y ||
                it.axis == MotionEvent.AXIS_HAT_X || it.axis == MotionEvent.AXIS_HAT_Y
        }
        if (!hasStickAxes) return

        var rawX = event.getAxisValue(MotionEvent.AXIS_X)
        var rawY = event.getAxisValue(MotionEvent.AXIS_Y)

        // A few inexpensive PS3-style pads expose the left stick as HAT axes.
        if (abs(rawX) < 0.01f && abs(rawY) < 0.01f) {
            rawX = event.getAxisValue(MotionEvent.AXIS_HAT_X)
            rawY = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
        }

        val x = normalizeAxis(rawX)
        val y = normalizeAxis(rawY)
        lastDeviceName = device.name ?: "Oyun kolu"
        lastAxisX = x
        lastAxisY = y
        updateDebugPanel()

        val flatX = device.getMotionRange(MotionEvent.AXIS_X)?.flat ?: 0.08f
        val flatY = device.getMotionRange(MotionEvent.AXIS_Y)?.flat ?: 0.08f
        val deadZoneX = max(0.16f, flatX * 1.5f)
        val deadZoneY = max(0.16f, flatY * 1.5f)
        val moveX = applyDeadZone(x, deadZoneX)
        val moveY = applyDeadZone(y, deadZoneY)
        if (moveX == 0f && moveY == 0f) return

        val now = event.eventTime
        val dt = if (lastMotionTime == 0L) 16L else (now - lastMotionTime).coerceIn(1L, 40L)
        lastMotionTime = now

        // Faster response near the edge, while retaining fine control near center.
        val speed = 2.0f
        val dx = moveX * dt * speed
        val dy = moveY * dt * speed
        val metrics = resources.displayMetrics
        cursorX = (cursorX + dx).coerceIn(dp(12).toFloat(), metrics.widthPixels - dp(12).toFloat())
        cursorY = (cursorY + dy).coerceIn(dp(12).toFloat(), metrics.heightPixels - dp(12).toFloat())

        mainHandler.post {
            cursorView?.let { view ->
                val params = view.layoutParams as WindowManager.LayoutParams
                params.x = cursorX.toInt() - dp(23)
                params.y = cursorY.toInt() - dp(23)
                try {
                    windowManager.updateViewLayout(view, params)
                    view.alpha = 1f
                } catch (_: Exception) {
                    // The accessibility overlay may be recreated by Android.
                }
            }
            mainHandler.removeCallbacks(hideHint)
            mainHandler.postDelayed(hideHint, 1800L)
        }
    }

    private fun normalizeAxis(value: Float): Float = value.coerceIn(-1f, 1f)

    private fun applyDeadZone(value: Float, deadZone: Float): Float {
        if (abs(value) <= deadZone) return 0f
        val scaled = (abs(value) - deadZone) / (1f - deadZone)
        return scaled.coerceIn(0f, 1f) * if (value < 0f) -1f else 1f
    }

    private fun updateDebugPanel() {
        val x = String.format(java.util.Locale.US, "%.2f", lastAxisX)
        val y = String.format(java.util.Locale.US, "%.2f", lastAxisY)
        mainHandler.post {
            debugView?.text = "MIRAÇ MOUSE  •  $lastDeviceName\nSOL ANALOG  X: $x   Y: $y"
        }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount > 0) return false
        when (event.keyCode) {
            // The physical X button is reported as BUTTON_A by many Android pads.
            KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_X,
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                tapAtCursor()
                return true
            }
            KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_BACK -> {
                performGlobalAction(GLOBAL_ACTION_BACK)
                return true
            }
            KeyEvent.KEYCODE_BUTTON_Y, KeyEvent.KEYCODE_HOME -> {
                performGlobalAction(GLOBAL_ACTION_HOME)
                return true
            }
        }
        return false
    }

    private fun tapAtCursor() {
        if (Build.VERSION.SDK_INT < 24) return
        val path = android.graphics.Path().apply {
            moveTo(cursorX, cursorY)
        }
        val gesture = android.accessibilityservice.GestureDescription.Builder()
            .addStroke(android.accessibilityservice.GestureDescription.StrokeDescription(path, 0, 70))
            .build()
        dispatchGesture(gesture, null, null)
        cursorView?.alpha = 1f
        mainHandler.removeCallbacks(hideHint)
        mainHandler.postDelayed(hideHint, 1800L)
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    override fun onDestroy() {
        mainHandler.removeCallbacksAndMessages(null)
        cursorView?.let {
            try { windowManager.removeView(it) } catch (_: Exception) {}
        }
        debugView?.let {
            try { windowManager.removeView(it) } catch (_: Exception) {}
        }
        cursorView = null
        debugView = null
        super.onDestroy()
    }

    private inner class CursorView : View(this@ControllerAccessibilityService) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            paint.style = Paint.Style.FILL
            paint.color = Color.BLACK
            canvas.drawCircle(cx, cy, dp(18).toFloat(), paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(3).toFloat()
            paint.color = Color.rgb(255, 155, 35)
            canvas.drawCircle(cx, cy, dp(16).toFloat(), paint)
            paint.strokeWidth = dp(2).toFloat()
            canvas.drawLine(cx - dp(21), cy, cx + dp(21), cy, paint)
            canvas.drawLine(cx, cy - dp(21), cx, cy + dp(21), paint)
            paint.style = Paint.Style.FILL
            paint.color = Color.WHITE
            canvas.drawCircle(cx, cy, dp(4).toFloat(), paint)
        }
    }
}
