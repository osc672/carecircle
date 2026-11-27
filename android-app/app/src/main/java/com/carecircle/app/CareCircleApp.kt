package com.carecircle.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.carecircle.app.data.local.AppDatabase

class CareCircleApp : Application() {

    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Initialize local Room Database
        database = AppDatabase.getDatabase(this)

        // Create Android Notification Channels
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // 1. High-Priority Emergency SOS Channel
            val emergencyChannel = NotificationChannel(
                CHANNEL_EMERGENCY,
                "CareCircle Emergency SOS",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical alerts when an elderly family member triggers SOS"
                enableVibration(true)
                enableLights(true)
            }

            // 2. Scheduled Medicine Reminders Channel
            val medicineChannel = NotificationChannel(
                CHANNEL_MEDICINES,
                "CareCircle Medicine Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for scheduled doses and confirmations"
                enableVibration(true)
            }

            // 3. Family Activity & General Channel
            val generalChannel = NotificationChannel(
                CHANNEL_GENERAL,
                "CareCircle Family Activity",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily check-ins, doctor appointments, and family updates"
            }

            notificationManager.createNotificationChannels(
                listOf(emergencyChannel, medicineChannel, generalChannel)
            )
        }
    }

    companion object {
        const val CHANNEL_EMERGENCY = "carecircle_emergency"
        const val CHANNEL_MEDICINES = "carecircle_medicines"
        const val CHANNEL_GENERAL = "carecircle_general"

        lateinit var instance: CareCircleApp
            private set
    }
}
