# Wizhy Calendar

**A professional, offline-first Android calendar application by Wizhy Studio.**

[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](https://android.com)
[![Language](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-purple.svg)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/badge/License-Proprietary-red.svg)](LICENSE)

---

## About

Wizhy Calendar is a fast, polished, offline-first Android calendar application. It helps you manage your personal and professional schedules without requiring an account, a backend server, or an internet connection.

### Key features (V1)

- **Four calendar views:** Month, Week, Day, and Agenda
- **Full event management:** Create, edit, delete events with titles, descriptions, locations, colors, and categories
- **Recurring events:** Daily, weekly, monthly, yearly, with custom intervals and exception handling
- **Event reminders:** Native Android notifications with reliable exact alarm scheduling
- **Multiple local calendars:** Create and manage personal, work, family, or custom calendars
- **Device calendar integration:** Optionally view and write events to Android device calendars
- **Home-screen widget:** See today's date and upcoming events at a glance
- **ICS import/export:** Import and export events in the standard iCalendar format
- **Search:** Find events by title, description, or location
- **Themes:** Light, dark, and follow-system theme support
- **Privacy-first:** No ads, no account required, no data sent to servers

---

## Technology Stack

| Component | Technology |
|---|---|
| Language | Kotlin 2.0+ |
| UI Framework | Jetpack Compose |
| Design System | Material 3 |
| Architecture | MVVM + Repository |
| Navigation | Navigation Compose 2.8+ |
| Local Database | Room |
| Preferences | DataStore |
| Async | Kotlin Coroutines + Flow |
| Reminder Scheduling | AlarmManager (`USE_EXACT_ALARM`) |
| Widget | Jetpack Glance |
| DI | Hilt |
| Testing | JUnit 5, MockK, Compose UI Test |
| Min SDK | Android 8.0 (API 26) |
| Target SDK | Android 16 (API 36) |

---

## Application Identity

| Property | Value |
|---|---|
| **Application ID** | `in.wizhy.calendar` |
| **Developer** | Wizhy Studio |
| **Category** | Productivity / Calendar |
| **Store** | Google Play |

---

## Repository Structure

```
Calendar-App/
├── app/                          # Android application module
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/in/wizhy/calendar/
│   │   │   │   ├── ui/           # Compose screens and components
│   │   │   │   ├── viewmodel/    # ViewModels
│   │   │   │   ├── domain/       # Use cases and business logic
│   │   │   │   ├── data/         # Repositories, Room, Calendar Provider
│   │   │   │   ├── reminder/     # Alarm scheduling and notifications
│   │   │   │   ├── widget/       # Glance home-screen widget
│   │   │   │   ├── ics/          # ICS import/export
│   │   │   │   └── di/           # Hilt dependency injection modules
│   │   │   └── res/              # Resources
│   │   ├── test/                 # Unit tests
│   │   └── androidTest/          # Instrumented and UI tests
│   └── build.gradle.kts
├── docs/                         # Project documentation
│   ├── PRD.md
│   ├── FEATURE_SCOPE.md
│   ├── ARCHITECTURE.md
│   ├── DESIGN_SYSTEM.md
│   ├── DATA_MODEL.md
│   ├── CALENDAR_SYNC_DESIGN.md
│   ├── RECURRENCE_AND_REMINDERS.md
│   ├── PERMISSIONS_AND_PRIVACY.md
│   ├── DEVELOPMENT_ROADMAP.md
│   ├── CHANGELOG.md
│   ├── TEST_PLAN.md
│   ├── QA_REPORT.md
│   ├── KNOWN_ISSUES.md
│   ├── RELEASE_CHECKLIST.md
│   └── GOOGLE_PLAY_PREPARATION.md
├── .gitignore
└── README.md
```

---

## How to Build

### Prerequisites

- Android Studio Ladybug (2024.2) or later
- JDK 17
- Android SDK with API 36

### Clone

```bash
git clone https://github.com/wizhy-studio/Calendar-App.git
cd Calendar-App
```

### Build debug APK

```bash
./gradlew assembleDebug
```

### Build release AAB

```bash
./gradlew bundleRelease
```

> Note: Release builds require a configured signing key. See `docs/RELEASE_CHECKLIST.md`.

### Install on device

```bash
./gradlew installDebug
```

Or using the Android CLI:

```bash
android run
```

---

## How to Run Tests

### Unit tests

```bash
./gradlew test
```

### Instrumented tests

```bash
./gradlew connectedAndroidTest
```

### Specific test class

```bash
./gradlew test --tests "in.wizhy.calendar.domain.recurrence.RecurrenceExpanderTest"
```

---

## Development Status

| Phase | Name | Status |
|---|---|---|
| Phase 1 | Project Audit, PRD and Architecture | ✅ Complete |
| Phase 2 | Design System and Application Shell | ⏳ Pending |
| Phase 3 | Month Calendar and Date Navigation | ⏳ Pending |
| Phase 4 | Event Management and Event Details | ⏳ Pending |
| Phase 5 | Week, Day and Agenda Views | ⏳ Pending |
| Phase 6 | Recurrence and Reminders | ⏳ Pending |
| Phase 7 | Multiple Calendars, Device Integration and Search | ⏳ Pending |
| Phase 8 | Settings, Widget, Import/Export and Polish | ⏳ Pending |
| Phase 9 | Full Integration, QA and Security | ⏳ Pending |
| Phase 10 | Production Readiness and Google Play Preparation | ⏳ Pending |

---

## Privacy

Wizhy Calendar stores all data locally on your device. No data is transmitted to any external server. No account is required. No analytics or advertising SDKs are included.

See [`docs/PERMISSIONS_AND_PRIVACY.md`](docs/PERMISSIONS_AND_PRIVACY.md) for complete details.

---

## License

Proprietary — Wizhy Studio. All rights reserved.
