# Wizhy Calendar — Technical Architecture

**Version:** 1.0  
**Date:** 2026-11-28  
**Status:** Approved for implementation

---

## 1. Architecture Overview

Wizhy Calendar uses **MVVM (Model-View-ViewModel)** with a **Repository pattern** and a clean **layered architecture**. Business logic is fully decoupled from the UI layer. This makes the codebase testable, maintainable, and extensible.

```
┌────────────────────────────────────────────────────┐
│                    UI LAYER                        │
│  Jetpack Compose Screens + ViewModels              │
├────────────────────────────────────────────────────┤
│                  DOMAIN LAYER                      │
│  Use Cases / Business Logic / Recurrence Engine    │
├────────────────────────────────────────────────────┤
│                   DATA LAYER                       │
│  Repositories  ←→  Room DB  ←→  Calendar Provider │
├────────────────────────────────────────────────────┤
│              CROSS-CUTTING CONCERNS                │
│  Reminder Scheduler  │  DataStore  │  ICS Parser   │
└────────────────────────────────────────────────────┘
```

---

## 2. Technology Stack

| Component | Technology | Version (target) |
|---|---|---|
| Language | Kotlin | 2.0+ |
| UI Framework | Jetpack Compose | BOM 2025.x |
| Design System | Material 3 | Latest stable |
| Architecture | MVVM + Repository | — |
| Navigation | Navigation Compose | 2.8+ |
| Local Database | Room | 2.7+ |
| Preferences | DataStore Preferences | 1.1+ |
| Async | Kotlin Coroutines + Flow | 1.9+ |
| Reminder Scheduling | AlarmManager + WorkManager | — |
| Widget | Jetpack Glance | 1.1+ |
| DI | Hilt | 2.52+ |
| Testing | JUnit 5, MockK, Compose UI Test | — |
| Linting | ktlint | — |
| Build | Gradle (Kotlin DSL) | — |
| Min SDK | Android 8.0 (API 26) | — |
| Target SDK | Android 16 (API 36) | — |

> **Note on Hilt:** Dependency injection via Hilt is included because it meaningfully reduces boilerplate for ViewModel factories, repository injection, and test doubles. If scope is a concern, it can be replaced with manual DI in a later review.

---

