package com.example.alarmapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class Alarm(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val label: String,
    val isEnabled: Boolean = true,
    val daysOfWeek: Int = 0 // Bitmask: Sun=1, Mon=2, Tue=4, Wed=8, Thu=16, Fri=32, Sat=64
) {
    fun isRecurring(): Boolean = daysOfWeek != 0
    
    fun isDayEnabled(dayIndex: Int): Boolean {
        // dayIndex 0 (Sunday) to 6 (Saturday)
        return (daysOfWeek and (1 shl dayIndex)) != 0
    }
}
