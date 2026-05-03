# Garmin Trainer

Garmin Trainer is a production-ready Android app built with Kotlin + Jetpack Compose that reads Garmin-originated workout data from **Android Health Connect**.

## Features (MVP)
- Health Connect permission flow on first launch
- Reads last 30 days of workouts from Health Connect
- Filters running sessions only
- Dashboard stats for last 7 days:
  - Total distance
  - Number of runs
  - Average pace
  - Last run date
- Recent runs list with date, distance, duration, pace, and calories
- Pull-to-refresh
- Empty state and permission denied state

## Tech Stack
- Kotlin
- Jetpack Compose (Material 3)
- MVVM + Repository
- Coroutines
- Health Connect SDK
- StateFlow

## Run Locally
1. Open this project in Android Studio (latest stable).
2. Let Gradle sync.
3. Ensure Health Connect is installed on your Android phone and Garmin Connect has synced workouts into it.
4. Run the app on a physical device (recommended) with Android 15.
5. Grant Health Connect permissions when prompted.

## Notes
- Data source is Health Connect only.
- No fake or seeded data is used.
