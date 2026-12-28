# QuillIndex — Banco de trabajo de paleografía cursiva y libros de censo

**QuillIndex** (`com.northfield.quillindex`) es un estudio genealógico y de manuscritos archivísticos creado para **mejora de tinta 100 % sin conexión**, **transcripción cursiva anclada por líneas** e **indexación estructurada de columnas de censo**.

## Capacidades principales
- **Motor CLAHE en el dispositivo para eliminación de manchas y sangrado**: Separa trazos de ferrogálica y grafito de manchas amarillentas y transparencias del reverso con un lienzo interactivo dividido.
- **Banco de trabajo con desplazamiento dividido sincronizado**: Toca cualquier anclaje de línea en la plancha para enfocar y editar la fila correspondiente, o divide líneas directamente en columnas tabulares.
- **Selector de fotos sin permisos y objetivo de compartir**: Importa escaneos mediante el selector del sistema o comparte imágenes directamente en QuillIndex, exportando Markdown, texto plano o CSV seguro.
- **QuillIndex Pro**: Paleografía multimodal **Gemini 2.5 Flash**, **dossiers PDF** lado a lado, **paquetes de investigación ZIP**, indexación de apellidos entre documentos y **copia de seguridad opcional en Firestore**.

## Compilación y verificación
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Privacidad y soporte
- Política de privacidad: [PRIVACY_POLICY.es.md](PRIVACY_POLICY.es.md)
- Desarrollador: Northfield Software LTD (`support@northfieldsoftware.co.uk`)
