package com.example.alarmapp.logic

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.alarmapp.data.Alarm
import java.util.Date

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedule(alarm: Alarm) {
        if (alarm.isEnabled) {
            ringAt(alarm.nextTriggerTime(), ringIntent(alarm.id))
        } else {
            cancel(alarm)
        }
    }

    fun snooze(alarmId: Int) {
        ringAt(System.currentTimeMillis() + SNOOZE_MILLIS, snoozeIntent(alarmId))
    }

    fun cancel(alarm: Alarm) {
        alarmManager.cancel(ringIntent(alarm.id))
        alarmManager.cancel(snoozeIntent(alarm.id))
    }

    private fun ringAt(time: Long, intent: PendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            Log.e("AlarmScheduler", "Not allowed to schedule exact alarms")
            return
        }
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, intent)
        Log.d("AlarmScheduler", "Next ring: ${Date(time)}")
    }

    private fun ringIntent(alarmId: Int) = pendingIntent(alarmId, "RING")

    // Its own action, so a snooze doesn't replace the alarm's next regular ring.
    private fun snoozeIntent(alarmId: Int) = pendingIntent(alarmId, "SNOOZE")

    private fun pendingIntent(alarmId: Int, action: String) = PendingIntent.getBroadcast(
        context,
        alarmId,
        Intent(context, AlarmReceiver::class.java).setAction(action).putExtra(EXTRA_ALARM_ID, alarmId),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private companion object {
        const val SNOOZE_MILLIS = 5 * 60 * 1000L
    }
}
