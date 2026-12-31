package io.github.auborddulit.kit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.auborddulit.kit.base.R

/** Une bibliothèque utilisée par l'app et sa licence. Avec une [adresse], la ligne ouvre sa page. */
class Bibliotheque(val nom: String, val licence: String, val adresse: String? = null)

/** Une connexion de l'app à Internet : [vers] quel service, et [pourquoi]. */
class EnvoiInternet(val vers: String, val pourquoi: String)

/** Un remerciement : app d'origine, données, cartes… Avec une [adresse], la ligne ouvre sa page. */
class Credit(val nom: String, val detail: String? = null, val adresse: String? = null)

/** Un encadré en tête d'À propos, pour une app non officielle (guide, § 14). */
class Encadre(val titre: String, val texte: String)

/** Ce que l'app remplit dans son écran [EcranAPropos]. */
class FicheAPropos(
    /** « 0.1.14 », donc `BuildConfig.VERSION_NAME`. */
    val version: String,
    /** « GPL-3.0 ». */
    val licence: String,
    /** L'adresse du dépôt : `https://github.com/auborddulit/indiana-notes`. */
    val codeSource: String,
    /**
     * Toutes les connexions de l'app à Internet, sans exception. Une liste vide affiche « Rien : l'app n'a pas
     * accès à Internet » : à réserver aux apps qui n'ont pas cette permission.
     */
    val envois: List<EnvoiInternet>,
    /** Les bibliothèques de l'app. Celles du kit s'ajoutent toutes seules. */
    val bibliotheques: List<Bibliotheque> = emptyList(),
    val credits: List<Credit> = emptyList(),
    val encadre: Encadre? = null,
    val auteur: String = "auborddulit",
    /** Le texte de la licence ; par défaut, le fichier `LICENSE` du dépôt. */
    val adresseLicence: String = "$codeSource/blob/HEAD/LICENSE",
    /** La page de la politique de confidentialité, si l'app en a une. */
    val confidentialite: String? = null,
    /** La page où signaler un problème : en général `$codeSource/issues`. Null : pas de ligne. */
    val signaler: String? = null,
)

/** Les bibliothèques de l'app, puis celles que le kit apporte et que l'app n'a pas déjà citées. */
internal fun List<Bibliotheque>.avecCellesDuKit(nomOutfit: String): List<Bibliotheque> {
    val duKit = listOf(
        Bibliotheque("Jetpack Compose, AndroidX", "Apache 2.0", "https://developer.android.com/jetpack/androidx"),
        Bibliotheque("Kotlin, coroutines", "Apache 2.0", "https://github.com/JetBrains/kotlin"),
        Bibliotheque("Kit graphisme", "MIT", "https://github.com/auborddulit/kit-graphisme-app"),
        Bibliotheque(nomOutfit, "SIL OFL 1.1", "https://github.com/Outfitio/Outfit-Fonts"),
    )
    val deja = map { it.nom.lowercase() }.toSet()
    return this + duKit.filter { it.nom.lowercase() !in deja }
}

/**
 * L'écran « À propos », dans l'ordre du guide (§ 8) : l'app ne donne que ses textes, dans [fiche].
 * [onQuoiDeNeuf] ouvre [EcranQuoiDeNeuf] ; null si l'app n'a pas de journal.
 */
