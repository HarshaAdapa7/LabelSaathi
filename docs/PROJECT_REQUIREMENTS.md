# Project Requirements

## Functional Requirements
- **Multilingual onboarding & UI**: Instant switching between English (`en`), Telugu (`te`), and Hindi (`hi`) persisted locally.
- **Hospital locator & routing**: Filter by All / Government / Private / Emergency / High Rated / Nearest, radius picker (5–50 km), straight-line/road estimate, Google Maps handoff, and direct dialing.
- **Emergency SOS**: 1-tap 108/112 dialing, emergency contact configuration, live GPS SMS alert, and offline first-aid guides with video tutorials.
- **Healthcare reminders**: Medications, doctor appointments, and periodic checkups stored in Room SQLite with exact alarms, boot recovery, snooze/done actions, and adherence tracking.
- **Alarm reliability guardrails**: Detect exact-alarm permission & battery-optimization restrictions on Android 12+ and guide users to allow uninterrupted medication alarms.
- **AI assistants**: Non-diagnostic offline reminder/first-aid agent plus voice-driven agentic tool execution with optional Gemini API cloud reasoning.
- **Medical reports vault & cloud sync**: Local JSON cache + authenticated Supabase PostgreSQL sync (`patient_profiles`, `medications`, `appointments`, `checkups`, `medical_reports`) and public read-only `doctors` directory.
- **Doctor portal**: Authenticated Supabase Auth sign-in for doctors to view/accept/decline appointment requests.

## Non-Functional Requirements
- **Privacy & Security**: Zero hardcoded credentials, modern publishable API keys only in client APK, strict owner-only RLS on all patient tables, non-diagnostic safety guardrails.
- **Reliability**: Zero crashes on cold start, graceful offline fallback on all network calls, exact alarm scheduling across device reboots.
- **Maintainability**: Pure Kotlin domain logic with JVM + Robolectric unit test coverage, zero unused dead branches.
- **Accessibility & UX**: High-contrast emergency controls, clean typography, no overlapping FABs or truncated critical labels.
