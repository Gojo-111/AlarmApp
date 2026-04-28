package com.example.alarmapp.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alarmapp.data.Alarm
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAlarmScreen(
    initialAlarm: Alarm?,
    onSave: (Alarm) -> Unit,
    onBack: () -> Unit
) {
    var hour by remember { mutableStateOf(initialAlarm?.hour ?: 12) }
    var minute by remember { mutableStateOf(initialAlarm?.minute ?: 0) }
    var label by remember { mutableStateOf(initialAlarm?.label ?: "") }
    var daysOfWeek by remember { mutableStateOf(initialAlarm?.daysOfWeek ?: 0) }

    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (initialAlarm == null) "Add Alarm" else "Edit Alarm") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Cancel") }
                },
                actions = {
                    Button(onClick = {
                        val alarm = Alarm(
                            id = initialAlarm?.id ?: 0,
                            hour = hour,
                            minute = minute,
                            label = label,
                            daysOfWeek = daysOfWeek,
                            isEnabled = true
                        )
                        onSave(alarm)
                    }) {
                        Text("Save")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = String.format(Locale.getDefault(), "%02d:%02d", hour, minute),
                fontSize = 64.sp,
                modifier = Modifier.padding(vertical = 32.dp)
            )
            
            Button(onClick = {
                TimePickerDialog(context, { _, h, m ->
                    hour = h
                    minute = m
                }, hour, minute, true).show()
            }) {
                Text("Select Time")
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Label") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("Repeat on:", style = MaterialTheme.typography.titleMedium)
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val days = listOf("S", "M", "T", "W", "T", "F", "S")
                for (i in 0..6) {
                    val isSelected = (daysOfWeek and (1 shl i)) != 0
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            daysOfWeek = if (isSelected) {
                                daysOfWeek and (1 shl i).inv()
                            } else {
                                daysOfWeek or (1 shl i)
                            }
                        },
                        label = { Text(days[i]) }
                    )
                }
            }
        }
    }
}
