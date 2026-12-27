package com.bilal.magicback

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Button
import android.widget.Toast
import kotlin.math.abs

class FloatingService : Service() {
    private lateinit var windowManager: WindowManager
    private lateinit var button: Button
    private lateinit var params: WindowManager.LayoutParams

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        button = Button(this).apply {
            text = "◀"
            textSize = 20f
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#FF5722"))
            }
        }

        params = WindowManager.LayoutParams(
            160, 160,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 400
        }

        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f

        button.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX - touchX).toInt()
                    params.y = startY + (event.rawY - touchY).toInt()
                    windowManager.updateViewLayout(button, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val dx = abs(event.rawX - touchX)
                    val dy = abs(event.rawY - touchY)
                    if (dx < 10 && dy < 10) {
                        val ok = BackService.instance?.performBack() ?: false
                        if (!ok) {
                            Toast.makeText(this, "Pehle Accessibility ON karo: Settings > Accessibility > Magicback", Toast.LENGTH_LONG).show()
                        }
                    }
                    true
                }
                else -> false
            }
        }

        button.setOnLongClickListener {
            stopSelf()
            true
        }

        windowManager.addView(button, params)
        Toast.makeText(this, "Magicback ON - Button ko drag karo, dabao to Back, long press to band", Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::button.isInitialized) windowManager.removeView(button)
    }
}
