# HyperRoutines

An Android **IF–THEN automation & operating modes** app—similar in spirit to **Samsung Modes & Routines**—designed with dedicated compatibility support for **Xiaomi HyperOS / MIUI**.

## Features

- **Modes & IF–THEN Routines:** Define operating modes and conditional automation rules using a structured trigger-and-action registry (`TriggerAndActionRegistry`).
- **Execution Engine:** Background rule evaluation and action execution (`AutomationExecutionEngine`) backed by a local database (`AutomationDatabase` / `AutomationRepository`) and pre-seeded templates (`DefaultCatalogSeed`).
- **System Integrations:**
  - `AutomationForegroundService` & `AutomationBroadcastReceiver` for reliable event monitoring
  - `HyperNotificationListenerService` for notification-based triggers
  - `HyperQuickSettingsTileService` for Quick Settings tile control
  - `HyperRoutineWidgetProvider` for home-screen widget access
- **HyperOS / MIUI Compatibility:** Dedicated helper (`XiaomiCompatibilityHelper`) and compatibility settings screen (`SettingsAndCompatibilityScreen`) for managing Xiaomi background/autostart permissions.
- **Bilingual UI:** Supports English and Persian (`values-fa`).

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt
├── data/       # Database, models, repository, default routine catalog
├── engine/     # Execution engine, trigger/action registry, Xiaomi compatibility
├── service/    # Foreground service, broadcast receiver, notification listener, QS tile, widget
└── ui/         # Jetpack Compose (Material 3) screens, ViewModel, theme, components
```

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Platform:** Android (`minSdk 24`, `targetSdk 36`, Java 11)

## Build

Open the project in **Android Studio** or build from the command line:

```bash
./gradlew assembleDebug
```
