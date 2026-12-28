# QuillIndex — Cursive Paleography &amp; Census Ledger Workbench (Italian)

**QuillIndex** (`com.northfield.quillindex`) è uno studio genealogico e di manoscritti d'archivio Android su misura per il **miglioramento dell'inchiostro offline al 100%**, la **trascrizione in corsivo ancorata alle righe** e l'**indicizzazione strutturata delle colonne del censimento**.

## Funzionalità principali
- **Motore CLAHE su dispositivo per sbavature e macchie**: Separa l'inchiostro ferrogallico sbiadito e i tratti a matita dalle macchie d'ingiallimento con un `Canvas` interattivo a confronto diviso.
- **Banco di lavoro a scorrimento diviso sincronizzato**: Confronta la scansione originale accanto alla tavola migliorata e modifica riga per riga.
- **Selettore foto senza permessi e target di condivisione**: Importa scansioni e condividi immagini, con widget Glance per la schermata Home.
- **QuillIndex Pro**: Paleografia **Gemini 2.5 Flash**, **dossier PDF** affiancati, **pacchetti di ricerca ZIP**, indicizzazione incrociata dei cognomi e **backup cloud Cloud Firestore** opzionale.

## Compilazione e verifica
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Privacy e supporto
- Informativa sulla privacy: [PRIVACY_POLICY.it.md](PRIVACY_POLICY.it.md)
- Sviluppatore: Northfield Software LTD (`support@northfieldsoftware.co.uk`)