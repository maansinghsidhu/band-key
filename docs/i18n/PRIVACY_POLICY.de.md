# Datenschutzrichtlinie — BandKey (`com.northfield.bandkey`)

**Datum des Inkrafttretens:** 28. Dezember 2026  
**Herausgeber:** Northfield Software LTD (Entwickler: Maani Singh)  
**Registrierte Adresse:** 89 Queens Head Road, Birmingham, UK  
**Kontakt:** `maanindersinghsidhu@gmail.com`

## 1. Offline-First &amp; Kein Zwangskonto
BandKeys Kernfunktionen (Prüfungstrainings, Vektorschaltpläne, Band-Plan-Atlas, Dipol-/SWR-Rechner und tägliche Quiz-Benachrichtigungen) laufen zu 100% lokal auf Ihrem Gerät mittels Room und Android DataStore. Es ist kein Konto oder Internet erforderlich.

## 2. Optionale Google-Anmeldung &amp; Cloud Firestore Sync
Wenn Sie sich optional mit Google anmelden, um Prüfungsfortschritte, schwache Unterelemente, KI-Tutor-Notizen und Antennenbauten geräteübergreifend zu synchronisieren:
- Die Authentifizierung erfolgt über Google Credential Manager und Firebase Authentication (`fleet-04-maani`, Mandant `band-key-vwwzu`).
- Synchronisierte Datensätze werden streng unter Ihrem privaten Benutzerdokument (`/users/{uid}/...`) in Cloud Firestore (`band-key`) gespeichert.
- Wir verkaufen oder teilen Ihre personenbezogenen Daten niemals mit Werbetreibenden.

## 3. Optionaler Gemini AI HF-Konzept-Tutor
Wenn Sie auf **Gemini HF-Tutor fragen** tippen, werden nur der ausgewählte öffentliche FCC-Fragetext, der Unterelementcode und der Schaltplantitel an Firebase AI Logic (`gemini-2.5-flash`) gesendet. Es werden keine persönlichen Identitätsdaten in KI-Prompts übermittelt.

## 4. Zahlungen &amp; Google Play Billing
Abonnements und lebenslange Freischaltungen werden direkt über Google Play Billing abgewickelt. Northfield Software LTD erhält oder speichert niemals Ihre Kreditkarten- oder Bankdaten.

## 5. Berechtigungen &amp; Datenlöschung
BandKey fordert null sensible Laufzeitberechtigungen an. Benachrichtigungen (`POST_NOTIFICATIONS`) sind für tägliche Quiz-Aktionen streng optional. Sie können sich jederzeit abmelden, lokale Lernaufzeichnungen löschen oder die Löschung von Cloud-Daten per E-Mail an `maanindersinghsidhu@gmail.com` anfordern.
