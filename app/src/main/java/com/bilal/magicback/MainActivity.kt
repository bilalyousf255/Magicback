package com.bilal.magicback

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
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
            text = "Magicback\nby Bilal Yousaf"
            textSize = 28f
        }

        val info = TextView(this).apply {
            text = "\n1. Pehle permission do\n2. Phir Start dabao\n3. Floating button har app ke upar aayega\n4. Ad aaye to button dabao, back ho jayega\n"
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
            text = "2. Start Magicback"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(this@MainActivity, FloatingService::class.java))
                    finish()
                } else {
                    btnPermission.performClick()
                }
            }
        }

        layout.addView(title)
        layout.addView(info)
        layout.addView(btnPermission)
        layout.addView(btnStart)
        setContentView(layout)
    }
}
