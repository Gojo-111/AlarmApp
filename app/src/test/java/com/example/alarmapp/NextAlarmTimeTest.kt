package com.example.alarmapp

import com.example.alarmapp.data.Alarm
import com.example.alarmapp.logic.nextTriggerTime
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class NextAlarmTimeTest {

    // Wednesday, 10:00
    private val now = time(2026, Calendar.JULY, 1, 10, 0)

    private val monday = 1 shl 1
    private val wednesday = 1 shl 3
    private val friday = 1 shl 5

    @Test
    fun laterToday() {
        assertNext(time(2026, Calendar.JULY, 1, 10, 30), alarm(10, 30))
    }

    @Test
    fun tomorrowWhenTheTimeHasPassed() {
        assertNext(time(2026, Calendar.JULY, 2, 9, 0), alarm(9, 0))
    }

    @Test
    fun tomorrowWhenTheTimeIsRightNow() {
        assertNext(time(2026, Calendar.JULY, 2, 10, 0), alarm(10, 0))
    }

    @Test
    fun repeatingAlarmRingsTodayIfItStillCan() {
        assertNext(time(2026, Calendar.JULY, 1, 11, 0), alarm(11, 0, wednesday))
    }

    @Test
    fun repeatingAlarmWaitsForTheNextChosenDay() {
        assertNext(time(2026, Calendar.JULY, 3, 9, 0), alarm(9, 0, monday or wednesday or friday))
    }

    @Test
    fun weeklyAlarmWaitsAFullWeekAfterRinging() {
        assertNext(time(2026, Calendar.JULY, 8, 10, 0), alarm(10, 0, wednesday))
    }

    @Test
    fun rollsOverTheEndOfTheYear() {
        val newYearsEve = time(2026, Calendar.DECEMBER, 31, 23, 0)
        val expected = time(2027, Calendar.JANUARY, 1, 7, 0)
        assertEquals(expected.timeInMillis, alarm(7, 0).nextTriggerTime(newYearsEve))
    }

    private fun assertNext(expected: Calendar, alarm: Alarm) =
        assertEquals(expected.timeInMillis, alarm.nextTriggerTime(now))

    private fun alarm(hour: Int, minute: Int, days: Int = 0) =
        Alarm(hour = hour, minute = minute, label = "", daysOfWeek = days)

    private fun time(year: Int, month: Int, day: Int, hour: Int, minute: Int): Calendar =
        Calendar.getInstance().apply {
            clear()
            set(year, month, day, hour, minute)
        }
}
