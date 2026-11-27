# Wizhy Calendar — Data Model

**Version:** 1.0  
**Date:** 2026-11-28  
**Status:** Approved for Phase 4 implementation

---

## 1. Overview

The local database is implemented using **Room** (SQLite). All local data is owned exclusively by Wizhy Calendar. External device calendar data is accessed through the Android Calendar Provider — it is **never duplicated** into Room.

---

## 2. Room Database Entities

### 2.1 `calendars` — Local Calendars

```sql
CREATE TABLE calendars (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT    NOT NULL,
    color_key   TEXT    NOT NULL,          -- Enum: BLUE, PURPLE, TEAL, AMBER, ROSE, GREEN
    is_visible  INTEGER NOT NULL DEFAULT 1, -- Boolean: 1=visible, 0=hidden
    is_default  INTEGER NOT NULL DEFAULT 0, -- Boolean: only one calendar default=1
    sort_order  INTEGER NOT NULL DEFAULT 0,
    created_at  INTEGER NOT NULL            -- Epoch millis
);
```

**Constraints:**
- At least one calendar must always exist (enforced at application level).
- `color_key` maps to a predefined palette in the design system.

---

### 2.2 `events` — All Events (Local)

```sql
CREATE TABLE events (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    calendar_id     INTEGER NOT NULL REFERENCES calendars(id) ON DELETE CASCADE,
    title           TEXT    NOT NULL,
    description     TEXT,
    location        TEXT,

    -- Timing
    is_all_day      INTEGER NOT NULL DEFAULT 0,

    -- For timed events: UTC epoch millis
    start_millis    INTEGER,
    end_millis      INTEGER,

    -- For all-day events: ISO date strings (YYYY-MM-DD), timezone-independent
    start_date      TEXT,
    end_date        TEXT,

    -- Color override (NULL = use calendar color)
    color_key       TEXT,

    -- Recurrence
    recurrence_id   INTEGER REFERENCES recurrence_rules(id) ON DELETE SET NULL,

    -- For exception events (instances that override a recurrence series)
    -- The original date this exception replaces (ISO string for all-day, epoch millis for timed)
    original_instance_date TEXT,
    original_instance_millis INTEGER,

    -- Source tracking
    source_type     TEXT NOT NULL DEFAULT 'LOCAL',  -- 'LOCAL' or 'EXCEPTION'

    created_at      INTEGER NOT NULL,
    updated_at      INTEGER NOT NULL
);

CREATE INDEX idx_events_calendar ON events(calendar_id);
CREATE INDEX idx_events_start    ON events(start_millis);
CREATE INDEX idx_events_start_date ON events(start_date);
CREATE INDEX idx_events_recurrence ON events(recurrence_id);
```

**Key design decisions:**

1. All-day events use `start_date` / `end_date` (plain ISO date strings) — **not** epoch millis. This prevents timezone-induced date shifts.
2. Timed events use `start_millis` / `end_millis` as UTC epoch milliseconds.
3. Recurrence is stored by reference to `recurrence_rules`. Occurrences are **not** stored as individual rows.
4. Exception occurrences (modified single instances of a recurring series) are stored as rows with `source_type = 'EXCEPTION'` and reference the original instance date.

---

### 2.3 `recurrence_rules` — Recurrence Definitions

```sql
CREATE TABLE recurrence_rules (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    event_id        INTEGER NOT NULL,   -- The root/parent event

    -- Frequency: DAILY, WEEKLY, MONTHLY, YEARLY
    frequency       TEXT    NOT NULL,

    -- Interval (e.g., every 2 weeks = WEEKLY with interval=2)
    interval_val    INTEGER NOT NULL DEFAULT 1,

    -- For WEEKLY: comma-separated day names (MO,TU,WE,TH,FR,SA,SU)
    by_day          TEXT,

    -- For MONTHLY: day of month (1–31), or NULL for "same weekday"
    by_month_day    INTEGER,

    -- For MONTHLY "nth weekday": e.g., "2MO" = second Monday
    by_set_pos      INTEGER,
    by_day_monthly  TEXT,

    -- End condition (only one should be set)
    end_type        TEXT NOT NULL,      -- FOREVER, UNTIL_DATE, COUNT
    until_date      TEXT,               -- ISO date (YYYY-MM-DD), for UNTIL_DATE
    count           INTEGER,            -- for COUNT

    -- Exclusion dates: comma-separated ISO dates/millis (overflows to recurrence_exceptions)
    -- Small sets stored inline; large sets in recurrence_exceptions table
    exception_dates TEXT
);

CREATE INDEX idx_rrule_event ON recurrence_rules(event_id);
```

---

### 2.4 `recurrence_exceptions` — Large Exception Sets

For events with many individual modifications or exclusions (overflow from inline `exception_dates`):

