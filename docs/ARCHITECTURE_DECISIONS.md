# Architecture Decisions (ADR)

## ADR-001: Supabase REST (OkHttp + `org.json`) Instead of `supabase-kt`
- **Context**: Existing Gradle setup includes OkHttp, Moshi, Retrofit, and Compose BOM `2024.09.00` without Ktor/supabase-kt.
- **Decision**: Implement `SupabaseClient` directly on OkHttp + `org.json` against Supabase PostgREST (`/rest/v1/*`) and Auth (`/auth/v1/*`).
- **Trade-off**: Zero new dependencies, smaller APK, fast builds; slightly more manual JSON mapping (mitigated by clean unit-tested helpers).

## ADR-002: Modern Publishable Key (`sb_publishable_...`) in `apikey` Header Only
- **Context**: Supabase docs prohibit sending `sb_publishable_*` keys as `Authorization: Bearer` tokens because they are opaque keys, not JWTs.
- **Decision**: Send `apikey: <sb_publishable_...>` on every request and send `Authorization: Bearer <user-jwt>` only when a user session is active.

## ADR-003: Owner-Only Per-Command RLS on All Patient Tables
- **Context**: Healthcare data requires strict tenant isolation.
- **Decision**: Every user-owned table (`patient_profiles`, `medications`, `appointments`, `checkups`, `medical_reports`) uses `user_id uuid default auth.uid() references auth.users(id) on delete cascade` with separate `SELECT`, `INSERT`, `UPDATE`, `DELETE` policies for `TO authenticated` using `(select auth.uid()) = user_id` (both `USING` and `WITH CHECK`). `doctors` is `SELECT`-only for `TO anon, authenticated`.

## ADR-004: Preserve Room DB & SharedPreferences File Names During Rebrand
- **Context**: Renaming `healthassist_database.db` or `healthassist_prefs` would silently orphan existing users' local reminders and settings.
- **Decision**: Rebrand all user-facing text and AI personas to `AarogyaSathi` while keeping storage identifiers unchanged until a versioned migration is justified.

## ADR-005: Pure Kotlin Domain Helpers for Testability
- **Context**: Android framework classes (`PowerManager`, `AlarmManager`, `org.json.JSONObject`) stub out in plain JVM unit tests.
- **Decision**: Keep `AdherenceCalculator`, `ActionValidator`, and `escapeJson` pure Kotlin so JVM unit tests run in milliseconds without Robolectric overhead.
