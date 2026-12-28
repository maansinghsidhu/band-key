# Privacy Policy — BandKey (`com.northfield.bandkey`)

**Effective Date:** December 28, 2026  
**Publisher:** Northfield Software LTD (Developer: Maani Singh)  
**Registered Address:** 89 Queens Head Road, Birmingham, UK  
**Contact:** `maanindersinghsidhu@gmail.com`

## 1. Offline-First & Zero Forced Account
BandKey's core FCC exam drills, vector schematics, band-plan atlas, dipole/SWR calculator, and daily question notifications run 100% locally on your device using Room and Android DataStore. No account creation or internet connection is required to study.

## 2. Optional Google Sign-In & Cloud Firestore Sync
If you optionally choose to sign in with Google in Settings to sync your exam attempts, weak subelements, AI tutor notes, and saved antenna builds across devices:
- Authentication is handled via Google Credential Manager and Firebase Authentication (`fleet-04-maani`, tenant `band-key-vwwzu`).
- Synced records are stored strictly under your private user document (`/users/{uid}/...`) in Cloud Firestore (`band-key`).
- We do not sell, rent, or share your personal data with advertisers or third-party data brokers.

## 3. Optional Gemini AI RF Concept Tutor
When you tap **Ask Gemini RF Tutor**, only the selected public FCC question text, subelement code, and schematic title are sent to Firebase AI Logic (`gemini-2.5-flash`) to generate your RF explanation. No personal identity information is included in AI prompts.

## 4. Payments & Google Play Billing
Subscriptions and lifetime unlocks are processed directly by Google Play Billing. Northfield Software LTD never receives or stores your credit card or banking details.

## 5. Permissions & Data Deletion
BandKey requests zero sensitive runtime permissions (no camera, location, microphone, or contacts). Notifications (`POST_NOTIFICATIONS`) are strictly optional for Daily Quiz actions. You may sign out, export/delete local study records, or request cloud record deletion anytime by emailing `maanindersinghsidhu@gmail.com`.
