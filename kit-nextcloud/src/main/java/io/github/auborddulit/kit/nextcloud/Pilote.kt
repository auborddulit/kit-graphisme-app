package io.github.auborddulit.kit.nextcloud

import android.content.Context
import android.content.Intent
import android.net.Uri
import io.github.auborddulit.kit.ErreurConnexion
import io.github.auborddulit.kit.EtatConnexion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Le chef d'orchestre de la connexion : il enchaîne les étapes de [FluxConnexion], garde les comptes
 * dans le [Coffre] et dit aux écrans du kit quoi montrer ([etat] se donne tel quel à `EcranConnexion`).
 *
 * L'app en crée un seul, au lancement, et le garde tant qu'elle vit :
 * - [demarrer] quand l'utilisateur appuie sur « Se connecter » (ou « Se reconnecter ») ;
 * - quand [pageAOuvrir] donne une adresse, l'app l'ouvre avec [ouvrirNavigateur] puis appelle [pageOuverte] ;
 * - [annuler] pour « Annuler », [deconnecter] pour « Se déconnecter ».
 *
 * La demande de connexion est gardée vingt minutes, le temps que le serveur l'attend : si Android
 * ferme l'app pendant que l'utilisateur est dans le navigateur, l'attente reprend au lancement suivant.
 *
 * @param portee là où tournent les attentes : une portée qui vit aussi longtemps que l'app.
 * @param unSeulCompte vrai pour une app à un seul compte : une nouvelle connexion remplace l'ancienne.
 * @param verifier ce que l'app vérifie sur le serveur avant d'accepter le compte, loin de l'écran.
 *   Par défaut : le serveur accepte les identifiants. Une app y cherche aussi la sienne (Notes,
 *   Tâches, Cookbook…) et lève `EchecConnexion(ErreurConnexion.APP_ABSENTE)` si elle manque.
 * @param avantDeGarder appelé quand la connexion est acceptée, juste avant de garder le compte.
 *   `dejaConnu` est vrai s'il s'agit d'une reconnexion au même compte : sinon, une app à un seul
 *   compte efface ici les données de l'ancien, pour qu'elles ne se mélangent pas aux nouvelles.
 */
