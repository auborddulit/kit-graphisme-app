# Brancher le kit dans une app

Mode d'emploi pour Claude Code, à suivre dans le dépôt de l'app. Une demande de fusion par app.

Le kit arrive dans l'app comme un **sous-module Git** : un dossier `kit-graphisme-app/` qui pointe vers une version précise de ce dépôt. L'app le fabrique avec son propre code. Rien n'est téléchargé d'ailleurs, ce qui convient à F-Droid.

## 1. Ajouter le sous-module

À la racine du dépôt de l'app :

```bash
git submodule add https://github.com/auborddulit/kit-graphisme-app.git kit-graphisme-app
git -C kit-graphisme-app checkout v0.1.0   # la version du kit voulue
git add .gitmodules kit-graphisme-app
```

## 2. Déclarer les modules dans `settings.gradle.kts`

```kotlin
include(":kit-base")
project(":kit-base").projectDir = file("kit-graphisme-app/kit-base")
include(":kit-code")
project(":kit-code").projectDir = file("kit-graphisme-app/kit-code")
// Seulement pour une app en Jetpack Compose :
include(":kit-compose")
project(":kit-compose").projectDir = file("kit-graphisme-app/kit-compose")
// Seulement pour une app qui se connecte à un Nextcloud (voir § 9) :
include(":kit-nextcloud")
project(":kit-nextcloud").projectDir = file("kit-graphisme-app/kit-nextcloud")
```

Le kit utilise les plugins déjà déclarés par l'app (`com.android.application` avec `apply false` suffit pour `com.android.library`). Pour une app en Compose, le plugin `org.jetbrains.kotlin.plugin.compose` doit être déclaré à la racine, ce qui est déjà le cas des apps Compose.

## 3. Ajouter la dépendance dans `app/build.gradle.kts`

```kotlin
dependencies {
    implementation(project(":kit-compose"))   // app en Compose (apporte aussi kit-base et kit-code)
    // implementation(project(":kit-nextcloud")) // en plus, pour une app connectée à un Nextcloud
    // ou, pour une app sans Compose :
    // implementation(project(":kit-code"))   // dates, recherche, secrets… (apporte aussi kit-base)
}
```

Le kit compile par défaut avec Android 36. Si l'app compile avec une autre version, mettre la même dans son `gradle.properties` :
- `kit.compileSdk=35` pour Android 35 ;
- `kit.compileSdk=37.2` pour Android 37 en version mineure 2 (`compileSdk { version = release(37) { minorApiLevel = 2 } }`). Cela demande l'Android Gradle Plugin 9.

Et lui dire **quelle version de Compose** l'app emploie, si ce n'est pas `2025.05.01` : la même que `compose-bom` dans `app/build.gradle.kts`.

- `kit.composeBom=2026.12.00`

Sans cela, l'app se fabrique mais peut planter à l'usage : Google change parfois la forme d'un composant entre deux versions (le panneau du bas, entre 2025 et 2026). `gradle/commun/app.gradle` (§ 4) refuse de fabriquer si les deux versions diffèrent.

Le kit fonctionne avec l'Android Gradle Plugin 8 (avec le plugin Kotlin) comme avec la version 9 (Kotlin intégré). Les deux cas sont vérifiés par GitHub Actions à chaque changement du kit (`essais/agp9/` et `essais/agp8/`).

## 4. Régler la fabrication de l'app

Dans `app/build.gradle.kts`, juste après le bloc `plugins` :

```kotlin
apply(from = rootProject.file("kit-graphisme-app/gradle/commun/app.gradle"))

android {
    namespace = "io.github.auborddulit.nouvelleapp"
    compileSdk = 36
    defaultConfig {
        applicationId = "io.github.auborddulit.nouvelleapp"
        minSdk = 26
        targetSdk = 36
        versionName = "0.1"   // X.Y, décidé à la main
    }
}
```

Ce fichier s'occupe de tout ce qui est pareil dans toutes les apps :

- **Version** : ajoute le numéro de fabrication (`0.1` devient `0.1.42`). Pour une app qui avait déjà un `versionCode` plus grand, écrire le décalage dans l'app : `versionCode = 1000`.
- **Signature** : avec la clé que donne la fabrication commune (§ 8). Sans elle, l'app devient une app d'essai (`….dev`, version `-dev`), signée avec une clé publique : elle s'installe à côté de la vraie et ne peut pas la remplacer.
- **« Quoi de neuf »** : copie dans l'APK le `CHANGELOG.md` qui est à la racine du projet Gradle.
- **Traductions** : un texte qui n'existe que dans une langue arrête `assembleRelease`. Un texte à ne pas traduire porte `translatable="false"`.
- **Réglages** : Java 17, `BuildConfig`, Compose si son plugin est là, prête pour F-Droid.

