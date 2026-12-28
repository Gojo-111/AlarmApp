package com.example.alarmapp.logic

import android.content.BroadcastReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Runs [work] in the background and keeps the app alive until it finishes. */
fun BroadcastReceiver.runAsync(work: suspend () -> Unit) {
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
        try {
            work()
        } finally {
            pendingResult.finish()
        }
    }
}
