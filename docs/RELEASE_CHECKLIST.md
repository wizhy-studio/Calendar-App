# Wizhy Calendar — Release Checklist

**Version:** 1.0  
**Date:** 2026-11-28  
**Status:** Release Candidate Ready (Unsigned AAB verified; user signing required before Play upload)

---

## Pre-Release Checklist

### Application Identity
- [x] Application ID confirmed: `in.wizhy.calendar`
- [x] Version name set (`1.0.0`)
- [x] Version code set (`1`)
- [x] Package name does not conflict with existing Play listings
- [x] Namespace matches application ID

### Build
- [x] Release build compiles without errors (`bundleRelease` verified)
- [x] ProGuard/R8 configured (`isMinifyEnabled = true`, `isShrinkResources = true`, Room + Kotlin Serialization keep rules)
- [x] Release AAB generated (`app/build/outputs/bundle/release/app-release.aab`)
- [ ] Signed with upload keystore (user must generate local `wizhy-upload-keystore.jks` + `keystore.properties` before Play upload)
- [x] Keystore file NOT committed to git
- [x] Signing passwords NOT committed to git

### Assets
- [x] Launcher icon (adaptive Indigo `#4F46E5` + Calendar vector icon)
- [ ] Google Play feature graphic (1024×500px) — to be uploaded in Play Console
- [ ] Phone screenshots (at least 2, up to 8) — capture from physical device/emulator

### Store Listing
- [x] App title: "Wizhy Calendar"
- [x] Short description (≤80 characters)
- [x] Full description (≤4000 characters, natural language, no keyword stuffing)
- [x] Category: Productivity
- [x] Email contact set (`wizhy.studio@gmail.com`)
- [ ] Privacy policy URL set (publish `docs/PRIVACY_POLICY.md` to live HTTPS URL)

### Privacy and Compliance
- [x] Privacy policy drafted (`docs/PRIVACY_POLICY.md`)
- [x] Data Safety guidance completed (`docs/GOOGLE_PLAY_PREPARATION.md`)
- [x] No sensitive permissions beyond justified use
- [x] `USE_EXACT_ALARM` justified (calendar/reminder core use case)
- [x] No ads, ad SDK, or advertising identifier
- [x] `android:allowBackup="false"` set

### Technical Compliance
- [x] `targetSdk = 36` (Android 16)
- [x] `minSdk = 26` (Android 8.0)
- [x] No banned APIs used
- [x] No hardcoded credentials or API keys

### Testing
- [x] Phase 9 QA report completed (45/45 unit tests passing, `lintDebug` 0 errors)
- [ ] Tested on physical device / emulator (`connectedDebugAndroidTest` + TalkBack walkthrough pending device availability)

### Git
- [x] All changes committed with meaningful commit messages
- [x] No secrets in git history
- [x] `.gitignore` covers keystore, `local.properties`, build outputs
