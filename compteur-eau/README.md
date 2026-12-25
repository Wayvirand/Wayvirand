# Compteur d'eau

Application Android (Kotlin, Jetpack Compose) pour compter ses verres d'eau et suivre un objectif quotidien.

- Ajout et retrait d'un verre, anneau de progression, volume en ml
- Objectif réglable (1 à 20 verres, 8 par défaut) et taille du verre (100 à 500 ml, 250 par défaut)
- Remise à zéro automatique chaque jour, historique sur 7 jours, série de jours réussis
- Données stockées uniquement sur le téléphone, aucune permission demandée

Android 8.0 (API 26) ou plus récent.

## Compiler

Ouvrir ce dossier `compteur-eau` dans Android Studio et lancer **Run**, ou avec le SDK Android installé :

```sh
./gradlew testDebugUnitTest assembleDebug
```

L'APK est créé dans `app/build/outputs/apk/debug/app-debug.apk`.
