package com.example.golkulahealth

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

class VaccinationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val cattle = intent.getStringExtra("cattle") ?: "Cattle"
        val vaccine = intent.getStringExtra("vaccine") ?: "Vaccine"
        val notification = NotificationCompat
            .Builder(context, "vaccination_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Vaccination Due Today!")
            .setContentText("$cattle needs $vaccine today!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(
            System.currentTimeMillis().toInt(), notification)
    }
}