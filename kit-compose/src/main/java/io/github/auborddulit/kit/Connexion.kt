package io.github.auborddulit.kit

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.auborddulit.kit.base.R

// Connexion à un Nextcloud (guide, § 10) : l'affichage commun à toutes les apps.
// Ce fichier ne parle à aucun serveur : l'app lui donne l'état de la connexion et reçoit les appuis.

/** Ce qui a empêché la connexion, avec le message à afficher. Mêmes mots dans toutes les apps. */
enum class ErreurConnexion(@StringRes val texte: Int) {
    /** Pas de réseau, ou adresse inconnue. */
    INTROUVABLE(R.string.kit_connexion_erreur_introuvable),
    PAS_NEXTCLOUD(R.string.kit_connexion_erreur_pas_nextcloud),
    PAS_HTTPS(R.string.kit_connexion_erreur_pas_https),
    REFUSE(R.string.kit_connexion_erreur_refuse),
    /** L'app attendue sur le serveur (Notes, Tâches, Cookbook…) n'y est pas. */
    APP_ABSENTE(R.string.kit_connexion_erreur_app_absente),
    /** Les vingt minutes pour terminer dans le navigateur sont passées. */
    DELAI(R.string.kit_connexion_erreur_delai),
    /** Le certificat du serveur n'est ni reconnu d'office ni installé sur le téléphone. */
    CERTIFICAT(R.string.kit_connexion_erreur_certificat),
}

/** Où en est la connexion. */
sealed interface EtatConnexion {
    /** L'utilisateur tape l'adresse. [erreur] : le message à montrer sous le champ, s'il y en a un. */
    data class Saisie(val erreur: ErreurConnexion? = null) : EtatConnexion

    /** L'app interroge le serveur, avant d'ouvrir le navigateur. */
    data object EnCours : EtatConnexion

    /** La page du serveur est ouverte dans le navigateur : l'app attend. [serveur] : son nom, sans « https:// ». */
    data class Attente(val serveur: String) : EtatConnexion
}

/**
 * L'écran de connexion à un Nextcloud, affiché à la première ouverture et pour se reconnecter.
 * En haut, l'icône au trait, le nom de l'app ([debutNom] fin et gris, [finNom] gras et couleur d'accent)
 * et sa [signature]. [phrase] dit ce que l'app range sur le serveur (« Indiana Notes range tes notes sur ton
 * serveur Nextcloud. Indique son adresse pour commencer. »). [appServeur] : le nom de l'app attendue sur
 * le serveur (« Notes », « Tâches »…), pour le message qui dit qu'elle manque.
 * [onFermer] : pour une reconnexion, ou l'ajout d'un compte. Un bouton « Annuler » ramène alors à l'app
 * sans rien effacer. Null à la première connexion : il n'y a rien derrière cet écran.
 */