@Composable
fun EcranAPropos(
    icone: Painter,
    debutNom: String,
    finNom: String,
    signature: String,
    fiche: FicheAPropos,
    onRetour: () -> Unit,
    modifier: Modifier = Modifier,
    onQuoiDeNeuf: (() -> Unit)? = null,
) {
    val liens = LocalUriHandler.current
    // Un téléphone sans navigateur ne doit pas faire planter l'app.
    val ouvrir: (String) -> Unit = { adresse -> runCatching { liens.openUri(adresse) } }
    Column(modifier.fillMaxSize()) {
        EnTeteSecondaire(stringResource(R.string.kit_a_propos), onRetour)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Blason(icone, debutNom, finNom, Modifier.padding(top = 8.dp, bottom = 24.dp), signature)

            if (fiche.encadre != null) {
                Column(
                    Modifier.padding(bottom = 16.dp).fillMaxWidth()
                        .background(Kit.couleurs.accentDoux, RoundedCornerShape(16.dp)).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(fiche.encadre.titre, style = MaterialTheme.typography.titleMedium, color = Kit.couleurs.texteAccentDoux)
                    Text(fiche.encadre.texte, style = MaterialTheme.typography.bodySmall, color = Kit.couleurs.texteAccentDoux)
                }
            }

            CarteDeLignes {
                LigneReglage(stringResource(R.string.kit_version), valeur = fiche.version)
                if (onQuoiDeNeuf != null) {
                    Separateur()
                    LigneReglage(stringResource(R.string.kit_quoi_de_neuf), onClick = onQuoiDeNeuf)
                }
            }

            TitreSection(stringResource(R.string.kit_envoi_internet))
            CarteDeLignes {
                if (fiche.envois.isEmpty()) LigneReglage(stringResource(R.string.kit_rien_envoye))
                fiche.envois.forEachIndexed { i, envoi ->
                    if (i > 0) Separateur()
                    LigneReglage(envoi.vers, sousTitre = envoi.pourquoi)
                }
                if (fiche.confidentialite != null) {
                    Separateur()
                    LigneReglage(stringResource(R.string.kit_confidentialite), onClick = { ouvrir(fiche.confidentialite) })
                }
            }
            if (fiche.envois.isNotEmpty()) Aide(stringResource(R.string.kit_rien_d_autre), Modifier.padding(start = 10.dp, top = 8.dp))
            Spacer(Modifier.height(20.dp))

            CarteDeLignes {
                LigneReglage(stringResource(R.string.kit_licence), valeur = fiche.licence, onClick = { ouvrir(fiche.adresseLicence) })
                Separateur()
                LigneReglage(
                    stringResource(R.string.kit_code_source), onClick = { ouvrir(fiche.codeSource) },
                    valeur = if (fiche.codeSource.startsWith("https://github.com/")) "GitHub" else fiche.codeSource.substringAfter("://").substringBefore('/'),
                )
                if (fiche.signaler != null) {
                    Separateur()
                    LigneReglage(stringResource(R.string.kit_signaler), onClick = { ouvrir(fiche.signaler) })
                }
                Separateur()
                LigneReglage(stringResource(R.string.kit_auteur), valeur = fiche.auteur)
                Separateur()
                Bibliotheques(fiche.bibliotheques.avecCellesDuKit(stringResource(R.string.kit_outfit)), ouvrir)
            }

            if (fiche.credits.isNotEmpty()) {
                TitreSection(stringResource(R.string.kit_merci))
                CarteDeLignes {
                    fiche.credits.forEachIndexed { i, credit ->
                        if (i > 0) Separateur()
                        LigneReglage(credit.nom, sousTitre = credit.detail, onClick = credit.adresse?.let { { ouvrir(it) } })
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** L'icône au trait, le nom et la signature de l'app, centrés : en tête d'À propos et de la connexion. */
@Composable
fun Blason(icone: Painter, debutNom: String, finNom: String, modifier: Modifier = Modifier, signature: String? = null) {
    val c = Kit.couleurs
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icone, contentDescription = null, tint = c.texte, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(20.dp))
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontFamily = Outfit, fontWeight = FontWeight.Light, color = c.texteSecondaire)) { append(debutNom) }
                withStyle(SpanStyle(fontFamily = Outfit, fontWeight = FontWeight.Bold, color = c.accent)) { append(finNom) }
            },
            fontSize = 28.sp, textAlign = TextAlign.Center,
            modifier = Modifier.semantics { contentDescription = debutNom + finNom; heading() },
        )
        if (signature != null) {
            Text(
                signature, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic,
                color = c.texteSecondaire, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun CarteDeLignes(contenu: @Composable () -> Unit) {
    Carte(interieur = PaddingValues(0.dp), espacement = 0.dp) { contenu() }
}

/** La ligne « Bibliothèques », qui se déplie sur place. */
@Composable
private fun Bibliotheques(liste: List<Bibliotheque>, ouvrir: (String) -> Unit) {
    val c = Kit.couleurs
    var deplie by rememberSaveable { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .clickable(role = Role.Button) { deplie = !deplie }
            // Le lecteur d'écran dit si la liste est dépliée.
            .semantics { if (deplie) collapse { deplie = false; true } else expand { deplie = true; true } }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.kit_bibliotheques), style = MaterialTheme.typography.bodyLarge, color = c.texte, modifier = Modifier.weight(1f))
        Text(liste.size.toString(), style = MaterialTheme.typography.bodyMedium, color = c.texteSecondaire)
        Icon(if (deplie) KitIcones.Haut else KitIcones.Bas, contentDescription = null, tint = c.texteAttenue, modifier = Modifier.padding(start = 4.dp).size(22.dp))
    }
    AnimatedVisibility(deplie) {
        Column(Modifier.padding(bottom = 8.dp)) {
            liste.forEach { b ->
                Column(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .then(if (b.adresse != null) Modifier.clickable(role = Role.Button) { ouvrir(b.adresse) } else Modifier)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(b.nom, style = MaterialTheme.typography.bodyMedium, color = c.texte)
                    Aide(b.licence)
                }
            }
        }
    }
}
