# @@NOM@@ — consignes pour Claude Code

*FR : @@SIGNATURE@@ · EN : @@SIGNATURE_EN@@*

- Dépôt : `@@DEPOT@@`, public
- Identifiant : `io.github.auborddulit.@@PAQUET@@` (ne change plus après la première publication)
- Nom affiché : « @@DEBUT@@ » fin, « @@FIN@@ » en gras
- Licence : GPL-3.0 ou ultérieure. Vérifier que chaque bibliothèque est compatible.

## Le kit fait foi

Le look, le code commun et la façon de travailler viennent du sous-module `kit-graphisme-app/`. Avant de commencer, lire ses fichiers `CLAUDE.md`, `GUIDE-DE-STYLE.md` et `BRANCHER-LE-KIT.md`. En cas de contradiction, ce fichier passe avant le guide ; signaler la contradiction au lieu de trancher seul.

- Reprendre ce que le kit fournit (écrans, dates, recherche, secrets, notifications, connexion Nextcloud) au lieu de le réécrire. Un manque du kit devient un ticket dans son dépôt.
- Une maquette validée avant tout changement d'écran.
- Tutoiement ; anglais dans `values/`, français dans `values-fr/`. Aucun texte ni code couleur dans les écrans.
- Un bandeau, jamais de toast. Aucun service Google.

## Avec qui tu travailles

Le propriétaire n'est pas développeur : il décide, et essaie l'app sur son téléphone (Pixel sous CalyxOS).

- Français simple, sans jargon.
- S'arrêter et demander avant tout choix qui change ce qu'il voit, ce qui sort du téléphone, ou qui serait pénible à défaire. Questions à choix cliquables, celui conseillé en premier, marqué « (recommandé) ».
- Décider seul pour le reste (bibliothèques, organisation du code, essais), et le dire en une phrase.
- À la fin de chaque étape : ce qui marche, ce qui n'a pas été vérifié, ce qu'il doit essayer.
- Ne jamais affaiblir un essai pour le faire passer. Ne jamais demander un mot de passe ou une clé dans la conversation.
- Tenir à jour `SUIVI.md`, et le lire en premier.

## But

@@PHRASE@@

<!-- À compléter avec le propriétaire : ce qu'il fait avec l'app, et ce qu'elle ne fait pas. -->

## Règles à ne jamais enfreindre

1. **Aucun accès à Internet** tant que le propriétaire ne l'a pas décidé. Sinon : dire chaque connexion dans `FICHE` (`Ecrans.kt`) et dans le README. Un essai vérifie que « À propos » dit vrai.
2. **Dépôt public** : aucun secret, aucune donnée personnelle. Données fictives dans les essais, les tickets et les captures.

## Fabrication

GitHub Actions, avec la fabrication commune du kit (`.github/workflows/fabrication.yml`) : un APK d'essai par demande de fusion, un APK signé `@@FICHIER@@.apk` à chaque fusion. Tout changement visible a sa ligne dans `CHANGELOG.md`, en français et en anglais.
