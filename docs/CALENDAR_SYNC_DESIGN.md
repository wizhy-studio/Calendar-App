# Wizhy Calendar — Calendar Synchronization Design

**Version:** 1.0  
**Date:** 2026-11-28  
**Status:** Approved for Phase 7 implementation

---

## 1. Overview

Wizhy Calendar supports two independently managed calendar data sources:

| Source | Description | Phase |
|---|---|---|
| **Local Wizhy Calendars** | Created and owned by the app. Stored in Room. | Phase 4 |
| **Device Calendars** | Read from the Android Calendar Provider. Optional, permission-required. | Phase 7 |

These are **not merged** into a single database. They are displayed together in the UI but kept separate for data integrity.

---

## 2. Local Wizhy Calendars

### 2.1 Characteristics

- Stored entirely in the Room `calendars` and `events` tables.
- Not synchronized with any external service.
- Available offline always.
- Under complete control of the user.

### 2.2 Operations

| Operation | Behavior |
|---|---|
| Create calendar | Insert row in `calendars` |
| Rename | Update `calendars.name` |
| Change color | Update `calendars.color_key` |
| Toggle visibility | Update `calendars.is_visible` |
| Delete calendar | Delete from `calendars`; cascade deletes all `events`, `reminders`, `recurrence_rules` for that calendar. Cancel all associated alarms. Show warning: "This will permanently delete all X events in [Name]." |

**Delete confirmation:** Always confirm. Never silently delete. Show event count before confirming.

---

## 3. Android Calendar Provider Integration

### 3.1 What It Is

The Android Calendar Provider (`CalendarContract`) is a system content provider that exposes calendars and events from accounts configured on the device (e.g., Google Account calendars, Samsung Calendar, Exchange, etc.).

**What users gain:**
- See their existing Google/Exchange/etc. calendars in Wizhy Calendar.
- Optionally write new events to those calendars.
- A single calendar view combining personal and work schedules.

**What this is NOT:**
- Not Google Calendar API (no OAuth, no server calls).
- Not a sync service (we do not run a background sync adapter).
- Not a mandatory requirement (the user opts in).

---

### 3.2 Permissions Required

| Permission | Type | Purpose |
|---|---|---|
| `READ_CALENDAR` | Dangerous (runtime) | Read device calendars and events |
| `WRITE_CALENDAR` | Dangerous (runtime) | Create/edit/delete events in device calendars |

**Rules:**
- Do not request either permission on launch.
- Request only when the user explicitly enables device calendar integration.
- Explain clearly what access will be used for before the system dialog appears.
- Handle denial: local calendars continue to work normally.
- Handle revocation: detect at next access attempt, re-prompt or disable gracefully.
- Never request `WRITE_CALENDAR` unless the user specifically wants to create events in device calendars.

---

### 3.3 Integration Architecture

**Read-only vs. read-write:**

V1 offers **two levels** of device calendar access, selectable by the user:

| Level | Permissions | Capability |
|---|---|---|
| View only | `READ_CALENDAR` | Display device calendar events; cannot modify them |
| Full integration | `READ_CALENDAR` + `WRITE_CALENDAR` | Display + create/edit/delete via Calendar Provider |

**Default:** View only (requires fewer permissions, reduces risk).

---

### 3.4 Data Flow

```
Android Calendar Provider
        │
        │  ContentResolver queries (IO dispatcher)
        ▼
DeviceCalendarRepository
        │
        │  maps to domain model: DeviceCalendarEvent
        ▼
EventRepository.observeEventsInWindow()
        │   (merges local + device events)
        ▼
CalendarViewModel → Compose UI
```

Device calendar events are **never stored in Room**. They are fetched live from the provider and merged with local events in memory.

The only Room table that references device data is `device_event_mappings`, which tracks provider event IDs for update/delete operations.

---

### 3.5 Deduplication Rules

A device calendar event and a local Wizhy event are **never the same record**. No automatic deduplication is performed. The source (`LOCAL` vs `DEVICE`) is always visible in the event detail.

If a user has an event in their Google Calendar and manually creates the same event in Wizhy, it appears twice — clearly labeled by source. This is intentional and transparent.

---

### 3.6 Writing to Device Calendars

When `WRITE_CALENDAR` is granted and the user creates an event:

1. Event creation form shows a calendar selector.
2. Device calendars appear in the list alongside local Wizhy calendars, clearly distinguished.
3. If a device calendar is chosen:
   - Insert via `ContentResolver` into `CalendarContract.Events`.
   - Store the returned `_ID` in `device_event_mappings` for future updates/deletes.
   - Do not store a copy in Room's `events` table.
4. If a local calendar is chosen:
   - Insert into Room normally.

**Conflict prevention:**
- Writing to a device calendar inserts a new event — it never modifies an existing provider event unless the user explicitly edits it.
- Never silently overwrite a device calendar event.
- If `ContentResolver.insert()` returns null or throws, show an error — do not silently swallow.

---

### 3.7 Updating Device Calendar Events

1. User opens an event detail for a device calendar event.
2. Taps Edit.
3. Edits are submitted.
4. `DeviceCalendarRepository.updateEvent()` calls `ContentResolver.update()` on the provider URI using the stored `provider_event_id`.
5. If the update fails (revoked permission, read-only calendar, provider unavailable): show error dialog, preserve user edits in the form.

**Read-only calendars:** Some device calendars are read-only (e.g., holidays, public calendars). These are detected by checking `CalendarContract.Calendars.ACCESS_LEVEL`. Events from read-only calendars are displayed but the Edit and Delete actions are disabled.

---

### 3.8 Deleting Device Calendar Events

Same flow as update. Uses `ContentResolver.delete()`.

**Warning dialog:** "This will delete the event from [Calendar Name] on your device. This cannot be undone."

---

### 3.9 Available Device Calendar Selector

In Settings → Device Calendar Integration, the user can:
- See all calendars available from the provider.
- Toggle individual calendars on or off.
- Understand which account each calendar belongs to.

Selected device calendar IDs are stored in DataStore (`selected_device_calendar_ids`).

---

### 3.10 Handling Missing or Unavailable Calendars

| Scenario | Behavior |
|---|---|
| Provider unavailable | Show inline warning in calendar list. Do not crash. |
| Calendar deleted from device | Its events no longer appear. `device_event_mappings` entries cleaned up. |
| Permission revoked | Detect on query. Show banner: "Device calendar access was removed. Re-enable in Settings." |
| Read-only calendar | Show events but disable edit/delete actions. |
| Calendar with unsupported recurrence | Show as single events (safe fallback). |

---

## 4. Source Labeling in UI

Every event in every view must clearly indicate its source:

- **Local events:** Dot = Wizhy calendar color. No special label needed.
- **Device events:** Dot = device calendar color. "From [Account Name]" shown in event detail.

The event detail screen always shows:
- Calendar name
- Calendar color dot
- If device event: account name / source label

---

## 5. What This Architecture Does NOT Do

| Not supported | Reason |
|---|---|
| Two-way sync between Wizhy and cloud | No backend; local-first design |
| Conflict resolution | Out of scope for V1 |
| Creating Google Calendar events via API | Uses Calendar Provider, not Google Calendar API |
| Sync adapter registration | Not required for read/write access |
| Cross-device sync of Wizhy local calendars | Out of scope for V1 |
| Contact/attendee integration | Out of scope for V1 |

---

*This design governs the Phase 7 implementation of calendar synchronization.*
