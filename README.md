# Lecteur Audio EPUB Android

Application Android open source pour importer un fichier EPUB local et le lire à voix haute avec le moteur vocal natif du téléphone, sans service cloud et sans moteur vocal embarqué propriétaire.

## Fonctionnalités

- Import EPUB via Storage Access Framework.
- Lecture vocale avec `android.speech.tts.TextToSpeech`.
- Utilisation des voix hors ligne fournies par Android, Google Voice, Samsung Voice ou tout moteur TTS installé.
- Réglages de vitesse, ton et voix dans un écran Paramètres.
- Filtrage des voix disponibles par langue.
- Reprise de lecture persistante : EPUB importés, livre sélectionné et position audio sont sauvegardés via DataStore.
- Dépendances Readium Kotlin Toolkit 3.1.2 déclarées pour préparer l'intégration EPUB avancée.

## Captures et état du projet

Le projet est au stade MVP : la lecture audio EPUB fonctionne et la base est prête pour une première publication GitHub. L'extraction texte EPUB est volontairement minimale pour valider le flux utilisateur avant l'intégration complète Readium `Publication`/`Navigator`.

## Prérequis

- Android Studio récent.
- JDK 17.
- Android SDK installé via Android Studio.
- Téléphone Android en mode développeur ou émulateur.
- Android 6.0/API 23 minimum, car `readium-navigator:3.1.2` déclare `minSdk 23`.

## Construire et tester

Ouvrir le dossier dans Android Studio, laisser Gradle synchroniser les dépendances, puis lancer la variante `debug`.

En ligne de commande :

```powershell
.\gradlew.bat :app:assembleDebug --warning-mode all
.\gradlew.bat test --warning-mode all
```

Sur macOS/Linux :

```bash
./gradlew :app:assembleDebug --warning-mode all
./gradlew test --warning-mode all
```

## Architecture

Voir [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Roadmap

Voir [docs/ROADMAP.md](docs/ROADMAP.md).

## Contribuer

Les contributions sont bienvenues. Voir [CONTRIBUTING.md](CONTRIBUTING.md).

## Sécurité

Pour signaler une vulnérabilité ou un problème de confidentialité, voir [SECURITY.md](SECURITY.md).

## Licence

Ce projet est publié sous licence Apache License 2.0. Voir [LICENSE](LICENSE).
