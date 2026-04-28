package com.example.alarmapp

import com.example.alarmapp.data.Alarm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.*

class AlarmLogicTest {

    @Test
    fun testAlarmRecurringLogic() {
        val alarm = Alarm(
            hour = 10,
            minute = 30,
            label = "Test",
            daysOfWeek = 2 // Monday only
        )
        
        assertTrue(alarm.isRecurring())
        assertTrue(alarm.isDayEnabled(1)) // Monday
        assertEquals(false, alarm.isDayEnabled(0)) // Sunday
    }

    @Test
    fun testBitmask() {
        // Mon (2) + Wed (8) = 10
        val daysOfWeek = (1 shl 1) or (1 shl 3)
        assertEquals(10, daysOfWeek)
        
        val alarm = Alarm(hour = 8, minute = 0, label = "", daysOfWeek = daysOfWeek)
        assertTrue(alarm.isDayEnabled(1))
        assertTrue(alarm.isDayEnabled(3))
        assertTrue(!alarm.isDayEnabled(2))
    }
}
