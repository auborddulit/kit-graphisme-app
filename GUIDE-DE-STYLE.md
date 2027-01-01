# Guide de style des apps d'auborddulit

Ce guide dit à quoi ressemblent et comment se comportent toutes mes apps Android. Il vaut pour les nouvelles apps, et pour les anciennes au fur et à mesure qu'elles sont reprises (voir « Écarts à corriger » à la fin).

Il a été tiré de neuf dépôts : The French Tchou (la référence), Padpermi, Task Norris, Sudo Sandwich, All Your Tank, Data Vador (ex-Conso 4G), Paillasson, Inspector Widget (ex-The Fridge Door) et Gust Busters (ex-AF Wind Widget). Hannibal Lecteur (ex-Ticketoscope) et Mister Trait (ex-Trait d'Union) l'ont suivi ensuite.

**Pour Claude Code :** chaque dépôt d'app renvoie à ce guide dans son `CLAUDE.md`. En cas de contradiction, le cahier des charges de l'app passe avant ce guide, et ce guide passe avant les habitudes. Signale toujours une contradiction au lieu de trancher seul.

---

## 1. L'esprit

1. **Rien ne sort du téléphone sans raison.** Pas de compte, pas de pistage, pas de publicité, aucun service Google (ni Play Services, ni Firebase, ni Google Maps, ni polices téléchargées). Chaque connexion à Internet se justifie et s'écrit dans « À propos » et dans le README.
2. **Une app fait une seule chose, bien.** Elle remplace souvent une app trop grosse et n'en garde que l'utile. Peu de dépendances, pas d'architecture lourde.
3. **Honnête sur ses limites.** L'app se dit « non officielle » quand elle utilise le service de quelqu'un d'autre. Elle parle d'horaires « indicatifs » ou de position « estimée ». Elle n'affirme que ce qu'elle a vérifié (« Ouvert dans l'agenda », pas « Ajouté »).
4. **Utilisable hors ligne.** Ce qui est sur le téléphone reste affiché sans réseau (voir § 10).
5. **Libre et propre.** Le code est public. Aucune vraie donnée personnelle dans le dépôt, les tickets ou les captures : seulement des données fictives. Aucun secret dans le dépôt.

## 2. Identité

### Nom et signature
- Le nom est un **jeu de mots** qui sonne bien et se retient (The French Tchou, Task Norris, Sudo Sandwich, Paillasson…).
- Chaque app a une **signature d'une ligne**, obligatoire, en français et en anglais. Exemple : « Le plein, c'est pour les autres. » Elle apparaît sous le titre du README et en bas de l'écran « À propos ».

### Icônes
- Chaque app a **son icône**, sous forme d'icône adaptative Android avec un **calque monochrome** (pour les icônes à thème d'Android 13 et plus).
- **Un seul dessin par app** : le dessin Arcticons ci-dessous sert pour l'icône de l'app, le calque monochrome et le pack Mister Trait. L'outil `outils/icones.py` fabrique les fichiers Android ([`BRANCHER-LE-KIT.md`](BRANCHER-LE-KIT.md), § 10) : ils ne se modifient jamais à la main.
- **L'icône de l'app** : le dessin au trait encre `#14181A` de 2 dp, sur un fond éclatant propre à l'app (tableau plus bas). Pas de fond transparent, pas de deuxième couleur dans le trait.
- **Exception** : All Your Tank garde son œil en pixels blancs sur fond noir. Dans le pack, il a un dessin au trait comme les autres.
- **Obligatoire : une version Arcticons**, rangée dans le dépôt de l'app sous `branding/arcticons/<nom_de_l_app>.svg`. C'est le style « trait blanc fin » que suivent toutes les apps. Consignes de dessin :
  - un SVG de 48 × 48 ;
  - un trait blanc `#FFFFFF` de 1 px, aux bouts et aux angles arrondis ;
  - aucun aplat, aucun dégradé, aucun texte ;
  - seulement des tracés et des formes simples (`path`, `circle`, `rect`, `line`…), sans transformation : c'est ce que sait convertir le pack.
- **Taille des dessins**, la même impression pour tous (`outils/icones.py harmoniser` s'en charge) :
  - le dessin tient dans un cadre de 42 × 42, au centre de la grille ;
  - un dessin compact occupe la surface d'un carré de 37 × 37 ; un dessin très large ou très haut va jusqu'au bord du cadre ;
  - le trait reste à 1 px, même quand le dessin est agrandi ;
  - moins de 3 % d'écart : on n'y touche pas ;
  - exception : la croix de Data Vador, qui remplit tous ses coins, vise 32,6 au lieu de 37.
- **Taille dans l'icône de l'app** : le dessin est agrandi 1,25 fois. Exception : Mairie Poppins, 1,40 fois, parce que ses détails paraissaient trop petits.
- **Le pack Mister Trait** ([dépôt](https://github.com/auborddulit/trait-d-union)) rassemble ces dessins en un pack d'icônes, à utiliser comme pack d'appoint de Paillasson à côté d'Arcticons. Il les récupère seul dans chaque dépôt, à chaque fabrication et chaque semaine. Pour une **nouvelle app**, ajouter une ligne dans son `sources.json` : le dépôt, le nom du dessin, l'identifiant de l'app et son activité de lancement.
- La licence des dessins Arcticons est **CC BY-SA 4.0**, celle d'Arcticons, pour pouvoir les y proposer.
- Quand l'icône de l'app est déjà dans ce style, le même dessin peut servir de premier plan et de calque monochrome.

**Couleur de fond de l'icône**, une par app (planche : [`13-icones`](maquettes/13-icones-planche.png)) :

| App | Fond |
|---|---|
| The French Tchou | `#FF7AA8` |
| Dirty Hurry | `#FFC21A` |
| Hannibal Lecteur | `#6FA8FF` |
| Task Norris | `#FF6B5E` |
| Mardi McFly | `#1FD6B5` |
| Indiana Notes | `#D9A066` |
| Magnum P.A. | `#FF8AE2` |
| MailGyver | `#9D92FF` |
| John McClean | `#B4C6D0` |
| Harry Popote | `#C77DFF` |
| All Your Tank | `#000000` |
| Data Vador | `#F4F1E8` |
| Gust Busters | `#35CFFF` |
| Mairie Poppins | `#D9B8FF` |
| Paillasson | `#FF9233` |
| Inspector Widget | `#B4E62E` |
| Mister Trait | `#4FE07A` |

Ces couleurs ne servent qu'à l'icône : dans l'app, on garde les accents du § 3. Une nouvelle app prend une couleur qui se distingue des autres, ajoutée ici et dans `outils/icones.json`. GitHub Actions vérifie que les deux disent la même chose et que le trait se lit (au moins 4,5:1).

### Mascotte
Facultative. Si une app en a une, elle se dessine d'un seul trait d'épaisseur constante, sans aplat ni dégradé (comme l'épingle de Padpermi).

## 3. Couleurs

### Le principe
- **Le choix par défaut est « Système »** : l'app prend la couleur du téléphone (Material You, Android 12 et plus).
- L'utilisateur peut choisir l'un des **6 accents** ci-dessous à la place. Sur Android 10 et 11, qui n'ont pas de couleur du téléphone, « Système » affiche Torrent.
- **Accent façon Tchou** : l'accent est foncé en thème clair et clair en thème sombre, pour rester lisible comme texte, comme bouton ou comme trait. Le texte posé sur l'accent est blanc en thème clair et presque noir en thème sombre.
- Tout accent garde un **contraste d'au moins 4,5:1** avec le fond, avec les cartes et avec le texte posé dessus.
- **Aucun code couleur dans les écrans** : tout passe par le thème du kit `kit-graphisme-app`.
- Les **couleurs de sens** ne changent jamais avec l'accent : rouge d'erreur Material 3 pour un retard, une suppression ou une alerte (`#B3261E` en clair, `#F2B8B5` en sombre).

### Les 6 accents

| Nom | Thème clair | Thème sombre | Texte sur l'accent (sombre) |
|---|---|---|---|
| Grenat | `#9C144A` | `#F58CA6` | `#280B13` |
| Abricot | `#B25200` | `#FFA571` | `#270E01` |
| Genêt | `#806704` | `#F8D14F` | `#1D1500` |
| Sapin | `#09633D` | `#75D5A0` | `#001C0D` |
| Torrent | `#027493` | `#77D2F5` | `#001924` |
| Gentiane | `#4A38C8` | `#9BA1FB` | `#12132C` |

Palette « Conflent » : des couleurs du pays. Contrastes vérifiés à chaque envoi par `outils/verifier_couleurs.py` : au moins 4,5:1 sur fond blanc, sur carte grise et sur fond noir. En thème clair, Genêt et Abricot tirent vers le brun : plus clairs, ils ne se liraient plus.

Les anciens accents deviennent : Sarcelle → Torrent, Bleu → Gentiane, Prune → Grenat, Cuivre → Abricot, Ocre → Genêt, Vert → Sapin. Un choix déjà enregistré suit tout seul (`Accent.depuisCle`). Les anciens noms n'existent plus dans le code.

### Les fonds (« Tchou épuré »)

| Rôle | Clair | Sombre |
|---|---|---|
| Fond des écrans | blanc pur `#FFFFFF` | noir pur `#000000` |
| Cartes, champs | gris très clair `#F3F3F3` | gris très foncé `#161616` |
| Texte | `#14181A` | `#ECEFEE` |
| Texte secondaire | `#566064` | `#A3ADB0` |
| Séparateurs | `#DFE3E1` | `#2A3134` |
| Scanface | `#FFFF66` |

Les barres du haut et du bas du téléphone sont transparentes, avec des icônes sombres en thème clair et claires en thème sombre, même quand le thème est forcé.

## 4. Typographie

- **Le nom de l'app, en haut de l'écran d'accueil, s'écrit en Outfit** : la première partie fine et grise, le mot fort en gras et couleur d'accent (« The French **Tchou** »). La police est fournie dans l'app (licence OFL), jamais téléchargée.
- **Tout le reste suit la police du téléphone**, et la taille de texte choisie dans le téléphone.
- Les chiffres qui changent sur place (heures, températures, compteurs) sont **tabulaires**, pour ne pas « danser ».

## 5. Formes et composants

Valeurs de départ tirées de Tchou, à confirmer par les maquettes du kit :
- **Cartes** : coins arrondis de 16 dp, sans bordure, sur fond gris (`#F3F3F3`).
- **Cartes teintées** : une carte peut prendre le fond doux de l'un des 6 accents pour montrer une **catégorie choisie par l'utilisateur** (la catégorie d'une note, d'une tâche…). C'est possible dans toutes les apps, jamais obligatoire.
  - Le nom de la catégorie est toujours écrit sur la carte, dans la couleur « texte doux » de son accent : jamais la couleur seule (§ 11).
  - Un élément sans catégorie garde la carte grise.
  - Une catégorie garde sa couleur quel que soit l'accent de l'app, même « Système ». « Système » n'est pas proposé comme couleur de catégorie : il n'a pas de teinte fixe.
  - Pas de pastille du même accent sur une carte teintée : elle ne se verrait pas.
  - Maquette : [`05-tuiles-teintees`](maquettes/05-tuiles-teintees-planche.png).
- **Bouton principal** : pleine largeur, 56 dp de haut, coins de 16 dp, couleur d'accent. Un seul bouton principal par écran.
- **Bouton secondaire** : même forme, contour fin, pas de remplissage.
- **Pastilles** (« aujourd'hui », « en retard ») : forme de gélule, fond d'accent doux, texte d'accent foncé. Une pastille peut aussi prendre l'accent d'une catégorie, sur le fond de l'écran ou sur une carte grise (exemple : [`06-lignes-pastilles`](maquettes/06-lignes-pastilles-planche.png)).
- **Rangée de filtres** : des pastilles de 40 dp, sous la recherche, qui défilent de côté (« Toutes », « Favoris », puis une par catégorie). Un seul filtre actif à la fois. Maquette : [`20-filtres`](maquettes/20-filtres-planche.png).
  - **La pastille choisie prend la couleur de sa catégorie**, sans point. Pour « Toutes », « Favoris » ou une catégorie sans couleur, elle prend l'accent de l'app.
  - Les autres pastilles sont grises, avec un point de la couleur de leur catégorie si elle en a une.
  - S'il n'y a rien à filtrer (écran vide), pas de rangée.
- **Titres de section** : petits, gris, au-dessus des cartes.
- **Champ de saisie** : fond de carte, coins de 16 dp, 56 dp de haut. Un titre gris au-dessus, et un exemple grisé tant que le champ est vide. Une erreur s'écrit en rouge sous le champ, qui prend alors un contour rouge.
- **Boîte de confirmation** : fond de carte, coins de 28 dp. « Annuler » en couleur d'accent ; le bouton qui confirme s'écrit en rouge quand l'action efface quelque chose (§ 9).
- **Carte d'état**, en haut de l'accueil : ce qui se passe, ce que ça change, et une action (« Réessayer », « Se reconnecter »).
- Tous ces éléments sont fournis par le kit : une app ne les redessine pas.

## 6. Écrans, navigation et menus

Les écrans types validés sont dans [`maquettes/`](maquettes) : accueil, réglages, À propos et réglage d'un widget, en clair et en sombre. S'y ajoutent deux exemples de catégories en couleur (§ 5), des tuiles teintées et des pastilles dans une liste, les six écrans de la connexion à un Nextcloud (§ 10) et les écrans communs (14 à 20 : À propos, Quoi de neuf, bandeau, panneau du bas, écran vide, filtres).

### L'écran d'accueil
- **En haut à gauche, l'icône au trait de l'app et son nom** (en Outfit, voir § 4). L'icône prend la couleur du texte : noire en thème clair, blanche en thème sombre. Une app qui a une mascotte peut la mettre à la place de l'icône.
- **En haut à droite, la roue dentée ⚙** qui ouvre les réglages. C'est le seul chemin vers les réglages, et ils ne sont jamais cachés dans un menu.
- Entre les deux, au besoin, un ou deux boutons à icône pour une action de tout l'écran (chercher, actualiser), placés à gauche de la ⚙.

### Les grandes parties de l'app
- **3 parties ou plus** : une barre d'onglets en bas, avec une icône et un mot par onglet (Padpermi, Sudo Sandwich). L'en-tête avec le nom et la ⚙ reste sur le premier onglet.
- **2 parties** : un sélecteur à cases sous l'en-tête (Tchou : « À venir · Passés »).
- **Plusieurs éléments du même genre** (des listes, des cuves) : des onglets en haut, un par élément (Task Norris).

### Les écrans secondaires (détail, réglages, À propos…)
- **Une seule ligne d'en-tête** : la flèche de retour à gauche, le titre de l'écran à côté, puis les boutons à icône et le menu ⋮ à droite.
- Le nom de l'app n'y apparaît pas.
- Le geste ou la touche « retour » du téléphone fait toujours la même chose que la flèche.

### L'action principale
- **Un bouton flottant avec son texte**, en bas à droite : une icône et un verbe (« + Importer », « + Ajouter »). Il reste visible quand la liste défile.
- Au plus un par écran. Sur un écran qui n'a pas de liste, ou pour une action qui termine un parcours (« Ajouter le widget »), on utilise à la place le bouton principal pleine largeur (§ 5).

### Le menu ⋮
- Il ne contient que **les actions sur l'élément affiché** : partager, renommer, déplacer, supprimer…
- **Jamais Réglages ni À propos** : la ⚙ suffit.
- « Supprimer » vient en dernier.

### Les choix sur un élément
Un appui long, ou le bouton d'un élément, ouvre un **panneau qui monte du bas** avec les actions possibles (Task Norris, All Your Tank). Ces actions sont aussi accessibles sans appui long, pour le lecteur d'écran.

- Coins de 24 dp en haut, une poignée, le nom de l'élément, puis une ligne par action avec son icône (maquette [`18-panneau`](maquettes/18-panneau-planche.png)).
- Ce qui efface s'écrit en rouge et vient en dernier.
- Le même panneau sert à choisir dans une liste de 4 choix ou plus (§ 7) : la ligne choisie a une coche.

### Le retour après une action
- Ce qui se défait (supprimer une tâche, cocher, archiver) se fait **tout de suite**, avec **un bandeau en bas** qui dit ce qui s'est passé et propose « Annuler ».
- **Le bandeau** a les couleurs inversées : sombre en thème clair, clair en thème sombre, avec « Annuler » dans la couleur d'accent de l'autre thème (maquette [`17-bandeau`](maquettes/17-bandeau-planche.png)). Il reste **4 secondes** pour une simple information, **8 secondes** s'il propose une action ou dit une erreur, et plus longtemps si le téléphone le demande (lecteur d'écran). Il se chasse du doigt. Un nouveau bandeau remplace le précédent, et le bouton flottant remonte au-dessus.
- Ce qui ne se défait pas (effacer un billet et son PDF, se déconnecter, tout réinitialiser) demande d'abord **une question de confirmation** (§ 9).
- Pas de petit message qui disparaît tout seul (« toast ») : on utilise le bandeau.

## 7. Écrans de réglages

### Ordre des sections, de haut en bas
1. **Compte**, si l'app se connecte à un serveur : le serveur et le nom d'utilisateur, puis « Se déconnecter » (§ 10)
2. Les réglages propres à l'app
3. **Apparence** : Thème, puis Couleur d'accent
4. **Langue** : Système · Français · English
5. **Mes données** : sauvegarder et restaurer (si l'app a des données à elle)
6. **L'appli** : une ligne « À propos » qui ouvre un écran séparé
7. Tout en bas, en petit : « Nom de l'app 1.2.3 · licence »

### Règles
- **Mêmes mots partout.** Thème : *Système · Clair · Sombre*, dans cet ordre. Couleur d'accent : *Système* puis les 6 accents.
- **Un changement s'applique tout de suite**, sans bouton « Enregistrer ». Deux exceptions : ce qui doit être testé (un compte, une clé), avec un bouton « Enregistrer et tester », et l'ajout d'un widget, avec un bouton « Ajouter le widget ».
- **La commande dépend du nombre de choix** : un sélecteur à cases pour 2 ou 3 choix, un interrupteur pour oui ou non, une ligne qui ouvre une liste pour 4 choix ou plus.
- **Taille du sélecteur à cases** : un cadre de 40 dp de haut, des cases de 32 dp, un texte de 14. La zone à toucher de chaque case fait quand même 48 dp : elle dépasse un peu au-dessus et en dessous du cadre (§ 11).
- **Pastilles de couleur d'accent** : serrées à gauche, une tous les 46 dp, la première alignée sur le texte de la carte.
- **Une phrase d'explication en gris** sous chaque réglage qui n'est pas évident (« « Système » suit le mode clair ou sombre du téléphone. »).

### Réglages d'un widget
1. Un aperçu du widget en haut, qui change en direct.
2. Le contenu (ce qu'affiche le widget).
3. L'apparence : fond *Opaque · Semi-transparent · Transparent*, et couleurs *Système*, un des 6 accents ou *Perso*.
4. Le bouton « Ajouter le widget » (ou « Enregistrer » pour un widget déjà posé).

Précisions :
- Le fond du widget est la couleur de carte du kit (`kit_carte`). *Semi-transparent* = cette couleur à 50 % d'opacité ; *Transparent* = pas de fond.
- Un widget qui montre plusieurs éléments (par exemple deux lignes) a **un choix de couleur par élément**. Deux éléments peuvent prendre la même couleur. « Système » y est toujours la couleur principale du téléphone, et les valeurs par défaut sont choisies pour que les éléments se distinguent (par exemple Système et Abricot).
- Les réglages qui valent pour tous les widgets de l'app (nom affiché d'un élément, fréquence d'actualisation) vont dans **les réglages de l'app**, pas dans celui du widget.
- Jamais les couleurs d'une marque (opérateur, réseau de transport…) : « Perso » permet à l'utilisateur de les choisir lui-même.

## 8. Écran « À propos »

L'écran est fourni par le kit : l'app ne donne que ses textes (maquettes [`14`](maquettes/14-a-propos-planche.png) et [`15`](maquettes/15-a-propos-variante-planche.png)). Toujours dans cet ordre :
1. Icône, nom et signature, puis un encadré pour une app non officielle
2. **Version**, et une ligne « Quoi de neuf », qui ouvre le journal des changements : une carte par version, dans la langue de l'app (maquette [`16`](maquettes/16-quoi-de-neuf-planche.png))
3. **Ce que l'app envoie sur Internet** : chaque connexion, vers quel service et pourquoi. Ou bien « Rien : l'app n'a pas accès à Internet. » Puis la politique de confidentialité, si l'app en a une
4. **Licence**, **code source** (lien vers le dépôt), « Signaler un problème » (facultatif) et **auteur**
5. **Bibliothèques utilisées**, chacune avec sa licence (repliées, elles se déplient sur place)
6. Les crédits éventuels (données, cartes, police, app d'origine pour un fork)

## 9. Textes

- **Tutoiement partout.** Seule exception : Densitron, qui vouvoie.
- **Français et anglais dans toutes les apps.** L'anglais est la langue par défaut (`values/`) et le français est dans `values-fr/`. **Aucun texte visible écrit en dur dans le code.**
- **Phrases courtes et sans jargon**, avec un verbe d'action pour les boutons (« Importer », « Ouvrir le PDF d'origine »).
- **Confirmation** : une question, puis la conséquence. « Supprimer ce billet ? » puis « Le billet et son PDF seront effacés du téléphone. » Le bouton reprend le verbe (« Supprimer »), pas « OK ».
- **Erreur** : ce qui s'est passé, puis ce que tu peux faire. « Aucun code n'a été trouvé dans ce PDF. Ouvre le PDF d'origine depuis le billet. » Jamais de message technique brut.
- **État vide** : l'icône au trait, ce qui manque (« Aucune note pour l'instant »), puis ce qui s'affichera là ou comment commencer. Un bouton seulement si l'écran n'a pas déjà un bouton flottant qui fait la même chose (maquette [`19`](maquettes/19-ecran-vide-planche.png)).
- **Typographie française** :
  - guillemets « » ;
  - espaces insécables avant les unités et dans les durées (« 310 m », « 1 h 15 ») ;
  - point médian · comme séparateur (« Enregistré sur le téléphone · disponible hors ligne ») ;
  - flèche → pour un trajet.
- **Les noms de marques d'autrui** ne servent qu'à désigner leur service. Pas de logo ni de couleurs d'autrui dans l'app.

## 10. Réseau et hors ligne

- Sans réseau, l'app **reste utilisable** : elle affiche ce qu'elle a déjà, avec l'heure de la dernière mise à jour (« Mis à jour il y a 5 min ») et un bouton « Réessayer ».
- L'adresse de chaque serveur est définie à un seul endroit. Chaque requête dit qui elle est (`User-Agent` avec le nom et la version de l'app).
- L'app ménage les serveurs gratuits ou communautaires : peu de requêtes, rien en tâche de fond sans raison, et les gros téléchargements seulement en Wi-Fi quand c'est possible.
- Une position ou une donnée personnelle ne part vers un serveur que si l'écran le dit au moment où elle part.

### Connexion à un Nextcloud

Pour toute app qui range ses données sur un serveur Nextcloud. Les écrans, les textes et le champ de saisie viennent du kit : une app ne les redessine pas, et les mots sont les mêmes partout.

**Les écrans** (maquettes [`07`](maquettes/07-connexion-adresse-planche.png) à [`12`](maquettes/12-deconnexion-planche.png)) :

1. **L'adresse du serveur** : un seul champ, vide, avec `https://cloud.exemple.org` en exemple grisé, une phrase qui dit ce que l'app range sur le serveur, un seul bouton « Se connecter » et une phrase d'aide.
2. **L'attente du navigateur** : « Termine la connexion sur la page de ton serveur, dans le navigateur, puis reviens ici », avec « Rouvrir la page » et « Annuler ».
3. **Les erreurs**, en rouge sous le champ (tableau ci-dessous).
4. **La reconnexion** : quand le serveur n'accepte plus l'app, une carte « Ton serveur refuse la connexion » en haut de l'accueil, avec « Se reconnecter ». Rien n'est effacé. Si la reconnexion échoue, l'écran de l'adresse a en plus un bouton « Annuler », qui ramène à l'app.
5. **La section « Compte »**, en tête des réglages (§ 7) : « Serveur Nextcloud », avec le serveur et le nom d'utilisateur, puis « Se déconnecter ».
6. **La boîte « Se déconnecter ? »** : ce qui est effacé du téléphone, ce qui reste sur le serveur et, en rouge, le nombre de changements pas encore envoyés.

| Ce qui s'est passé | Message |
|---|---|
| Pas de réseau, ou adresse inconnue | « Aucun serveur trouvé à cette adresse. Vérifie l'adresse et ton réseau. » |
| Ce n'est pas un Nextcloud | « Cette adresse ne répond pas comme un serveur Nextcloud. Vérifie l'adresse. » |
| L'adresse n'est pas en `https://` | « Seules les adresses en https:// sont acceptées. Corrige le début de l'adresse. » |
| Le serveur refuse | « Le serveur a refusé la connexion. Réessaie. » |
| L'app attendue (Notes, Tâches, Cookbook…) n'est pas sur le serveur | « L'app Notes n'est pas installée sur ce serveur. Demande à la personne qui s'en occupe de l'ajouter. » |
| Le délai est passé | « Le délai de vingt minutes est passé. Recommence la connexion. » |
| Le certificat du serveur n'est pas reconnu | « Ton téléphone ne reconnaît pas le certificat de ce serveur. Installe-le dans les réglages du téléphone, puis réessaie. » |

**Les règles** :

- **Une seule façon de se connecter** : la page du serveur, ouverte dans le navigateur (le « Login Flow v2 » de Nextcloud). L'app ne voit jamais le vrai mot de passe : elle reçoit un mot de passe d'application. Pas de saisie d'un identifiant et d'un mot de passe dans l'app.
- **Seulement en `https://`**, ajouté tout seul si l'utilisateur ne le tape pas.
- **Les certificats installés à la main sur le téléphone sont acceptés**, pour les serveurs de maison.
- Le mot de passe d'application est gardé chiffré par le téléphone (le « Keystore » d'Android). Il n'apparaît dans aucun journal.
- L'app attend jusqu'à vingt minutes que l'utilisateur termine dans le navigateur, et la connexion en cours reprend si Android ferme l'app entre-temps.
- À la déconnexion, l'app demande au serveur de retirer son mot de passe d'application.
- Le nom que l'app annonce au serveur (`User-Agent`) est son nom lisible : c'est lui que Nextcloud montre dans « Appareils et sessions ».
- L'écran « À propos » dit ce qui part vers le Nextcloud (§ 8).

**Qui fournit quoi** : le kit fournit l'affichage (`kit-compose`), les textes (`kit-base`) et le mécanisme qui parle au serveur (`kit-nextcloud`). Une app ne réécrit rien de tout cela : elle ajoute seulement ce qui lui est propre (quelle app elle attend sur le serveur, ce qu'elle efface à la déconnexion).

`kit-nextcloud` est la seule brique du kit à avoir accès à Internet, et seulement vers le serveur que l'utilisateur a tapé : une app qui ne se connecte à aucun Nextcloud ne la branche pas, et reste sans accès à Internet. La brique applique d'elle-même toutes les règles ci-dessus. Elle garde un compte ou plusieurs, au choix de l'app : Task Norris garde plusieurs comptes, les autres un seul. Elle n'ajoute aucune bibliothèque réseau.

Densitron, qui n'est pas une app Android, reprend les écrans et les règles, avec le vouvoiement (§ 9).

## 11. Accessibilité

- Zones à toucher d'au moins 48 dp.
- Une description pour le lecteur d'écran sur chaque bouton qui n'a qu'une icône.
- Jamais une information portée par la couleur seule : on ajoute toujours un mot ou une icône.
- Le texte suit la taille choisie dans le téléphone, et rien n'est coupé quand elle est grande.

## 12. Animations

Discrètes et courtes. Elles accompagnent, elles n'apportent jamais une information à elles seules. Pas d'animation sans fin, sauf pendant un chargement.

## 13. Technique et publication

- **Nouvelle app** : fabriquée avec la commande du kit ([`BRANCHER-LE-KIT.md`](BRANCHER-LE-KIT.md), § 13), en Kotlin, Jetpack Compose et Material 3.
- **Identifiant** : `io.github.auborddulit.<nom>` pour toute nouvelle app. Les apps existantes gardent le leur, car le changer oblige à réinstaller l'app et fait perdre ses données.
- **Licence** : GPL-3.0 ou ultérieure. AGPL-3.0 ou ultérieure si l'app dépend d'un serveur à moi. Un fork garde la licence et le copyright d'origine. Le kit graphisme, lui, est sous MIT pour pouvoir aller dans toutes les apps.
- **Code commun** : les dates (« hier à 18 h 40 »), la recherche sans accents, les secrets chiffrés, les notifications et les règles de sauvegarde viennent du kit ([`BRANCHER-LE-KIT.md`](BRANCHER-LE-KIT.md), § 12). Une app ne les réécrit pas.
- **Sauvegardes d'Android** : un secret n'y va jamais. Une app qui retrouve ses données sur un serveur n'y met rien (`@xml/kit_sauvegarde_aucune`).
- **Prête pour F-Droid** : pas de bloc de dépendances chiffré par Google (`dependenciesInfo` désactivé), uniquement des bibliothèques libres.

### Fabrication et publication des APK

Toutes les apps utilisent **la même fabrication**, rangée dans le kit : [`.github/workflows/fabriquer-apk.yml`](.github/workflows/fabriquer-apk.yml). Chaque app l'appelle depuis son propre workflow, avec quelques réglages ([`BRANCHER-LE-KIT.md`](BRANCHER-LE-KIT.md), § 8). Une correction faite dans le kit profite à toutes les apps.

- **Chaque demande de fusion** : les essais, puis un **APK d'essai** à télécharger dans l'onglet *Actions* (artefact `apk-essai`). Il est fabriqué sans la vraie clé : il ne remplace pas l'app installée.
- **Chaque fusion dans la branche principale** : un APK signé, publié en **version numérotée `vX.Y.N`** et sous l'étiquette fixe **`latest`**. Le lien `…/releases/latest/download/NomDeLApp.apk` mène donc toujours à la dernière version.
- **Numéro de version** : je décide `X.Y` (0.1, 0.2, 1.0…) dans le `build.gradle` de l'app (`versionName = "0.1"`). `N` est le numéro de fabrication (`GITHUB_RUN_NUMBER`), ajouté à chaque fusion. Le `versionCode` est ce même numéro, plus un décalage fixe si l'app en avait déjà un plus grand. La fabrication refuse une version qui n'a pas la forme `X.Y.N`.
- **Nom du fichier** : le nom de l'app sans espace ni apostrophe, `NomDeLApp.apk` (`DataVador.apk`, `MisterTrait.apk`). Chaque version a aussi `NomDeLApp.apk.sha256`, pour vérifier le fichier téléchargé.
- **Notes de version** : la première partie de `CHANGELOG.md`, puis la liste des changements depuis la version précédente. `CHANGELOG.md` est en français et en anglais (`## version — date`, puis `### Français` et `### English`) et sert aussi d'écran « Quoi de neuf ».
- **Signature** : la clé et ses mots de passe vivent dans les Secrets GitHub, jamais dans le dépôt. Chaque app garde les noms de secrets qu'elle a déjà ; son workflow les passe à la fabrication commune. Sans clé, rien n'est publié. Un APK qui ne serait pas signé avec cette clé n'est pas publié non plus.
- **Dans le code de l'app** : la version, la signature, la copie du journal et le contrôle des traductions viennent d'un seul fichier du kit, [`gradle/commun/app.gradle`](gradle/commun/app.gradle) ([`BRANCHER-LE-KIT.md`](BRANCHER-LE-KIT.md), § 4). Une app ne les réécrit pas.

## 14. Modèle de README

```markdown
<img src="docs/icon.png" alt="" width="96" align="right">

# Nom de l'app

Une phrase qui dit ce que fait l'app et pour qui, **sans Google et sans compte**.

*La signature.*

## Ce qu'elle fait
## Installer
## Vie privée        ← ce qui sort du téléphone, ou « rien »
## Licence

---

## English
(the same, shorter)
```

Pour une app non officielle, un encadré en tête le dit (comme Data Vador).

## 15. Façon de travailler

- **Un ticket par changement** : le besoin, le critère d'acceptation, comment vérifier.
- **Une demande de fusion par ticket**, en français, qui le ferme (`Closes #N` : ce mot-clé reste en anglais). Elle dit ce qui a été testé et ce qui ne l'a pas été.
- **Une maquette validée avant tout changement d'écran.** Les maquettes ont la taille d'un vrai téléphone (412 × 915), avec de vrais textes en français et des données fictives.
- **La fabrication GitHub Actions doit être verte** avant toute fusion. Ne jamais affaiblir un test pour la faire passer.
- **Les questions se posent dans le ticket**, avec des choix et une recommandation, et rien ne change en attendant la réponse.
- **Compte rendu en fin de tâche**, en langage simple : ce qui change pour l'utilisateur, ce qui a été vérifié, ce que je dois tester sur mon téléphone.
- Commits en français, à l'impératif, une idée par commit.

---

## Écarts à corriger, app par app

À traiter une app à la fois, chacune par ses propres tickets.

Le dessin Arcticons est fait pour toutes les apps (`branding/arcticons/`). Il reste à le mettre à la taille commune et à refaire l'icône de chaque app avec l'outil du kit (§ 2). Il reste à ajouter la signature là où elle manque. Quand un accent disparaît, l'app qui l'avait enregistré prend celui qui le remplace (§ 3), ou repasse sur « Système » s'il n'y en a pas, sans plantage.

| App | Principaux écarts |
|---|---|
| **The French Tchou** | Passer au kit (fonds blanc et noir purs). Palette : prendre les 6 accents du kit (§ 3). Textes en dur dans le code, français seulement : passer en français et anglais. Versions à la main. « Importer des billets PDF » devient un bouton flottant « + Importer ». Les petits messages (toasts) deviennent des bandeaux. |
| **Sudo Sandwich** | Remplacer ses 5 accents par les 6 du kit. Passer au tutoiement. Signature : « Sudo, fais-moi un sandwich. » Les petits messages (toasts) deviennent des bandeaux. |
| **Padpermi** | Ajouter « Système » et adopter les accents façon Tchou (le kit d'identité est à mettre à jour). Thème dans l'ordre Système · Clair · Sombre. Passer au tutoiement. « À propos » à sortir des réglages. En-tête des écrans secondaires sur une seule ligne. |
| **Task Norris** | Ajouter le choix de l'accent. « Auto » devient « Système ». Section Apparence à placer après les réglages de l'app. « À propos » à créer. Icône et nom à gauche, ⚙ à droite : Réglages et À propos sortent du menu ⋮. Connexion Nextcloud : remplacer son assistant d'ajout de compte et son champ de saisie par ceux du kit, et son mécanisme de connexion par `kit-nextcloud`, en gardant plusieurs comptes (§ 10). Son réglage réseau, qui refuse les certificats installés à la main, est à retirer. |
| **All Your Tank** | Mettre à jour les outils de fabrication avant tout. « Téléphone » devient « Système », « Neutre » disparaît, accents du kit. Passer en français et anglais. L'identifiant `fr.allyourtank.app` reste. En haut de l'accueil, l'icône et le nom de l'app à la place de « Brasserie ». |
| **Data Vador** (ex-Conso 4G) | Brancher `kit-base`. Widget : couleurs du kit, une couleur par ligne (Système, accent ou Perso), plus de couleurs des opérateurs, fond à 3 choix. Réglage du widget au modèle commun. App : accueil avec les deux lignes, l'icône, ⟳ et ⚙ ; réglages séparés (Lignes avec le nom affiché, Alertes, Actualisation, Apparence, Diagnostic, À propos). Tutoiement, français et anglais, textes hors des fichiers d'écran. Maquettes : dans le dépôt de Data Vador (`docs/maquettes/`). |
| **Paillasson** | Fait : kit, signature « Entre, c'est ouvert. » et Arcticons. Nouveau : le pack d'appoint (Mister Trait). |
| **Inspector Widget** (ex-The Fridge Door) | Réglages du widget : enregistrement immédiat et modèle commun (aujourd'hui « Annuler / Enregistrer »). |
| **Gust Busters** (ex-AF Wind Widget) | Fork en anglais seulement : ajouter le français. **Sortir la clé de signature du dépôt public** et la mettre dans les Secrets GitHub. Priorité basse pour le reste. |
| **Hannibal Lecteur** (ex-Ticketoscope) | Kit appliqué (demande de fusion n° 1 de son dépôt). Signature : « Le silence des portillons. » |
| **Mister Trait** (ex-Trait d'Union) | Nouvelle app, faite avec le kit dès le départ. Signature : « J'ai pitié des icônes en couleur. » |
| **Indiana Notes** | Connexion Nextcloud : remplacer son écran, son champ de saisie et son mécanisme de connexion par ceux du kit (§ 10). L'utilisateur reste connecté ; seule nouveauté pour lui, les certificats installés à la main sont acceptés. |
| **Harry Popote** | Connexion Nextcloud : remplacer ses écrans de départ et d'attente du navigateur par ceux du kit, et son mécanisme de connexion par `kit-nextcloud` ; l'écran de connexion à la main et les adresses en `http://` disparaissent (§ 10). Son réglage réseau est à retirer. |
| **Magnum P.A.** | Connexion Nextcloud : partir directement des écrans du kit et de `kit-nextcloud` (§ 10). |
| **Densitron** | N'emploie pas le kit Android : reprendre les écrans, les textes et les règles de la connexion Nextcloud (§ 10), avec le vouvoiement. |
