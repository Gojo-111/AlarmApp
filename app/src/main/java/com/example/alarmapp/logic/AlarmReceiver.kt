package com.example.alarmapp.logic

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.alarmapp.data.AlarmDatabase

const val EXTRA_ALARM_ID = "ALARM_ID"

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = runAsync {
        val dao = AlarmDatabase.getDatabase(context).alarmDao()
        val alarm = dao.getAlarmById(intent.getIntExtra(EXTRA_ALARM_ID, -1)) ?: return@runAsync

        AlarmNotification(context).show(alarm)

        if (alarm.isRecurring()) {
            AlarmScheduler(context).schedule(alarm)
        } else {
            dao.updateAlarm(alarm.copy(isEnabled = false))
        }
    }
}
