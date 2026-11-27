# Wizhy Calendar — Permissions and Privacy

**Version:** 1.0  
**Date:** 2026-11-28  
**Status:** Reference document — updated after each phase

---

## 1. Privacy Principles

Wizhy Calendar applies **privacy by design**:

- No data leaves the device without explicit user action.
- No analytics SDK.
- No advertising SDK or advertising identifier.
- No registration requirement.
- No backend server.
- No third-party data sharing.
- Minimum permission footprint.

---

## 2. Android Permissions

### 2.1 Declared Permissions

| Permission | Category | Purpose | When requested |
|---|---|---|---|
| `USE_EXACT_ALARM` | Normal (auto-granted) | Schedule exact-time event reminders — core calendar functionality | Declared in manifest; granted automatically |
| `POST_NOTIFICATIONS` | Dangerous (runtime, Android 13+) | Display event reminder notifications | Contextually, when first reminder is set |
| `READ_CALENDAR` | Dangerous (runtime) | Read device calendar events (optional feature) | Contextually, when user enables device integration |
| `WRITE_CALENDAR` | Dangerous (runtime) | Write events to device calendars (optional feature) | Contextually, when user opts in to full integration |
| `RECEIVE_BOOT_COMPLETED` | Normal | Reschedule alarms after device reboot | Declared in manifest; auto-granted |
| `SCHEDULE_EXACT_ALARM` | Special | Not declared — `USE_EXACT_ALARM` is used instead | — |

### 2.2 Permissions NOT Requested

| Permission | Why not requested |
|---|---|
| `INTERNET` | No network communication in V1 |
| `ACCESS_NETWORK_STATE` | No network communication |
| `READ_CONTACTS` | No contact lookup feature |
| `READ_EXTERNAL_STORAGE` | SAF used for ICS import — no broad storage access |
| `WRITE_EXTERNAL_STORAGE` | SAF used for ICS export — no broad storage access |
| `GET_ACCOUNTS` | Not accessing account credentials |
| `AD_ID` | No advertising |
| `FOREGROUND_SERVICE` | No foreground service required |

---

## 3. Permission Request Timing (Contextual, Never Automatic)

### 3.1 POST_NOTIFICATIONS

**When:** User creates their first event and sets a reminder.

**Flow:**
1. User saves an event with a reminder.
2. App checks `NotificationManager.areNotificationsEnabled()`.
3. If not enabled: show in-app rationale bottom sheet before the system dialog.
4. Rationale text: *"Wizhy Calendar needs notification permission to remind you of upcoming events. Without it, you won't receive event reminders."*
5. Buttons: [Not now] [Enable]
6. If user taps Enable: request `POST_NOTIFICATIONS`.
7. If denied: acknowledge gracefully, disable reminder scheduling, offer Settings shortcut.

### 3.2 READ_CALENDAR / WRITE_CALENDAR

**When:** User navigates to Settings → Device Calendar Integration and taps "Enable".

**Flow:**
1. Show explanation screen before any permission dialog:
   - *"Wizhy Calendar can display events from calendars already on your device (like Google Calendar). Your event data stays on your device. Wizhy Calendar does not send it to any server."*
2. User confirms.
3. Request `READ_CALENDAR` (always first).
4. If `READ_CALENDAR` granted and user opts for full integration: request `WRITE_CALENDAR`.
5. If denied: device integration feature is unavailable. Local calendars unaffected.

---

## 4. Data Storage

| Data type | Where stored | Encrypted |
|---|---|---|
| Local events, calendars, reminders | Room (SQLite on-device) | Android file-system encryption (device-level) |
| User preferences | DataStore (on-device) | Android file-system encryption |
| Device calendar data | Never stored; queried live from Calendar Provider | — |
| Notification alarms | Android AlarmManager | — |

---

## 5. Data Sharing

Wizhy Calendar does **not** share any user data with any external service.

| Recipient | Data shared |
|---|---|
| Any external server | None |
| Analytics service | None |
| Advertising network | None |
| Operating system | Only: notification content (displayed to user), alarm schedule (triggers notifications) |
| Android Calendar Provider | Events written by user request to their own device calendars |

---

## 6. Data Deletion

| Scenario | Result |
|---|---|
| User deletes an event | Removed from Room and all associated reminders cancelled |
| User deletes a local calendar | All events in that calendar deleted from Room |
| User disables device integration | Device events no longer displayed; no Room data affected |
| User uninstalls the app | All Room data, DataStore preferences, and scheduled alarms are deleted by Android automatically |

---

## 7. Logging Policy

**Production builds:** No personal data logged. No event titles, descriptions, locations, or calendar names appear in logcat output.

**Debug builds:** Debug-level logs may include non-personal metadata (event IDs, timestamps) for troubleshooting only.

---

## 8. Security Rules

- No hardcoded API keys, secrets, or credentials.
- No secrets in source code or git history.
- `local.properties` excluded from git.
- No keystore files committed to git.
- No test data with real personal events committed.
- ProGuard/R8 enabled in release builds.
- No `allowBackup=true` for sensitive data (review before release).

---

## 9. Privacy Policy Requirements

A privacy policy must be published at a valid HTTPS URL before Google Play submission.

**Minimum required content:**
- What data is stored locally.
- What permissions are requested and why.
- Confirmation that no data is shared with third parties.
- How users can delete their data (uninstall).
- Contact information.

**Hosting:** A simple static page is sufficient. GitHub Pages (`wizhy-studio.github.io`) is a free option. Confirm URL with the user before Play submission.

**Draft:** A draft privacy policy is provided as part of Phase 10 deliverables.

---

## 10. Google Play Data Safety

Based on V1 implementation:

| Question | Answer |
|---|---|
| Does the app collect or share any of the required user data types? | No |
| Is all user data encrypted in transit? | N/A — no data transmitted |
| Does the app provide a way for users to request data deletion? | Yes — delete events and uninstall |

**Data Safety form answers will be verified against the final implementation before submission.**

---

*This document is updated after each phase as permissions and data handling are confirmed.*
