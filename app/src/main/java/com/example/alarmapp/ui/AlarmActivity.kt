package com.example.alarmapp.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alarmapp.logic.AlarmNotification
import com.example.alarmapp.logic.AlarmScheduler
import com.example.alarmapp.logic.EXTRA_ALARM_ID
import com.example.alarmapp.ui.theme.AlarmAppTheme

/** The full-screen Snooze and Dismiss buttons. The sound comes from [AlarmNotification]. */
class AlarmActivity : ComponentActivity() {

    private val alarmId get() = intent.getIntExtra(EXTRA_ALARM_ID, -1)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showOverLockScreen()

        setContent {
            AlarmAppTheme {
                ActiveAlarmScreen(
                    onDismiss = ::stopRinging,
                    onSnooze = ::snooze
                )
            }
        }
    }

    /** Called when another alarm rings while this screen is still open. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    private fun snooze() {
        AlarmScheduler(this).snooze(alarmId)
        stopRinging()
    }

    private fun stopRinging() {
        AlarmNotification(this).cancel(alarmId)
        finish()
    }

    private fun showOverLockScreen() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
    }
}

@Composable
fun ActiveAlarmScreen(onDismiss: () -> Unit, onSnooze: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.primaryContainer) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Alarm Is Ringing!", style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(48.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(0.7f).height(64.dp)
            ) {
                Text("Dismiss", fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onSnooze,
                modifier = Modifier.fillMaxWidth(0.7f).height(64.dp)
            ) {
                Text("Snooze (5 min)", fontSize = 24.sp)
            }
        }
    }
}
