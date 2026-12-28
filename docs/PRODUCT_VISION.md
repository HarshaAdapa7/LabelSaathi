# AarogyaSathi — Product Vision

## Mission
Make life-saving healthcare navigation, reliable medication adherence, multilingual guidance (English, Telugu, Hindi), and personal health records **offline-first, private, and instantly accessible** for every Indian household — without dark patterns, ad clutter, or paywalled emergencies.

## Target Users
1. **Chronic-care patients** (diabetes, hypertension, thyroid, cardiac) needing rock-solid Android medication alarms that survive OEM battery killers.
2. **Elderly & regional-language families** in Tier-2/3 cities and rural areas who prefer Telugu or Hindi voice/text assistance and large, high-contrast SOS buttons.
3. **Caregivers** supporting parents remotely who need clear adherence tracking and one-tap emergency escalation.
4. **Patients in emergencies** who need sub-second access to 108/112, GPS SMS alerts, nearby trauma hospitals, and offline first-aid steps without network dependency.

## Core Differentiation
- **Offline-first reliability**: Room SQLite + `AlarmManager.setExactAndAllowWhileIdle` + `BootReceiver` + offline first-aid protocols work with zero internet.
- **Native trilingual UX** (English / Telugu / Hindi) across UI, voice assistant, AI agent, and first-aid guides.
- **Zero-monetization-friction emergencies**: No diagnostic upsells, ads, or subscription walls blocking 108/112 or medication reminders.
- **Patient-owned cloud sync**: Optional encrypted-in-transit Supabase PostgreSQL backup protected by strict per-user Row Level Security (`auth.uid() = user_id`).
