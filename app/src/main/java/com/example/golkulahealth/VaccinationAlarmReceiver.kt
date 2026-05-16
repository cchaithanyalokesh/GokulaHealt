package com.example.golkulahealth

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class VaccinationAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {

        val cattleName = intent.getStringExtra("cattleName") ?: "Your Cattle"
        val vaccineName = intent.getStringExtra("vaccineName") ?: "Vaccination"

        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "vac_channel",
                "Vaccination Reminders",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, "vac_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Vaccination Due!")
            .setContentText("$cattleName needs $vaccineName today!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}