Dans une app qui a déjà tout cela : retirer ses blocs `signingConfigs`, `compileOptions`, `kotlinOptions`, `buildFeatures`, `dependenciesInfo`, sa copie du journal, son calcul de version et sa clé d'essai, puis le réglage `signature` de son workflow (§ 8). **La vraie clé ne change pas** : mettre d'abord son empreinte dans `empreinte-certificat`, pour que rien ne soit publié en cas d'erreur.

Dans chaque workflow qui compile l'app sans passer par la fabrication commune, faire récupérer le sous-module (`submodules: true` dans `actions/checkout`). Sans cela, la fabrication échoue avec « Project directory … kit-base does not exist ».

## 5. Utiliser le kit

**App en Compose :** entourer l'app de `KitTheme`, en lui passant les choix enregistrés :

```kotlin
KitTheme(mode = ModeTheme.depuisCle(prefs.theme), accent = Accent.depuisCle(prefs.accent)) {
    // les écrans
}
```

Ensuite, dans les écrans :

- **Couleurs :** `Kit.couleurs.accent`, `Kit.couleurs.texteSecondaire`… Jamais de code couleur dans un écran.
- **Catégorie en couleur** (guide, § 5) : `Carte(accent = Accent.GENTIANE) { … }` pour une carte teintée, `Text(nom, color = Kit.teintes(Accent.GENTIANE).texteDoux)` pour le nom de la catégorie, `Pastille(nom, accent = Accent.GENTIANE)` pour une pastille. L'app enregistre la catégorie avec `accent.cle` et la relit avec `Accent.depuisCle`.
- **Accueil :** `EnTeteAccueil(icone = painterResource(R.drawable.ic_trait), debutNom = "Sudo ", finNom = "Sandwich", onReglages = …)`.
- **Écrans secondaires :** `EnTeteSecondaire(titre, onRetour)`.
- **Connexion à un Nextcloud** (guide, § 10) : `EcranConnexion(…)` pour l'adresse, les erreurs (`EtatConnexion.Saisie(ErreurConnexion.INTROUVABLE)`) et l'attente du navigateur (`EtatConnexion.Attente("cloud.exemple.org")`) ; `CarteReconnexion(onReconnecter = …)` en haut de l'accueil ; `SectionCompte(serveur, utilisateur, onDeconnecter = …)` en tête des réglages ; `BoiteDeconnexion(texte, onDeconnecter = …, onAnnuler = …, enAttente = 3)`. Le mécanisme qui parle au serveur est dans `kit-nextcloud` (§ 9).
- **Saisie et confirmation :** `ChampDeSaisie(valeur, onChange, titre = …, exemple = …, erreur = …)`, `BoiteConfirmation(titre, texte, confirmer, onConfirmer, onAnnuler)`, `BoutonTexte("Annuler", onClick = …)`, `CarteEtat(titre, sousTitre = …, action = "Réessayer", onAction = …)`.
- **Réglages :** les sections propres à l'app (`TitreSection`, `Carte`, `LigneReglage`, `LigneInterrupteur`), puis `SectionApparence(…)`, puis le reste, dans l'ordre du guide (§ 7).
- **Action principale :** `BoutonFlottant("Recette", onClick = …)` dans le `floatingActionButton` du `Scaffold`.
- **Textes communs :** `stringResource(io.github.auborddulit.kit.base.R.string.kit_reglages)`…

**App sans Compose, ou widget :** utiliser les couleurs `@color/kit_fond`, `@color/kit_texte`, `@color/kit_<accent>`… et les textes `@string/kit_…`. Les valeurs changent seules en thème sombre (`values-night`).

## 6. Anciens réglages

Si l'app enregistrait déjà un thème ou un accent sous d'autres noms, convertir l'ancienne valeur au premier lancement. Un accent qui n'existe plus devient « Système » (`Accent.depuisCle` le fait déjà pour toute valeur inconnue).

## 7. Mettre à jour le kit plus tard

```bash
git -C kit-graphisme-app fetch --tags
git -C kit-graphisme-app checkout v0.2.0
git add kit-graphisme-app
```