```sql
CREATE TABLE recurrence_exceptions (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    recurrence_id   INTEGER NOT NULL REFERENCES recurrence_rules(id) ON DELETE CASCADE,

    -- The date of the excluded/modified instance
    -- ISO date for all-day, epoch millis (as text) for timed
    instance_key    TEXT NOT NULL,

    -- EXCLUDED = instance is deleted; MODIFIED = replaced by an exception event row
    exception_type  TEXT NOT NULL DEFAULT 'EXCLUDED',

    -- If MODIFIED, points to the exception event in events table
    exception_event_id INTEGER REFERENCES events(id) ON DELETE SET NULL
);

CREATE INDEX idx_exc_recurrence ON recurrence_exceptions(recurrence_id);
```

---

### 2.5 `reminders` — Event Reminders

```sql
CREATE TABLE reminders (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    event_id    INTEGER NOT NULL REFERENCES events(id) ON DELETE CASCADE,

    -- Minutes before event start (0 = at event time, negative = after)
    minutes_before INTEGER NOT NULL,

    -- Alarm method: NOTIFICATION (only type in V1)
    method      TEXT NOT NULL DEFAULT 'NOTIFICATION'
);

CREATE INDEX idx_reminders_event ON reminders(event_id);
```

**Supported minutes_before values (UI):**

| Label | minutes_before |
|---|---|
| At event time | 0 |
| 5 minutes before | 5 |
| 10 minutes before | 10 |
| 15 minutes before | 15 |
| 30 minutes before | 30 |
| 1 hour before | 60 |
| 1 day before | 1440 |
| Custom | user-entered |

---

### 2.6 `device_event_mappings` — Provider Integration

This table maps Android Calendar Provider events to their provider IDs, enabling reliable update and delete operations:

```sql
CREATE TABLE device_event_mappings (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    provider_event_id   INTEGER NOT NULL UNIQUE,  -- CalendarContract.Events._ID
    provider_calendar_id INTEGER NOT NULL,
    -- Snapshot for change detection
    provider_dtstart    INTEGER,
    provider_dtend      INTEGER,
    last_synced_at      INTEGER NOT NULL
);

CREATE UNIQUE INDEX idx_mapping_provider ON device_event_mappings(provider_event_id);
```

---

### 2.7 `user_preferences` — Stored via DataStore

User preferences are **not** stored in Room. They use **DataStore Preferences**:

| Key | Type | Default |
|---|---|---|
| `theme` | String | `SYSTEM` (LIGHT / DARK / SYSTEM) |
| `time_format` | String | `SYSTEM` (12H / 24H / SYSTEM) |
| `week_start` | String | `MONDAY` (SUNDAY / MONDAY / SATURDAY) |
| `default_reminder_minutes` | Int | `15` |
| `default_calendar_id` | Long | `1` |
| `show_declined_events` | Boolean | `false` |
| `device_calendar_enabled` | Boolean | `false` |
| `selected_device_calendar_ids` | String (JSON) | `""` |

---

## 3. Entity Relationship Diagram

```
calendars ───────────────────────────────── 1:N
    │                                         │
    └──> events ──────────────────── recurrence_rules
              │                               │
              └──> reminders                  └──> recurrence_exceptions
              │
              └──> [device_event_mappings]  (for DEVICE source events)
```

---

## 4. All-Day Event Date Handling

This is a critical correctness concern.

**Rule:** All-day events are **always** stored and read as `LocalDate` strings (`YYYY-MM-DD`), never as UTC timestamps.

**Rationale:** Storing `2026-12-25T00:00:00Z` for a Christmas event is incorrect — in UTC+5:30, this represents December 25 at midnight, but if the device's timezone changes to UTC−5, the displayed date shifts to December 24. This is a known and common bug in calendar applications.

**Implementation:**
- `is_all_day = 1` → use `start_date` and `end_date` (TEXT).
- `is_all_day = 0` → use `start_millis` and `end_millis` (INTEGER, UTC epoch ms).
- The domain model enforces this via sealed classes:

```kotlin
sealed class EventTiming {
    data class Timed(val start: Instant, val end: Instant) : EventTiming()
    data class AllDay(val start: LocalDate, val end: LocalDate) : EventTiming()
}
```

---

## 5. Recurrence Model: No Row Explosion

Recurring events are stored as **one root event row** plus **one recurrence_rules row**. Individual occurrences are **not** stored as separate database rows.

The `RecurrenceExpander` domain class computes occurrences dynamically for a requested date window.

**Exception handling:**
- A deleted single occurrence → adds an `EXCLUDED` exception to `recurrence_exceptions`.
- A modified single occurrence → adds a `MODIFIED` exception plus a new `events` row of `source_type = 'EXCEPTION'`.
- "Edit this and all following" → copies the root event to a new series starting at the modified date; adds an `until_date` to the original rule ending before the split date.

---

## 6. Database Migration Strategy

Room migrations will be explicit (not `fallbackToDestructiveMigration`). Every schema change must include a tested migration script.

Migration naming: `Migration(fromVersion, toVersion)` with descriptive comments.

**Initial schema:** Version 1 (Phase 4).

---

## 7. Indexing Strategy

Indexes are defined above. Additional composite indexes will be added during Phase 9 performance testing if query analysis reveals bottlenecks.

---

*Data model is subject to refinement during implementation. Version bumps require a documented migration.*
