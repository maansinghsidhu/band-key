# Informativa sulla Privacy — BandKey (`com.northfield.bandkey`)

**Data di Efficacia:** 28 dicembre 2026  
**Editore:** Northfield Software LTD (Sviluppatore: Maani Singh)  
**Indirizzo Registrato:** 89 Queens Head Road, Birmingham, UK  
**Contatto:** `maanindersinghsidhu@gmail.com`

## 1. Offline-First &amp; Nessun Account Forzato
Le funzioni principali di BandKey (quiz d'esame, schemi vettoriali, atlante delle bande, calcolatore dipoli/ROS e notifiche quiz giornaliere) funzionano al 100% localmente sul tuo dispositivo tramite Room e Android DataStore. Non è richiesto alcun account o connessione internet per studiare.

## 2. Accesso Google Facoltativo &amp; Sincronizzazione Cloud Firestore
Se scegli facoltativamente di accedere con Google nelle impostazioni per sincronizzare i progressi d'esame, i sottoelementi deboli, le note del tutor AI e le antenne salvate tra i dispositivi:
- L'autenticazione è gestita tramite Google Credential Manager e Firebase Authentication (`fleet-04-maani`, tenant `band-key-vwwzu`).
- I record sincronizzati sono memorizzati rigorosamente sotto il tuo documento utente privato (`/users/{uid}/...`) in Cloud Firestore (`band-key`).
- Non vendiamo, affittiamo o condividiamo i tuoi dati personali con inserzionisti o broker di terze parti.

## 3. Tutor di Concetti RF Gemini AI Opzionale
Quando tocchi **Chiedi al Tutor RF Gemini**, vengono inviati a Firebase AI Logic (`gemini-2.5-flash`) solo il testo della domanda pubblica FCC selezionata, il codice del sottoelemento e il titolo dello schema per generare la spiegazione RF. Nessuna informazione di identità personale è inclusa nei prompt AI.

## 4. Pagamenti &amp; Google Play Billing
Gli abbonamenti e gli sblocchi a vita sono elaborati direttamente da Google Play Billing. Northfield Software LTD non riceve né memorizza mai i dati della tua carta di credito o bancari.

## 5. Autorizzazioni &amp; Eliminazione dei Dati
BandKey richiede zero autorizzazioni di runtime sensibili. Le notifiche (`POST_NOTIFICATIONS`) sono rigorosamente facoltative per le azioni del quiz giornaliero. Puoi uscire, esportare/eliminare i record di studio locali o richiedere l'eliminazione dei record cloud in qualsiasi momento inviando un'e-mail a `maanindersinghsidhu@gmail.com`.
