# Wizhy Calendar — Changelog

**Format:** [Semantic Versioning](https://semver.org) | Date: ISO 8601

---

## [1.0.0] — 2026-11-28 — Phase 10 Complete (Release Candidate)

### Added & Finalized
- Custom adaptive launcher icon (Indigo `#4F46E5` background + white/indigo calendar vector glyph)
- Release build configuration with R8 minification (`isMinifyEnabled = true`), resource shrinking (`isShrinkResources = true`), `proguard-rules.pro` (Room + Kotlin Serialization keep rules), and `keystore.properties` signing support
- Set `android:allowBackup="false"` in `AndroidManifest.xml` for user calendar data privacy
- Added `docs/PRIVACY_POLICY.md` and finalized `docs/GOOGLE_PLAY_PREPARATION.md` and `docs/RELEASE_CHECKLIST.md`
- Verified `bundleRelease` AAB build (`app/build/outputs/bundle/release/app-release.aab`)

---

## [0.9.0] — 2026-11-28 — Phase 9 Complete

### Added & Verified
- Added `MidnightAndDstEdgeCaseTest` verifying midnight-spanning timeline clamping and DST fall-back local wall-clock preservation (45/45 unit tests passing)
- Fixed `MissingPermission` Android Lint error in `NotificationHelper.kt`; verified `lintDebug` passes with 0 errors
- Completed static security, permission, and privacy audit (0 `INTERNET`/`AD_ID` permissions, 0 sensitive logs, all receivers `exported="false"`)
- Updated `docs/QA_REPORT.md` and `docs/KNOWN_ISSUES.md` with full verification evidence

---

## [0.8.0] — 2026-11-28 — Phase 8 Complete

### Added
- Persistent preferences via Jetpack DataStore (`UserPreferencesRepository` storing Theme, Time format, Week-start day, and Default reminder)
- Full `SettingsScreen` with Appearance, Calendar & Time, Reminders & Notifications (including system notification settings shortcut), Calendars & Data, and About Wizhy Calendar
- Native Android home-screen widget (`WizhyWidgetReceiver`, `wizhy_widget.xml`, `wizhy_widget_info.xml`) showing today's date, upcoming events from Room, tap-to-open-calendar, and `+` create-event shortcut, with automatic refresh on event changes
- RFC 5545 iCalendar `.ics` import and export (`IcsCodec` + `ImportExportScreen`) using Android Storage Access Framework (no broad storage permissions) with import preview and duplicate detection
- Unit tests (`IcsCodecTest`)

---

## [0.7.0] — 2026-11-28 — Phase 7 Complete

### Added
- Room database migration `MIGRATION_2_3` (`version = 2` → `version = 3`) adding `device_event_mappings` table with unique index on `provider_event_id`
- Multiple local calendars CRUD (`CalendarsScreen` & `CalendarsViewModel`) with create, rename, recolor, visibility toggle, and delete confirmation showing exact event count (preventing deletion of the last remaining calendar)
- Offline event search (`SearchScreen` & `SearchViewModel`) backed by `EventDao.searchEvents` matching title, description, location, and calendar name
- Optional Android Calendar Provider integration (`DeviceCalendarProvider`, `DeviceCalendarViewModel`, `DeviceCalendarScreen`) with contextual `READ_CALENDAR` permission flow, read-only calendar detection, account labeling, and defensive error handling
- Unit tests (`CalendarsViewModelTest`, `SearchViewModelTest`)

---

## [0.6.0] — 2026-11-28 — Phase 6 Complete

### Added
- `RecurrenceRule` and pure Kotlin `RecurrenceExpander` supporting `DAILY`, `WEEKLY` (selected weekdays), `MONTHLY`, and `YEARLY` recurrence with custom intervals, `FOREVER` / `UNTIL_DATE` / `COUNT` end conditions, and explicit skip-month policy for nonexistent dates (Feb 29, 30th, 31st)
- Room database migration `MIGRATION_1_2` (`version = 1` → `version = 2`) adding `recurrence_rules`, `recurrence_exceptions`, and `reminders` tables plus `recurrence_id` and `original_instance_date` columns on `events`
- Scoped recurring event edit/delete (`ONLY_THIS`, `THIS_AND_FOLLOWING`, `ALL_EVENTS`) in `LocalEventRepository`, `EventEditorViewModel`, and `EventDetailViewModel`
- Dynamic recurrence expansion in `AppShellViewModel` preserving local wall-clock time across DST transitions
- Native Android notification & alarm subsystem: `NotificationHelper` (`wizhy_reminders` channel), `ReminderScheduler` (`AlarmManager.setExactAndAllowWhileIdle` with rolling 90-day / 10-occurrence window), `AlarmReceiver`, and `BootReceiver` (reboot, app update, timezone, and system time recovery)
- Contextual `POST_NOTIFICATIONS` rationale sheet in `EventEditorScreen` (never requested on first launch)
- Unit tests (`RecurrenceExpanderTest`, `RecurrenceDstAndReminderTest`)

---

## [0.5.0] — 2026-11-28 — Phase 5 Complete

### Added
- `TimelineLayoutEngine` pure Kotlin layout engine partitioning day events into all-day items and column-packed non-overlapping timed blocks (handling multi-day events and hidden calendars)
- `AgendaBuilder` grouping upcoming events chronologically by date with all-day events sorted first
- `WeekCalendarView` 7-day time grid with all-day row, 24-hour timeline, overlapping event columns, current-time indicator, and week navigation
- `DayCalendarView` vertical daily timeline with separate all-day section, 24-hour labels, overlapping event columns, current-time dot/line, and day navigation
- `AgendaScreen` chronological upcoming-events list grouped by date with Today/Tomorrow headers, calendar badges, and empty state
- Unified Room event observation in `AppShellViewModel` keeping Month, Week, Day, and Agenda views consistent
- Unit tests (`TimelineLayoutEngineTest`, `AgendaBuilderTest`)

---

## [0.4.0] — 2026-11-28 — Phase 4 Complete

### Added
- Room database (`WizhyCalendarDatabase` v1) with `calendars` and `events` tables, foreign key cascade, indexes, and automatic seeding of the default `Personal` local calendar
- Domain models (`CalendarEvent`, `WizhyCalendar`, `EventTiming.Timed`, `EventTiming.AllDay`, `EventSource`) and `EventMappers` enforcing ISO `LocalDate` strings for all-day events and UTC epoch millis for timed events
- `EventValidator` checking required title, valid date/time ordering, and calendar selection without silently mutating user-entered dates or times
- `LocalCalendarRepository` and `LocalEventRepository` wired via `WizhyCalendarApp`
- `EventEditorScreen` & `EventEditorViewModel` supporting Create and Edit flows, Material 3 `DatePickerDialog` and `TimePicker`, all-day toggle, calendar selector, 6-color event picker, location, and notes
- `EventDetailScreen` & `EventDetailViewModel` supporting event details display, Edit navigation, and Delete with `WizhyConfirmDialog`
- Live Room event observation in `AppShellViewModel` wired into `MonthCalendarView` (including multi-day event spanning and tap-to-open `EventDetailRoute`)
- Unit tests (`EventValidatorTest`, `EventMappersTest`, `EventEditorViewModelTest`) and Room persistence test (`RoomDatabasePersistenceTest`)

---

## [0.3.0] — 2026-11-28 — Phase 3 Complete

### Added
- `MonthGridCalculator` pure Kotlin date-grid engine supporting leap years (including century rules), 28/29/30/31-day months, year boundaries, and configurable week-start day (`MONDAY`, `SUNDAY`, `SATURDAY`)
- `MonthCalendarView` Compose UI with animated month transitions, weekday header row, 6×7 day grid (minimum 48dp touch targets), today/selected date highlights, event indicator dots, and selected-day event list below the grid
- `MonthEventSummary` UI model ready for Phase 4 Room event data
- Updated `AppShellViewModel` with `displayedMonth`, `firstDayOfWeek`, `selectDate`, `previousMonth`, `nextMonth`, and `jumpToToday`
- Unit tests (`MonthGridCalculatorTest`, expanded `AppShellViewModelTest`) and Compose UI test (`MonthCalendarViewTest`)

---

## [0.2.0] — 2026-11-28 — Phase 2 Complete

### Added
- Native Android project scaffold (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, Kotlin 2.3.20, AGP 9.0.1, Compose BOM 2026.03.01, Navigation 3)
- Wizhy Calendar Design System (`Color.kt`, `Type.kt`, `Shape.kt`, `Spacing.kt`, `Theme.kt`) with Light, Dark, and Follow-system theme support and edge-to-edge system bar handling
- Six semantic `EventColor` categories (`BLUE`, `PURPLE`, `TEAL`, `AMBER`, `ROSE`, `GREEN`) with light/dark chip and accent tokens
- Responsive `WizhyAppShell` with bottom `NavigationBar` on compact screens and `NavigationRail` on wide screens (≥600dp)
- Four top-level navigation tabs: Calendar, Agenda, Calendars, Settings
- Navigation 3 back-stack routing (`MainNavigation`, `NavigationKeys`) for Search, New Event, Device Calendars, and Import/Export shells
- Reusable UI components (`WizhyEmptyState`, `WizhyLoadingState`, `WizhyErrorState`, `WizhyConfirmDialog`, `WizhyInfoSheet`, `WizhyCalendarTopBar`, `CalendarViewSegmentedSelector`, `WizhySectionTopBar`)
- `AppShellViewModel` with unit tests (`AppShellViewModelTest`) and Compose UI test (`WizhyAppShellTest`)

---

## [0.1.0] — 2026-11-28 — Phase 1 Complete

### Added
- Project repository initialized on GitHub
- Product Requirements Document (`docs/PRD.md`)
- Feature Scope document (`docs/FEATURE_SCOPE.md`)
- Architecture document (`docs/ARCHITECTURE.md`)
- Design System proposal (`docs/DESIGN_SYSTEM.md`)
- Data Model specification (`docs/DATA_MODEL.md`)
- Calendar Synchronization Design (`docs/CALENDAR_SYNC_DESIGN.md`)
- Recurrence and Reminders Design (`docs/RECURRENCE_AND_REMINDERS.md`)
- Permissions and Privacy document (`docs/PERMISSIONS_AND_PRIVACY.md`)
- Development Roadmap (`docs/DEVELOPMENT_ROADMAP.md`)
- Changelog (`docs/CHANGELOG.md`)
- Known Issues (`docs/KNOWN_ISSUES.md`)
- README (`README.md`)
- .gitignore (Android project)

### Technical decisions made
- Application ID: `in.wizhy.calendar`
- Min SDK: 26 (Android 8.0)
- Target SDK: 36 (Android 16)
- UI: Jetpack Compose + Material 3
- Database: Room
- DI: Hilt
- Reminder scheduling: `USE_EXACT_ALARM` (justified by core calendar use case)
- Recurrence model: single root event + rule; dynamic expansion; no row explosion
- All-day events: stored as `LocalDate` strings, not UTC timestamps
- Sync model: local Room events + Android Calendar Provider (never merged, labeled by source)

---

*New entries are added after each phase completion.*
