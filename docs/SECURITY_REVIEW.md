# Security Review

## Fixed Issues
1. **Hardcoded MongoDB Atlas credentials removed** from `MedicalReportsRepository.kt` and `AgenticToolExecutor.kt`. *Action required by owner*: rotate password on the legacy MongoDB cluster since git history still holds it.
2. **Hardcoded Doctor Portal password (`"doc123"`) removed** from `AppViewModel.kt`; replaced with Supabase Auth (`signInWithEmailPassword`).
3. **Gemini API key moved off URL query string** to `x-goog-api-key` header in `GeminiApiClient.kt` and `AgenticAIEngine.kt`.
4. **Supabase publishable key header hygiene**: `sb_publishable_...` sent strictly in `apikey` header; `Authorization: Bearer <jwt>` used only for signed-in user sessions.
5. **Owner-only Row Level Security (RLS)** on all 5 user-owned tables (`patient_profiles`, `medications`, `appointments`, `checkups`, `medical_reports`) using `TO authenticated` and `(select auth.uid()) = user_id`. `get_advisors(type="security")` returned `0` lints.
6. **JSON injection prevented** in `OnDeviceHealthcareAgent.kt` via `escapeJson(...)`.
7. **Git hygiene**: `.env`, `local.properties`, and `debug.keystore` confirmed excluded by `.gitignore`.

## Remaining Security Risks (Prioritized)
1. **High — Client-side Gemini API key exposure**: `supabase/functions/gemini-proxy/index.ts` is ready; deploy it with `GEMINI_API_KEY` secret and switch `GeminiApiClient`/`AgenticAIEngine` to call the proxy before public release.
2. **High — Unencrypted local Room/JSON PHI**: `medical_reports/*.json` and `healthassist_database.db` are now excluded from unencrypted cloud auto-backup (`backup_rules.xml` + `data_extraction_rules.xml`), but remain unencrypted inside app-private storage (consider SQLCipher for strict compliance).
3. **Resolved (Iter 2) — In-memory Supabase Auth session**: Replaced with Android Keystore AES-256-GCM encrypted `SecureSessionStore.kt` + automatic token refresh.
4. **Resolved (Iter 2) — Unencrypted cloud auto-backup**: Hardened `backup_rules.xml` and `data_extraction_rules.xml` to exclude PHI databases, scanned reports, and session prefs.
5. **Low — Explicit Room Migrations**: Replaced deprecated `fallbackToDestructiveMigration()` with `fallbackToDestructiveMigrationOnDowngrade(dropAllTables = false)`; add versioned `Migration` objects before bumping DB schema beyond v3.
