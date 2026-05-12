package com.example.arogyasahayalocal.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.arogyasahayalocal.data.AppRepository
import com.example.arogyasahayalocal.util.ReminderScheduler

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        AppRepository(context).getReminders { reminders ->
            reminders.forEach { ReminderScheduler.scheduleDaily(context, it) }
            pendingResult.finish()
        }
    }
}