## 3. Module Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/in/wizhy/calendar/
│   │   │   ├── WizhyCalendarApp.kt           # Application class
│   │   │   ├── MainActivity.kt               # Single activity host
│   │   │   │
│   │   │   ├── ui/                           # UI LAYER
│   │   │   │   ├── theme/                    # Design system tokens
│   │   │   │   ├── navigation/               # Nav graph + routes
│   │   │   │   ├── screens/
│   │   │   │   │   ├── calendar/             # Month/Week/Day views
│   │   │   │   │   ├── agenda/               # Agenda view
│   │   │   │   │   ├── event/                # Create / Edit / Detail
│   │   │   │   │   ├── calendars/            # Calendar management
│   │   │   │   │   ├── search/               # Search screen
│   │   │   │   │   └── settings/             # Settings screen
│   │   │   │   └── components/               # Shared Compose components
│   │   │   │
│   │   │   ├── viewmodel/                    # ViewModels per screen
│   │   │   │
│   │   │   ├── domain/                       # DOMAIN LAYER
│   │   │   │   ├── model/                    # Domain models (pure Kotlin)
│   │   │   │   ├── usecase/                  # Use cases
│   │   │   │   └── recurrence/               # Recurrence expansion engine
│   │   │   │
│   │   │   ├── data/                         # DATA LAYER
│   │   │   │   ├── local/
│   │   │   │   │   ├── db/                   # Room database
│   │   │   │   │   ├── entity/               # Room entities
│   │   │   │   │   ├── dao/                  # DAOs
│   │   │   │   │   └── mapper/               # Entity ↔ Domain mappers
│   │   │   │   ├── provider/                 # Android Calendar Provider
│   │   │   │   └── repository/               # Repository implementations
│   │   │   │
│   │   │   ├── reminder/                     # Reminder scheduling
│   │   │   │   ├── ReminderScheduler.kt
│   │   │   │   ├── AlarmReceiver.kt
│   │   │   │   └── BootReceiver.kt
│   │   │   │
│   │   │   ├── widget/                       # Glance home-screen widget
│   │   │   │
│   │   │   ├── ics/                          # ICS import/export
│   │   │   │
│   │   │   └── di/                           # Hilt modules
│   │   │
│   │   └── res/                              # Resources
│   ├── test/                                 # Unit tests
│   └── androidTest/                          # Instrumented / UI tests
└── build.gradle.kts
```

---

## 4. UI Layer

### 4.1 Single Activity

The app uses **one Activity** (`MainActivity`) hosting the Compose Navigation graph. All screens are composable destinations.

### 4.2 Navigation

Navigation uses **Navigation Compose** with a typed-route approach (Kotlin Serializable route objects from Navigation 2.8+).

**Bottom Navigation destinations:**

| Tab | Screen |
|---|---|
| Calendar | Month / Week / Day view (toggled via top bar) |
| Agenda | Upcoming events list |
| Calendars | Calendar management |
| Settings | App settings |

**Additional navigable screens:**

- Event Detail
- Create Event / Edit Event
- Search
- Device Calendar Integration
- Import / Export
- Permission explanation screens

### 4.3 ViewModel pattern

Each screen has a corresponding ViewModel. ViewModels:
- Expose `StateFlow<UiState>` to the screen.
- Expose `SharedFlow<UiEvent>` for one-time events (navigation, snackbars).
- Never reference Android `Context` directly (except via Hilt-provided application context where needed).
- Delegate all business logic to use cases.

---

## 5. Domain Layer

### 5.1 Domain Models

Domain models are plain Kotlin data classes, independent of Room or any Android API:

```kotlin
data class CalendarEvent(
    val id: Long,
    val title: String,
    val description: String?,
    val startInstant: Instant,       // Timed events: UTC Instant
    val endInstant: Instant,
    val startDate: LocalDate?,       // All-day events only
    val endDate: LocalDate?,
    val isAllDay: Boolean,
    val location: String?,
    val calendarId: Long,
    val colorKey: EventColor,
    val recurrenceRule: RecurrenceRule?,
    val reminders: List<ReminderOffset>,
    val sourceType: EventSource       // LOCAL or DEVICE
)

enum class EventSource { LOCAL, DEVICE }
```

### 5.2 Use Cases

One use case per business action:

| Use Case | Responsibility |
|---|---|
| `GetEventsForDateRangeUseCase` | Expand recurring events, return instances in a date window |
| `CreateEventUseCase` | Validate + persist + schedule reminders |
| `UpdateEventUseCase` | Update (single / this+future / all) + reschedule |
| `DeleteEventUseCase` | Delete (single / this+future / all) + cancel reminders |
| `GetCalendarsUseCase` | List all local + device calendars |
| `SearchEventsUseCase` | Full-text search over local events |
| `ImportIcsUseCase` | Parse and import .ics file |
| `ExportIcsUseCase` | Generate .ics content for export |

### 5.3 Recurrence Engine

See `docs/RECURRENCE_AND_REMINDERS.md` for the detailed recurrence model.

The engine is a pure Kotlin class with no Android dependencies, fully unit-testable:

```kotlin
class RecurrenceExpander {
    fun expand(
        rule: RecurrenceRule,
        dtStart: LocalDateTime,
        windowStart: LocalDate,
        windowEnd: LocalDate,
        exceptions: Set<LocalDate>
    ): List<LocalDateTime>
}
```

---

## 6. Data Layer

### 6.1 Repository interfaces (domain-defined)

```kotlin
interface EventRepository {
    fun observeEventsInWindow(start: Instant, end: Instant): Flow<List<CalendarEvent>>
    suspend fun getEventById(id: Long): CalendarEvent?
    suspend fun insertEvent(event: CalendarEvent): Long
    suspend fun updateEvent(event: CalendarEvent)
    suspend fun deleteEvent(id: Long)
    suspend fun searchEvents(query: String): List<CalendarEvent>
}

