package com.example.arogyasahayalocal.receivers

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.arogyasahayalocal.MainActivity
import com.example.arogyasahayalocal.R
import com.example.arogyasahayalocal.data.entity.MedicineReminder
import com.example.arogyasahayalocal.util.NotificationHelper
import com.example.arogyasahayalocal.util.ReminderScheduler

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationHelper.createChannels(context)

        val reminderId = intent.getIntExtra(ReminderScheduler.EXTRA_REMINDER_ID, 0)
        val name = intent.getStringExtra(ReminderScheduler.EXTRA_MEDICINE_NAME).orEmpty()
        val dosage = intent.getStringExtra(ReminderScheduler.EXTRA_DOSAGE).orEmpty()
        val hour = intent.getIntExtra(ReminderScheduler.EXTRA_HOUR, 8)
        val minute = intent.getIntExtra(ReminderScheduler.EXTRA_MINUTE, 0)

        val openApp = Intent(context, MainActivity::class.java)
        val contentIntent = PendingIntent.getActivity(
            context,
            reminderId,
            openApp,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Medicine time")
            .setContentText("$name - $dosage")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Please take $name ($dosage)."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        val canNotify = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (canNotify) {
            NotificationManagerCompat.from(context).notify(reminderId, notification)
        }

        ReminderScheduler.scheduleDaily(
            context,
            MedicineReminder(
                id = reminderId,
                medicineName = name,
                dosage = dosage,
                hourOfDay = hour,
                minute = minute
            )
        )
    }
}
