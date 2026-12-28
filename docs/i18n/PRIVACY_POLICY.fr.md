# Politique de confidentialité — QuillIndex

**Date d'entrée en vigueur :** 28 décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, Royaume-Uni  
**Contact :** `support@northfieldsoftware.co.uk` · `+447821354276`

## 1. Stockage local prioritaire hors-ligne
QuillIndex fonctionne hors-ligne par défaut. Les scans, paramètres de filtres CLAHE, transcriptions, lignes de recensement et index patronymiques sont stockés localement sur votre appareil dans la base de données Room privée et les préférences DataStore.

## 2. Fonctionnalités cloud optionnelles (Offre Pro)
- **Paléographie Gemini 2.5 Flash (Firebase AI Logic) :** Lorsque vous appuyez explicitement sur **Transcrire la planche** avec l'abonnement Pro actif, l'image améliorée est transmise en toute sécurité à Google Firebase AI Logic dans le seul but de renvoyer le JSON de transcription structurée.
- **Connexion Google optionnelle et sauvegarde cloud :** Se connecter avec Google Credential Manager dans les paramètres est strictement optionnel. Lorsqu'elle est activée, vos documents et enregistrements sont stockés sous le chemin utilisateur privé (`users/{uid}/...`) dans Cloud Firestore (`quill-index`).

## 3. Permissions et absence de traqueurs tiers
- **Appareil photo (`android.permission.CAMERA`) :** Utilisé uniquement lors de la capture d'un scan dans l'atelier.
- **Sélecteur de photos :** Utilise le sélecteur de photos natif sans permission intrusive d'Android.
- QuillIndex ne contient **aucune publicité** et **aucun kit de développement d'analyse comportementale tiers**.

## 4. Suppression des données
Vous pouvez vous déconnecter, effacer les folios locaux ou demander la suppression complète des enregistrements synchronisés dans le cloud en contactant `support@northfieldsoftware.co.uk`.
