# Alarm Clock Android Application

A complete, modern Android alarm clock application built with Kotlin, Jetpack Compose, and MVVM architecture.

## 🚀 Features

- **MVVM Architecture**: Clean separation of concerns using ViewModel, LiveData/StateFlow, and Repository patterns.
- **Jetpack Compose UI**: 100% declarative UI built with Material 3 components.
- **Alarm Management**:
  - Create, edit, and delete alarms.
  - Enable/disable alarms with a simple toggle.
  - Set recurring alarms for specific days of the week.
- **Robust Scheduling**:
  - Uses `AlarmManager` with exact scheduling (`setExactAndAllowWhileIdle`).
  - Alarms trigger even when the app is closed or the device is in Doze mode.
- **Active Alarm UI**:
  - Full-screen activity that appears over the lock screen.
  - Plays the default system alarm sound and vibrates.
  - Includes Snooze (5 minutes) and Dismiss functionality.
- **Resilience**:
  - Automatically reschedules all active alarms after a device reboot using a `BroadcastReceiver`.

## 🛠 Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Database**: Room (for local persistence)
- **Architecture**: MVVM
- **Navigation**: Jetpack Compose Navigation
- **Asynchronous Work**: Kotlin Coroutines & Flow
- **Dependency Management**: Gradle Version Catalog (`libs.versions.toml`)

## 📂 Project Structure

- `com.example.alarmapp.data`: Room entities (`Alarm`), DAO, and Database configuration.
- `com.example.alarmapp.logic`: Core business logic including `AlarmScheduler`, `AlarmReceiver`, and `BootReceiver`.
- `com.example.alarmapp.ui`: 
  - `AlarmViewModel`: Manages UI state and coordinates between data and logic layers.
  - `screens/`: Compose screens for the Alarm List and Add/Edit flows.
  - `AlarmActivity`: The dedicated activity for triggered alarms.

## 🧪 Testing

- **Unit Tests**: Found in `app/src/test`. Includes logic verification for bitmask day calculations and recurrence logic.
- **UI Tests**: Found in `app/src/androidTest`. Verifies navigation flows and UI component presence using the Compose Testing library.

## ⚙️ Requirements

- Android Studio Ladybug (or newer)
- Minimum SDK: 24 (Android 7.0)
- Target SDK: 36 (Android 15)

## 📝 How Alarm Scheduling Works

1. **Scheduling**: When an alarm is saved or enabled, the `AlarmScheduler` calculates the next trigger time (in milliseconds) based on the current time and selected recurring days.
2. **Registration**: It uses `AlarmManager.setExactAndAllowWhileIdle` to register a `PendingIntent` that targets the `AlarmReceiver`.
3. **Triggering**: At the scheduled time, the system broadcasts the intent. The `AlarmReceiver` catches it and starts `AlarmActivity`.
4. **Active UI**: `AlarmActivity` uses `setShowWhenLocked(true)` and `setTurnScreenOn(true)` to ensure the user sees the alarm immediately, even if the device is locked.
