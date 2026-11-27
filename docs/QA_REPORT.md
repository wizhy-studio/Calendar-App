# Wizhy Calendar — QA Report

**Version:** 1.0  
**Date:** 2026-11-28  
**Status:** Phase 1 — Planning only (no implementation to test)

---

## Phase 9 QA Results — Full Integration, QA and Security

**Date:** 2026-11-28  
**Build & Lint status:** ✅ `testDebugUnitTest`, `lintDebug` (0 errors), `assembleDebug`, and `compileDebugAndroidTestKotlin` all passed (`GRADLE_EXIT:0`)

### 1. Automated Unit Tests (45/45 Passed)

| Suite | Executed | Passed | Failed | Skipped |
|---|---|---|---|---|
| `MidnightAndDstEdgeCaseTest` | 2 | 2 | 0 | 0 |
| `IcsCodecTest` | 2 | 2 | 0 | 0 |
| `CalendarsViewModelTest` | 2 | 2 | 0 | 0 |
| `SearchViewModelTest` | 1 | 1 | 0 | 0 |
| `RecurrenceExpanderTest` | 6 | 6 | 0 | 0 |
| `RecurrenceDstAndReminderTest` | 3 | 3 | 0 | 0 |
| `EventValidatorTest` | 4 | 4 | 0 | 0 |
| `EventMappersTest` | 2 | 2 | 0 | 0 |
| `EventEditorViewModelTest` | 3 | 3 | 0 | 0 |
| `TimelineLayoutEngineTest` | 3 | 3 | 0 | 0 |
| `AgendaBuilderTest` | 1 | 1 | 0 | 0 |
| `MonthGridCalculatorTest` | 7 | 7 | 0 | 0 |
| `AppShellViewModelTest` | 9 | 9 | 0 | 0 |
| **Total** | **45** | **45** | **0** | **0** |

### 2. Instrumented & On-Device Tests (Blocked — No Emulator/Device Connected)

| Suite | Compiled | Executed | Blocked | Reason |
|---|---|---|---|---|
| `RoomDatabasePersistenceTest` | ✅ | 0 | 2 | No Android emulator/device connected |
| `MonthCalendarViewTest` | ✅ | 0 | 2 | No Android emulator/device connected |
| `WizhyAppShellTest` | ✅ | 0 | 2 | No Android emulator/device connected |

### 3. Security & Privacy Verification

- **Permissions audit:** `AndroidManifest.xml` declares only `USE_EXACT_ALARM`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `READ_CALENDAR`, and `WRITE_CALENDAR`. No `INTERNET`, `AD_ID`, `READ_EXTERNAL_STORAGE`, or `WRITE_EXTERNAL_STORAGE`.
- **Component export audit:** Only `MainActivity` is `exported="true"`. `AlarmReceiver`, `BootReceiver`, and `WizhyWidgetReceiver` are `exported="false"`.
- **Static code scan:** Zero `Log.*`, `println`, hardcoded URLs, API keys, or secrets in `app/src/main/kotlin`.
- **Android Lint (`lintDebug`):** Fixed `MissingPermission` in `NotificationHelper.kt` by adding defensive `SecurityException` handling; re-ran `lintDebug` with 0 errors.

---

## Phase 8 QA Results

**Date:** 2026-11-28  
**Build status:** ✅ `assembleDebug` and `compileDebugAndroidTestKotlin` passed (`GRADLE_EXIT:0`)

| Test category | Tests planned | Tests executed | Passed | Failed | Blocked |
|---|---|---|---|---|---|
| Unit tests (`IcsCodecTest`) | 2 | 2 | 2 | 0 | 0 |
| Unit tests (Phases 2–7 suites) | 41 | 41 | 41 | 0 | 0 |
| Instrumented tests (`RoomDatabasePersistenceTest`, `MonthCalendarViewTest`, `WizhyAppShellTest`) | 6 | 0 (compiled only) | — | — | 6 (no emulator/device connected) |

---

## Phase 7 QA Results

**Date:** 2026-11-28  
**Build status:** ✅ `assembleDebug` and `compileDebugAndroidTestKotlin` passed (`GRADLE_EXIT:0`)

| Test category | Tests planned | Tests executed | Passed | Failed | Blocked |
|---|---|---|---|---|---|
| Unit tests (`CalendarsViewModelTest`) | 2 | 2 | 2 | 0 | 0 |
| Unit tests (`SearchViewModelTest`) | 1 | 1 | 1 | 0 | 0 |
| Unit tests (Phases 2–6 suites) | 38 | 38 | 38 | 0 | 0 |
| Instrumented tests (`RoomDatabasePersistenceTest`, `MonthCalendarViewTest`, `WizhyAppShellTest`) | 6 | 0 (compiled only) | — | — | 6 (no emulator/device connected) |

---

## Phase 6 QA Results

