package com.bilal.magicback

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Button

class FloatingService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var button: Button
    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        button = Button(this)
        button.text = "◀"
        button.textSize = 16f
        button.setTextColor(0xFF111111.toInt())
        button.setShadowLayer(6f, 0f, 0f, 0xFFFFFFFF.toInt())
        button.gravity = Gravity.CENTER
        button.setPadding(0, 0, 0, 0)
        button.minWidth = 0
        button.minHeight = 0
        button.includeFontPadding = false

        val shape = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(0xCCFFFFFF.toInt(), 0x44FFFFFF.toInt())
        )
        shape.shape = GradientDrawable.OVAL
        shape.setStroke(4, 0xFF222222.toInt())
        button.background = shape

        val params = WindowManager.LayoutParams(
            90,
            90,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = 0
        params.y = 400

        button.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - initialTouchX).toInt()
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(button, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val dx = kotlin.math.abs(event.rawX - initialTouchX)
                    val dy = kotlin.math.abs(event.rawY - initialTouchY)
                    if (dx < 10 && dy < 10) { button.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP, android.view.HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING)
val tg = android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC, 100)
tg.startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 80)
                        BackService.instance?.performBack()
                    }
                        
                    
                    true
                }
                else -> false
            }
        }

        windowManager.addView(button, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::button.isInitialized) {
            windowManager.removeView(button)
        }
    }
}
