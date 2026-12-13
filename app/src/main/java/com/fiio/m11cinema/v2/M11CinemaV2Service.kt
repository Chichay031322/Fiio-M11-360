package com.fiio.m11cinema.v2

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.audiofx.BassBoost
import android.media.audiofx.EnvironmentalReverb
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import androidx.core.app.NotificationCompat

class M11CinemaV2Service : Service() {

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var reverb: EnvironmentalReverb? = null

    private var isEnabled = true
    private var virtPercent = 75
    private var bassPercent = 65
    private var warmthPercent = 50
    private var balanceProgress = 50 // 0 = Full Left, 50 = Center, 100 = Full Right

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(101, buildNotification("360 Cinema DSP Active"))
        initAudioEffects()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            if (it.hasExtra("ENABLED")) isEnabled = it.getBooleanExtra("ENABLED", true)
            if (it.hasExtra("VIRT")) virtPercent = it.getIntExtra("VIRT", virtPercent)
            if (it.hasExtra("BASS")) bassPercent = it.getIntExtra("BASS", bassPercent)
            if (it.hasExtra("WARMTH")) warmthPercent = it.getIntExtra("WARMTH", warmthPercent)
            if (it.hasExtra("BALANCE")) balanceProgress = it.getIntExtra("BALANCE", balanceProgress)
        }
        applyAllParameters()
        return START_STICKY
    }

    private fun initAudioEffects() {
        try {
            equalizer = Equalizer(0, 0).apply { enabled = true }
            bassBoost = BassBoost(0, 0).apply { enabled = true }
            virtualizer = Virtualizer(0, 0).apply { enabled = true }
            reverb = EnvironmentalReverb(0, 0).apply {
                roomLevel = (-1000).toShort()
                reverbLevel = (-600).toShort()
                decayTime = 900
                enabled = true
            }
            applyAllParameters()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun applyAllParameters() {
        equalizer?.enabled = isEnabled
        bassBoost?.enabled = isEnabled
        virtualizer?.enabled = isEnabled
        reverb?.enabled = isEnabled

        // 1. Spatial Virtualizer & Cinema Reverb
        virtualizer?.let { virt ->
            if (virt.strengthSupported) {
                val strength = ((virtPercent / 100.0) * 1000).toInt().coerceIn(0, 1000)
                virt.setStrength(strength.toShort())
            }
        }
        reverb?.let { rev ->
            rev.roomLevel = (-1800 + (virtPercent * 8)).coerceIn(-2000, -400).toShort()
            rev.reverbLevel = (-1400 + (virtPercent * 8)).coerceIn(-1600, -200).toShort()
            rev.decayTime = (300 + (virtPercent * 9)).coerceIn(200, 1500)
        }

        // 2. Sub-Bass Slam
        bassBoost?.let { bb ->
            if (bb.strengthSupported) {
                val strength = ((bassPercent / 100.0) * 1000).toInt().coerceIn(0, 1000)
                bb.setStrength(strength.toShort())
            }
        }

        // 3. Tube Warmth & Air EQ curve
        equalizer?.let { eq ->
            val bands = eq.numberOfBands.toInt()
            val maxGain = (eq.bandLevelRange[1] * 0.70).toInt()
            for (i in 0 until bands) {
                val freqHz = eq.getCenterFreq(i.toShort()) / 1000
                val level: Short = when {
                    freqHz <= 120 -> ((bassPercent / 100.0) * (maxGain * 0.65)).toInt().toShort()
                    freqHz in 121..450 -> ((warmthPercent / 100.0) * (maxGain * 0.75)).toInt().toShort()
                    freqHz in 451..2500 -> ((warmthPercent / 100.0) * (maxGain * 0.35)).toInt().toShort()
                    else -> ((virtPercent / 100.0) * (maxGain * 0.60)).toInt().toShort()
                }
                eq.setBandLevel(i.toShort(), level)
            }
        }

        // 4. L / R Channel Balance (-1.0f Left to +1.0f Right)
        val balanceOffset = (balanceProgress - 50) / 50.0f
        try {
            Settings.System.putFloat(contentResolver, "master_balance", balanceOffset)
        } catch (_: Exception) {
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "m11_cinema_v2",
                "M11 360 Cinema Pro",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(statusText: String): Notification {
        return NotificationCompat.Builder(this, "m11_cinema_v2")
            .setContentTitle("M11 360 Cinema Pro")
            .setContentText(statusText)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        equalizer?.release()
        bassBoost?.release()
        virtualizer?.release()
        reverb?.release()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
