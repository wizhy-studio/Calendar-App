# Wizhy Calendar — Recurrence and Reminders Design

**Version:** 1.0  
**Date:** 2026-11-28  
**Status:** Approved for Phase 6 implementation

---

## 1. Recurrence Architecture

### 1.1 Storage Model

Recurrence is modeled using a **single root event + rule** pattern. No individual occurrence rows are pre-generated and stored.

**Why not store every occurrence?**

- Monthly recurrence running for 2 years = 24 rows.
- Weekly recurrence running for 2 years = 104 rows.
- Daily recurrence running for 1 year = 365 rows.
- For 100 recurring events, that becomes thousands of orphaned records, complex cascade deletes, and impossible-to-maintain exception handling.

**Correct model:** Store one `events` row (the series root), one `recurrence_rules` row, and compute occurrences on-demand via `RecurrenceExpander`.

---

### 1.2 Supported Recurrence Frequencies

| Frequency | RRULE FREQ | Example |
|---|---|---|
| Daily | `DAILY` | Every day, every 3 days |
| Weekly | `WEEKLY` | Every Monday and Wednesday |
| Monthly | `MONTHLY` | On the 15th, or the last Friday |
| Yearly | `YEARLY` | Every December 25th |

**Custom intervals:** `INTERVAL` field supports any positive integer.

**Selected weekdays:** `BYDAY` field (MO, TU, WE, TH, FR, SA, SU).

**Monthly by weekday:** `BYDAY=2MO` means "second Monday of the month".

---

### 1.3 End Conditions

| Type | Storage | Description |
|---|---|---|
| `FOREVER` | `end_type = 'FOREVER'` | Recurs indefinitely |
| `UNTIL_DATE` | `end_type = 'UNTIL_DATE'`, `until_date = 'YYYY-MM-DD'` | Ends on or before this date |
| `COUNT` | `end_type = 'COUNT'`, `count = N` | Ends after N occurrences |

---

### 1.4 RecurrenceExpander: Pure Kotlin Engine

The `RecurrenceExpander` class is in the domain layer. It has zero Android dependencies.

```kotlin
class RecurrenceExpander {

    /**
     * Returns all occurrence start datetimes of a recurring event
     * that fall within [windowStart, windowEnd] (inclusive, LocalDate).
     *
     * @param rule         The recurrence rule
     * @param dtStart      The original event start (LocalDateTime in user's local zone)
     * @param windowStart  First date to include in results
     * @param windowEnd    Last date to include in results
     * @param exceptions   Set of LocalDates to exclude from results
     */
    fun expand(
        rule: RecurrenceRule,
        dtStart: LocalDateTime,
        windowStart: LocalDate,
        windowEnd: LocalDate,
        exceptions: Set<LocalDate> = emptySet()
    ): List<LocalDateTime>
}
```

**Algorithm:**

1. Start from `dtStart`.
2. Advance by `interval` periods according to `frequency`.
3. For `WEEKLY` with `byDay`, emit only matching weekdays.
4. For `MONTHLY`:
   - If `byMonthDay` is set: emit that day of month (see edge cases below).
   - If `bySetPos` + `byDay` is set: compute nth weekday of month.
5. Skip dates in `exceptions`.
6. Stop when occurrence date > `windowEnd` OR end condition satisfied.
7. Return occurrences within `[windowStart, windowEnd]`.

---

### 1.5 Edge Cases — Documented Behavior

| Scenario | Behavior |
|---|---|
| Monthly on 31st, and month has 30 days | **Skip that month.** No silent date adjustment. |
| Monthly on 31st in February | **Skip February** in non-leap years. Skip February even in leap years (Feb 29 ≠ Feb 31). |
| Monthly on 29th in February, non-leap year | **Skip.** |
| Monthly on 29th in February, leap year | **Include.** Feb 29 exists. |
| Weekly crossing month boundary | Emit normally. Week boundaries are independent of months. |
| Event near midnight | Stored as `Instant` (UTC). Display converted to user's local timezone. No date shift. |
| DST spring-forward (clocks move ahead 1 hour) | Recurring event retains its **local wall time**. If meeting is at 10:00, it appears at 10:00 after DST. The UTC Instant changes. |
| DST fall-back (clocks move back 1 hour) | Same: event retains local wall time. |
| Timezone change by user | All existing events' UTC instants are unchanged. Display recalculates in new zone. |
| `UNTIL_DATE` on a date with no occurrence | The last occurrence before `until_date` is the final one. |

**The rule for nonexistent dates:** When a recurring date does not exist (e.g., Feb 31), **skip** that occurrence entirely. Do not silently shift to the nearest valid date. The user set a recurrence for a specific day, and silently moving it would create unexpected events.

---

### 1.6 Editing Recurring Events

When a user edits a recurring event, present three options:

| Option | Behavior |
|---|---|
| **Only this event** | Insert a `MODIFIED` exception for this instance. Store a new `events` row of `source_type = 'EXCEPTION'`. |
| **This and following events** | End the current series before this occurrence (set `until_date`). Create a new series event starting from this occurrence with the new rule. |
| **All events** | Update the root `events` row and `recurrence_rules` row. All existing exceptions are preserved unless the rule change makes them invalid. |

**Validation for "this and following":**
- If the user is editing the very first occurrence, treat as "all events" (no prior occurrences to preserve).
- Confirm with the user that past occurrences will not change.

---

### 1.7 Deleting Recurring Events

Same three options:

| Option | Behavior |
|---|---|
| **Only this event** | Insert an `EXCLUDED` exception for this instance's date. |
| **This and following events** | Set `until_date` on the recurrence rule to one day before this occurrence. |
| **All events** | Delete the root `events` row (cascades to `recurrence_rules`, `reminders`, `recurrence_exceptions`). Cancel all future notifications. |

