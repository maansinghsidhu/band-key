# Politique de Confidentialité — BandKey (`com.northfield.bandkey`)

**Date d'entrée en vigueur :** 28 décembre 2026  
**Éditeur :** Northfield Software LTD (Développeur : Maani Singh)  
**Adresse enregistrée :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**Contact :** `maanindersinghsidhu@gmail.com`

## 1. Fonctionnement Hors Ligne et Absence de Compte Obligatoire
Les examens blancs FCC, les schémas vectoriels, l'atlas des bandes, la calculatrice de dipôles/ROS et les notifications de questions quotidiennes de BandKey s'exécutent 100 % localement sur votre appareil à l'aide de Room et d'Android DataStore. Aucune création de compte ni connexion Internet n'est requise pour étudier.

## 2. Connexion Google Optionnelle et Synchronisation Cloud Firestore
Si vous choisissez optionnellement de vous connecter avec Google dans les Paramètres pour synchroniser vos tentatives d'examen, vos sous-éléments faibles, vos notes du tuteur IA et vos constructions d'antennes enregistrées entre vos appareils :
- L'authentification est gérée via Google Credential Manager et Firebase Authentication (`fleet-04-maani`, locataire `band-key-vwwzu`).
- Les enregistrements synchronisés sont stockés strictement sous votre document utilisateur privé (`/users/{uid}/...`) dans Cloud Firestore (`band-key`).
- Nous ne vendons, ne louons ni ne partageons vos données personnelles avec des annonceurs ou des courtiers de données tiers.

## 3. Tuteur de Concepts RF Gemini AI Optionnel
Lorsque vous touchez **Demander au tuteur RF Gemini**, seuls le texte public sélectionné de la question FCC, le code du sous-élément et le titre du schéma sont envoyés à Firebase AI Logic (`gemini-2.5-flash`) pour générer votre explication RF. Aucune information d'identité personnelle n'est incluse dans les invites de l'IA.

## 4. Paiements et Google Play Billing
Les abonnements et les déblocages à vie sont traités directement par Google Play Billing. Northfield Software LTD ne reçoit ni ne stocke jamais les détails de votre carte bancaire ou de vos informations de paiement.

## 5. Autorisations et Suppression des Données
BandKey demande zéro autorisation sensible à l'exécution (pas de caméra, de localisation, de microphone ou de contacts). Les notifications (`POST_NOTIFICATIONS`) sont strictement facultatives pour les actions du questionnaire quotidien. Vous pouvez vous déconnecter, exporter/supprimer les enregistrements d'étude locaux ou demander la suppression des enregistrements cloud à tout moment en envoyant un e-mail à `maanindersinghsidhu@gmail.com`.
