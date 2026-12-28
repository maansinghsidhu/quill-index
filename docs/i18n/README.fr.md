# QuillIndex — Atelier de paléographie cursive et de registres de recensement

**QuillIndex** (`com.northfield.quillindex`) est un studio de généalogie et de manuscrits archivistiques conçu pour **l’amélioration de l’encre 100 % hors-ligne**, **la transcription cursive ancrée par ligne** et **l’indexation structurée des colonnes de recensement**.

## Capacités principales
- **Moteur CLAHE sur l’appareil pour la suppression des taches et transparences** : Sépare les traits d’encre méta-gallo-ferrique et de graphite des taches jaunies et de la transparence du verso grâce à un canevas interactif divisé.
- **Atelier à défilement divisé et synchronisé** : Touchez n’importe quelle ancre de ligne sur la planche pour cibler et modifier la ligne correspondante, ou découpez les lignes directement en colonnes tabulaires.
- **Sélecteur de photos sans permission et partage** : Importez des scans via le sélecteur du système ou partagez des images directement dans QuillIndex, et exportez en Markdown, texte brut ou CSV sécurisé.
- **QuillIndex Pro** : Paléographie multimodale **Gemini 2.5 Flash**, **dossiers PDF** comparatifs, **lots de recherche ZIP**, indexation des patronymes multi-document et **sauvegarde cloud optionnelle sur Cloud Firestore**.

## Compilation et vérification
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Confidentialité et support
- Politique de confidentialité : [PRIVACY_POLICY.fr.md](PRIVACY_POLICY.fr.md)
- Développeur : Northfield Software LTD (`support@northfieldsoftware.co.uk`)
