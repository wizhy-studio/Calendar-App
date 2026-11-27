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
**Wizhy Calendar** *(14 / 30 characters)*

### Short Description (≤80 characters)
*Offline calendar with reminders, recurring events & device calendar sync.* *(74 / 80 characters)*

### Full Description
**Wizhy Calendar** is a fast, polished, offline-first calendar designed for people who value their time — and their privacy.

**Features:**
- **Four calendar views:** Month, Week, Day, and Agenda
- **Complete event management:** Create, edit, and delete events with titles, locations, notes, colors, and all-day support
- **Recurring events:** Daily, weekly, monthly, and yearly rules with custom intervals, weekday selection, and single/series editing
- **Reliable reminders:** Native Android notifications with exact alarm scheduling and reboot recovery
- **Multiple local calendars:** Organize Personal, Work, Family, or custom calendars with visibility toggles
- **Optional device calendar integration:** View calendars already on your device with clear source labeling
- **Home-screen widget:** See today's date and upcoming events at a glance
- **iCalendar (.ics) import & export:** Back up or transfer events using Android's system file picker
- **Offline search & themes:** Search events offline and choose Light, Dark, or Follow system theme

**Privacy by design:**
No ads. No mandatory account. No internet permission. All your events stay on your device.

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

## 6. App Signing & Publication Steps

**Recommendation:** Use Google Play App Signing (Google manages the release key; you manage the upload key).

**Steps to generate your upload keystore and build a signed `.aab`:**
1. Generate a private upload keystore locally (keep it outside the Git repository):
   ```bash
   keytool -genkey -v -keystore wizhy-upload-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias wizhy_upload
   ```
2. Create `keystore.properties` in the project root (already excluded by `.gitignore`):
   ```properties
   storeFile=C:/path/to/wizhy-upload-keystore.jks
   storePassword=YOUR_STORE_PASSWORD
   keyAlias=wizhy_upload
   keyPassword=YOUR_KEY_PASSWORD
   ```
3. Build the signed Android App Bundle:
   ```bash
   ./gradlew bundleRelease
   ```
   Output: `app/build/outputs/bundle/release/app-release.aab`

**Steps to publish on Google Play Console:**
1. Publish `docs/PRIVACY_POLICY.md` at a public HTTPS URL (e.g., GitHub Pages).
2. Create the app in Google Play Console (`Wizhy Calendar`, Productivity, Free).
3. Upload `app-release.aab` to the **Internal testing** track first and verify on a physical device.
4. Complete Store Listing (title, descriptions, adaptive icon, 1024×500 feature graphic, phone screenshots).
5. Complete Data Safety (No data collected or shared), Content Rating (Everyone), and App Access (no login required).
6. Submit for Google Play review.

---

*This document is completed in Phase 10.*
