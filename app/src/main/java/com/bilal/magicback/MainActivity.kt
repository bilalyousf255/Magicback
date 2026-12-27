package com.bilal.magicback

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 100, 60, 60)
        }

        val title = TextView(this).apply {
            text = "Back Button Pro\nby Bilal Yousaf"
            textSize = 28f
            gravity = Gravity.CENTER
        }

        val info = TextView(this).apply {
            text = "\n1. Pehle permission do\n2. Phir Start dabao\n3. Floating button har app par ayega"
            textSize = 16f
        }

        val btnPermission = Button(this).apply {
            text = "1. Permission Do"
            setOnClickListener {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            }
        }

        val btnStart = Button(this).apply {
            text = "2. Start Back Button Pro"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(this@MainActivity, FloatingService::class.java))
                    finish()
                } else {
                    btnPermission.performClick()
                }
            }
        }

        val spacer = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        val icon = ImageView(this).apply {
            setImageResource(R.mipmap.ic_launcher)
            layoutParams = LinearLayout.LayoutParams(550, 550).apply {
                gravity = Gravity.CENTER_HORIZONTAL
            }
        }

        layout.addView(title)
        layout.addView(info)
        layout.addView(btnPermission)
        layout.addView(btnStart)
        layout.addView(spacer)
        layout.addView(icon)
        setContentView(layout)
    }
}
