# Finance Tracker

A native Android app for tracking personal income, expenses, and notes. Data stays on the device in a local Room database, with optional JSON backup and restore.

**Package:** `com.techbyte.cashapp`  
**Version:** `1.0.0`  
**Currency:** LKR (Sri Lankan Rupee)

## Features

- **Dashboard** with available balance, projected balance, pending totals, period filters, and recent transactions
- **Income** records with pending or received status
- **Expenses** with categories, pending or paid status, and monthly or custom date filters
- **Notes** for related personal records
- **Settings** for dark theme and local JSON backup/restore
- Offline-first storage with no account, cloud sync, or network permission

Available balance uses received income minus paid expenses. Projected balance also includes pending income and pending expenses. Month and custom-date filters affect period totals and lists. Available balance stays all-time.

## Tech stack

- Kotlin
- Jetpack Compose and Material 3
- Navigation Compose
- Room
- DataStore Preferences
- Kotlin Coroutines and Flow
- Gradle (Kotlin DSL)

## Requirements

- Android Studio Ladybug (2024.2) or newer
- JDK 17
- Android SDK 36
- A device or emulator running Android 8.0 (API 26) or higher

## Getting started

1. Clone the repository:

   ```bash
   git clone https://github.com/Ammaramd22/FinanceTracker.git
   cd FinanceTracker
   ```

2. Create a `local.properties` file in the project root and point it at your Android SDK. Android Studio usually creates this file automatically:

   ```properties
   sdk.dir=C\:\\Users\\you\\AppData\\Local\\Android\\Sdk
   ```

3. Open the project in Android Studio and wait for Gradle sync to finish.

4. Run the `app` configuration on a device or emulator.

### Command line

On Windows:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
```

On macOS or Linux:

```bash
./gradlew assembleDebug
./gradlew installDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

## Tests

Unit tests cover balance and period calculations:

```powershell
.\gradlew.bat test
```

Instrumented tests require a connected device or emulator:

```powershell
.\gradlew.bat connectedAndroidTest
```

## Release build

Release signing is optional and local. Keep your keystore and `keystore.properties` on your machine; they are gitignored.

1. Place your keystore in the project root.
2. Create `keystore.properties` from the following template:

   ```properties
   storeFile=your-release.jks
   storePassword=YOUR_STORE_PASSWORD
   keyAlias=YOUR_KEY_ALIAS
   keyPassword=YOUR_KEY_PASSWORD
   ```

3. Build the signed release APK:

   ```powershell
   .\gradlew.bat assembleRelease
   ```

If `keystore.properties` is missing, the release build still runs without a custom signing config.

## Project structure

```text
app/src/main/java/com/techbyte/cashapp/
  data/           Room database, repositories, backup, and settings
  domain/         Models and balance calculations
  ui/             Compose screens and view models
  util/           Currency and date formatting
app/src/test/     Unit tests
app/src/androidTest/  Instrumented tests
```

## Backup format

Settings can export and restore a JSON backup named `finance-tracker-backup.json`. Restore replaces current income, expenses, categories, and notes after confirmation. Backup files are created and selected by the user; the app does not upload them.

## Privacy

Finance Tracker stores records only on the device. Android Auto Backup is disabled in the manifest. Keep exported JSON files in a location you control.

## License

No license file is included in this repository. All rights remain with the author.
