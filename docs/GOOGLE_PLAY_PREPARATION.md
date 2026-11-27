# Wizhy Calendar — Google Play Preparation

**Version:** 1.0  
**Date:** 2026-11-28  
**Status:** To be completed in Phase 10

---

## 1. Google Play Requirements (as of 2026)

### Target API
New apps and updates submitted from **31 August 2026** must target **Android 16 (API 36)** or higher.

**Wizhy Calendar target SDK:** 36 ✅

### Required minimum
- compileSdk: 36
- targetSdk: 36
- minSdk: 26 (Android 8.0 — covers approximately 99% of active Android devices)

---

## 2. Store Listing Content

### App Title
**Wizhy Calendar** *(max 50 characters)*

### Short Description (≤80 characters)
*Offline calendar with reminders, recurring events & device calendar sync.*

### Full Description Draft
*(To be finalized in Phase 10 with accurate feature list)*

**Wizhy Calendar** is a fast, polished, offline-first calendar designed for people who value their time — and their privacy.

**Features:**
- Month, Week, Day, and Agenda views
- Create, edit, and delete events with reminders
- Recurring events: daily, weekly, monthly, yearly
- Multiple local calendars with custom colors
- Optional sync with calendars already on your device
- Home-screen widget with today's date and upcoming events
- Import and export events in iCalendar (.ics) format
- Light and dark themes
- Works completely offline — no account required

**Privacy:**
No ads. No account. No data sent to servers. All your events stay on your device.

---

## 3. Data Safety Declaration

Based on V1 implementation:

| Data type | Collected | Shared | Encrypted |
|---|---|---|---|
| Calendar events | No (stays on device) | No | File system encryption |
| Location data | No | No | — |
| Device identifiers | No | No | — |
| Personal info | No | No | — |

**Answers for Data Safety form:**
- Does your app collect or share any of the required user data types? **No**
- Is all user data encrypted in transit? **N/A — no data transmitted**
- Do you provide a way for users to request that their data be deleted? **Yes — delete events and uninstall app**

---

## 4. Privacy Policy

The privacy policy must be:
- Published at a live HTTPS URL before submission.
- Accurate — based on the final implemented code and all integrated SDKs.
- Linked in the Play Console store listing.

**Recommended hosting:** GitHub Pages at `https://wizhy-studio.github.io/privacy/calendar`

**Content requirements:**
- What data is stored locally (events, preferences)
- What permissions are requested and why (notifications, calendar access)
- Confirmation that no data is shared with third parties
- How users can delete their data (delete events within app; uninstall removes all data)
- Contact information for the developer

**Draft:** Provided as a separate document in Phase 10.

---

## 5. Release Track

Recommended release path:

1. **Internal testing track** — Upload first AAB; test with internal team.
2. **Closed testing (Alpha)** — Invite selected users for real-world feedback.
3. **Open testing (Beta)** — Optional; expand to more users.
4. **Production** — Full public release.

---

## 6. App Signing

**Recommendation:** Use Google Play App Signing (Play manages the upload key; Google manages the release key).

**Steps:**
1. Generate upload keystore locally.
2. Opt in to Google Play App Signing in Play Console.
3. Sign AAB with upload keystore.
4. Store keystore securely (NOT in git).

---

## 7. Submission Checklist

*(Completed in Phase 10)*

- [ ] Play Console account created
- [ ] App created in Play Console
- [ ] AAB uploaded
- [ ] Store listing complete
- [ ] Privacy policy URL added
- [ ] Data Safety form completed
- [ ] Content rating answered
- [ ] Target countries selected
- [ ] Pricing (Free) confirmed
- [ ] Review submitted

---

*This document is completed in Phase 10.*
