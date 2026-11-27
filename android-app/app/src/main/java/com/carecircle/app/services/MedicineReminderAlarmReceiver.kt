package com.carecircle.app.services

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.carecircle.app.CareCircleApp
import com.carecircle.app.MainActivity

/**
 * Local Exact AlarmReceiver using Android AlarmManager
 * Ensures critical medicine alerts are delivered even when device is offline or without internet connectivity
 */
class MedicineReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medicineName = intent.getStringExtra("medicine_name") ?: "Medicine"
        val dosage = intent.getStringExtra("dosage") ?: "1 dose"
        val logId = intent.getStringExtra("log_id") ?: ""

        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("log_id", logId)
            putExtra("action", "confirm_medicine")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            logId.hashCode(),
            mainIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CareCircleApp.CHANNEL_MEDICINES)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("⏰ Time for Medicine: $medicineName")
            .setContentText("Please take $dosage now. Tap to confirm.")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(logId.hashCode(), notification)
    }
}
