package com.example.alarmapp.logic

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.alarmapp.ui.AlarmActivity

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra("ALARM_ID", -1)
        Log.d("AlarmReceiver", "Alarm triggered! ID: $alarmId")

        if (alarmId != -1) {
            val fullScreenIntent = Intent(context, AlarmActivity::class.java).apply {
                putExtra("ALARM_ID", alarmId)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            context.startActivity(fullScreenIntent)
        }
    }
}
