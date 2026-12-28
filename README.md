# AlarmApp

[![Android CI](https://github.com/Gojo-111/AlarmApp/actions/workflows/android.yml/badge.svg)](https://github.com/Gojo-111/AlarmApp/actions/workflows/android.yml)

A simple alarm clock for Android, written in Kotlin with Jetpack Compose.

You can add, edit and delete alarms, switch them on and off, and repeat them on the days you pick. When one rings, you can dismiss it or snooze it for 5 minutes.

## How it works

Alarms are saved on the phone in a Room database. When you save one, the app works out the next time it should ring and hands that to Android's `AlarmManager`, which wakes the app up even if it's closed.

When the time comes:

1. `AlarmReceiver` wakes up and shows a notification that plays the alarm sound.
2. If the phone is locked, the notification opens a full-screen page with Snooze and Dismiss. If you're using the phone, you get a banner to tap instead.
3. A repeating alarm gets scheduled for its next day. A one-time alarm turns itself off.

The app uses a notification because Android 10 and newer don't let an app open a screen while it's in the background. This also means alarms can't ring if notifications are turned off, so the app shows a warning when they are.

Android forgets scheduled alarms when the phone restarts. `BootReceiver` sets them again.

## Where things are

Everything is in `app/src/main/java/com/example/alarmapp`:

- `data`: the `Alarm` class and the database
- `logic`: scheduling, ringing, and restarts
- `ui`: the screens and the view model

`NextAlarmTime.kt` is a good place to start. It decides when an alarm rings next, and most of the tests are about it.

## Run it

Open the project in Android Studio and press Run. It needs Android 7.0 or newer.

To run the tests:

```
./gradlew test                   # on your computer
./gradlew connectedAndroidTest   # needs a phone or emulator
```

## Limits

- Snooze is always 5 minutes.
- Every alarm uses the phone's default alarm sound.
- If you change time zone, alarms keep the old time until you save them again or restart the phone.

## License

[MIT](LICENSE)
