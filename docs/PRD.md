# Wizhy Calendar — Product Requirements Document (PRD)

**Version:** 1.0  
**Date:** 2026-11-28  
**Author:** Wizhy Studio  
**Status:** Approved for Phase 2 implementation

---

## 1. Product Overview

**Wizhy Calendar** is a professional, offline-first native Android calendar application published under **Wizhy Studio**. It is a standalone productivity app that enables users to manage their personal and professional schedules through a polished, reliable, and intuitive interface.

### 1.1 Mission Statement

Wizhy Calendar helps users take control of their time by providing a fast, visually polished, and completely reliable calendar experience — without requiring an account, a backend server, or an internet connection.

### 1.2 Target Audience

- Android users aged 16–45 who want a beautiful, capable calendar.
- Users who prefer local-first apps that do not require cloud accounts.
- Users who want to view both their personal events and device-synced calendars in one place.
- Productivity-conscious users who need reliable reminders and recurring events.

### 1.3 App Identity

| Property | Value |
|---|---|
| **App name** | Wizhy Calendar |
| **Developer** | Wizhy Studio |
| **Application ID** | `in.wizhy.calendar` |
| **Package** | `in.wizhy.calendar` |
| **Minimum SDK** | Android 8.0 (API 26) |
| **Target SDK** | Android 16 (API 36) |
| **Category** | Productivity / Calendar |
| **Platform** | Android |
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose + Material 3 |
| **Store** | Google Play |
| **GitHub** | https://github.com/wizhy-studio/Calendar-App |

---

## 2. Confirmed Product Decisions

The following decisions are locked and do not require further confirmation.

| Requirement | Decision |
|---|---|
| Calendar synchronization | Local Wizhy calendars + optional Android Calendar Provider integration |
| Event reminders | Yes — mandatory |
| Recurring events | Yes — mandatory |
| Development platform | Native Android |
| Primary language | Kotlin |
| UI framework | Jetpack Compose |
| UI components | Material 3 |
| Source control | GitHub |
| Development workflow | 10 sequential phases |
| Google Play publication | Required |
| Advertisements | None in V1 |
| Mandatory account | None |
| Backend | None — offline-first |
| Gamification | Not in V1 without explicit approval |

---

## 3. Product Philosophy

Wizhy Calendar must be:

- **Fast** — Responsive to touch, quick to load.
- **Intuitive** — Users should not need instructions for common tasks.
- **Visually polished** — Professional, premium feel consistent with Material 3.
- **Reliable** — Events, reminders, and recurrence must behave predictably.
- **Private** — No data leaves the device without user consent.
- **Accessible** — Usable with TalkBack, large fonts, and high-contrast modes.
- **Offline-first** — All core functionality works without an internet connection.

---

## 4. Feature Requirements Summary

### 4.1 Calendar Views

| View | Priority | Phase |
|---|---|---|
| Month view | P0 | Phase 3 |
| Week view | P0 | Phase 5 |
| Day view | P0 | Phase 5 |
| Agenda view | P0 | Phase 5 |

### 4.2 Event Management

| Feature | Priority | Phase |
|---|---|---|
| Create / Edit / Delete events | P0 | Phase 4 |
| All-day events | P0 | Phase 4 |
| Event colors | P0 | Phase 4 |
| Location field | P1 | Phase 4 |
| Notes / description | P1 | Phase 4 |
| Validation | P0 | Phase 4 |

### 4.3 Recurring Events

| Feature | Priority | Phase |
|---|---|---|
| Daily / Weekly / Monthly / Yearly | P0 | Phase 6 |
| Custom intervals | P1 | Phase 6 |
| Selected weekdays | P0 | Phase 6 |
| End date / count / none | P0 | Phase 6 |
| Edit one / this+future / all | P0 | Phase 6 |
| Recurrence exceptions | P0 | Phase 6 |

### 4.4 Reminders and Notifications

| Feature | Priority | Phase |
|---|---|---|
| Reminder presets (5m, 15m, 1h, 1d, etc.) | P0 | Phase 6 |
| Custom reminder time | P1 | Phase 6 |
| Multiple reminders per event | P1 | Phase 6 |
| Native Android notifications | P0 | Phase 6 |
| Reboot recovery | P0 | Phase 6 |
| Exact alarm handling | P0 | Phase 6 |

### 4.5 Multiple Calendars

| Feature | Priority | Phase |
|---|---|---|
| Local calendars (create, rename, color, delete) | P0 | Phase 7 |
| Calendar visibility toggle | P0 | Phase 7 |
| Android Calendar Provider integration | P1 | Phase 7 |
| Permission handling | P0 | Phase 7 |

### 4.6 Additional Features

| Feature | Priority | Phase |
|---|---|---|
| Search | P1 | Phase 7 |
| Home screen widget | P1 | Phase 8 |
| ICS import/export | P2 | Phase 8 |
| Settings screen | P0 | Phase 8 |
| Theme support (Light / Dark / System) | P0 | Phase 2 |
| 12h / 24h time format | P0 | Phase 8 |
| Week-start preference | P0 | Phase 8 |

---

## 5. Non-Requirements for V1

The following are explicitly excluded from V1:

- No advertisements (AdMob or any ad SDK).
- No mandatory user account or registration.
- No cloud backend or server sync.
- No attendee/collaboration features.
- No gamification (streaks, XP, achievements) without explicit approval.
- No Google Calendar API (uses Android Calendar Provider instead).
- No keyword-stuffed or fake store listing content.

---

## 6. Privacy and Security Requirements

- No personal event data transmitted externally.
- No analytics SDK in V1.
- No advertising SDK.
- No hardcoded API keys or secrets.
- Permissions requested contextually, not on first launch.
- Local-only storage — Room database.
- Clear permission rationale before requesting calendar or notification access.
- Accurate privacy policy based on actual implementation.

---

## 7. Accessibility Requirements

- TalkBack compatibility.
- Minimum 48×48 dp touch targets.
- Sufficient color contrast (WCAG AA minimum).
- Support for system font scaling.
- Semantic content descriptions.
- Keyboard navigation where applicable.

---

## 8. Performance Requirements

- App launch under 2 seconds on mid-range devices.
- Month navigation must be smooth (60 fps).
- No ANR (Application Not Responding) errors.
- Database operations always on background threads.
- Recurrence expansion must not block the UI thread.

---

## 9. Google Play Compliance

- Target API 36 (Android 16) for submission.
- Data Safety form must accurately reflect implementation.
- No sensitive permissions requested beyond genuine use.
- Privacy policy must be publicly hosted at a valid HTTPS URL.
- App rating: Everyone (no mature content).

---

*This PRD is a living document and will be updated after each phase completion.*
