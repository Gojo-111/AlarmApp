package com.example.alarmapp

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.alarmapp.data.Alarm
import com.example.alarmapp.ui.AlarmViewModel
import com.example.alarmapp.ui.screens.AddEditAlarmScreen
import com.example.alarmapp.ui.screens.AlarmListScreen
import com.example.alarmapp.ui.theme.AlarmAppTheme

class MainActivity : ComponentActivity() {

    private var notificationsAllowed by mutableStateOf(true)

    private val askForNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { notificationsAllowed = it }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            askForNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            AlarmAppTheme {
                val navController = rememberNavController()
                val viewModel: AlarmViewModel = viewModel()
                var editingAlarm by rememberSaveable { mutableStateOf<Alarm?>(null) }

                NavHost(navController = navController, startDestination = "list") {
                    composable("list") {
                        AlarmListScreen(
                            viewModel = viewModel,
                            notificationsAllowed = notificationsAllowed,
                            onOpenSettings = ::openAppSettings,
                            onAddAlarm = {
                                editingAlarm = null
                                navController.navigate("add_edit")
                            },
                            onEditAlarm = { alarm ->
                                editingAlarm = alarm
                                navController.navigate("add_edit")
                            }
                        )
                    }
                    composable("add_edit") {
                        AddEditAlarmScreen(
                            initialAlarm = editingAlarm,
                            onSave = { alarm ->
                                if (editingAlarm == null) {
                                    viewModel.addAlarm(alarm)
                                } else {
                                    viewModel.updateAlarm(alarm)
                                }
                                navController.popBackStack()
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        notificationsAllowed = NotificationManagerCompat.from(this).areNotificationsEnabled()
    }

    private fun openAppSettings() = startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
    )
}
