package com.bilal.magicback
import android.app.AlertDialog
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var clock: TextView

    private val tick = object : Runnable {
        override fun run() {
            val format = SimpleDateFormat("h:mm a   EEE, d MMM yyyy", Locale.ENGLISH)
            clock.text = format.format(Date())
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
WindowInsetsControllerCompat(window, window.decorView).apply {
    hide(WindowInsetsCompat.Type.systemBars())
    systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
}

        val root = FrameLayout(this)

        val bg = ImageView(this).apply {
            val stream = assets.open("received_2263196957927235.jpeg")
            setImageBitmap(BitmapFactory.decodeStream(stream))
            scaleType = ImageView.ScaleType.FIT_XY
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        clock = TextView(this).apply {
            setBackgroundColor(Color.parseColor("#1B0A8F"))
            setTextColor(Color.WHITE)
            textSize = 15f
            gravity = Gravity.CENTER_VERTICAL
            setPadding(40, 0, 40, 0)
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (38 * resources.displayMetrics.density).toInt()
            )
        }

        fun spacer(weight: Float): View {
            return View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, weight
                )
            }
        }

        fun invisibleButton(): Button {
            return Button(this).apply {
                setBackgroundColor(Color.TRANSPARENT)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 7f
                )
            }
        }

        val btnPermission = invisibleButton().apply {
            setOnClickListener {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        }

        val btnStart = invisibleButton().apply {
    setOnClickListener {
        when {
            !Settings.canDrawOverlays(this@MainActivity) ->
                btnPermission.performClick()
            !isAccessibilityOn() -> showAccessSteps()
            else -> {
                startService(Intent(this@MainActivity, FloatingService::class.java))
                finish()
            }
        }
    }
        }      

        val overlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 0, 60, 0)
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        overlay.addView(spacer(53f))
        overlay.addView(btnPermission)
        overlay.addView(spacer(1f))
        overlay.addView(btnStart)
        overlay.addView(spacer(32f))

        root.addView(bg)
        root.addView(overlay)
        root.addView(clock)
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        handler.post(tick)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(tick)
    }    private fun isAccessibilityOn(): Boolean {
        val s = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return s.contains(packageName)
    }

     
        private fun showAccessSteps() {
        AlertDialog.Builder(this)
            .setTitle("ایک آخری قدم")
            .setMessage("1۔ اگلی اسکرین پر Installed apps کھولو\n2۔ Magic Back چنو\n3۔ اوپر والا بٹن آن کرو\n4۔ Allow دباؤ\n5۔ واپس آ کر Start دباؤ")
            .setPositiveButton("کھولو") { _, _ ->
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
            .setNegativeButton("بعد میں", null)
            .show()
    }
}
