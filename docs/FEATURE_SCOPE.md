# Wizhy Calendar — Feature Scope (V1)

**Version:** 1.0  
**Date:** 2026-11-28  
**Status:** Approved

---

## In Scope for V1

### Calendar Views
- [x] Month view — grid with event indicators and selected-day event list
- [x] Week view — 7-day time grid with event blocks
- [x] Day view — vertical daily timeline
- [x] Agenda view — chronological upcoming events list
- [x] View switching (tab or toggle in top bar)
- [x] Today shortcut

### Event Management
- [x] Create event (title, date, time, all-day, description, location, calendar, color, reminder, recurrence)
- [x] View event details
- [x] Edit event
- [x] Delete event with confirmation
- [x] All-day events
- [x] Event colors (6 predefined colors)
- [x] Event validation (empty title, invalid dates, end before start)

### Recurring Events
- [x] Daily, weekly, monthly, yearly recurrence
- [x] Custom intervals
- [x] Selected weekdays (BYDAY)
- [x] End conditions: forever, until date, after N occurrences
- [x] Edit/delete: only this / this and following / all events
- [x] Recurrence exceptions

### Reminders and Notifications
- [x] Reminder presets: At time, 5m, 10m, 15m, 30m, 1h, 1d
- [x] Custom reminder time
- [x] Multiple reminders per event
- [x] Native Android notifications (AlarmManager + USE_EXACT_ALARM)
- [x] Notification channels
- [x] Post-reboot recovery (BootReceiver)
- [x] Permission handling (POST_NOTIFICATIONS)

### Multiple Calendars
- [x] Create, rename, recolor, delete local calendars
- [x] Calendar visibility toggle
- [x] Default calendar preference
- [x] Calendar colors applied to events

### Android Device Calendar Integration
- [x] Optional read access to device calendars (READ_CALENDAR)
- [x] Optional write access (WRITE_CALENDAR)
- [x] Device calendar selector in Settings
- [x] Source labeling (Local vs. Device)
- [x] Permission handling and graceful degradation

### Search
- [x] Event search by title, description, location
- [x] Search results screen
- [x] Navigate to event from result

### Home-Screen Widget
- [x] Today's date
- [x] Upcoming events (up to 5)
- [x] Shortcut to open app
- [x] Shortcut to create event
- [x] Responsive sizes (2×2 and 4×2)

### Import/Export
- [x] Import .ics via SAF (Android Storage Access Framework)
- [x] Export events/calendar as .ics via SAF
- [x] Duplicate detection (by ICS UID)
- [x] Preview before import

### Settings
- [x] Theme (Light / Dark / Follow system)
- [x] Time format (12h / 24h / Follow system)
- [x] Week start day
- [x] Default reminder
- [x] Default calendar
- [x] Device calendar integration
- [x] About screen (version, privacy policy)

### Themes
- [x] Light theme
- [x] Dark theme
- [x] Follow system theme

---

## Out of Scope for V1

| Feature | Reason |
|---|---|
| Advertisements | Explicitly excluded |
| Mandatory user account | Offline-first design |
| Cloud/server sync | No backend |
| Google Calendar API | Calendar Provider used instead |
| Attendees / meeting collaboration | Out of scope |
| Gamification (streaks, XP, achievements) | Not approved |
| Contact integration | Out of scope |
| Maps / route navigation | Out of scope |
| Natural language event creation | Out of scope |
| Multiple reminder types (email, SMS) | Notification only in V1 |
| Cross-device calendar sync of local data | Out of scope |

---

## Technical Risk Assessment

| Risk | Severity | Mitigation |
|---|---|---|
| Recurrence edge cases (Feb 29, 31st of month) | High | Explicit "skip" policy, unit tests |
| DST handling in reminders | High | Store UTC, recalculate on timezone change |
| USE_EXACT_ALARM Play policy compliance | Medium | Justified by core calendar use case |
| Calendar Provider availability across OEMs | Medium | Defensive null checks, graceful degradation |
| Room migration correctness | Medium | Explicit migrations, never destructive |
| Widget RemoteViews memory limits | Low | Small widget layouts, no large bitmaps |
| ICS parser edge cases (non-standard RRULE) | Low | Validation + skip on parse failure |

---

*Feature scope is frozen for V1. Any additions require documented approval.*
