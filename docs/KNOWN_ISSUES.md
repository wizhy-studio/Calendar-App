# Wizhy Calendar — Known Issues

**Version:** 1.0  
**Date:** 2026-11-28  
**Last updated:** Phase 1

---

## Open Issues

### Phase 9 — QA & Verification

| ID | Severity | Description | Status |
|---|---|---|---|
| KI-003 | Info | `sleek.design` design reference is not directly accessible via tools; design direction derived from documented principles and secondary research. | Acknowledged |
| KI-004 | Medium | Instrumented tests (`connectedDebugAndroidTest`), TalkBack walkthrough, and live alarm/widget visual verification could not be executed in this environment because no Android emulator or physical device is connected. | Blocked (requires device/emulator) |
| KI-005 | Info | `lintDebug` reports 0 errors and 31 non-blocking informational/dependency-version warnings. | Accepted |

---

## Anticipated Risks (Pre-Implementation)

These are not yet bugs — they are known technical risk areas requiring careful implementation:

| ID | Area | Risk | Mitigation plan |
|---|---|---|---|
| AR-001 | Recurrence | Monthly recurrence on 29th/30th/31st — month may not contain that day | Defined "skip month" policy in RECURRENCE_AND_REMINDERS.md |
| AR-002 | Reminders | DST transition may shift alarm trigger times | Recalculate all alarms on ACTION_TIMEZONE_CHANGED |
| AR-003 | Reminders | Device reboot clears all scheduled alarms | BootReceiver reschedules rolling 90-day window |
| AR-004 | Calendar Provider | Some OEMs restrict or modify Calendar Provider behavior | Defensive null checks, graceful degradation documented |
| AR-005 | Room | Schema migrations must not destroy user data | Explicit (not fallback-destructive) migrations mandated |
| AR-006 | Widget | Glance widget RemoteViews has memory constraints | Small layouts, no large bitmaps in widget |
| AR-007 | Permissions | USE_EXACT_ALARM Play policy compliance | Justified by core calendar/reminder use case; documented |
| AR-008 | All-day events | UTC timestamp storage causes date shifts across timezones | LocalDate string storage mandated in data model |
| AR-009 | ICS import | Non-standard RRULE strings from third-party apps | Validation + graceful skip on parse failure |

---

## Resolved Issues

| ID | Description | Resolution | Phase |
|---|---|---|---|
| KI-001 | Android CLI not installed | Installed via official installer | Phase 1 |
| KI-002 | Empty repository | Confirmed; project starts fresh | Phase 1 |

---

*Known issues are updated after every phase completion.*
