# Next Iteration Plan (Iteration 3)

After Iteration 2 passed 17/17 tests, build, and live emulator cold start, the highest-leverage improvements for **Iteration 3** are:

1. **Deploy `gemini-proxy` Edge Function & Wire Client**
   - Deploy `supabase/functions/gemini-proxy/index.ts` via Supabase MCP/CLI (once `GEMINI_API_KEY` secret is provided) and update `GeminiApiClient` / `AgenticAIEngine` to call it with the user's Supabase JWT.
2. **Real On-Device Prescription OCR**
   - Replace stub `AppViewModel.uploadPrescriptionDocument()` with ML Kit Text Recognition (`com.google.mlkit:text-recognition`) extracting medicine names, dosages, and dates directly on-device before saving to Room + Supabase.
3. **Caregiver Missed-Dose Push Notifications**
   - Supabase Edge Function + cron/FCM alert sending real-time notifications to a linked caregiver account when a chronic-care dose goes unacknowledged past the grace window.
4. **Release Hardening & APK Size Optimization**
   - Enable `isMinifyEnabled = true` and `isShrinkResources = true` for `release`, test with ProGuard keep rules, and consider migrating `AppDatabase` schema export (`exportSchema = true`) for explicit versioned migrations.
5. **Live Google Places / Routes Integration**
   - Wire `HospitalRepository.placesApi` and `RoutesRepository.routesApi` with graceful fallback to `VerifiedHealthcareData` once `GOOGLE_MAPS_API_KEY` is provided in `.env`.
