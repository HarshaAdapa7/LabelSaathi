# Competitor Analysis

| Dimension | Practo | Apollo 24\|7 | Tata 1mg | AarogyaSathi (Current) | Advantage / Gap |
|---|---|---|---|---|---|
| **Problem solving** | Doctor booking & clinics | Hospital ecosystem + pharmacy | Pharmacy & diagnostics | Offline SOS, reminders, trilingual guide, vault | Stronger offline/emergency focus; weaker live doctor network |
| **Functionality** | Strong booking, reviews | Broad elective care | Strong fulfillment | Medications, checkups, appointments, SOS, first-aid, AI | Needs live Google Places/Maps key & prescription OCR |
| **UX/UI** | Cluttered upsells | Moderate clutter | Banner-heavy | Clean Material 3, minimal, high-contrast SOS | Fixing lingering `HealthAssist` branding & FAB overlap |
| **Technology** | Cloud-first | Cloud-first | Cloud-first | Kotlin + Compose + Room + Supabase RLS | Add encrypted session persistence & offline queue |
| **AI capabilities** | Basic chat/triage | Symptom bots | Medicine info | Offline NLP + Gemini REST + voice agentic tools | Needs live Gemini key & safer proxy in prod |
| **Security** | Proprietary | Proprietary | Proprietary | Owner-only Supabase RLS, 0 advisor lints, no hardcoded creds | Needs encrypted local storage (SQLCipher/Keystore) & ABDM review |
| **Performance** | Heavy SDKs | Heavy | Heavy | Lightweight 23.5 MB debug APK, offline-first Room | Add Compose baseline profiles / release R8 minify |
| **Reliability** | Network-dependent | Network-dependent | Network-dependent | Exact alarms + boot receiver + OEM battery checks (adding) | Strongest differentiator vs super-apps |
| **Differentiation** | Large doctor supply | Hospital trust | Fast delivery | Trilingual offline-first + zero-friction SOS + alarm reliability | Clear niche for Tier-2/3 & chronic/elderly families |

## Biggest Remaining Competitive Weaknesses
1. Real prescription OCR scanning (currently `uploadPrescriptionDocument` saves a stub record — must integrate ML Kit Text Recognition in a future iteration).
2. Live hospital discovery via Google Places API (wired only when `GOOGLE_MAPS_API_KEY` is provided; currently uses `VerifiedHealthcareData` fallback).
3. Multi-device caregiver sync & push notifications for missed doses.
4. Persistent Supabase Auth refresh token storage (currently session lives in memory).
