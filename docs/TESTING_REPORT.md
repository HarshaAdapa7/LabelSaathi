# Testing Report

## Iteration 0 Verified Results
| Suite / Check | Result | Evidence |
|---|---|---|
| `:app:assembleDebug` | PASS | `app-debug.apk` (23.53 MB), `BUILD SUCCESSFUL in 3m 12s` |
| `ExampleUnitTest` | PASS | Included in `:app:testDebugUnitTest`, `BUILD SUCCESSFUL in 6m 36s` |
| `ExampleRobolectricTest` | PASS | Verified `R.string.app_name == "AarogyaSathi"` on SDK 36 |
| Live emulator cold start (`ArogyaSathi_API36`) | PASS | PID `2283`, 0 `AndroidRuntime`/`FATAL` exceptions in logcat |
| Visual screenshot inspection | PASS (2 minor UX issues found) | `app_screen.png` (`HealthAssist` header), `home_screen.png` (FAB overlap on scroll), `profile_screen.png` (truncated subtitle) |
| Supabase security advisor | PASS | `0` lints on `fxtidozakkhkgpjtlcbd` |

## Iteration 2 Verified Results
| Suite / Check | Result | Evidence |
|---|---|---|
| `com.example.AdherenceAndAgentTest` | PASS | 6/6 tests, 0 failures, 0 errors |
| `com.example.SupabaseSyncMergeHelperTest` | PASS | 4/4 tests, 0 failures, 0 errors |
| `com.example.ExampleUnitTest` | PASS | 6/6 tests, 0 failures, 0 errors |
| `com.example.ExampleRobolectricTest` | PASS | 1/1 test, 0 failures, 0 errors |
| `:app:assembleDebug` | PASS | `BUILD SUCCESSFUL in 29s` |
| Emulator cold start (`ArogyaSathi_API36`) | PASS | PID `5886`, 0 crashes with `SecureSessionStore` (AndroidKeyStore) & hardened backup rules |
| Suite / Check | Result | Evidence |
|---|---|---|
| `com.example.AdherenceAndAgentTest` | PASS | 6/6 tests, 0 failures, 0 errors |
| `com.example.ExampleUnitTest` | PASS | 6/6 tests, 0 failures, 0 errors |
| `com.example.ExampleRobolectricTest` | PASS | 1/1 test, 0 failures, 0 errors |
| `:app:assembleDebug` (after `BackHandler` fix) | PASS | `BUILD SUCCESSFUL in 1m 9s` |
| Emulator cold start & Medication screen (`ArogyaSathi_API36`) | PASS | PID `5440`, 0 crashes; Alarm Reliability Guard rendered `Battery Settings` CTA dynamically |
| Android system Back navigation E2E | PASS | Caught bug (Back exited app), added `BackHandler`, verified `KEYCODE_BACK` returns cleanly to Home (`mCurrentFocus=MainActivity`) |
| Profile Cloud Sync subtitle truncation check | PASS | Verified `iter1_profile_fixed.png` (no mid-word truncation) |
