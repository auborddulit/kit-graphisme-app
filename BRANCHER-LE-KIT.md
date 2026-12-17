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
// Seulement pour une app en Jetpack Compose :
include(":kit-compose")
project(":kit-compose").projectDir = file("kit-graphisme-app/kit-compose")
```

Le kit utilise les plugins déjà déclarés par l'app (`com.android.application` avec `apply false` suffit pour `com.android.library`). Pour une app en Compose, le plugin `org.jetbrains.kotlin.plugin.compose` doit être déclaré à la racine, ce qui est déjà le cas des apps Compose.

## 3. Ajouter la dépendance dans `app/build.gradle.kts`

```kotlin
dependencies {
    implementation(project(":kit-compose"))   // app en Compose (apporte aussi kit-base)
    // ou, pour une app sans Compose :
    // implementation(project(":kit-base"))
}
```

Le kit compile par défaut avec Android 36. Si l'app compile avec une autre version, mettre la même dans son `gradle.properties` :
- `kit.compileSdk=35` pour Android 35 ;
- `kit.compileSdk=37.2` pour Android 37 en version mineure 2 (`compileSdk { version = release(37) { minorApiLevel = 2 } }`). Cela demande l'Android Gradle Plugin 9.

Le kit fonctionne avec l'Android Gradle Plugin 8 (avec le plugin Kotlin) comme avec la version 9 (Kotlin intégré). Les deux cas sont vérifiés par GitHub Actions à chaque changement du kit (`essais/agp9/` pour la version 9).

## 4. Fabrication GitHub Actions

Dans chaque workflow qui compile l'app, faire récupérer le sous-module :

```yaml
- uses: actions/checkout@…
  with:
    submodules: true
```

Sans cela, la fabrication échoue avec « Project directory … kit-base does not exist ».

## 5. Utiliser le kit

**App en Compose :** entourer l'app de `KitTheme`, en lui passant les choix enregistrés :

```kotlin
KitTheme(mode = ModeTheme.depuisCle(prefs.theme), accent = Accent.depuisCle(prefs.accent)) {
    // les écrans
}
```

Ensuite, dans les écrans :

- **Couleurs :** `Kit.couleurs.accent`, `Kit.couleurs.texteSecondaire`… Jamais de code couleur dans un écran.
- **Accueil :** `EnTeteAccueil(icone = painterResource(R.drawable.ic_trait), debutNom = "Sudo ", finNom = "Sandwich", onReglages = …)`.
- **Écrans secondaires :** `EnTeteSecondaire(titre, onRetour)`.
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
