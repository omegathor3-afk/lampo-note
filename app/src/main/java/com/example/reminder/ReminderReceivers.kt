package com.example.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * The alarm fired: show the one reminder, then set tomorrow's.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // The one-minute trial from settings: show it and stop, so tomorrow's
        // real alarm keeps its own time.
        if (intent.getBooleanExtra(DailyReminder.EXTRA_TEST, false)) {
            DailyReminder.notify(context)
            return
        }
        if (!DailyReminder.isEnabled(context)) return
        DailyReminder.notify(context)
        DailyReminder.schedule(context)
    }
}

/**
 * A phone that restarts forgets every alarm. Without this, the reminder would
 * go quiet until the writer opened the app again - worse than no reminder,
 * because they think it is still on.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED &&
            action != "android.intent.action.QUICKBOOT_POWERON"
        ) return
        if (DailyReminder.isEnabled(context)) DailyReminder.schedule(context)
    }
}
