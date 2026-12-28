# Política de privacidad — QuillIndex

**Fecha de entrada en vigor:** 28 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, Reino Unido  
**Contacto:** `support@northfieldsoftware.co.uk` · `+447821354276`

## 1. Almacenamiento local con prioridad offline
QuillIndex opera sin conexión por defecto. Los escaneos, ajustes de filtros CLAHE, transcripciones, filas de censo e índices de apellidos se almacenan localmente en tu dispositivo dentro de la base de datos Room privada y preferencias DataStore.

## 2. Funciones opcionales en la nube (Nivel Pro)
- **Paleografía Gemini 2.5 Flash (Firebase AI Logic):** Cuando tocas explícitamente **Transcribir plancha** con Pro activo, la imagen mejorada se transmite de forma segura a Google Firebase AI Logic exclusivamente para devolver el JSON de transcripción estructurada.
- **Inicio de sesión opcional con Google y copia en la nube:** Iniciar sesión con Google Credential Manager en Ajustes es estrictamente opcional. Cuando se habilita, tus documentos y registros se almacenan bajo la ruta privada del usuario (`users/{uid}/...`) en Cloud Firestore (`quill-index`).

## 3. Permicios y cero rastreadores de terceros
- **Cámara (`android.permission.CAMERA`):** Se usa únicamente al capturar un escaneo dentro del banco de trabajo.
- **Selector de fotos:** Utiliza el selector de fotos sin permisos del sistema Android.
- QuillIndex contiene **cero anuncios** y **cero SDKs de análisis de comportamiento de terceros**.

## 4. Eliminación de datos
Puedes cerrar sesión, borrar folios locales o solicitar la eliminación completa de los registros en la nube contactando a `support@northfieldsoftware.co.uk`.
