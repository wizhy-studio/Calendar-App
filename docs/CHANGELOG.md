# Wizhy Calendar — Changelog

**Format:** [Semantic Versioning](https://semver.org) | Date: ISO 8601

---

## [Unreleased] — Phase 2+

Changes in progress.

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
