# Changelog

Toutes les modifications notables du projet seront documentées dans ce fichier.

Le format suit l'esprit de Keep a Changelog, et le projet utilise une version sémantique lorsque cela devient utile.

## [0.1.0] - 2026-04-25

### Ajouté

- Projet Android Kotlin + Jetpack Compose.
- Import EPUB via Storage Access Framework.
- Extraction texte EPUB minimale.
- Lecture vocale via `android.speech.tts.TextToSpeech`.
- Paramètres voix : vitesse, ton, voix native et filtrage par langue.
- Barre de contrôle de lecture compacte.
- Reprise de lecture persistante avec DataStore.
- Dépendances Readium Kotlin Toolkit 3.1.2 préparées.
- Tests unitaires pour validation d'import, préférences vocales, filtrage voix et persistance.
