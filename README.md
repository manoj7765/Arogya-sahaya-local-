# Arogya-Sahaya Local

Kotlin Android app for a localized medication and wellness tracker for rural/elderly healthcare support.

## Implemented Features

- Medical profile with name, age, chronic conditions, and emergency contact.
- Pill reminder form for morning, afternoon, and night medicine schedules.
- Medicine intake history with **Taken** and **Missed** tracking.
- Exact `AlarmManager` reminders with notification channel and boot rescheduling.
- ASHA Connect screen with simulated local health camp calendar entries.
- Vital log for BP, heart rate, and optional glucose.
- 7-day trend graph using MPAndroidChart.
- Local Room database with DAO and Repository pattern.
- Premium high-contrast UI with large fonts, rounded controls, and polished dashboard cards.
- SOS mode with simulated emergency alert.

## Tech Stack

- Kotlin
- Android Gradle Plugin
- Room Database
- Medicine intake history table
- AlarmManager notifications
- MPAndroidChart

## Open and Run in Android Studio

1. Open Android Studio.
2. Select **File > Open**.
3. Choose this project folder:
   `C:\Users\admin\Documents\Codex\2026-05-07\files-mentioned-by-the-user-whatsapp\ArogyaSahayaLocal_FINAL_CORRECTED`
4. Let Android Studio finish **Gradle Sync**. If prompted, install the required SDK/build tools and Kotlin plugin updates.
5. Open **Device Manager** and create an emulator, for example:
   - Pixel 6 or Pixel 7
   - API 35 or newer system image
6. Click **Run**.
7. On first launch, allow notification permission.
8. If Android opens exact alarm permission settings, allow alarms for the app so medicine reminders can trigger accurately.

## Important Project Files

- `app/src/main/java/com/example/arogyasahayalocal/MainActivity.kt`
- `app/src/main/java/com/example/arogyasahayalocal/data/AppRepository.kt`
- `app/src/main/java/com/example/arogyasahayalocal/data/AppDatabase.kt`
- `app/src/main/java/com/example/arogyasahayalocal/data/entity/MedicineIntakeHistory.kt`
- `app/src/main/java/com/example/arogyasahayalocal/util/ReminderScheduler.kt`
- `app/src/main/java/com/example/arogyasahayalocal/receivers/ReminderReceiver.kt`
- `app/src/main/AndroidManifest.xml`

## Troubleshooting

- If Gradle Sync says SDK 35 is missing, open **Tools > SDK Manager** and install **Android SDK Platform 35**.
- If MPAndroidChart does not download, check that Android Studio has internet access and that `https://jitpack.io` is reachable.
- If notifications do not show on Android 13+, confirm notification permission is allowed in emulator app settings.
- If exact reminders do not trigger in Doze, confirm **Alarms & reminders** permission is enabled for this app.
