package com.fiio.m11cinema.v2

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "M11 360 Cinema V2"
            textSize = 24f
            gravity = Gravity.CENTER
        }

        val startButton = Button(this).apply {
            text = "Enable 360 Cinema DSP"
            setOnClickListener {
                val intent = Intent(this@MainActivity, M11CinemaV2Service::class.java).apply {
                    putExtra("ENABLED", true)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(intent)
                } else {
                    startService(intent)
                }
            }
        }

        val stopButton = Button(this).apply {
            text = "Disable 360 Cinema DSP"
            setOnClickListener {
                stopService(Intent(this@MainActivity, M11CinemaV2Service::class.java))
            }
        }

        layout.addView(title)
        layout.addView(startButton)
        layout.addView(stopButton)

        setContentView(layout)
    }
}