class PiloteConnexion(
    private val coffre: Coffre,
    http: Http,
    private val portee: CoroutineScope,
    private val unSeulCompte: Boolean = true,
    private val verifier: (flux: FluxConnexion, ident: Identifiants) -> Unit = { flux, ident -> flux.capacites(ident) },
    private val avantDeGarder: suspend (ident: Identifiants, dejaConnu: Boolean) -> Unit = { _, _ -> },
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val horloge: () -> Long = { System.currentTimeMillis() },
    private val pauseSondage: Long = PAUSE_SONDAGE,
) {
    private val flux = FluxConnexion(http)
    private var travail: Job? = null

    private val _etat = MutableStateFlow<EtatConnexion>(EtatConnexion.Saisie())
    private val _comptes = MutableStateFlow(coffre.comptes())
    private val _pageAOuvrir = MutableStateFlow<String?>(null)

    /** Où en est la connexion : à donner tel quel à `EcranConnexion`. */
    val etat: StateFlow<EtatConnexion> = _etat

    /** Les comptes connectés. Vide : personne n'est connecté. */
    val comptes: StateFlow<List<Identifiants>> = _comptes

    /** Le compte connecté d'une app à un seul compte, ou null. */
    val compte: Identifiants? get() = _comptes.value.firstOrNull()

    /** L'adresse de la page de connexion à ouvrir dans le navigateur maintenant, ou null. Voir [pageOuverte]. */
    val pageAOuvrir: StateFlow<String?> = _pageAOuvrir

    /** L'adresse de la page de connexion en attente, pour « Rouvrir la page », ou null. */
    val page: String? get() = if (_etat.value is EtatConnexion.Attente) coffre.demande()?.first?.urlPage else null

    init {
        // L'app a été fermée pendant que l'utilisateur était dans le navigateur : l'attente reprend.
        coffre.demande()?.let { (demande, expireA) ->
            _etat.value = EtatConnexion.Attente(Adresse.hote(demande.urlPage))
            travail = portee.launch { sonder(demande, expireA) }
        }
    }

    /**
     * Commence la connexion au serveur dont l'utilisateur a tapé l'adresse. Sert aussi à se
     * reconnecter à un compte que le serveur refuse (avec `ident.serveur`) : rien n'est effacé.
     */
    fun demarrer(saisie: String) {
        travail?.cancel()
        coffre.oublierDemande()
        _pageAOuvrir.value = null
        val serveur = Adresse.normaliser(saisie)
        if (serveur == null) {
            _etat.value = EtatConnexion.Saisie(if (Adresse.autreQueHttps(saisie)) ErreurConnexion.PAS_HTTPS else ErreurConnexion.INTROUVABLE)
            return
        }
        _etat.value = EtatConnexion.EnCours
        travail = portee.launch {
            val demande = try {
                withContext(io) { flux.demarrer(serveur) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _etat.value = EtatConnexion.Saisie(erreurDe(e))
                return@launch
            }
            val expireA = horloge() + DUREE_DEMANDE
            coffre.garderDemande(demande, expireA)
            _etat.value = EtatConnexion.Attente(Adresse.hote(demande.urlPage))
            _pageAOuvrir.value = demande.urlPage
            sonder(demande, expireA)
        }
    }

    /** L'écran a lancé le navigateur sur la page de connexion. */
    fun pageOuverte() {
        _pageAOuvrir.value = null
    }

    /** Abandonne la connexion en cours, ou efface le message d'erreur. */
    fun annuler() {
        travail?.cancel()
        coffre.oublierDemande()
        _pageAOuvrir.value = null
        _etat.value = EtatConnexion.Saisie()
    }

    /**
     * Déconnexion : le compte est oublié tout de suite, puis son mot de passe d'application est retiré
     * du serveur si le réseau le permet. Les données de l'app, c'est à l'app de les effacer.
     */
    fun deconnecter(ident: Identifiants) {
        coffre.oublierCompte(ident)
        _comptes.value = coffre.comptes()
        portee.launch { withContext(io) { flux.revoquer(ident) } }
    }

    private fun erreurDe(e: Exception): ErreurConnexion = (e as? EchecConnexion)?.erreur ?: ErreurConnexion.INTROUVABLE

    /** Demande régulièrement au serveur si l'utilisateur a accepté la connexion dans le navigateur. */
    private suspend fun sonder(demande: DemandeConnexion, expireA: Long) {
        while (horloge() < expireA) {
            delay(pauseSondage)
            val ident = try {
                withContext(io) { flux.sonder(demande) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val erreur = erreurDe(e)
                if (erreur != ErreurConnexion.INTROUVABLE) {
                    echouer(erreur)
                    return
                }
                null // Réseau coupé un instant (le navigateur est au premier plan) : on redemandera.
            }
            if (ident != null) {
                terminer(ident)
                return
            }
        }
        // Le serveur n'attend plus au bout de vingt minutes.
        echouer(ErreurConnexion.DELAI)
    }

    private fun echouer(erreur: ErreurConnexion) {
        coffre.oublierDemande()
        _pageAOuvrir.value = null
        _etat.value = EtatConnexion.Saisie(erreur)
    }

    private suspend fun terminer(ident: Identifiants) {
        _etat.value = EtatConnexion.EnCours
        _pageAOuvrir.value = null
        coffre.oublierDemande()
        var garde = false
        try {
            var erreur: ErreurConnexion? = null
            for (essai in 1..ESSAIS_VERIFICATION) {
                erreur = try {
                    withContext(io) { verifier(flux, ident) }
                    null
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    erreurDe(e)
                }
                if (erreur != ErreurConnexion.INTROUVABLE) break
                if (essai < ESSAIS_VERIFICATION) delay(pauseSondage)
            }
            if (erreur == null) {
                try {
                    avantDeGarder(ident, coffre.comptes().any { it.memeCompte(ident) })
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // L'app n'a pas pu se préparer pour ce compte : il n'est pas gardé.
                    erreur = ErreurConnexion.REFUSE
                }
            }
            if (erreur != null) {
                // Le mot de passe d'application ne servira pas : on le retire du serveur.
                withContext(io) { flux.revoquer(ident) }
                _etat.value = EtatConnexion.Saisie(erreur)
                return
            }
            coffre.garderCompte(ident, seul = unSeulCompte)
            garde = true
            _comptes.value = coffre.comptes()
            _etat.value = EtatConnexion.Saisie()
        } catch (e: CancellationException) {
            // « Annuler » pendant la vérification : le mot de passe d'application ne reste pas sur le serveur.
            if (!garde) portee.launch { withContext(io) { flux.revoquer(ident) } }
            throw e
        }
    }

    companion object {
        /** Temps entre deux questions au serveur pendant que l'utilisateur est dans le navigateur. */
        const val PAUSE_SONDAGE = 2_000L

        /** Nextcloud garde une demande de connexion vingt minutes. */
        const val DUREE_DEMANDE = 20 * 60 * 1000L

        /** Nombre d'essais de la vérification quand le réseau se coupe juste après le navigateur. */
        const val ESSAIS_VERIFICATION = 3
    }
}

/**
 * Ouvre la page de connexion dans le navigateur du téléphone. Rend faux s'il n'y a aucun navigateur,
 * ou si l'adresse n'est pas en https.
 */
fun ouvrirNavigateur(context: Context, adresse: String): Boolean {
    if (!adresse.startsWith("https://", ignoreCase = true)) return false
    return try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(adresse)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: Exception) {
        false
    }
}
