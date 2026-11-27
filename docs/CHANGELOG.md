# Wizhy Calendar — Changelog

**Format:** [Semantic Versioning](https://semver.org) | Date: ISO 8601

---

## [Unreleased] — Phase 3+

Changes in progress.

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
