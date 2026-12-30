package io.github.auborddulit.kit.nextcloud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import io.github.auborddulit.kit.EcranConnexion
import io.github.auborddulit.kit.EtatConnexion

/**
 * L'écran de connexion du kit (`EcranConnexion`), déjà relié au [pilote] : l'app n'a rien d'autre à
 * brancher. « Se connecter » lance la connexion, la page du serveur s'ouvre dans le navigateur,
 * « Rouvrir la page » la rouvre et « Annuler » abandonne.
 *
 * L'app montre cet écran tant que `pilote.comptes` est vide (ou, pour une app à plusieurs comptes,
 * tant que l'utilisateur ajoute un compte).
 *
 * @param adresseDeDepart le texte déjà dans le champ : vide en général.
 */
@Composable
fun EcranConnexionNextcloud(
    pilote: PiloteConnexion,
    icone: Painter,
    debutNom: String,
    finNom: String,
    phrase: String,
    appServeur: String,
    modifier: Modifier = Modifier,
    signature: String? = null,
    adresseDeDepart: String = "",
) {
    val contexte = LocalContext.current
    val etat by pilote.etat.collectAsState()
    val aOuvrir by pilote.pageAOuvrir.collectAsState()
    var adresse by rememberSaveable { mutableStateOf(adresseDeDepart) }

    // La page de connexion s'ouvre une seule fois, dès que le serveur l'a donnée.
    LaunchedEffect(aOuvrir) {
        aOuvrir?.let {
            ouvrirNavigateur(contexte, it)
            pilote.pageOuverte()
        }
    }

    EcranConnexion(
        icone = icone,
        debutNom = debutNom,
        finNom = finNom,
        phrase = phrase,
        appServeur = appServeur,
        etat = etat,
        adresse = adresse,
        onAdresse = {
            adresse = it
            // Le message d'erreur s'efface dès que l'utilisateur corrige l'adresse.
            if ((etat as? EtatConnexion.Saisie)?.erreur != null) pilote.annuler()
        },
        onConnecter = { pilote.demarrer(adresse) },
        onRouvrir = { pilote.page?.let { ouvrirNavigateur(contexte, it) } },
        onAnnuler = { pilote.annuler() },
        modifier = modifier,
        signature = signature,
    )
}
