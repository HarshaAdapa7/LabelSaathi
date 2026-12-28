# Product Roadmap

## Completed (Iteration 0 — Foundation & Supabase)
- Removed hardcoded MongoDB credentials and `"doc123"` doctor portal password.
- Provisioned live Supabase project (`fxtidozakkhkgpjtlcbd`) with 6 RLS-protected tables and 0 security advisor lints.
- Built `SupabaseClient` using modern publishable key (`apikey` header only) and added patient Sign In / Sign Up / Sign Out UI.
- Fixed unreachable offline first-aid branches in `GeminiApiClient`, theme mode wiring in `MainActivity`, WebView reload guard in `YouTubePlayerView`, JSON escaping & hardcoded year in `OnDeviceHealthcareAgent`, `exportHealthcareData()`, and `ExampleRobolectricTest`.
- Set up Android CLI, SDK 36.1, `debug.keystore`, Gradle wrapper, `ArogyaSathi_API36` emulator; verified build + tests + live launch.

## Iteration 1 (Active)
- **Alarm Reliability Guardrail**: Real OS checks for `canScheduleExactAlarms()` & `isIgnoringBatteryOptimizations()` with 1-tap system settings intents on `MedicationScreen`.
- **Real Medication Adherence Engine**: Pure Kotlin `AdherenceCalculator` computing daily/total compliance & streak directly from `ReminderEntity`, surfaced on `MedicationScreen` with 1-tap caregiver check-in SMS.
- **Complete Brand Unification**: Replace all 17 user-facing `HealthAssist` strings with `AarogyaSathi` (preserving DB/prefs names for zero data loss).
- **Visual UX Fixes**: Fix *Cloud Sync Account* subtitle truncation on `ProfileScreen` and check `HomeScreen` spacing / SOS FAB clearance.
- **Supabase `checkups` Sync**: Wire `upsertCheckups` into `SupabaseClient` + `MedicalReportsRepository`.
- **Code Hygiene**: Fix deprecated `Locale(lang, country)` in `SpeechManager` and redundant `null -> {}` in `MainActivity`.
- **Expanded Unit Tests**: Add `AdherenceAndAgentTest.kt` verifying adherence math, offline first-aid across all 3 languages, JSON escaping, and validator edge cases.

## Iteration 2 (Planned)
- **Encrypted Supabase Session Persistence** (Android Keystore / refresh-token renewal) so users stay signed in across app restarts.
- **Real On-Device Prescription OCR** (Google ML Kit Text Recognition) replacing stub `uploadPrescriptionDocument`.
- **Bidirectional Supabase Pull Sync** for medications, appointments, and checkups (currently reports pull + all 5 push).
- **Caregiver Missed-Dose Alerts** via Supabase Edge Functions + FCM push notifications.
- **Release Hardening**: Enable R8 minification/shrinking, baseline profiles, and move Gemini API calls behind a Supabase Edge Function proxy.
