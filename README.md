# LabelSaathi – Offline Regional Language Label Reader

LabelSaathi is an offline-first native Android accessibility app (Kotlin + Jetpack Compose) that helps elderly, rural, and Telugu/Hindi-speaking users read and hear English medicine and food packaging labels on-device.

## Architecture

```
CameraX / Photo Picker
        │
        ▼
ImageQualityAnalyzer (EXIF rotation, low-light / glare / blur check, optional contrast boost)
        │
        ▼
OcrEngine (On-device ML Kit Text Recognition v2 — Latin + Devanagari fallback)
        │
        ▼
LanguageIdentifierService (On-device ML Kit Language ID)
        │
        ▼
LabelSectionParser (Deterministic, hallucination-free grouping into Warnings, Dosage, Expiry, Ingredients, Nutrition)
        │
        ▼
TranslationManager (On-device ML Kit Translate — English / Telugu / Hindi offline packs)
        │
        ▼
TextToSpeechManager (Android TTS — te-IN / hi-IN / en-IN with adjustable clarity rate)
        │
        ▼
ScanHistoryRepository (Local Room DB — 100% private on device)
```

## Key Modules

- `domain/` — Domain models, `Task` coroutine bridge, deterministic `LabelSectionParser`.
- `ml/` — `ImageQualityAnalyzer`, `OcrEngine`, `LanguageIdentifierService`, `TranslationManager`, `TextToSpeechManager`.
- `data/local/` — Room database (`LabelSaathiDatabase`, `ScanDao`, `ScanRecordEntity`, `ScanHistoryRepository`).
- `data/preferences/` — DataStore Preferences for target language, UI language, speech speed, Wi-Fi-only downloads, auto-speak, contrast boost, large text, and safety disclaimer speech toggle.
- `ui/` — Material 3 high-contrast accessible Compose screens (`ScanScreen`, `ResultScreen`, `HistoryScreen`, `ModelsSettingsScreen`, `LabelSaathiRoot`), localized UI strings (`English`, `తెలుగు`, `हिन्दी`).

## Offline Setup

1. Open the **Models** tab while connected to the internet.
2. Download the **English**, **Telugu (`తెలుగు`)**, and/or **Hindi (`हिन्दी`)** offline translation packs (~30 MB each).
3. Verify device **TTS Voices** status; tap **Install Voice** if Telugu or Hindi voice data is missing on the handset.
4. Switch the device to Airplane Mode — live scanning, OCR, section organization, translation, speech playback, and scan history continue running offline on-device.

## Completed vs Deferred

- **Completed**
  - CameraX live preview with tap-to-focus, flash toggle, zoom slider, and zero-permission Photo Picker fallback.
  - Real on-device image quality checks and optional grayscale contrast boost.
  - Real ML Kit Text Recognition v2 (Latin & Devanagari fallback) with line confidence reporting.
  - Real ML Kit Language Identification & Translation with opt-in offline model download/delete management.
  - Real Android TextToSpeech playback (`te-IN`, `hi-IN`, `en-IN`) with speed control (`0.65×`, `0.78×`, `1.0×`) and spoken medicine safety disclaimer.
  - Deterministic bilingual section organizer preserving verbatim original text.
  - Local Room scan history with search, filters, bookmarks, and delete/clear controls.
  - Full UI localization in English, Telugu, and Hindi, plus extra-large text accessibility mode and adaptive NavigationBar/NavigationRail layout.
  - Live `ConnectivityManager` Online/Offline status pill.
  - Unit & Robolectric tests for parsing, image quality, Room persistence, and key Compose UI flows.
- **Deferred (Roadmap)**
  - [ ] Tesseract OCR fallback for printed Telugu script (ML Kit v2 currently supports Latin and Devanagari scripts).
  - [ ] ML Kit Document Scanner perspective-flattening flow for curved bottles.
  - [ ] Additional regional language packs (e.g., Kannada, Tamil, Bengali).
  - [ ] Hardware airplane-mode latency benchmark on physical iQOO device.

## Safety & Privacy

LabelSaathi processes images and text exclusively on the device and does not upload packaging photos or scans to any server. It translates visible text verbatim and does not provide medical advice; users should always verify dosages and warnings with a doctor or pharmacist.
