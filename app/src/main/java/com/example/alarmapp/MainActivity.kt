package com.example.alarmapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlarmAppTheme {
                val navController = rememberNavController()
                val viewModel: AlarmViewModel = viewModel()
                var editingAlarm by remember { mutableStateOf<Alarm?>(null) }

                NavHost(navController = navController, startDestination = "list") {
                    composable("list") {
                        AlarmListScreen(
                            viewModel = viewModel,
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
}