---

## 2. Reminder and Notification Architecture

### 2.1 Exact Alarms

**Permission used:** `USE_EXACT_ALARM`

Wizhy Calendar's core functionality is scheduling time-sensitive event reminders. This qualifies under Google Play policy for `USE_EXACT_ALARM`, which is auto-granted and cannot be revoked.

**Scheduling API:** `AlarmManager.setExactAndAllowWhileIdle()`

This API fires alarms even in Doze mode, making it appropriate for event reminders.

---

### 2.2 Reminder Scheduling Flow

```
Event saved / updated
    │
    ▼
ReminderScheduler.scheduleForEvent(event: CalendarEvent)
    │
    ├── Cancel any existing alarms for this event
    │   (using unique PendingIntent tag: eventId + minutesBefore)
    │
    └── For each reminder on the event:
        │
        ├── Compute trigger time:
        │   timed event: startInstant minus minutesBefore minutes
        │   all-day event: startDate at 09:00 local time minus minutesBefore
        │
        ├── If trigger time is in the past: skip
        │
        └── AlarmManager.setExactAndAllowWhileIdle(
                type = RTC_WAKEUP,
                triggerAtMillis = triggerInstant.toEpochMilli(),
                pendingIntent = buildReminderPendingIntent(eventId, minutesBefore)
            )
```

---

### 2.3 Notification Design

**Notification channel:** `wizhy_reminders`
- Importance: `NotificationManager.IMPORTANCE_HIGH`
- Sound: system default
- Vibration: enabled
- Lights: enabled

**Notification content:**
- Title: Event title
- Text: Date + time, e.g., "Today at 3:00 PM" or "Tomorrow at 10:00 AM"
- Sub-text: Calendar name
- Color: Event color (primary accent hex)
- Small icon: Wizhy Calendar launcher icon (monochrome)
- Large icon: Calendar color circle (optional)
- Tap action: `PendingIntent` → `EventDetailActivity` with `eventId`
- Actions: "View" (redundant with tap) — optional for V1

**Notification ID:** `eventId.toInt()` (unique per event; deterministic for cancellation)

**Duplicate prevention:** Always cancel before re-scheduling. Use `PendingIntent.FLAG_UPDATE_CURRENT`.

---

### 2.4 Reliability — Recovery Scenarios

| Trigger | Handler | Action |
|---|---|---|
| Device boot | `BootReceiver` (`RECEIVE_BOOT_COMPLETED`) | Query all future events with reminders; reschedule all |
| App update | `BootReceiver` (fires on update) | Same as boot |
| Timezone change | `BroadcastReceiver(ACTION_TIMEZONE_CHANGED)` | Recalculate all trigger times; reschedule all |
| System time change | `BroadcastReceiver(ACTION_TIME_CHANGED)` | Same as timezone change |

**BootReceiver query strategy:**
1. Query Room for all events with start > now.
2. For each event, query its `reminders`.
3. For recurring events, expand next 90 days of occurrences, schedule up to 10 future alarms per series (to avoid scheduling thousands of alarms at once).
4. For events with start in next 90 days (or the first N occurrences), schedule alarms.

**Why limit to 90 days / N occurrences?**  
Android has a soft limit on the number of registered `PendingIntents`. Scheduling years of daily reminders at boot would exhaust system resources. The reminder is rescheduled progressively as alarms fire (each notification fire triggers the next scheduling cycle for recurring events).

---

### 2.5 Recurring Event Reminder Scheduling

For a recurring event with a reminder, we do not schedule an alarm for every future occurrence on creation. Instead:

1. At creation, schedule alarms for the next 10 future occurrences within 90 days.
2. When occurrence N fires (`AlarmReceiver`), schedule occurrence N+10 (if it falls within 90 days of today).
3. At boot, reschedule using the same rolling window.

This balances reliability with system resource usage.

---

### 2.6 Notification Permission (Android 13+)

On Android 13 (API 33) and above, `POST_NOTIFICATIONS` is a runtime permission.

**Handling strategy:**
1. Do NOT request permission on first launch.
2. When user creates their first event with a reminder, show an **in-app explanation** bottom sheet: "Notifications let Wizhy Calendar remind you of events. Tap 'Enable' to allow."
3. Only then request `POST_NOTIFICATIONS`.
4. If denied: suppress notification scheduling. Show inline settings prompt. App remains fully usable.
5. If denied permanently: guide to system Settings → App → Notifications.

---

### 2.7 All-Day Event Reminder Times

All-day events do not have a clock time. Reminders for all-day events fire at **09:00 local time** on the specified offset day.

| Reminder option | Fires |
|---|---|
| "On the day" | 09:00 on event start date |
| "1 day before" | 09:00 the day before event start date |
| "2 days before" | 09:00 two days before |

The 09:00 default will be configurable from Settings in Phase 8 (`all_day_reminder_hour` preference).

---

## 3. Summary of Difficult Cases

| Case | Verdict |
|---|---|
| Monthly on 31st in a 30-day month | Skip month |
| Feb 29 on non-leap year | Skip |
| Edit first occurrence of series | Treat as "edit all" |
| Reminder for deleted event | Cancel alarm immediately |
| Reminder after timezone change | Recalculate and reschedule all |
| Recurring reminder on boot | Schedule next 10 occurrences in rolling 90-day window |
| DST — 2:00 AM non-existent hour | Clock skips to 3:00 AM; alarm fires at 3:00 AM local wall clock |
| DST — 2:00 AM repeated hour | Alarm fires once at the first occurrence of the ambiguous time |

---

*This document governs the Phase 6 implementation of recurrence and reminders.*
