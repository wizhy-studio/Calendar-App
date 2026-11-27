# Wizhy Calendar — Release Checklist

**Version:** 1.0  
**Date:** 2026-11-28  
**Status:** To be completed in Phase 10

---

## Pre-Release Checklist

### Application Identity
- [ ] Application ID confirmed: `in.wizhy.calendar`
- [ ] Version name set (e.g., `1.0.0`)
- [ ] Version code set (e.g., `1`)
- [ ] Package name does not conflict with existing Play listings
- [ ] Namespace matches application ID

### Build
- [ ] Release build compiles without errors
- [ ] ProGuard/R8 does not break Room, Hilt, or Navigation
- [ ] Signed AAB generated
- [ ] Keystore file NOT committed to git
- [ ] Signing passwords NOT committed to git
- [ ] AAB verified with `bundletool` or Play Console upload

### Assets
- [ ] Launcher icon (adaptive icon, 108×108dp foreground, 72×72dp background)
- [ ] Splash screen / branding
- [ ] Google Play feature graphic (1024×500px)
- [ ] Phone screenshots (at least 2, up to 8)
- [ ] Tablet screenshots (if targeting tablets)

### Store Listing
- [ ] App title: "Wizhy Calendar"
- [ ] Short description (≤80 characters)
- [ ] Full description (≤4000 characters, natural language, no keyword stuffing)
- [ ] Category: Productivity
- [ ] Email contact set
- [ ] Website URL set (Wizhy Studio)
- [ ] Privacy policy URL set (live HTTPS link)

### Privacy and Compliance
- [ ] Privacy policy published at valid HTTPS URL
- [ ] Data Safety form completed accurately
- [ ] No sensitive permissions beyond justified use
- [ ] USE_EXACT_ALARM justified (calendar/reminder core use case)
- [ ] No ads, ad SDK, or advertising identifier
- [ ] Content rating questionnaire completed
- [ ] Target audience verified (Everyone)

### Technical Compliance
- [ ] targetSdk = 36 (Android 16)
- [ ] minSdk = 26 (Android 8.0)
- [ ] No banned APIs used
- [ ] Google Play Developer Program Policies reviewed
- [ ] No hardcoded credentials or API keys

### Testing
- [ ] Phase 9 QA report signed off
- [ ] All critical and high severity issues resolved
- [ ] Tested on physical device (Android 8+ and Android 14+)
- [ ] Tested on emulator
- [ ] Light and dark theme tested
- [ ] TalkBack accessibility tested

### Git
- [ ] All changes committed with meaningful commit messages
- [ ] No secrets in git history
- [ ] .gitignore covers keystore, local.properties, build outputs

---

*This checklist is completed in Phase 10.*
