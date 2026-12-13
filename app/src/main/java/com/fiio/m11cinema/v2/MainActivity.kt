package com.fiio.m11cinema.v2

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    private var dspEnabled = true
    private lateinit var virtSeek: SeekBar
    private lateinit var bassSeek: SeekBar
    private lateinit var warmthSeek: SeekBar
    private lateinit var balanceSeek: SeekBar

    private lateinit var virtLabel: TextView
    private lateinit var bassLabel: TextView
    private lateinit var warmthLabel: TextView
    private lateinit var balanceLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#121212"))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 36, 40, 36)
        }

        val title = TextView(this).apply {
            text = "FiiO M11 360 Cinema Pro"
            textSize = 21f
            setTextColor(Color.WHITE)
        }
        root.addView(title)

        val masterSwitch = Switch(this).apply {
            text = "360 Cinema DSP Engine"
            textSize = 16f
            setTextColor(Color.parseColor("#4CAF50"))
            isChecked = true
            setPadding(0, 24, 0, 24)
            setOnCheckedChangeListener { _, isChecked ->
                dspEnabled = isChecked
                sendDspUpdate()
            }
        }
        root.addView(masterSwitch)

        // Spatial Virtualizer
        virtLabel = makeLabel("Spatial Virtualizer: 75%")
        virtSeek = makeSeekBar(75) { progress ->
            virtLabel.text = "Spatial Virtualizer: $progress%"
            sendDspUpdate()
        }
        root.addView(virtLabel)
        root.addView(virtSeek)

        // Sub-Bass Slam
        bassLabel = makeLabel("Sub-Bass Slam: 65%")
        bassSeek = makeSeekBar(65) { progress ->
            bassLabel.text = "Sub-Bass Slam: $progress%"
            sendDspUpdate()
        }
        root.addView(bassLabel)
        root.addView(bassSeek)

        // Tube Warmth & Air
        warmthLabel = makeLabel("Tube Warmth & Air: 50%")
        warmthSeek = makeSeekBar(50) { progress ->
            warmthLabel.text = "Tube Warmth & Air: $progress%"
            sendDspUpdate()
        }
        root.addView(warmthLabel)
        root.addView(warmthSeek)

        // L / R Channel Balance
        balanceLabel = makeLabel("L / R Channel Balance: Center (0)")
        balanceSeek = makeSeekBar(50) { progress ->
            balanceLabel.text = when {
                progress == 50 -> "L / R Channel Balance: Center (0)"
                progress < 50 -> "L / R Channel Balance: Left ${50 - progress}%"
                else -> "L / R Channel Balance: Right ${progress - 50}%"
            }
            sendDspUpdate()
        }
        root.addView(balanceLabel)
        root.addView(balanceSeek)

        // Quick Action Row
        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 28, 0, 0)
        }

        val centerBtn = Button(this).apply {
            text = "Center L/R"
            setOnClickListener {
                balanceSeek.progress = 50
            }
        }

        val cinemaPresetBtn = Button(this).apply {
            text = "360 Cinema Preset"
            setOnClickListener {
                virtSeek.progress = 85
                bassSeek.progress = 75
                warmthSeek.progress = 65
                balanceSeek.progress = 50
            }
        }

        btnRow.addView(centerBtn)
        btnRow.addView(cinemaPresetBtn)
        root.addView(btnRow)

        scroll.addView(root)
        setContentView(scroll)

        sendDspUpdate()
    }

    private fun makeLabel(initialText: String): TextView {
        return TextView(this).apply {
            text = initialText
            textSize = 14f
            setTextColor(Color.parseColor("#E0E0E0"))
            setPadding(0, 22, 0, 8)
        }
    }

    private fun makeSeekBar(initial: Int, onChange: (Int) -> Unit): SeekBar {
        return SeekBar(this).apply {
            max = 100
            progress = initial
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    onChange(progress)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
    }

    private fun sendDspUpdate() {
        val intent = Intent(this, M11CinemaV2Service::class.java).apply {
            putExtra("ENABLED", dspEnabled)
            putExtra("VIRT", virtSeek.progress)
            putExtra("BASS", bassSeek.progress)
            putExtra("WARMTH", warmthSeek.progress)
            putExtra("BALANCE", balanceSeek.progress)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }
}
