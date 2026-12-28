# BandKey — Design Identity Specification (`com.northfield.bandkey`)

## 1. Brand Archetype & Mood
- **Archetype:** **Tactical RF Field Manual**
- **Personality:** Crisp, high-legibility amateur radio field reference inspired by ARRL technical manuals, brushed-aluminum RF test benches, and oscilloscope spectrum graticules. Zero generic SaaS gradients, zero purple Material boilerplate, zero sign-up friction.
- **Navigation Paradigm:** **Segmented Band-Chart & Schematic Inspector Sheet**
  - Top tactical mode console (`statusBarsPadding()`) switches cleanly between:
    1. **Exam Drill** — Offline NCVEC Technician / General / Extra drills with Leitner weak-subelement weighting, inline interactive vector schematic diagrams, expandable **Schematic Inspector Sheet** (`ModalBottomSheet`), and Pro **Gemini 2.5 Flash RF Tutor**.
    2. **Band Atlas** — Interactive **RF Band-Allocation Spectrum Ruler** (`Canvas`) across 160m–70cm with license-class & mode filters and searchable ITU/ARRL band-plan table.
    3. **Antenna Lab** — Interactive **Resonant Half-Wave Dipole & Quarter-Wave Vertical Geometry Visualizer** (`Canvas`) paired with `468 / f_MHz` dipole/coax velocity-factor & SWR mismatch loss calculator + saveable Field Kit presets.
    4. **Field Log** — Subelement mastery analytics, exam history, custom weak-topic drills (Pro), CSV/JSON/PDF diagnostics, Daily QOTD Notification trigger, Play Billing Pro upgrade, and optional Google/Firestore cloud sync.

## 2. Verified WCAG AA Light & Dark Palette (`>= 4.5:1` Contrast)
| Token | Light Mode (`#F5F5F0` Field Paper) | Dark Mode (`#111311` Bench Chassis) | Verified Contrast Notes |
|---|---|---|---|
| `background` / `surface` | `#F5F5F0` | `#111311` | Base manual & darkroom field surfaces |
| `surfaceVariant` / `surfaceContainer` | `#E6E6DE` / `#FFFFFF` | `#1B1F1B` / `#181C18` | Clear card/chart separation without heavy borders |
| `onSurface` / `onBackground` | `#111311` | `#F5F5F0` | `> 16:1` primary legibility |
| `onSurfaceVariant` | `#444742` | `#B8BCB4` | `> 8:1` secondary technical metadata |
| `primary` | `#B45309` (on Light) | `#F59E0B` (on Dark) | `>= 4.6:1` on `#F5F5F0`; `> 8.5:1` on `#111311` |
| `onPrimary` | `#FFFFFF` | `#111311` | `5.03:1` (Light) / `> 8.5:1` (Dark) |
| `TacticalAmber` (Signature Highlight) | `#D97706` (with `#111311` ink) | `#D97706` (with `#111311` ink) | `5.77:1` ink contrast on amber badges & active segments |
| `secondary` | `#2563EB` | `#60A5FA` | `4.72:1` on `#F5F5F0` (`5.16:1` with `#FFFFFF` ink); `> 7.5:1` on `#111311` |
| `error` | `#B91C1C` | `#F87171` | `> 6.5:1` Light / `> 6.8:1` Dark |

- **Material You Dynamic Color:** Supported as an optional toggle in Settings (defaults **OFF** so BandKey's Tactical RF Field Manual palette anchors brand recognition on first launch).

## 3. Typography & Numeric Discipline
- **Display & UI Headings:** `Space Grotesk` (`space_grotesk_regular.ttf`, `space_grotesk_medium.ttf`, `space_grotesk_bold.ttf`)
- **Numeric Telemetry, Frequencies, Formulas & Sub-element Codes:** `IBM Plex Mono` (`ibm_plex_mono_regular.ttf`, `ibm_plex_mono_medium.ttf`, `ibm_plex_mono_semibold.ttf`) with `fontFeatureSettings = "tnum"` on all frequencies, SWR ratios, dipole leg lengths, exam timers, and scores.
- **Font-Scale Resilience:** Tested up to `150%` (`1.5f`) font scaling — cards use flexible `heightIn(min = 48.dp)` and vertical stacking fallback where needed without clipping.

## 4. Signature Interactive Canvas & Motion
1. **Interactive RF Band-Allocation Spectrum Ruler (`SpectrumRulerCanvas`)**: Proportional frequency segments with touch-scrubbable band selection, license-class privilege bars (Technician, General, Extra), mode markers (CW/DATA/SSB/FM), and subtle `TextHandleMove` haptic ticks when stepping across bands.
2. **Resonant Half-Wave Dipole & RLC Vector Schematic Canvas (`DipoleGeometryCanvas` & `SchematicDiagramCanvas`)**: Live scaled wavelength geometry showing feedpoint balun, radiating legs (`234 / f` ft), coax electrical stub, and tappable circuit symbols opening the **Schematic Inspector Sheet**.

## 5. Native Android Superpower
- **Notification Action Daily FCC Question-of-the-Day Quiz**: Rich Android notification with **4 inline `A / B / C / D` action buttons** handled by `QotdAnswerReceiver` directly in the notification shade—grading the answer, updating the streak, and displaying the immediate explanation in-place without forcing an app launch.