interface CalendarRepository {
    fun observeCalendars(): Flow<List<WizhyCalendar>>
    suspend fun createCalendar(calendar: WizhyCalendar): Long
    suspend fun updateCalendar(calendar: WizhyCalendar)
    suspend fun deleteCalendar(id: Long)
}
```

### 6.2 Repository implementations

Each interface has one implementation in the data layer, composing local Room DAOs and the Android Calendar Provider (for device integration).

### 6.3 Source of truth

- **Local Wizhy events** → Room database is the source of truth.
- **Device calendar events** → Android Calendar Provider is the source of truth; they are read (and optionally written) through the provider, never duplicated into Room.
- **External event mapping** → A `DeviceEventMapping` table in Room tracks provider event IDs used for update/delete operations.

---

## 7. Reminder Scheduling Architecture

### 7.1 Strategy

Wizhy Calendar is a **calendar application** — its core use case is time-sensitive event reminders. This qualifies it for `USE_EXACT_ALARM` under Google Play policy.

**Decision:** Use `USE_EXACT_ALARM` (auto-granted, cannot be revoked) rather than `SCHEDULE_EXACT_ALARM` (requires user to manually enable in Settings → Alarms & Reminders).

This provides reliable reminder delivery and eliminates the unreliable permission dialog flow.

**Justification:** Wizhy Calendar's core functionality is scheduling and reminding users of time-specific events. This matches the documented `USE_EXACT_ALARM` use case per Android documentation and Google Play policy.

### 7.2 Scheduling flow

```
Event saved
    → ReminderScheduler.scheduleForEvent(event)
        → AlarmManager.setExactAndAllowWhileIdle(...)
            → fires AlarmReceiver (BroadcastReceiver)
                → posts Android Notification
                    → tap → opens EventDetailScreen
```

### 7.3 Reliability handling

| Scenario | Handling |
|---|---|
| Device reboot | `BootReceiver` reschedules all future reminders |
| App update | `BootReceiver` reschedules all future reminders |
| Event edit | Old alarm cancelled, new alarm scheduled |
| Event delete | Alarm cancelled |
| Time zone change | `ACTION_TIMEZONE_CHANGED` broadcast reschedules |
| System time change | `ACTION_TIME_CHANGED` broadcast reschedules |
| Recurrence rule change | All future occurrence alarms recalculated |

### 7.4 Notification channels

| Channel ID | Purpose | Importance |
|---|---|---|
| `wizhy_reminders` | Event reminder notifications | HIGH |
| `wizhy_sync` | Background sync status (future) | LOW |

---

## 8. Home-Screen Widget

**Technology:** Jetpack Glance 1.1+

The widget uses `GlanceAppWidget` with `GlanceSizeMode.Responsive` to adapt between small (2×2) and medium (4×2) configurations.

**Update triggers:**
- Event insert, update, or delete (via `GlanceAppWidgetManager.updateAll()`)
- Periodic `WorkManager` job (once per hour max)

**Data source:** Widget reads directly from Room via a coroutine in `provideGlance`. No separate widget database.

---

## 9. ICS Import/Export

- Parser: Custom Kotlin parser implementing RFC 5545 for the subset of properties needed (VEVENT, DTSTART, DTEND, RRULE, EXDATE, SUMMARY, DESCRIPTION, LOCATION).
- Import: Android Storage Access Framework (SAF) — no `READ_EXTERNAL_STORAGE` required.
- Export: SAF `ACTION_CREATE_DOCUMENT` — no `WRITE_EXTERNAL_STORAGE` required.
- Duplicate detection: Based on UID field in imported ICS.
- Malformed file handling: Show error dialog, do not crash, do not partial-import.

---

## 10. Build Configuration

```kotlin
// app/build.gradle.kts
android {
    compileSdk = 36
    defaultConfig {
        applicationId = "in.wizhy.calendar"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}
```

---

## 11. Testing Strategy

| Level | Framework | Coverage target |
|---|---|---|
| Unit tests | JUnit 5 + MockK | Business logic, recurrence engine, mappers |
| Integration tests | Room in-memory DB | Repository operations, migrations |
| UI tests | Compose UI Testing | Critical user flows |
| Journey tests | android CLI | On-device end-to-end |

---

*Architecture is subject to refinement during implementation. Significant changes require documentation update.*