Puis une demande de fusion : « Passe au kit graphisme 0.2.0 », en disant ce qui change à l'écran.

## 8. Fabriquer et publier l'APK avec la fabrication commune

Les règles sont dans le guide de style, § 13. Dans l'app, un seul workflow (garder le nom du fichier existant, pour que le numéro de fabrication continue) :

```yaml
name: Fabrication

on:
  push:
    branches: [main]
  pull_request:
  workflow_dispatch:

concurrency:
  group: fabrication-${{ github.ref }}
  cancel-in-progress: ${{ github.ref != 'refs/heads/main' }}

permissions:
  contents: read

jobs:
  apk:
    permissions:
      contents: write # seul le travail « Publication » écrit, sans voir la clé
    uses: auborddulit/kit-graphisme-app/.github/workflows/fabriquer-apk.yml@main
    with:
      nom: Paillasson             # titre des versions
      fichier: Paillasson.apk     # NomDeLApp.apk
      essais: testReleaseUnitTest # tâches Gradle lancées avant la fabrication
    # Sans KEY_ALIAS valable, la fabrication prend la première clé du fichier ;
    # sans KEY_PASSWORD, le mot de passe du fichier.
    secrets:
      # Les secrets de l'app, sous leurs noms actuels :
      KEYSTORE_BASE64: ${{ secrets.KEYSTORE_BASE64 }}
      KEYSTORE_PASSWORD: ${{ secrets.KEYSTORE_PASSWORD }}
      KEY_ALIAS: ${{ secrets.KEY_ALIAS }}
      KEY_PASSWORD: ${{ secrets.KEY_PASSWORD }}
```

