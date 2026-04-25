# Contribuer

Merci de contribuer au projet Lecteur Audio EPUB Android.

## Principes

- Garder l'application légère et utilisable hors ligne.
- Utiliser le moteur TTS natif Android uniquement.
- Préférer les bibliothèques open source maintenues.
- Eviter les services cloud, OCR ou dépendances payantes dans le MVP.
- Garder les changements petits, testables et faciles à relire.

## Installation locale

1. Installer Android Studio et le SDK Android.
2. Ouvrir le dossier du projet.
3. Laisser Gradle synchroniser.
4. Lancer les vérifications :

```powershell
.\gradlew.bat :app:assembleDebug --warning-mode all
.\gradlew.bat test --warning-mode all
```

## Avant une Pull Request

- Vérifier que la build debug passe.
- Vérifier que les tests unitaires passent.
- Tester manuellement l'import EPUB et la lecture vocale si le changement touche l'UI, l'import ou le TTS.
- Mettre à jour `README.md`, `docs/ARCHITECTURE.md` ou `docs/ROADMAP.md` si le comportement change.

## Style de code

- Kotlin idiomatique.
- Jetpack Compose pour l'UI.
- Pas de logique métier lourde directement dans les composables.
- DataStore pour les préférences simples.
- Tests unitaires pour les règles pures : filtrage, codec, validation, progression.

## Licence des contributions

Sauf mention contraire explicite, toute contribution soumise au projet est fournie sous la licence Apache License 2.0 du projet.