**Date:** 2026-11-28  
**Build status:** ✅ `assembleDebug` and `compileDebugAndroidTestKotlin` passed (`GRADLE_EXIT:0`)

| Test category | Tests planned | Tests executed | Passed | Failed | Blocked |
|---|---|---|---|---|---|
| Unit tests (`RecurrenceExpanderTest`) | 6 | 6 | 6 | 0 | 0 |
| Unit tests (`RecurrenceDstAndReminderTest`) | 3 | 3 | 3 | 0 | 0 |
| Unit tests (Phases 2–5 suites) | 29 | 29 | 29 | 0 | 0 |
| Instrumented tests (`RoomDatabasePersistenceTest`, `MonthCalendarViewTest`, `WizhyAppShellTest`) | 6 | 0 (compiled only) | — | — | 6 (no emulator/device connected) |

---

## Phase 5 QA Results

**Date:** 2026-11-28  
**Build status:** ✅ `assembleDebug` and `compileDebugAndroidTestKotlin` passed (`GRADLE_EXIT:0`)

| Test category | Tests planned | Tests executed | Passed | Failed | Blocked |
|---|---|---|---|---|---|
| Unit tests (`TimelineLayoutEngineTest`) | 3 | 3 | 3 | 0 | 0 |
| Unit tests (`AgendaBuilderTest`) | 1 | 1 | 1 | 0 | 0 |
| Unit tests (`EventValidatorTest`, `EventMappersTest`, `EventEditorViewModelTest`) | 9 | 9 | 9 | 0 | 0 |
| Unit tests (`MonthGridCalculatorTest`, `AppShellViewModelTest`) | 16 | 16 | 16 | 0 | 0 |
| Instrumented tests (`RoomDatabasePersistenceTest`, `MonthCalendarViewTest`, `WizhyAppShellTest`) | 6 | 0 (compiled only) | — | — | 6 (no emulator/device connected) |

---

## Phase 4 QA Results

**Date:** 2026-11-28  
**Build status:** ✅ `assembleDebug` and `compileDebugAndroidTestKotlin` passed (`GRADLE_EXIT:0`)

| Test category | Tests planned | Tests executed | Passed | Failed | Blocked |
|---|---|---|---|---|---|
| Unit tests (`MonthGridCalculatorTest`) | 7 | 7 | 7 | 0 | 0 |
| Unit tests (`AppShellViewModelTest`) | 9 | 9 | 9 | 0 | 0 |
| Unit tests (`EventValidatorTest`) | 4 | 4 | 4 | 0 | 0 |
| Unit tests (`EventMappersTest`) | 2 | 2 | 2 | 0 | 0 |
| Unit tests (`EventEditorViewModelTest`) | 3 | 3 | 3 | 0 | 0 |
| Instrumented tests (`RoomDatabasePersistenceTest`, `MonthCalendarViewTest`, `WizhyAppShellTest`) | 6 | 0 (compiled only) | — | — | 6 (no emulator/device connected) |

---

## Phase 3 QA Results

**Date:** 2026-11-28  
**Build status:** ✅ `assembleDebug` and `compileDebugAndroidTestKotlin` passed (`GRADLE_EXIT:0`)

| Test category | Tests planned | Tests executed | Passed | Failed | Blocked |
|---|---|---|---|---|---|
| Unit tests (`MonthGridCalculatorTest`) | 7 | 7 | 7 | 0 | 0 |
| Unit tests (`AppShellViewModelTest`) | 9 | 9 | 9 | 0 | 0 |
| Instrumented UI tests (`MonthCalendarViewTest`, `WizhyAppShellTest`) | 4 | 0 (compiled only) | — | — | 4 (no emulator/device connected) |

---

## Phase 2 QA Results

**Date:** 2026-11-28  
**Build status:** ✅ `assembleDebug` and `compileDebugAndroidTestKotlin` passed (`GRADLE_EXIT:0`)

| Test category | Tests planned | Tests executed | Passed | Failed | Blocked |
|---|---|---|---|---|---|
| Unit tests (`AppShellViewModelTest`) | 5 | 5 | 5 | 0 | 0 |
| Instrumented UI tests (`WizhyAppShellTest`) | 2 | 0 (compiled only) | — | — | 2 (no emulator/device connected) |

---

## Phase 1 QA Results

Phase 1 is a planning and documentation phase. No production code was written. No runtime tests were executed.

| Test category | Tests planned | Tests executed | Passed | Failed | Blocked |
|---|---|---|---|---|---|
| Unit tests | 0 | 0 | — | — | — |
| Integration tests | 0 | 0 | — | — | — |
| UI tests | 0 | 0 | — | — | — |
| Manual tests | 0 | 0 | — | — | — |

**Build status:** Not executed (no code yet)

**Documentation review:** Complete

---

*QA results will be recorded here after each phase.*
