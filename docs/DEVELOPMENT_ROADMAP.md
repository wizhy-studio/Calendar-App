# Wizhy Calendar — Development Roadmap

**Version:** 1.0  
**Date:** 2026-11-28  
**Status:** Active

---

## Roadmap Overview

| Phase | Name | Focus | Status |
|---|---|---|---|
| **Phase 1** | Project Audit, PRD and Architecture | Planning | ✅ Complete |
| **Phase 2** | Design System and Application Shell | Foundation | ✅ Complete |
| **Phase 3** | Month Calendar and Date Navigation | Core calendar | ✅ Complete |
| **Phase 4** | Event Management and Event Details | CRUD + persistence | ✅ Complete |
| **Phase 5** | Week, Day and Agenda Views | All four views | ✅ Complete |
| **Phase 6** | Recurrence and Reminders | Recurring events + notifications | ✅ Complete |
| **Phase 7** | Multiple Calendars, Device Integration and Search | Calendar management | ✅ Complete |
| **Phase 8** | Settings, Widget, Import/Export and Polish | Features + UX polish | ✅ Complete |
| **Phase 9** | Full Integration, QA and Security | Testing + verification | ✅ Complete |
| **Phase 10** | Production Readiness and Google Play Preparation | Release | ✅ Complete |

---

## Phase 1 — Project Audit, PRD and Architecture

**Status:** ✅ Complete  
**Date completed:** 2026-11-28

### Deliverables completed:
- [x] Repository audit (confirmed empty)
- [x] PRD (`docs/PRD.md`)
- [x] Architecture document (`docs/ARCHITECTURE.md`)
- [x] Data model (`docs/DATA_MODEL.md`)
- [x] Design system proposal (`docs/DESIGN_SYSTEM.md`)
- [x] Calendar sync design (`docs/CALENDAR_SYNC_DESIGN.md`)
- [x] Recurrence and reminders design (`docs/RECURRENCE_AND_REMINDERS.md`)
- [x] Permissions and privacy (`docs/PERMISSIONS_AND_PRIVACY.md`)
- [x] Feature scope (`docs/FEATURE_SCOPE.md`)
- [x] Development roadmap (`docs/DEVELOPMENT_ROADMAP.md`)
- [x] Known issues (`docs/KNOWN_ISSUES.md`)
- [x] Changelog (`docs/CHANGELOG.md`)
- [x] README (`README.md`)

---

## Phase 2 — Design System and Application Shell

**Status:** ⏳ Awaiting PROCEED

### Objectives:
- Create Android project using `android create` CLI
- Establish Wizhy Calendar design system in Kotlin/Compose
- Implement Material 3 theme with Light/Dark/System support
- Implement bottom navigation (Calendar, Agenda, Calendars, Settings)
- Implement navigation architecture (Navigation Compose 2.8+)
- Create reusable component library
- Implement top bar with view selector (Month/Week/Day)
- Implement FAB
- Implement common dialogs, bottom sheets, loading and empty states
- Establish edge-to-edge layout handling

### Expected output:
Navigable app shell with final visual direction. No calendar data features.

### Dependencies:
- Android CLI installed ✅
- Project directory initialized ✅
- Design system defined ✅

---

## Phase 3 — Month Calendar and Date Navigation

**Status:** ⏳ Awaiting Phase 2 completion

### Objectives:
- Implement month calendar composable
- Week-start preference support
- Date selection
- Today shortcut
- Previous/next month navigation
- Today highlight + selected date highlight
- Event dot indicators
- Selected day event list below grid
- Leap year and month-length correctness
- Date calculation unit tests

---

## Phase 4 — Event Management and Event Details

**Status:** ⏳ Awaiting Phase 3 completion

### Objectives:
- Room database setup (entities, DAOs, database class)
- Repository implementations
- Use case implementations
- Event creation form (all fields)
- Event detail screen
- Event edit screen
- Event delete with confirmation
- All-day event toggle
- Event color selection
- Calendar selection
- Event validation
- DataStore preferences
- Persistence across app restarts

---

## Phase 5 — Week, Day and Agenda Views

**Status:** ⏳ Awaiting Phase 4 completion

### Objectives:
- Week view (7-day time grid)
- Day view (vertical timeline)
- Agenda view (chronological event list)
- View switching
- Event positioning by time
- Overlapping event handling
- All-day event section
- Current time indicator
- Week/day navigation
- Consistent data across all four views

---

## Phase 6 — Recurrence and Reminders

**Status:** ⏳ Awaiting Phase 5 completion

### Objectives:
- RecurrenceExpander engine (pure Kotlin, unit tested)
- Recurrence UI (frequency, interval, weekdays, end condition)
- Recurrence exception handling (delete/edit one/this+future/all)
- AlarmManager integration with USE_EXACT_ALARM
- Notification channels
- ReminderScheduler
- BootReceiver (reboot recovery)
- TimeChange/TimezoneChange broadcast handling
- POST_NOTIFICATIONS permission flow
- Reminder scheduling unit tests
- Recurrence edge case tests

---

## Phase 7 — Multiple Calendars, Device Integration and Search

**Status:** ⏳ Awaiting Phase 6 completion

### Objectives:
- Multiple local calendar CRUD
- Calendar visibility toggle
- Event filtering by calendar
- Android Calendar Provider integration (read + optional write)
- READ_CALENDAR / WRITE_CALENDAR permission handling
- Device calendar selector in Settings
- DeviceCalendarRepository
- device_event_mappings table
- Search screen (local events only)
- Full-text search with FTS or LIKE query
- Search result navigation

---

## Phase 8 — Settings, Widget, Import/Export and Polish

**Status:** ⏳ Awaiting Phase 7 completion

### Objectives:
- Settings screen (all preferences)
- Theme persistence
- Time format preference
- Week-start preference
- Default reminder preference
- Jetpack Glance home-screen widget
- Widget data updates on event changes
- ICS import (SAF, preview, duplicate detection)
- ICS export (SAF, single event and calendar)
- Polish: empty states, animations, transitions, accessibility
- TalkBack review pass

---

## Phase 9 — Full Integration, QA and Security

**Status:** ⏳ Awaiting Phase 8 completion

### Objectives:
- Complete unit test suite
- Room migration tests
- Recurrence engine edge case tests
- Reminder scheduling tests
- Compose UI tests (critical flows)
- TalkBack accessibility testing
- Light + dark theme testing
- Multiple device size testing
- Timezone and DST testing
- Leap year testing
- Security review (permissions, logging, secrets)
- Full QA report

---

## Phase 10 — Production Readiness and Google Play Preparation

**Status:** ⏳ Awaiting Phase 9 completion

### Objectives:
- Finalize applicationId (`in.wizhy.calendar`), versionCode, versionName
- Launcher icon and splash screen
- Release build configuration
- ProGuard/R8 configuration
- Signed AAB generation
- Google Play store listing assets (icon, screenshots, descriptions)
- Privacy policy draft
- Data Safety form guidance
- Final QA sign-off
- Release checklist
- Publication instructions

---

## Technical Dependencies Summary

| Technology | Minimum version |
|---|---|
| Kotlin | 2.0 |
| Jetpack Compose BOM | 2025.x |
| Room | 2.7 |
| Navigation Compose | 2.8 |
| Hilt | 2.52 |
| Glance | 1.1 |
| Android Gradle Plugin | 9.x |
| Gradle | 8.x |
| compileSdk | 36 |
| targetSdk | 36 |
| minSdk | 26 (Android 8.0) |

---

*This roadmap is updated after every phase completion.*
