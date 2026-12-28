# BandKey — Tactical RF Field Manual & FCC Ham Radio Exam Prep

**BandKey** (`com.northfield.bandkey`) is an offline-first amateur radio exam workbook, interactive vector schematic trainer, dipole/coax feedline calculator, and ITU/ARRL band-plan atlas engineered by **Northfield Software LTD**.

## Key Features

### Generous Free Tier (100% Offline, Zero Ads, Zero Forced Login)
- **Complete Technician, General & Extra Exam Drills**: Leitner weak-subelement spaced weighting across FCC NCVEC public-domain concepts and schematic questions.
- **Interactive Schematic Inspector**: Vector RLC resonance, Pi-match, NPN common-emitter, bridge rectifier, low-pass filter, and directional SWR coupler diagrams with tap-to-inspect component roles.
- **Interactive Band-Plan Spectrum Ruler**: Touch-scrubbable 160m–70cm spectrum ruler filterable by license class, mode (CW, Data/FT8, SSB, FM), and frequency search.
- **Dipole & Coax Feedline Lab**: Half-wave (`468 / f_MHz`) and quarter-wave (`234 / f_MHz`) geometry visualizer with RG-58, RG-8X, RG-213, LMR-400, and 450-ohm ladder-line attenuation + SWR mismatch ERP math.
- **Daily FCC Question-of-the-Day Notification**: Answer A/B/C/D directly inside the Android notification shade without opening the app.
- **Plain-Text, CSV & JSON Backup**: Portable study logs with formula-injection protection.

### BandKey Pro (Google Play Billing)
- **Gemini 2.5 Flash RF Concept Tutor**: Structured field analogies, step-by-step Ohm/decibel math, and memory hooks for missed exam questions.
- **Printable PDF Diagnostic Packet**: Export subelement readiness and dipole build sheets via Android Share Sheet.
- **Optional Multi-Device Cloud Sync**: Tenant-scoped Google Sign-In + Cloud Firestore backup.
- **Custom Weak-Topic Drill Generator**: Focus specifically on subelements below the 74% FCC pass mark.

## Build From Source (GitHub Actions / Gradle)
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Privacy
Read our full [Privacy Policy](PRIVACY_POLICY.md) or visit `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#band-key`.