@Composable
fun EcranConnexion(
    icone: Painter,
    debutNom: String,
    finNom: String,
    phrase: String,
    appServeur: String,
    etat: EtatConnexion,
    adresse: String,
    onAdresse: (String) -> Unit,
    onConnecter: () -> Unit,
    onRouvrir: () -> Unit,
    onAnnuler: () -> Unit,
    modifier: Modifier = Modifier,
    signature: String? = null,
    onFermer: (() -> Unit)? = null,
) {
    val c = Kit.couleurs
    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(56.dp))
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
        Spacer(Modifier.height(40.dp))

        if (etat is EtatConnexion.Attente) {
            CircularProgressIndicator(
                modifier = Modifier.size(40.dp), color = c.accent, trackColor = c.separateur, strokeWidth = 4.dp,
            )
            Spacer(Modifier.height(28.dp))
            Text(
                stringResource(R.string.kit_connexion_attente), style = MaterialTheme.typography.bodyLarge,
                color = c.texte, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 16.dp),
            )
            Text(
                etat.serveur, style = MaterialTheme.typography.bodySmall, color = c.texteSecondaire,
                textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp),
            )
            Spacer(Modifier.height(24.dp))
            BoutonSecondaire(stringResource(R.string.kit_connexion_rouvrir), onRouvrir)
            Spacer(Modifier.height(8.dp))
            BoutonTexte(stringResource(R.string.kit_renoncer), onAnnuler)
        } else {
            val saisie = etat as? EtatConnexion.Saisie
            Text(
                phrase, style = MaterialTheme.typography.bodyLarge, color = c.texte,
                textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(Modifier.height(28.dp))
            ChampDeSaisie(
                valeur = adresse, onChange = onAdresse,
                titre = stringResource(R.string.kit_connexion_adresse),
                exemple = stringResource(R.string.kit_connexion_exemple),
                erreur = saisie?.erreur?.let { stringResource(it.texte, appServeur) },
                actif = saisie != null,
                clavier = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go, autoCorrectEnabled = false),
                actionsClavier = KeyboardActions(onGo = { if (adresse.isNotBlank()) onConnecter() }),
            )
            Spacer(Modifier.height(16.dp))
            BoutonPrincipal(
                stringResource(if (saisie != null) R.string.kit_connexion_bouton else R.string.kit_connexion_en_cours),
                onConnecter, actif = saisie != null && adresse.isNotBlank(),
            )
            Text(
                stringResource(R.string.kit_connexion_aide), style = MaterialTheme.typography.bodySmall,
                color = c.texteSecondaire, textAlign = TextAlign.Center,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp),
            )
            if (onFermer != null) {
                Spacer(Modifier.height(8.dp))
                BoutonTexte(stringResource(R.string.kit_renoncer), onFermer)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/**
 * Carte d'état, en haut de l'accueil : ce qui se passe ([titre]), ce que ça change ([sousTitre]),
 * et une action facultative (« Réessayer », « Se reconnecter »).
 */
@Composable
fun CarteEtat(
    titre: String,
    modifier: Modifier = Modifier,
    sousTitre: String? = null,
    action: String? = null,
    onAction: () -> Unit = {},
) {
    val c = Kit.couleurs
    Carte(modifier, espacement = 4.dp) {
        Text(titre, style = MaterialTheme.typography.titleMedium, color = c.texte)
        if (sousTitre != null) Text(sousTitre, style = MaterialTheme.typography.bodySmall, color = c.texteSecondaire)
        if (action != null) {
            Box(
                Modifier.padding(top = 8.dp).heightIn(min = 48.dp).clip(RoundedCornerShape(50)).background(c.fond)
                    .clickable(role = Role.Button, onClick = onAction).padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(action, style = MaterialTheme.typography.labelLarge, color = c.accent)
            }
        }
    }
}

/**
 * La carte « Ton serveur refuse la connexion », quand le serveur n'accepte plus le mot de passe d'application.
 * « Se reconnecter » relance la connexion sans rien effacer. [sousTitre] rassure sur ce qui reste
 * possible (« Tes notes restent modifiables »).
 */
@Composable
fun CarteReconnexion(onReconnecter: () -> Unit, modifier: Modifier = Modifier, sousTitre: String? = null) {
    CarteEtat(
        stringResource(R.string.kit_connexion_refusee), modifier, sousTitre,
        action = stringResource(R.string.kit_connexion_se_reconnecter), onAction = onReconnecter,
    )
}

/**
 * La section « Compte », en tête des réglages d'une app connectée à un Nextcloud :
 * le serveur et le nom d'utilisateur, puis « Se déconnecter » (qui ouvre [BoiteDeconnexion]).
 */
@Composable
fun SectionCompte(serveur: String, utilisateur: String, onDeconnecter: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        TitreSection(stringResource(R.string.kit_section_compte))
        Carte(interieur = PaddingValues(0.dp), espacement = 0.dp) {
            LigneReglage(
                stringResource(R.string.kit_compte_serveur),
                sousTitre = stringResource(R.string.kit_compte_connecte, serveur, utilisateur),
            )
            Separateur()
            LigneReglage(stringResource(R.string.kit_compte_deconnecter), onClick = onDeconnecter)
        }
    }
}

/**
 * La boîte « Se déconnecter ? ». [texte] dit ce qui est effacé du téléphone et ce qui reste sur le serveur
 * (« Tes notes seront effacées de ce téléphone. Elles restent sur ton serveur Nextcloud. »).
 * [enAttente] : le nombre de changements pas encore envoyés, annoncés en rouge parce qu'ils seront perdus.
 */
@Composable
fun BoiteDeconnexion(texte: String, onDeconnecter: () -> Unit, onAnnuler: () -> Unit, enAttente: Int = 0) {
    BoiteConfirmation(
        titre = stringResource(R.string.kit_deconnexion_titre),
        texte = texte,
        confirmer = stringResource(R.string.kit_compte_deconnecter),
        onConfirmer = onDeconnecter,
        onAnnuler = onAnnuler,
        alerte = if (enAttente > 0) pluralStringResource(R.plurals.kit_deconnexion_en_attente, enAttente, enAttente) else null,
        efface = true,
    )
}
