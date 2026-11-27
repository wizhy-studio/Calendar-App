# Wizhy Calendar — Test Plan

**Version:** 1.0  
**Date:** 2026-11-28  
**Status:** Draft — updated per phase

---

## 1. Testing Strategy

| Level | Framework | Scope |
|---|---|---|
| Unit tests | JUnit 5 + MockK | Business logic, recurrence engine, mappers, use cases |
| Integration tests | Room in-memory DB, Hilt testing | Repository operations, database migrations |
| UI tests | Compose UI Testing Library | Critical user flows |
| Device journey tests | android CLI + android screen/layout | On-device end-to-end journeys |
| Manual testing | Physical/emulator | Accessibility, theme, edge cases |

---

## 2. Test Areas by Phase

### Phase 3 — Month Calendar

| Test | Type | Expected result |
|---|---|---|
| January 2024 displays 31 days | Unit | 31 day cells rendered |
| February 2024 displays 29 days (leap year) | Unit | 29 day cells rendered |
| February 2025 displays 28 days | Unit | 28 day cells rendered |
| Month starting on Saturday handled correctly | Unit | Correct leading empty cells |
| Today is highlighted | UI | Today cell has primaryContainer badge |
| Selecting a date updates bottom list | UI | Correct events shown |
| Previous month navigation | UI | Month decrements |
| Next month navigation | UI | Month increments |
| Today shortcut returns to current month | UI | Current month displayed, today selected |

### Phase 4 — Event Management

| Test | Type | Expected result |
|---|---|---|
| Create event with all fields | Integration | Event persisted in Room |
| Create event with empty title | Unit | Validation error shown |
| End time before start time | Unit | Validation error shown |
| All-day event stored as LocalDate | Unit | No millis stored; date string stored |
| Event survives app restart | Integration | Event present after cold start |
| Delete event cancels reminders | Integration | No alarm fires for deleted event |
| Edit event reschedules reminder | Integration | Alarm updated to new time |

### Phase 6 — Recurrence

| Test | Type | Expected result |
|---|---|---|
| Daily recurrence — 7 days | Unit | 7 occurrences returned |
| Weekly recurrence on Mon+Wed over 2 weeks | Unit | 4 occurrences |
| Monthly on 31st — February | Unit | February skipped |
| Monthly on 31st — April | Unit | April skipped |
| Monthly on 29th — Feb 2025 (non-leap) | Unit | February 2025 skipped |
| Monthly on 29th — Feb 2024 (leap) | Unit | Feb 29 2024 included |
| Yearly recurrence — 3 years | Unit | 3 occurrences |
| UNTIL_DATE respected | Unit | No occurrences after until date |
| COUNT=5 produces exactly 5 occurrences | Unit | 5 occurrences |
| Exception exclusion respected | Unit | Excluded dates absent from results |
| Edit "only this" creates exception | Integration | Root unchanged; exception event created |
| Edit "this and following" splits series | Integration | Original series ends; new series starts |
| Delete "all events" cancels all alarms | Integration | No future notifications |
| Reminder fires at correct time | Manual/Device | Notification at right time |
| Reminder after reboot | Manual/Device | Notification fires as scheduled |
| Reminder after timezone change | Manual/Device | Notification at correct local time |

### Phase 7 — Device Calendar Integration

| Test | Type | Expected result |
|---|---|---|
| Device calendars load with READ_CALENDAR | Manual/Device | Device calendars visible |
| Denial of READ_CALENDAR degrades gracefully | Manual/Device | Local calendars still work |
| Write to device calendar | Manual/Device | Event appears in device calendar |
| Read-only calendar shows disabled edit/delete | Manual/Device | Actions disabled |
| Device calendar event shows source label | UI | "From [account]" visible in detail |

### Phase 9 — Full QA

#### Date and time
- Midnight events
- Events spanning midnight
- Timezone change mid-use
- DST spring-forward (clocks forward)
- DST fall-back (clocks back)
- Year boundary (Dec 31 → Jan 1)
- Event on Feb 29 in leap year

#### UI / Accessibility
- Light theme
- Dark theme
- Large font (200% scale)
- TalkBack mode
- Landscape orientation
- Small screen (360dp width)
- Large screen / tablet
- Touch target sizes

#### Technical
- Build in release mode
- ProGuard/R8 does not break Room or Hilt
- No secrets in release APK/AAB
- Permission manifest review
- Database migration from V1 to V2 (if schema changed)

---

## 3. Test Reporting Format

Each phase QA section includes:

```
Tests executed: N
  Passed:  N
  Failed:  N
  Blocked: N (reason)
  Skipped: N (reason)
```

Failing tests are documented with:
- Expected behavior
- Actual behavior
- Reproduction steps
- Severity: Critical / High / Medium / Low

---

*Test plan is updated and test results appended after each phase.*
