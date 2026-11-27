# Privacy Policy — Wizhy Calendar

**Effective Date:** November 28, 2026  
**Developer:** Wizhy Studio  
**Application:** Wizhy Calendar (`in.wizhy.calendar`)  
**Contact:** wizhy.studio@gmail.com

---

## 1. Overview

Wizhy Calendar is an offline-first Android calendar application developed by Wizhy Studio. Your calendar events, reminders, and preferences are personal. Wizhy Calendar is designed so that your data stays on your device.

---

## 2. Information We Store Locally

When you use Wizhy Calendar, the following data is stored **only on your device** in a local SQLite (Room) database and Jetpack DataStore preferences:

- **Local calendars:** Calendar names, colors, and visibility settings.
- **Events:** Event titles, dates, times, all-day status, locations, notes/descriptions, recurrence rules, and exceptions.
- **Reminders:** Reminder offsets (e.g., 15 minutes before) and local alarm schedules.
- **App preferences:** Selected theme, time format, week-start day, and default reminder setting.

**Wizhy Calendar does not require an account and does not transmit, upload, or sell any of your calendar data to external servers.**

---

## 3. Permissions We Request

Wizhy Calendar requests only the permissions required for its core calendar features:

- **`POST_NOTIFICATIONS` (Android 13+, optional, requested contextually):** Used to display event reminder notifications that you schedule. Requested only when you configure a reminder.
- **`USE_EXACT_ALARM`:** Used to fire event reminders at the exact time you requested, even when the device is in Doze mode.
- **`RECEIVE_BOOT_COMPLETED`:** Used to restore your scheduled local reminders after your device restarts or the app updates.
- **`READ_CALENDAR` / `WRITE_CALENDAR` (optional, requested contextually):** Used only if you explicitly enable Device Calendar Integration to view or manage calendars already configured on your Android device (via Android's Calendar Provider). If denied, local Wizhy calendars continue working normally.

Wizhy Calendar does **not** request `INTERNET`, `AD_ID`, `READ_EXTERNAL_STORAGE`, or `WRITE_EXTERNAL_STORAGE` permissions. Importing and exporting `.ics` files uses Android's Storage Access Framework so you choose the exact file to read or write.

---

## 4. Third-Party Services, Analytics, and Advertising

- **Advertisements:** Wizhy Calendar contains **no advertisements** and integrates **no advertising SDKs**.
- **Analytics & Tracking:** Wizhy Calendar integrates **no analytics or tracking SDKs**.
- **External Servers:** Wizhy Calendar has **no backend server** and sends **no data over the internet**.

---

## 5. Data Retention and Deletion

You have full control over your data:

- **Delete individual events or calendars:** Deleting an event or local calendar inside Wizhy Calendar permanently removes it from the local database and cancels associated reminders.
- **Disable device calendar integration:** You can turn off device calendar access at any time in Settings or Android System Settings.
- **Uninstall the app:** Uninstalling Wizhy Calendar permanently removes all local databases, preferences, and scheduled alarms from your device (`android:allowBackup="false"` is enabled so personal calendar data is not automatically uploaded to cloud backups).

---

## 6. Children's Privacy

Wizhy Calendar does not knowingly collect personal information from children or any users, as no personal data is collected or transmitted off the device.

---

## 7. Changes to This Privacy Policy

If future updates introduce new features (such as optional cloud sync or monetization), this Privacy Policy will be updated before those changes take effect.

---

## 8. Contact Us

If you have questions about this Privacy Policy, contact Wizhy Studio at:  
**Email:** wizhy.studio@gmail.com

---

> **Hosting Note for Play Console:** Publish this document at a public HTTPS URL (for example, via GitHub Pages at `https://wizhy-studio.github.io/Calendar-App/privacy-policy`) and paste that live HTTPS URL into the Google Play Console Store Listing and Data Safety sections.
