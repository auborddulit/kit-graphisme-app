package io.github.auborddulit.kit.nextcloud

import io.github.auborddulit.kit.ErreurConnexion
import java.io.IOException
import java.net.URLEncoder
import java.security.cert.CertPathValidatorException
import java.security.cert.CertificateException
import javax.net.ssl.SSLPeerUnverifiedException
import org.json.JSONObject

/** Ce que le serveur donne au début de la connexion : la page à ouvrir, et de quoi demander le résultat. */
data class DemandeConnexion(val urlPage: String, val jeton: String, val urlSondage: String) {
    /** Le jeton est un secret temporaire : il n'apparaît pas dans un journal. */
    override fun toString(): String = "DemandeConnexion(urlPage=…, jeton=…, urlSondage=…)"
}

/** Un compte, une fois la connexion acceptée : le serveur, le nom d'utilisateur et le mot de passe d'application. */
data class Identifiants(val serveur: String, val utilisateur: String, val motDePasse: String) {
    /** Vrai si [autre] est le même compte (même serveur, même nom d'utilisateur), quel que soit le mot de passe. */
    fun memeCompte(autre: Identifiants): Boolean =
        serveur == autre.serveur && utilisateur.equals(autre.utilisateur, ignoreCase = true)

    /** Le mot de passe d'application n'apparaît jamais dans un journal. */
    override fun toString(): String = "Identifiants(serveur=$serveur, utilisateur=$utilisateur, motDePasse=…)"
}

/** La connexion a échoué. [erreur] : la raison, avec le message commun à afficher (guide, § 10). */
class EchecConnexion(val erreur: ErreurConnexion, cause: Throwable? = null) : Exception(erreur.name, cause)

/**
 * La connexion par la page du serveur, ouverte dans le navigateur (« Login Flow v2 » de Nextcloud) :
 * 1. [demarrer] demande au serveur une page de connexion ;
 * 2. l'app ouvre cette page dans le navigateur et appelle [sonder] de temps en temps ;
 * 3. quand l'utilisateur a accepté, [sonder] rend les [Identifiants] (une seule fois) ;
 * 4. [capacites] vérifie que le serveur accepte ces identifiants, et dit ce qu'il sait faire.
 * L'app ne voit jamais le vrai mot de passe : elle reçoit un mot de passe d'application.
 * Le plus souvent, l'app ne s'en sert pas directement : [PiloteConnexion] enchaîne ces étapes.
 */
class FluxConnexion(private val http: Http) {

    /** [serveur] : une adresse rendue par [Adresse.normaliser]. */
    fun demarrer(serveur: String): DemandeConnexion {
        val reponse = envoyer(Requete("POST", "$serveur/index.php/login/v2", mapOf("Accept" to "application/json")))
        if (reponse.code != 200) throw EchecConnexion(ErreurConnexion.PAS_NEXTCLOUD)
        val json = objet(reponse.corps)
        val sondage = json?.optJSONObject("poll")
        val page = json?.texte("login")
        val jeton = sondage?.texte("token")
        val urlSondage = sondage?.texte("endpoint")
        if (page == null || jeton.isNullOrEmpty() || urlSondage == null || !enHttps(page) || !enHttps(urlSondage)) {
            throw EchecConnexion(ErreurConnexion.PAS_NEXTCLOUD)
        }
        return DemandeConnexion(page, jeton, urlSondage)
    }

    /** Rend les identifiants si l'utilisateur a accepté la connexion dans le navigateur, sinon null (à redemander plus tard). */
    fun sonder(demande: DemandeConnexion): Identifiants? {
        if (!enHttps(demande.urlSondage)) throw EchecConnexion(ErreurConnexion.PAS_NEXTCLOUD)
        val reponse = envoyer(
            Requete(
                "POST", demande.urlSondage, mapOf("Accept" to "application/json"),
                corps = "token=" + URLEncoder.encode(demande.jeton, "UTF-8"),
                typeCorps = "application/x-www-form-urlencoded",
            ),
        )
        if (reponse.code == 404) return null
        if (reponse.code != 200) throw EchecConnexion(ErreurConnexion.PAS_NEXTCLOUD)
        val json = objet(reponse.corps)
        val serveur = json?.texte("server")?.let { Adresse.normaliser(it) }
        val utilisateur = json?.texte("loginName")
        val motDePasse = json?.texte("appPassword")
        if (serveur == null || utilisateur.isNullOrEmpty() || motDePasse.isNullOrEmpty()) {
            throw EchecConnexion(ErreurConnexion.PAS_NEXTCLOUD)
        }
        return Identifiants(serveur, utilisateur, motDePasse)
    }

    /**
     * Demande au serveur ce qu'il sait faire (ses « capacités »), avec les identifiants : c'est aussi la
     * façon de vérifier qu'il les accepte. Une app y cherche la sienne : par exemple
     * `capacites(ident).optJSONObject("notes")` pour l'app Notes, et lève
     * `EchecConnexion(ErreurConnexion.APP_ABSENTE)` si elle n'y est pas.
     */
    fun capacites(ident: Identifiants): JSONObject {
        val reponse = envoyer(
            Requete(
                "GET", "${ident.serveur}/ocs/v2.php/cloud/capabilities?format=json",
                mapOf(
                    "OCS-APIRequest" to "true",
                    "Accept" to "application/json",
                    "Authorization" to authBasic(ident.utilisateur, ident.motDePasse),
                ),
            ),
        )
        if (reponse.code == 401 || reponse.code == 403) throw EchecConnexion(ErreurConnexion.REFUSE)
        if (reponse.code != 200) throw EchecConnexion(ErreurConnexion.PAS_NEXTCLOUD)
        return objet(reponse.corps)?.optJSONObject("ocs")?.optJSONObject("data")?.optJSONObject("capabilities")
            ?: throw EchecConnexion(ErreurConnexion.PAS_NEXTCLOUD)
    }

    /** Efface le mot de passe d'application sur le serveur (déconnexion). Au mieux : n'échoue jamais. */
    fun revoquer(ident: Identifiants) {
        try {
            http.executer(
                Requete(
                    "DELETE", "${ident.serveur}/ocs/v2.php/core/apppassword",
                    mapOf("OCS-APIRequest" to "true", "Authorization" to authBasic(ident.utilisateur, ident.motDePasse)),
                ),
            )
        } catch (e: Exception) {
            // Sans réseau, le mot de passe reste sur le serveur : l'utilisateur peut le retirer dans ses réglages Nextcloud.
        }
    }

    private fun envoyer(requete: Requete): Reponse = try {
        http.executer(requete)
    } catch (e: IOException) {
        throw EchecConnexion(if (certificatRefuse(e)) ErreurConnexion.CERTIFICAT else ErreurConnexion.INTROUVABLE, e)
    }

    /**
     * Vrai si le serveur a bien répondu, mais que son certificat n'est ni reconnu d'office ni installé
     * sur le téléphone. Une coupure de réseau pendant l'échange n'en est pas une.
     */
    private fun certificatRefuse(e: Throwable): Boolean =
        generateSequence(e) { it.cause }.take(8).any {
            it is CertificateException || it is CertPathValidatorException || it is SSLPeerUnverifiedException
        }

    private fun enHttps(url: String) = url.startsWith("https://", ignoreCase = true)

    private fun objet(texte: String): JSONObject? = try {
        JSONObject(texte)
    } catch (e: Exception) {
        null
    }

    /** La valeur de [cle] si c'est bien un texte, sinon null. */
    private fun JSONObject.texte(cle: String): String? = opt(cle) as? String
}
