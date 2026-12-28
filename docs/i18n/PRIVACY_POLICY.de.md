# Datenschutzrichtlinie — QuillIndex

**Gültig ab:** 28. Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**Kontakt:** `support@northfieldsoftware.co.uk` · `+447821354276`

## 1. Lokale Offline-Speicherung
QuillIndex arbeitet standardmäßig offline. Scans, CLAHE-Filtereinstellungen, Transkripte, Zensuszeilen und Namensindizes werden lokal auf Ihrem Gerät in der privaten Room-Datenbank und den DataStore-Einstellungen gespeichert.

## 2. Optionale Cloud-Funktionen (Pro-Stufe)
- **Gemini 2.5 Flash Paläographie (Firebase AI Logic):** Wenn Sie explizit auf **Platte transkribieren** tippen, wird das verbesserte Bild sicher an Google Firebase AI Logic übertragen, um strukturiertes Transkriptions-JSON zurückzugeben.
- **Optionale Google-Anmeldung & Cloud-Backup:** Die Anmeldung mit dem Google Credential Manager in den Einstellungen ist streng optional. Wenn sie aktiviert ist, werden Ihre Dokumente und Einträge unter Ihrem privaten Benutzerpfad (`users/{uid}/...`) in Cloud Firestore (`quill-index`) gespeichert.

## 3. Berechtigungen & keine Werbung von Drittanbietern
- **Kamera (`android.permission.CAMERA`):** Wird nur beim Aufnehmen eines Scans in der Werkbank verwendet.
- **Fotoauswahl:** Verwendet die berechtigungsfreie Android-Fotoauswahl.
- QuillIndex enthält **keinerlei Werbung** und **keine Tracking-SDKs von Drittanbietern**.

## 4. Datenlöschung
Sie können sich abmelden, lokale Folios löschen oder die vollständige Löschung von Cloud-Datensätzen unter `support@northfieldsoftware.co.uk` anfordern.
