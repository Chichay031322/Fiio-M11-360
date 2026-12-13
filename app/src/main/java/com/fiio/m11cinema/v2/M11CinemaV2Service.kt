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
import androidx.core.app.NotificationCompat

class M11CinemaV2Service : Service() {

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var reverb: EnvironmentalReverb? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(101, buildNotification("360 Cinema DSP Active"))
        initAudioEffects()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val enabled = intent?.getBooleanExtra("ENABLED", true) ?: true
        setEffectsEnabled(enabled)
        return START_STICKY
    }

    private fun initAudioEffects() {
        try {
            equalizer = Equalizer(0, 0).apply {
                enabled = true
            }
            bassBoost = BassBoost(0, 0).apply {
                if (strengthSupported) {
                    setStrength(650.toShort())
                }
                enabled = true
            }
            virtualizer = Virtualizer(0, 0).apply {
                if (strengthSupported) {
                    setStrength(750.toShort())
                }
                enabled = true
            }
            reverb = EnvironmentalReverb(0, 0).apply {
                roomLevel = (-1000).toShort()
                reverbLevel = (-600).toShort()
                decayTime = 900
                enabled = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setEffectsEnabled(enabled: Boolean) {
        equalizer?.enabled = enabled
        bassBoost?.enabled = enabled
        virtualizer?.enabled = enabled
        reverb?.enabled = enabled
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "m11_cinema_v2",
                "M11 360 Cinema V2",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(statusText: String): Notification {
        return NotificationCompat.Builder(this, "m11_cinema_v2")
            .setContentTitle("M11 360 Cinema V2")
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
