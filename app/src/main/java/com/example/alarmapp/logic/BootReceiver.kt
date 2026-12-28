package com.example.alarmapp.logic

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.alarmapp.data.AlarmDatabase
import kotlinx.coroutines.flow.first

/** Android forgets scheduled alarms on restart, so set them again. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        runAsync {
            val scheduler = AlarmScheduler(context)
            AlarmDatabase.getDatabase(context).alarmDao().getAllAlarms().first()
                .filter { it.isEnabled }
                .forEach(scheduler::schedule)
        }
    }
}
