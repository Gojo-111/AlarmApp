package com.example.alarmapp.logic

import com.example.alarmapp.data.Alarm
import java.util.Calendar

/** The next time this alarm should ring, strictly after [now]. */
fun Alarm.nextTriggerTime(now: Calendar = Calendar.getInstance()): Long {
    val next = (now.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    if (next <= now) {
        next.add(Calendar.DAY_OF_YEAR, 1)
    }

    if (isRecurring()) {
        // Calendar counts Sunday as 1, the bitmask counts it as 0.
        while (!isDayEnabled(next.get(Calendar.DAY_OF_WEEK) - 1)) {
            next.add(Calendar.DAY_OF_YEAR, 1)
        }
    }

    return next.timeInMillis
}
