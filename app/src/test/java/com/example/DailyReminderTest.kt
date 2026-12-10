package com.example

import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.reminder.BootReceiver
import com.example.reminder.DailyReminder
import com.example.reminder.ReminderReceiver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.Calendar

/**
 * The reminder is the one thing that brings a writer back tomorrow, so it is
 * proved rather than assumed: the alarm exists, it lands at the chosen hour,
 * the notification carries the right words, and a reboot does not silence it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class DailyReminderTest {

    private lateinit var context: Context

    private val alarmManager get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val notificationManager
        get() = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        shadowOf(notificationManager).setNotificationsEnabled(true)
        DailyReminder.cancel(context)
        context.getSharedPreferences(DailyReminder.PREFS, Context.MODE_PRIVATE)
            .edit().clear().commit()
        DailyReminder.init(context)
    }

    @Test
    fun offUntilTheWriterAsksForIt() {
        assertFalse(DailyReminder.isEnabled(context))
        assertNull("nothing may be scheduled while it is off", shadowOf(alarmManager).nextScheduledAlarm)
        assertNull(shadowOf(notificationManager).getNotification(DailyReminder.NOTIFICATION_ID))
    }

    @Test
    fun switchingItOnSchedulesOneAlarmAtTheChosenHour() {
        DailyReminder.setTime(context, 21, 30)
        DailyReminder.setEnabled(context, true)

        assertTrue(DailyReminder.isEnabled(context))
        val alarm = shadowOf(alarmManager).nextScheduledAlarm
        assertNotNull("an alarm must be scheduled", alarm)

        val at = Calendar.getInstance().apply { timeInMillis = alarm!!.triggerAtTime }
        assertEquals(21, at.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, at.get(Calendar.MINUTE))
        assertTrue("the alarm is in the future", alarm!!.triggerAtTime > System.currentTimeMillis())
    }

    @Test
    fun theAlarmFiresOneNotificationWithTheWritersOwnWords() {
        DailyReminder.setEnabled(context, true)
        ReminderReceiver().onReceive(context, Intent(DailyReminder.ACTION_FIRE))

        val posted = shadowOf(notificationManager).getNotification(DailyReminder.NOTIFICATION_ID)
        assertNotNull("the reminder must actually post", posted)
        assertEquals(DailyReminder.CHANNEL_ID, posted.channelId)
        assertEquals("The butterfly is waiting", posted.extras.getCharSequence("android.title").toString())
        assertEquals("Today's page is still empty", posted.extras.getCharSequence("android.text").toString())
    }

    @Test
    fun theReminderSpeaksArabicWhenTheAppIsInArabic() {
        context.getSharedPreferences("space_ocean_locale_prefs", Context.MODE_PRIVATE)
            .edit().putString("preferred_language", "ar").commit()
        DailyReminder.setEnabled(context, true)
        ReminderReceiver().onReceive(context, Intent(DailyReminder.ACTION_FIRE))

        val posted = shadowOf(notificationManager).getNotification(DailyReminder.NOTIFICATION_ID)
        assertNotNull(posted)
        assertEquals("الفراشة مستنياك", posted.extras.getCharSequence("android.title").toString())
        assertEquals("صفحة النهاردة لسه فاضية", posted.extras.getCharSequence("android.text").toString())
    }

    @Test
    fun firingSetsTomorrowsAlarmSoItRepeatsOnceADay() {
        DailyReminder.setTime(context, 8, 0)
        DailyReminder.setEnabled(context, true)
        DailyReminder.cancel(context) // today's alarm is gone; only the receiver's next one counts

        ReminderReceiver().onReceive(context, Intent(DailyReminder.ACTION_FIRE))

        val tomorrow = shadowOf(alarmManager).nextScheduledAlarm
        assertNotNull("the next day must be scheduled by the receiver itself", tomorrow)
        val at = Calendar.getInstance().apply { timeInMillis = tomorrow!!.triggerAtTime }
        assertEquals(8, at.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, at.get(Calendar.MINUTE))
    }

    @Test
    fun aRebootBringsTheReminderBack() {
        DailyReminder.setTime(context, 19, 15)
        DailyReminder.setEnabled(context, true)
        // A reboot wipes every pending alarm.
        DailyReminder.cancel(context)

        BootReceiver().onReceive(context, Intent(Intent.ACTION_BOOT_COMPLETED))

        val restored = shadowOf(alarmManager).nextScheduledAlarm
        assertNotNull("BOOT_COMPLETED must restore the alarm", restored)
        val at = Calendar.getInstance().apply { timeInMillis = restored!!.triggerAtTime }
        assertEquals(19, at.get(Calendar.HOUR_OF_DAY))
        assertEquals(15, at.get(Calendar.MINUTE))
    }

    @Test
    fun switchingItOffRemovesTheAlarmAndStopsTheNotification() {
        DailyReminder.setEnabled(context, true)
        DailyReminder.setEnabled(context, false)

        assertNull("nothing may stay scheduled", shadowOf(alarmManager).nextScheduledAlarm)

        ReminderReceiver().onReceive(context, Intent(DailyReminder.ACTION_FIRE))
        assertNull(shadowOf(notificationManager).getNotification(DailyReminder.NOTIFICATION_ID))
    }

    @Test
    fun theTrialFromSettingsFiresInAMinuteAndKeepsTomorrowsAlarm() {
        DailyReminder.setTime(context, 7, 45)
        DailyReminder.setEnabled(context, true)
        DailyReminder.cancel(context)

        DailyReminder.scheduleTest(context, seconds = 60)

        val trial = shadowOf(alarmManager).nextScheduledAlarm
        assertNotNull("the trial must be scheduled", trial)
        val inAMinute = System.currentTimeMillis() + 60_000L
        assertTrue(
            "the trial lands about a minute out, not at the chosen hour",
            kotlin.math.abs(trial!!.triggerAtTime - inAMinute) < 5_000L
        )

        // Firing the trial shows the notification and does not chain another alarm.
        ReminderReceiver().onReceive(
            context,
            Intent(DailyReminder.ACTION_FIRE).putExtra(DailyReminder.EXTRA_TEST, true)
        )
        assertNotNull(shadowOf(notificationManager).getNotification(DailyReminder.NOTIFICATION_ID))
        assertNull("a trial must not take over tomorrow's slot", shadowOf(alarmManager).nextScheduledAlarm)
    }
}
