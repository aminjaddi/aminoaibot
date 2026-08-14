package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.example.data.PreferencesManager

class AminoApplication : Application() {

    companion object {
        const val OVERLAY_CHANNEL_ID = "amino_overlay_channel"
        lateinit var instance: AminoApplication
            private set
    }

    lateinit var preferencesManager: PreferencesManager
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        preferencesManager = PreferencesManager(this)
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val overlayChannel = NotificationChannel(
                OVERLAY_CHANNEL_ID,
                "AMINO Floating Gaming HUD",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "خدمة القائمة العائمة للألعاب"
                setShowBadge(false)
            }

            notificationManager.createNotificationChannel(overlayChannel)
        }
    }
}