Autres réglages, si besoin : `dossier` (projet Gradle ailleurs qu'à la racine), `tache` et `sortie` (autre tâche ou autre APK, par exemple une variante), `tache-essai` et `sortie-essai` (un autre APK pour les demandes de fusion, par exemple celui de debug), `joindre` (d'autres fichiers à joindre à la version, comme `mapping.txt`), `java` (17 par défaut), `empreinte-certificat` (refuser de publier si le certificat n'est pas le bon), `empreinte-contenu` (pour un passage programmé : ne publier que si le contenu a changé).

Une app qui signe à sa façon (sans `gradle/commun/app.gradle`) dit sous quels noms elle lit la clé, avec `signature` :

```yaml
      signature: |
        MON_FICHIER=fichier
        MON_MOT_DE_PASSE=mot-de-passe
        MON_ALIAS=alias
        MON_MOT_DE_PASSE_CLE=mot-de-passe-cle
```

Avant de publier, la fabrication vérifie que l'APK est bien signé avec la clé des Secrets.

## 9. Se connecter à un Nextcloud (`kit-nextcloud`)

Seulement pour une app qui range ses données sur un Nextcloud. Les règles sont dans le guide, § 10 ; la brique les applique d'elle-même. Elle apporte la permission d'accès à Internet et accepte les certificats installés à la main sur le téléphone.

**Au lancement de l'app**, une seule fois (dans la classe `Application`, par exemple) :

```kotlin
val pilote = PiloteConnexion(
    coffre = Coffre(context),                      // les comptes, chiffrés par le téléphone
    http = HttpJava("Indiana Notes (Android)"),    // le nom lisible de l'app, montré par Nextcloud
    portee = porteeDeLApp,                         // une portée qui vit aussi longtemps que l'app
    unSeulCompte = true,                           // false pour une app à plusieurs comptes
    verifier = { flux, ident ->                    // l'app attendue est-elle sur le serveur ?
        if (!flux.capacites(ident).has("notes")) throw EchecConnexion(ErreurConnexion.APP_ABSENTE)
    },
    avantDeGarder = { ident, dejaConnu ->          // un autre compte : effacer les données de l'ancien
        if (!dejaConnu) depot.toutEffacer()
    },
)
```

**Dans les écrans :**

- **Pas encore connecté** (`pilote.comptes` est vide) : `EcranConnexionNextcloud(pilote, icone, debutNom, finNom, phrase, appServeur = "Notes")`. C'est l'écran du kit, déjà relié : rien d'autre à brancher.
- **Parler au serveur** : `pilote.compte` donne le serveur, le nom d'utilisateur et le mot de passe d'application ; `authBasic(utilisateur, motDePasse)` fabrique l'en-tête à envoyer. L'app garde ses propres appels (avec `HttpJava` ou avec sa bibliothèque réseau).
- **Le serveur refuse** (réponse 401) : montrer `CarteReconnexion(onReconnecter = { pilote.demarrer(compte.serveur) })`, puis l'écran de connexion tant que `pilote.etat` n'est pas revenu à `EtatConnexion.Saisie()`, avec `adresseDeDepart = compte.serveur` et `onFermer = {}` : le bouton « Annuler » ramène alors à l'app. Rien n'est effacé.
- **Réglages** : `SectionCompte(Adresse.nomAffiche(compte.serveur), compte.utilisateur, onDeconnecter = …)`.
- **Se déconnecter** : après `BoiteDeconnexion`, appeler `pilote.deconnecter(compte)`, puis effacer les données de l'app.
- **Plusieurs comptes** (`unSeulCompte = false`) : `pilote.comptes` donne la liste ; une nouvelle connexion s'ajoute aux autres.

**Ce que l'app retire :** son propre mécanisme de connexion, son coffre de mots de passe et, dans `AndroidManifest.xml`, son réglage `android:networkSecurityConfig` s'il existe (sinon la fabrication s'arrête sur un conflit avec celui du kit). La ligne `android:usesCleartextTraffic="false"` peut rester.

**Pour que les utilisateurs restent connectés** quand l'app avait déjà un coffre au même format (Indiana Notes) : lui donner les anciens noms, `Coffre(context, fichier = "coffre", alias = "indiana_coffre")`. Sinon, l'utilisateur se reconnecte une fois après la mise à jour : le dire dans la demande de fusion.

**Essais automatiques de l'app :** `Coffre(rangement, chiffre)` et `PiloteConnexion(…)` acceptent un faux rangement, un faux chiffrement et un faux serveur (`Http`), comme dans les essais du kit (`kit-nextcloud/src/test/`).

## 10. Fabriquer l'icône de l'app

Les règles sont dans le guide, § 2. La couleur de fond de chaque app est dans `outils/icones.json` du kit : une nouvelle app s'y ajoute d'abord, ainsi que dans le tableau du guide.

À la racine de l'app, avec `data_vador` comme exemple :

```bash
python3 kit-graphisme-app/outils/icones.py harmoniser branding/arcticons/data_vador.svg
python3 kit-graphisme-app/outils/icones.py fabriquer data_vador branding/arcticons/data_vador.svg app/src/main/res
```

L'outil écrit `drawable/ic_launcher_foreground.xml`, `values/icone_fond.xml` et `mipmap-anydpi-v26/ic_launcher.xml`. Ensuite :

- **retirer les anciens fichiers d'icône** : les autres `ic_launcher*` (`mipmap-anydpi`, `mipmap-anydpi-v33`, `ic_launcher_round`, `ic_launcher_monochrome`, `ic_launcher_background`…) et l'ancienne couleur de fond. Attention, un `mipmap-anydpi-v33` oublié passerait devant la nouvelle icône. Garder les images PNG si l'app accepte Android 7 ou plus ancien, et les refaire ;
- dans `AndroidManifest.xml`, `android:icon` et `android:roundIcon` valent tous deux `@mipmap/ic_launcher` ;
- vérifier que rien d'autre dans l'app n'emploie les fichiers retirés (notification, écran de démarrage, en-tête) ;
- refaire `docs/icon.png`.

**Mardi McFly** : harmoniser aussi ses 31 dessins du jour (`branding/arcticons/mardi_mcfly_*.svg`).

## 11. Les écrans communs

À reprendre tels quels, au lieu de les redessiner (guide, § 5 à 9). Dans une app qui a déjà les siens, les remplacer un par un et retirer l'ancien code.

**À propos** — l'app ne donne que ses textes. `envois` cite toutes les connexions de l'app ; une liste vide affiche « Rien : l'app n'a pas accès à Internet », à réserver aux apps qui n'ont pas cette permission. Les bibliothèques du kit s'ajoutent toutes seules.

```kotlin
EcranAPropos(
    icone = painterResource(R.drawable.ic_trait), debutNom = "Indiana ", finNom = "Notes",
    signature = stringResource(R.string.signature),
    fiche = FicheAPropos(
        version = BuildConfig.VERSION_NAME, licence = "GPL-3.0",
        codeSource = "https://github.com/auborddulit/indiana-notes",
        envois = listOf(EnvoiInternet(stringResource(R.string.envoi_serveur), stringResource(R.string.envoi_serveur_detail))),
        bibliotheques = listOf(Bibliotheque("kotlinx.serialization", "Apache 2.0")),
        credits = listOf(Credit("Nextcloud Notes", stringResource(R.string.credit_notes), "https://github.com/nextcloud/notes-android")),
        encadre = null,   // Encadre(titre, texte) pour une app non officielle
        // Facultatifs : une ligne chacun.
        signaler = "https://github.com/auborddulit/indiana-notes/issues", confidentialite = null,
    ),
    onRetour = …, onQuoiDeNeuf = …,
)
```

**Quoi de neuf** — `EcranQuoiDeNeuf(onRetour = …)` lit le `CHANGELOG.md` du dépôt, que `gradle/commun/app.gradle` copie dans l'APK (§ 4).

**Langue** — `SectionLangue()` dans les réglages, après `SectionApparence`. Rien à enregistrer : Android 13 et plus garde le choix, le kit s'en charge avant. Pour une app qui accepte Android 12 ou plus ancien, ajouter dans son activité :

```kotlin
override fun attachBaseContext(base: Context) = super.attachBaseContext(LangueAppli.habiller(base))
```

Une notification ou un widget prend ses textes avec `LangueAppli.habiller(context)`. Si l'app enregistrait déjà la langue elle-même avant Android 13, reprendre l'ancien choix une fois avec `LangueAppli.garder(context, Langue.depuisCle(ancienne))`. Une app qui passe par AppCompat garde son mécanisme et utilise `SectionLangue(langue, onLangue)`.

**Bandeau** — `CadreEcran` remplace `Scaffold` : il place le bouton flottant et le bandeau.

```kotlin
val bandeau = remember { SnackbarHostState() }
CadreEcran(bandeau = bandeau, boutonFlottant = { BoutonFlottant(ecrire, onClick = …) }) { marges -> … }

portee.launch {
    depot.supprimer(note)
    if (bandeau.montrer(noteSupprimee, action = annuler)) depot.remettre(note)
}
```

`montrer` rend vrai si l'utilisateur a touché l'action. Sans action, le bandeau reste 4 secondes ; `long = true` le garde 8 secondes, pour une erreur.

**Panneau du bas** — `PanneauActions(titre, listOf(ActionPanneau(supprimer, KitIcones.Supprimer, efface = true) { … }, …), onFermer = …)` pour les actions d'un élément (ce qui efface passe tout seul en dernier), `PanneauChoix(titre, options, choisi, onChoix, onFermer)` pour 4 choix ou plus, `Panneau(titre, onFermer) { refermer -> … }` pour un contenu libre.

**Filtres** — `RangeeFiltres(listOf(Filtre(cle, nom, accent), …), choisi, onChoix)`, sans marge autour : la rangée va d'un bord à l'autre de l'écran. Un filtre peut avoir un appui long (`libelleAppuiLong`, `onAppuiLong`), par exemple pour modifier une catégorie.

**Écran vide** — `EcranVide(icone, titre, texte = …)`, avec `action` et `onAction` si l'écran n'a pas de bouton flottant.

## 12. Le code commun (`kit-code`)

Sans écran et sans Internet : pour toutes les apps, avec ou sans Compose. À reprendre au lieu de réécrire.

**Dates** (Android 8 et plus) — dans la langue des textes de l'app :

| Appel | Donne |
|---|---|
| `Dates.jour(contexte, jour)` | « aujourd'hui », « hier », « demain », « jeudi », « 4 janv. » |
| `Dates.jour(…, nomDuJour = false, majuscule = true)` | « 4 janv. » même dans la semaine ; « Demain » en tête de liste |
| `Dates.jourCourt(…)`, `Dates.jourLong(…)` | « 15 janv. », « vendredi 15 janvier » (avec l'année si elle est différente) |
| `Dates.heure(contexte, heure)` | « 18 h 40 » en français, l'heure du téléphone en anglais |
| `Dates.quand(contexte, millisecondes)` | « hier à 18 h 40 », « le 23 déc. à 9 h » |
| `Dates.ilYA(contexte, millisecondes)` | « à l'instant », « il y a 5 min », « il y a 2 h », puis comme `quand` |

Pour une phrase propre à l'app (« Modifiée hier à… »), partir de `Dates.proximite(jour)`.

**Recherche** — `Recherche.mots(saisie)` puis `Recherche.correspond(mots, titre, lieu)` : sans majuscules ni accents, tous les mots, dans n'importe quel ordre. `Recherche.passages(texte, mots)` donne ce qu'il faut surligner.

**Secrets** — une clé d'accès, un jeton, un mot de passe : `Secrets(contexte).ecrire(nom, secret)`, `lire(nom)`, `effacer(nom)`. Rien n'est écrit en clair, et la clé de chiffrement ne sort pas du téléphone. `illisible(nom)` dit qu'il faut redemander le secret (après une restauration, par exemple). Un compte Nextcloud passe par `Coffre` (§ 9). Une app qui a déjà des secrets sous un autre format les relit une fois avec son ancien code, puis les range ici : **l'utilisateur ne doit pas avoir à les retaper**.

**Notifications** — l'app déclare la permission `POST_NOTIFICATIONS` et écrit sa notification. Le kit fait le reste :

```kotlin
Notifications.canal(contexte, "rappels", nom, description)   // avant chaque notification
if (Notifications.autorisees(contexte, "rappels")) …         // autorisation, app et canal

// Dans un écran Compose, quand l'utilisateur active « Me prévenir » :
val demander = rememberDemandeNotifications { oui -> reglages.prevenir = oui }
```

La demande gère la question d'Android, un refus, et un refus définitif (elle ouvre alors les réglages du téléphone).

**Sauvegardes d'Android** — pour une app qui ne doit rien laisser sortir du téléphone (un compte, des secrets, des données relues sur un serveur), dans `AndroidManifest.xml` :

```xml
<application
    android:allowBackup="false"
    android:dataExtractionRules="@xml/kit_sauvegarde_aucune"
    android:fullBackupContent="false">
```

`allowBackup="false"` seul ne suffit pas : depuis Android 12, il n'empêche plus la copie vers un nouveau téléphone. Une app qui a des réglages à garder écrit ses propres règles, et en exclut ses secrets.

**Essais sur un faux téléphone** (Robolectric) — `apply(from = rootProject.file("kit-graphisme-app/gradle/commun/faux-telephone.gradle"))` rend leur téléchargement fiable.

**Une app qui branchait le kit avant `kit-code`** ajoute les deux lignes de `settings.gradle.kts` (§ 2). `Chiffre`, `ChiffreAndroid`, `Rangement` et `RangementPrefs` sont passés de `kit.nextcloud` à `kit.code` : seules les importations changent.

## 13. Créer une nouvelle app

La commande fabrique une app complète, prête à être essayée : accueil vide, réglages (thème, couleur, langue), « À propos », « Quoi de neuf », icône provisoire, essais, fabrication, README, `CLAUDE.md`, `SUIVI.md` et modèles de tickets. Le modèle est dans [`modele/`](modele) : il est fabriqué et essayé à chaque changement du kit.

**1. Demander au propriétaire**, avec des choix cliquables :

- le **nom** (un jeu de mots) et où il se coupe : début fin et gris, fin en gras ;
- la **signature**, en français et en anglais ;
- en une phrase, **ce que fait l'app** ;
- la **couleur de l'icône** : montrer celles que propose `python3 outils/nouvelle_app.py couleurs`, en image, à côté des icônes existantes.

**2. Créer le dépôt** sur GitHub, public et vide, au nom de l'app (`indiana-notes`), puis le cloner. C'est le propriétaire qui le crée, ou qui dit de le faire.

**3. Fabriquer l'app**, depuis un clone à jour du kit :

```bash
python3 outils/nouvelle_app.py creer ../indiana-notes --debut "Indiana " --fin "Notes" --fond "#D9A066" \
  --signature "Sa place est dans un carnet !" --signature-en "It belongs in a notebook!" \
  --phrase "Des notes rangées sur ton Nextcloud." --phrase-en "Notes kept on your Nextcloud."
```

Dans un dépôt Git, la commande branche aussi le kit (sous-module). Première demande de fusion : l'app telle quelle, avec la fabrication verte.

**4. Inscrire la couleur dans le kit**, dans une demande de fusion à part :

```bash
python3 outils/nouvelle_app.py inscrire --nom "Indiana Notes" --fond "#D9A066"
```

**5. Suivre `SUIVI.md`** : le vrai dessin de l'icône (§ 10, et `outils/icones.py entete` pour `ic_trait.xml`), la clé de signature que le propriétaire crée et range lui-même dans les Secrets, le pack Trait d'Union.

L'app de départ n'a **pas accès à Internet**. Pour lui en donner un : la permission dans le manifeste, chaque connexion dans `FICHE` (`Ecrans.kt`) et dans le README. Un essai échoue si « À propos » ne dit pas vrai. Pour une app connectée à un Nextcloud : § 9.
