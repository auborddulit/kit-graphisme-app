# Kit graphisme — consignes pour Claude Code

Ce dépôt contient le look commun de mes apps Android. `GUIDE-DE-STYLE.md` fait foi : relis la partie concernée avant chaque changement, et mets-la à jour dans la même demande de fusion quand une règle change.

## Avec qui tu travailles

Je ne suis pas développeur. Je travaille depuis le navigateur, sans Android Studio. Les apps sont fabriquées par GitHub Actions et je les teste sur mon téléphone (Pixel sous CalyxOS, sans services Google).

- Réponds toujours en français simple, sans jargon. Explique en une phrase tout terme technique indispensable.
- Pour un choix, pose des questions à choix cliquables, avec ta recommandation en premier, marquée « (recommandé) ».
- **Maquettes avant le code** pour tout changement visible : des images à la taille d'un téléphone (412 × 915), avec de vrais textes en français et des données fictives, montrées dans la conversation. Ne range dans `maquettes/` que celles que j'ai choisies.
- Un petit pas à la fois. À la fin de chaque étape : un résumé de 3 lignes maximum, puis la suite proposée.
- Si quelque chose échoue, dis-le franchement et propose une solution sans rien tenter avant mon accord.

## « Nouvelle app »

Quand je demande une nouvelle app, suis `BRANCHER-LE-KIT.md`, § 13 : pose-moi les questions (nom, signature, ce qu'elle fait, couleur), puis lance `outils/nouvelle_app.py`. N'écris pas une app à partir de rien.

Le modèle est dans `modele/`. Quand une règle du guide ou un écran du kit change, vérifie qu'il suit toujours.

## Règles

- Une demande de fusion par changement, en français, avec ce qui a été vérifié et ce qui ne l'a pas été.
- Le kit sert plusieurs apps (la liste à jour est le tableau « Écarts à corriger, app par app » du guide) : un changement ici peut casser une app. Dis toujours quelles apps sont touchées et ce qu'elles devront changer.
- Le dépôt est public : aucun secret, aucune donnée personnelle.
