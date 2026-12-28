# Informativa sulla privacy — QuillIndex

**Data di entrata in vigore:** 28 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**Contatto:** `support@northfieldsoftware.co.uk` · `+447821354276`

## 1. Memorizzazione locale offline
QuillIndex funziona offline per impostazione predefinita. Scansioni, impostazioni CLAHE, trascrizioni e indici dei cognomi sono memorizzati localmente nel database Room privato dell'app e nelle preferenze DataStore.

## 2. Funzioni cloud opzionali (Livello Pro)
- **Paleografia Gemini 2.5 Flash (Firebase AI Logic):** Quando tocchi esplicitamente **Trascrivi pagina** con Pro attivo, l'immagine del manoscritto migliorata viene trasmessa in modo sicuro a Google Firebase AI Logic al solo scopo di restituire il JSON di trascrizione strutturato.
- **Accesso Google opzionale e backup cloud:** L'accesso con Google Credential Manager è rigorosamente facoltativo. Se abilitato, documenti e indici sono archiviati nel percorso privato tenant (`users/{uid}/...`) in Cloud Firestore (`quill-index`).

## 3. Autorizzazioni e assenza di tracker pubblicitari
- **Fotocamera (`android.permission.CAMERA`):** Utilizzata solo quando scegli di catturare una scansione all'interno del banco di lavoro.
- **Selettore foto:** Utilizza il Photo Picker di sistema senza permessi.
- QuillIndex non contiene **alcuna pubblicità** e **nessun SDK di analisi comportamentale di terze parti**.

## 4. Eliminazione dei dati
Puoi disconnetterti, cancellare i fogli di esempio o richiedere l'eliminazione completa dei record sincronizzati nel cloud contattando `support@northfieldsoftware.co.uk`.