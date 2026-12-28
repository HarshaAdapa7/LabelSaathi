# Performance Report

## Measured Baselines (Iteration 0)
- **Debug APK size**: `23.53 MB` (unminified debug build, includes Compose Material Icons Extended + Maps + Firebase AI).
- **Clean incremental `:app:assembleDebug`**: `3m 12s` on first full Kotlin compile (no Gradle daemon).
- **Emulator cold start**: App rendered Language Selection immediately with WHPX acceleration and zero main-thread crashes.

## Identified Bottlenecks & Fixes
1. **Unconditional WebView reload (`YouTubePlayerView.kt`)**: Fixed in Iteration 0 by guarding `loadDataWithBaseURL` with `webView.tag != selectedVideo.youtubeVideoId`.
2. **RLS policy evaluation performance**: Wrapped `auth.uid()` in `(select auth.uid())` so Postgres evaluates it once per statement instead of per row.
3. **Missing indexes**: Added 11 B-tree indexes across `user_id`, `patient_phone`, `status`, and `specialization`. (Supabase performance advisor reports `unused_index` INFO simply because the tables are newly created with zero app queries yet.)
4. **Future release optimizations (Backlog)**:
   - Enable `isMinifyEnabled = true` + `isShrinkResources = true` for release builds (Material Icons Extended alone contributes several MB when unshrunk).
   - Add Compose Baseline Profiles to improve cold start on low-end Android devices.
