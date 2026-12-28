# BandKey (`band-key`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #82 of 150 (Wave 3 · Position #22/30)
- **Package ID:** `com.northfield.bandkey`
- **Google Play Title (`<= 30` chars):** `BandKey: Ham Radio Exam Prep`
- **Cluster & Pillar:** `C1` — STEM, Licensing Exams, Chess, Aviation & Deep-Skill Mastery Studios (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **90/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `band-key-vwwzu`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `band-key`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#band-key`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Offline FCC ham exam schematics, dipole calc & band atlas
- **Competitor Gap Verified:** Ham radio exam apps gate full Technician/General/Extra NCVEC question pools behind subscriptions, drop offline access in remote field tests, and fail to pair circuit-schematic drills with practical dipole antenna and band-plan field references.
- **Primary ASO Keyword:** `ham radio license exam prep`
- **Secondary ASO Keywords:** `fcc technician general extra`, `dipole antenna length calc`, `amateur radio band plan`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Segmented Band-Chart & Schematic Inspector Sheet**
- **Design Archetype:** Tactical RF Field Manual
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F5F5F0` · Dark Surface: `#111311`
  - Primary Accent: `#D97706` · Secondary Accent: `#2563EB`
- **Typography Pairing:** Space Grotesk + IBM Plex Mono (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive RF band-allocation spectrum ruler with privilege-class filters and resonant half-wave dipole geometry visualizer
- **Native Android Superpower:** Notification Action Daily FCC Question-of-the-Day Quiz with direct A/B/C/D inline answer buttons
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Offline NCVEC public-domain question-pool engine with weak-subelement Leitner weighting, interactive vector schematic-symbol & RLC circuit quiz renderer, half-wave/quarter-wave dipole & coax velocity-factor calculator (468/f_MHz), and searchable ITU/ARRL band-plan spectrum table.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline complete Technician, General & Extra exam drills with schematic questions, zero ads and zero login wall
- Interactive ARRL/FCC band-plan spectrum ruler filterable by license class, mode & frequency
- Half-wave dipole, quarter-wave vertical & SWR feedline loss calculator
- Plain-text & CSV mock-exam score breakdown share

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`bandkey_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`bandkey_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`bandkey_pro_lifetime`): `$44.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) personalized RF schematic & propagation breakdown for missed exam questions
- Multi-device study progress & custom field antenna log sync via Firebase Auth + Cloud Firestore
- Printable PDF mock-exam diagnostic packet & dipole build-sheet export
- Cross-class subelement mastery analytics, custom weak-topic drill generator & field-kit presets
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  gemini-2.5-flash structured-JSON RF Concept & Schematic Tutor that breaks down missed Extra/General exam circuit or propagation questions using intuitive field analogies and step-by-step Ohm/decibel math.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/exam_attempts`, `users/{uid}/antenna_builds`, `users/{uid}/weak_subelements`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-start-technician-schematic-drill.yaml`
- `.maestro/02-calculate-dipole-length-and-band-plan.yaml`
- `.maestro/03-answer-exam-and-review-weak-subelements.yaml`
