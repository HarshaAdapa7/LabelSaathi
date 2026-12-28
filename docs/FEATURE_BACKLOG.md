# Feature Backlog (Prioritized)

| Priority | Feature | Problem Solved | Impact | Feasibility | Status |
|---|---|---|---|---|---|
| **P0** | Alarm Reliability & Battery Optimization Guard | OEM Android battery killers silently drop medication alarms | Critical | High (native APIs) | Done (Iter 1) |
| **P0** | Medication Adherence Score & Caregiver Check-In SMS | One-way reminders lack compliance visibility & accountability | High | High (local Room + SMS) | Done (Iter 1) |
| **P0** | Brand Unification (`HealthAssist` → `AarogyaSathi`) | Conflicting app names hurt user trust on first launch | High | High | Done (Iter 1) |
| **P0** | Supabase `checkups` Sync | Schema table exists in Postgres but app only synced 4/5 tables | High | High | Done (Iter 1) |
| **P0** | Android System Back / Predictive Back Fix (`BackHandler`) | Pressing Back on any subscreen exited the entire app | Critical | High | Done (Iter 1) |
| **P1** | UI Truncation Fix (`ProfileScreen`) | Truncated Cloud Sync subtitle | Medium-High | High | Done (Iter 1) |
| **P1** | Encrypted Supabase Session Persistence | Users must re-authenticate on every cold app start | High | Medium | Done (Iter 2) |
| **P1** | On-Device Prescription OCR (ML Kit) | `uploadPrescriptionDocument` currently inserts a stub record | High | Medium | Backlog (Iter 3) |
| **P1** | Bidirectional Supabase Pull Sync (meds/appts/checkups) | Multi-device restore requires pulling all tables, not only reports | High | Medium | Done (Iter 2) |
| **P2** | Gemini API Supabase Edge Function Proxy | Eliminates embedding Gemini key in client APK | High (Security) | Medium | Ready to Deploy (Iter 2) |
| **P2** | Backup / PHI Exclusion Rules | Prevent unencrypted auto-backup of health records | High (Security) | High | Done (Iter 2) |
| **P2** | Live Google Places / Routes Wiring | Requires user's `GOOGLE_MAPS_API_KEY`; real traffic ETAs | High | Medium | Backlog (Iter 2) |
| **P2** | Caregiver Missed-Dose Push Alerts (FCM) | Remote alerts for elderly parents' missed doses | High | Medium-Low | Backlog (Iter 3) |
| **P2** | Release R8 Minification & Room Explicit Migrations | Replace `fallbackToDestructiveMigration()` & shrink APK | High | Medium | Backlog (Iter 3) |
