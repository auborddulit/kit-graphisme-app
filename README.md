# Kit graphisme des apps d'auborddulit

Le look commun de mes apps Android : couleurs, police, composants, écrans de réglages et règles de style.

*Plusieurs apps, une seule famille.*

## Ce qu'il contient

- [`GUIDE-DE-STYLE.md`](GUIDE-DE-STYLE.md) : les règles de style communes (l'esprit, l'identité, les couleurs, les écrans, les menus, les textes, la façon de travailler), et la liste de ce qui reste à corriger dans chaque app.
- [`maquettes/`](maquettes) : les écrans types validés (accueil, réglages, À propos, réglage d'un widget) deux exemples de catégories en couleur (tuiles teintées, pastilles) les écrans de la connexion à un Nextcloud et les écrans communs (À propos, Quoi de neuf, bandeau, panneau, écran vide, filtres), en clair et en sombre. Les fichiers `-planche.png` montrent les deux côte à côte.
- [`kit-base/`](kit-base) : couleurs, police Outfit et textes communs (français et anglais), pour toutes les apps et leurs widgets.
- [`kit-code/`](kit-code) : le code commun sans écran ni Internet : dates, recherche sans accents, secrets chiffrés, notifications. Pour toutes les apps, avec ou sans Compose.
- [`kit-compose/`](kit-compose) : le thème et les composants Jetpack Compose (en-têtes, cartes, boutons, réglages, À propos, Quoi de neuf, langue, bandeau, panneau, filtres…).
- [`kit-nextcloud/`](kit-nextcloud) : la connexion à un serveur Nextcloud, pour les apps qui en ont besoin. C'est la seule brique qui a accès à Internet.
- [`gradle/commun/`](gradle/commun) : la fabrication commune des apps (version, signature, journal, contrôle des traductions). `essai.keystore` est une clé d'essai publique : elle ne signe que des apps d'essai.
- [`modele/`](modele) : l'app de départ que fabrique la commande `outils/nouvelle_app.py` ([mode d'emploi](BRANCHER-LE-KIT.md#13-créer-une-nouvelle-app)). Elle est sous GPL-3.0, comme les apps ; le reste du kit est sous MIT.
- [`BRANCHER-LE-KIT.md`](BRANCHER-LE-KIT.md) : comment brancher le kit dans une app (sous-module Git).

## Apps concernées

Les apps d'auborddulit qui branchent le kit ou suivent son guide de style. La liste à jour est le tableau « [Écarts à corriger, app par app](GUIDE-DE-STYLE.md#écarts-à-corriger-app-par-app) » du guide de style : c'est la seule à tenir à jour quand une app arrive.

## Licence

MIT, pour que le kit puisse aller dans toutes les apps, quelle que soit leur licence (GPL, AGPL ou MIT). La police Outfit garde sa propre licence, la SIL Open Font License ([`licences/Outfit-OFL.txt`](licences/Outfit-OFL.txt)).

---

## English

The shared look of my Android apps: colors, font, components, settings screens and style rules. See [`GUIDE-DE-STYLE.md`](GUIDE-DE-STYLE.md) (in French). License: MIT (Outfit font: SIL Open Font License).
