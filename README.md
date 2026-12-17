# ReMemo — Groupe 16

ReMemo est une application Android de révision par flashcards. Chaque utilisateur dispose d’une bibliothèque locale et d’un historique de révisions. L’accueil regroupe les cartes nouvelles et celles dont l’échéance est atteinte.

## Installation et lancement

1. Cloner le dépôt avec `git clone https://github.com/gabriochee/4AL-Android-Groupe-16.git`.
2. Ouvrir le dossier `4AL-Android-Groupe-16` dans Android Studio. Installer la plateforme Android SDK 37 dans le SDK Manager et sélectionner le JDK intégré à Android Studio pour Gradle.
3. Laisser Android Studio synchroniser le projet avec le Gradle Wrapper fourni. La première synchronisation nécessite une connexion Internet.
4. Sélectionner un téléphone ou un émulateur sous Android 9 (API 28) ou version ultérieure, puis exécuter le module `app` avec **Run**.

Les comptes sont locaux à l’appareil. Pour la démonstration, utiliser un mot de passe fictif. Cette version pédagogique enregistre les mots de passe en clair dans la base locale.

## Première révision

1. Créer un compte et ouvrir la bibliothèque. Un compte neuf ne contient aucune carte.
2. Créer un deck linguistique et choisir **Anglais**. Ajouter une carte avec `chat` au recto et `conversation` au verso.
3. Lancer **Réviser** depuis le deck ou revenir à l’accueil et commencer les révisions du jour.
4. Toucher un mot souligné pour consulter le dictionnaire. Fermer la définition et toucher une zone vide de la carte pour la retourner.
5. Faire glisser le verso en diagonale pour enregistrer son évaluation.

| Direction | Évaluation |
| --- | --- |
| Haut gauche | Again |
| Haut droite | Hard |
| Bas gauche | Good |
| Bas droite | Easy |

Le bilan affiche la durée, le nombre de cartes, les évaluations, les XP et les prochaines échéances. Une carte déjà évaluée réapparaît quand son échéance est atteinte. Pour recommencer immédiatement une démonstration, ajouter une nouvelle carte.

## Suivre sa progression

Depuis l’accueil, toucher le bloc **Niveau** pour ouvrir la progression du compte connecté. L’écran affiche le grade actuel, les XP et la série de jours de révision. Le bouton **Accueil** et le bouton Retour d’Android ramènent à l’accueil.

Chaque carte évaluée rapporte 1 XP, avec 2 XP supplémentaires pour **Good** ou **Easy**. Le grade passe de Bronze à Argent à 500 XP, puis à Or à 1 500 XP. Plusieurs révisions le même jour comptent pour une seule journée dans la série. Si aucune carte n’a encore été révisée aujourd’hui, la série d’hier reste valable jusqu’à la fin de la journée.

## Fonctionnalités et choix techniques

- **Kotlin et Jetpack Compose** pour les écrans et les composants réutilisables. Le thème Material suit le mode clair ou sombre du système.
- **MVVM** pour séparer l’affichage, la gestion de l’état dans les ViewModels et les accès aux données dans les repositories.
- **Room** pour conserver les comptes, les decks, les cartes et les évaluations. Le couple identifiant de session et position de la carte empêche d’enregistrer deux fois le même passage.
- **FSRS** via `fsrskt` pour recalculer la stabilité et la difficulté après une évaluation et déterminer la prochaine révision.
- **Dictionnaire** via Free Dictionary API pour l’anglais et WiktApi pour le français. Les recherches sont asynchrones. Le cache Room distingue les mots par langue et permet de relire une définition déjà chargée sans réseau. En cas d’erreur réseau, une nouvelle tentative est proposée.
- **Bibliothèque** avec decks classiques ou linguistiques. L’éditeur permet d’associer des images, du son et des liens sur les deux faces. Les médias choisis sont copiés dans le stockage privé de l’application et affichés dans les aperçus et les révisions ; chaque face doit contenir du texte ou un média.

## Compilation et tests unitaires

Depuis la racine du dépôt, sous Windows avec PowerShell, exécuter

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

Sous macOS ou Linux, exécuter

```sh
sh gradlew :app:assembleDebug :app:testDebugUnitTest
```

Les tests couvrent notamment la sélection des cartes, la planification FSRS, le regroupement de l’historique, le dictionnaire, les XP, la série de jours consécutifs et le bilan de session. Ils s’exécutent sans téléphone ni émulateur.

- Rapport des tests dans `app/build/reports/tests/testDebugUnitTest/index.html`
- APK de développement dans `app/build/outputs/apk/debug/app-debug.apk`
