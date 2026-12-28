package com.example.alarmapp.logic

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import com.example.alarmapp.R
import com.example.alarmapp.data.Alarm
import com.example.alarmapp.ui.AlarmActivity

/**
 * The ringing alarm. Android doesn't let an app open a screen from the background, but it does allow
 * a notification that opens one. The notification also plays the sound, so the alarm rings even when
 * the phone is in use and only a banner is shown.
 */
class AlarmNotification(private val context: Context) {

    private val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun show(alarm: Alarm) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createChannel()
        }

        val openAlarm = PendingIntent.getActivity(
            context,
            alarm.id,
            Intent(context, AlarmActivity::class.java)
                .putExtra(EXTRA_ALARM_ID, alarm.id)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle(alarm.label.ifEmpty { "Alarm" })
            .setContentText("Tap to snooze or dismiss")
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSound(alarmSound(), AudioManager.STREAM_ALARM)
            .setVibrate(VIBRATION)
            .setOngoing(true)
            .setContentIntent(openAlarm)
            .setFullScreenIntent(openAlarm, true)
            .build()

        // Repeats the sound until the notification goes away.
        notification.flags = notification.flags or Notification.FLAG_INSISTENT

        manager.notify(alarm.id, notification)
    }

    fun cancel(alarmId: Int) = manager.cancel(alarmId)

    @RequiresApi(Build.VERSION_CODES.O)
    private fun createChannel() {
        val channel = NotificationChannel(CHANNEL_ID, "Ringing alarms", NotificationManager.IMPORTANCE_HIGH)
        channel.setSound(
            alarmSound(),
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        channel.enableVibration(true)
        channel.vibrationPattern = VIBRATION
        manager.createNotificationChannel(channel)
    }

    private fun alarmSound() = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

    private companion object {
        const val CHANNEL_ID = "ringing_alarms"
        val VIBRATION = longArrayOf(0, 500, 500)
    }
}
