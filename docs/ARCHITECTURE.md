# Architecture MVP

## Couches

- `library`: validation des imports et modele de livre.
- `epub`: extraction texte minimale depuis EPUB pour alimenter le TTS natif.
- `speech`: facade autour de `TextToSpeech`, etat de lecture et preferences vocales.
- `settings`: persistance DataStore des reglages voix.
- `MainViewModel` + `MainActivity`: orchestration et interface Compose.

## Reprise de lecture

DataStore conserve la liste des EPUB importes sous forme d'URI persistantes, le livre selectionne et l'index de l'enonce vocal courant. Au demarrage, l'application rouvre les URI disponibles, extrait a nouveau le texte, puis reprend la lecture depuis l'index sauvegarde lorsque l'utilisateur appuie sur Lire.

## TTS natif

L'application utilise uniquement `android.speech.tts.TextToSpeech`. Le manifeste declare `android.intent.action.TTS_SERVICE` dans `queries`, requis pour les apps Android 11+ qui enumerent les moteurs TTS.

Les voix qui demandent une connexion reseau sont masquees dans la liste afin de privilegier l'objectif hors ligne. Le bouton d'installation ouvre l'activite systeme d'installation des donnees vocales.

## Readium

Les dependances `readium-shared`, `readium-streamer` et `readium-navigator` sont deja declarees. La prochaine iteration doit brancher Readium pour ouvrir une `Publication`, rendre l'EPUB visuellement et synchroniser le TTS avec les locators au lieu d'utiliser l'extraction texte minimale.

Readium Kotlin Toolkit 3.1.2 impose `minSdk 23` via `readium-navigator`. L'application suit cette contrainte plutot que d'utiliser `tools:overrideLibrary`, afin d'eviter des erreurs runtime sur Android 5.x.
