package com.miractv.mouse

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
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
import kotlin.math.abs

class ControllerAccessibilityService : AccessibilityService() {
    private lateinit var windowManager: WindowManager
    private var cursorView: CursorView? = null
    private var cursorX = 500f
    private var cursorY = 350f
    private var lastMotionTime = 0L
    private val mainHandler = Handler(Looper.getMainLooper())
    private val hideHint = Runnable { cursorView?.alpha = 0.72f }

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
    }

    private fun showCursor() {
        if (cursorView != null) return
        val metrics = resources.displayMetrics
        cursorX = metrics.widthPixels / 2f
        cursorY = metrics.heightPixels / 2f
        val view = CursorView()
        val params = WindowManager.LayoutParams(
            42, 42,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = cursorX.toInt() - 21
            y = cursorY.toInt() - 21
        }
        try {
            windowManager.addView(view, params)
            cursorView = view
        } catch (_: Exception) {
            cursorView = null
        }
    }

    override fun onMotionEvent(event: MotionEvent) {
        if (event.action != MotionEvent.ACTION_MOVE) return
        if (!event.isFromSource(InputDevice.SOURCE_JOYSTICK) &&
            !event.isFromSource(InputDevice.SOURCE_GAMEPAD)) return

        val x = event.getAxisValue(MotionEvent.AXIS_X)
        val y = event.getAxisValue(MotionEvent.AXIS_Y)
        val now = event.eventTime
        val dt = if (lastMotionTime == 0L) 16L else (now - lastMotionTime).coerceIn(1L, 40L)
        lastMotionTime = now

        val deadZone = 0.18f
        val dx = if (abs(x) > deadZone) x * dt * 1.15f else 0f
        val dy = if (abs(y) > deadZone) y * dt * 1.15f else 0f
        if (dx == 0f && dy == 0f) return

        val metrics = resources.displayMetrics
        cursorX = (cursorX + dx).coerceIn(8f, metrics.widthPixels - 8f)
        cursorY = (cursorY + dy).coerceIn(8f, metrics.heightPixels - 8f)
        mainHandler.post {
            cursorView?.let { view ->
                val params = view.layoutParams as WindowManager.LayoutParams
                params.x = cursorX.toInt() - 21
                params.y = cursorY.toInt() - 21
                try { windowManager.updateViewLayout(view, params) } catch (_: Exception) {}
                view.alpha = 1f
            }
            mainHandler.removeCallbacks(hideHint)
            mainHandler.postDelayed(hideHint, 1800)
        }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount > 0) return false
        when (event.keyCode) {
            KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                tapAtCursor()
                return true
            }
            KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_BACK -> {
                performGlobalAction(GLOBAL_ACTION_BACK)
                return true
            }
            KeyEvent.KEYCODE_BUTTON_Y -> {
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
        mainHandler.postDelayed(hideHint, 1800)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        mainHandler.removeCallbacksAndMessages(null)
        cursorView?.let {
            try { windowManager.removeView(it) } catch (_: Exception) {}
        }
        cursorView = null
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
            canvas.drawCircle(cx, cy, 17f, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 3.5f
            paint.color = Color.rgb(255, 155, 35)
            canvas.drawCircle(cx, cy, 15f, paint)
            paint.strokeWidth = 2.5f
            canvas.drawLine(cx - 20f, cy, cx + 20f, cy, paint)
            canvas.drawLine(cx, cy - 20f, cx, cy + 20f, paint)
            paint.style = Paint.Style.FILL
            paint.color = Color.WHITE
            canvas.drawCircle(cx, cy, 3.5f, paint)
        }
    }
}
