package com.example.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.ui.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar
import java.util.Locale

/**
 * One local reminder a day, at the hour the writer picked.
 *
 * No server and no internet: an AlarmManager alarm wakes [ReminderReceiver],
 * which posts the notification and sets tomorrow's alarm. Off until the writer
 * turns it on in settings, because an app that notifies without being asked is
 * deleted the same day.
 */
object DailyReminder {

    const val PREFS = "writing_companion"
    const val KEY_ENABLED = "reminder_enabled"
    const val KEY_HOUR = "reminder_hour"
    const val KEY_MINUTE = "reminder_minute"

    const val CHANNEL_ID = "daily_reminder"
    const val NOTIFICATION_ID = 2001
    const val ACTION_FIRE = "com.example.action.DAILY_REMINDER"

    /** Marks the one-minute trial from settings, so it never eats tomorrow's alarm. */
    const val EXTRA_TEST = "reminder_is_test"

    const val DEFAULT_HOUR = 20
    const val DEFAULT_MINUTE = 0

    private const val LOCALE_PREFS = "space_ocean_locale_prefs"
    private const val KEY_LANG = "preferred_language"

    fun isEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_ENABLED, false)

    private val _enabled = MutableStateFlow(false)

    /** Same value the settings switch writes, so the home line follows it without a reopen. */
    val enabled = _enabled.asStateFlow()

    fun init(context: Context) {
        _enabled.value = isEnabled(context)
    }

    fun hour(context: Context): Int = prefs(context).getInt(KEY_HOUR, DEFAULT_HOUR)

    fun minute(context: Context): Int = prefs(context).getInt(KEY_MINUTE, DEFAULT_MINUTE)

    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply()
        _enabled.value = enabled
        if (enabled) schedule(context) else cancel(context)
    }

    fun setTime(context: Context, hourOfDay: Int, minuteOfHour: Int) {
        prefs(context).edit()
            .putInt(KEY_HOUR, hourOfDay)
            .putInt(KEY_MINUTE, minuteOfHour)
            .apply()
        if (isEnabled(context)) schedule(context)
    }

    /** The next time the chosen hour comes round, today if it has not passed yet. */
    fun nextTriggerMillis(context: Context, now: Long = System.currentTimeMillis()): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, hour(context))
            set(Calendar.MINUTE, minute(context))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
        }
        return calendar.timeInMillis
    }

    /**
     * setAndAllowWhileIdle, not an exact alarm: exact alarms need a special
     * permission the writer never granted, and a reminder that lands inside the
     * chosen hour keeps the promise. One shot only - the receiver sets the next
     * day's alarm, so a reboot or a timezone change re-derives the time instead
     * of drifting on a fixed repeat.
     */
    fun schedule(context: Context) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        manager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            nextTriggerMillis(context),
            alarmIntent(context)
        )
    }

    fun cancel(context: Context) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        manager.cancel(alarmIntent(context))
    }

    /**
     * "Try it now": the same alarm path the daily reminder takes, one minute
     * out, so the writer sees the real notification instead of trusting a
     * switch. It does not touch the stored time and the receiver does not chain
     * a second alarm from it.
     */
    fun scheduleTest(context: Context, seconds: Long = 60) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
            .setAction(ACTION_FIRE)
            .putExtra(EXTRA_TEST, true)
        val pending = PendingIntent.getBroadcast(
            context,
            2,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        manager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + seconds * 1000L,
            pending
        )
    }

    private fun alarmIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).setAction(ACTION_FIRE)
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            title(context, forChannelName = true),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = body(context)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    fun title(context: Context, forChannelName: Boolean = false): String =
        when (language(context)) {
            AppLanguage.ARABIC -> if (forChannelName) "تذكير يومي" else "الفراشة تنتظرك"
            // Every other language falls back to English rather than a
            // translation nobody has read.
            else -> if (forChannelName) "Daily reminder" else "The butterfly is waiting"
        }

    fun body(context: Context): String =
        when (language(context)) {
            AppLanguage.ARABIC -> "صفحة اليوم ما زالت فارغة"
            else -> "Today's page is still empty"
        }

    fun language(context: Context): AppLanguage {
        val code = context.getSharedPreferences(LOCALE_PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LANG, null)
        return AppLanguage.values().firstOrNull { it.code == code }
            ?: AppLanguage.values().firstOrNull { it.code == Locale.getDefault().language }
            ?: AppLanguage.ENGLISH
    }

    /** Posts the reminder itself. Returns false when notifications are switched off. */
    fun notify(context: Context): Boolean {
        ensureChannel(context)
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false

        val open = PendingIntent.getActivity(
            context,
            1,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title(context))
            .setContentText(body(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(open)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        return true
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
