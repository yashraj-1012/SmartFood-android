# SmartFood Android

SmartFood is a native Android nutrition and meal-logging app built with Kotlin and Jetpack Compose.

## Current functionality

- Log a meal from the built-in food picker and choose serving quantity.
- Save meal records locally on the device using SharedPreferences.
- View a date-based meal journal with daily calorie and macro totals.
- Open a meal detail screen and delete a saved meal.
- View dashboard calorie and macro totals calculated from meals logged today.
- Save profile details and basic notification/summary preferences locally.
- Device management is currently a demo/offline screen; camera and hardware pairing are not implemented.

## Tech stack

- Kotlin
- Jetpack Compose + Material 3
- Navigation Compose
- AndroidX lifecycle
- SharedPreferences for the current local persistence layer

## Build

Open the project in Android Studio and allow Gradle sync to finish.

On Windows PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

On macOS/Linux:

```bash
./gradlew testDebugUnitTest assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Data and limitations

Meal, profile, and preference data are stored locally on the device. They are not synced to a cloud account or backend. The current meal logger supports one selected food per meal entry; multi-food meal composition, a complete searchable nutrition database, real reminders, dark theme application, and hardware/camera integration remain future work.

## Development

Keep each screen in its own package/file, keep reusable UI in `components`, and keep persistence behind repository interfaces. Do not commit local IDE workspace files, build outputs, or signing credentials.
