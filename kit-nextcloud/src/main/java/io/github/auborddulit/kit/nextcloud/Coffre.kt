package io.github.auborddulit.kit.nextcloud

import android.content.Context
import io.github.auborddulit.kit.code.Chiffre
import io.github.auborddulit.kit.code.ChiffreAndroid
import io.github.auborddulit.kit.code.Rangement
import io.github.auborddulit.kit.code.RangementPrefs
import org.json.JSONArray
import org.json.JSONObject

/**
 * Ce qui doit rester secret : les comptes (adresse du serveur, nom d'utilisateur, mot de passe
 * d'application) et la demande de connexion en cours. Tout est chiffré avant d'être écrit ;
 * rien n'est écrit en clair, rien n'est mis dans un journal.
 *
 * Une app à un seul compte lit [compte] ; une app à plusieurs comptes lit [comptes].
 *
 * Si le téléphone ne sait pas chiffrer (cas très rare), rien n'est écrit : les comptes restent en
 * mémoire jusqu'à la fermeture de l'app, et il faudra se reconnecter à l'ouverture suivante.
 */
class Coffre(
    private val rangement: Rangement,
    private val chiffre: Chiffre,
    private val horloge: () -> Long = { System.currentTimeMillis() },
) {
    /**
     * Le coffre d'une app. [fichier] : le nom du fichier de préférences ; [alias] : le nom de la clé
     * dans le téléphone. Une app qui avait déjà son propre coffre au même format y met ses anciens
     * noms : ses utilisateurs restent connectés.
     */
    constructor(context: Context, fichier: String = "kit_nextcloud", alias: String = "kit_nextcloud") : this(
        RangementPrefs(context.applicationContext.getSharedPreferences(fichier, Context.MODE_PRIVATE)),
        ChiffreAndroid(alias),
    )

    private var comptesEnMemoire: List<Identifiants>? = null
    private var demandeEnMemoire: Pair<DemandeConnexion, Long>? = null

    /** Les comptes connectés, dans l'ordre où ils ont été ajoutés. */
    @Synchronized
    fun comptes(): List<Identifiants> {
        comptesEnMemoire?.let { return it }
        val lus = lire(COMPTES)?.let { texte ->
            try {
                val tableau = JSONArray(texte)
                (0 until tableau.length()).mapNotNull { identifiants(tableau.optJSONObject(it)) }
            } catch (e: Exception) {
                null
            }
        }
        // Ancien format, à un seul compte (celui d'Indiana Notes avant le kit).
            ?: listOfNotNull(lire(COMPTE)?.let { texte -> identifiants(objet(texte)) })
        return lus.also { comptesEnMemoire = it }
    }

    /** Le compte connecté d'une app à un seul compte, ou null s'il n'y en a pas ou s'il est illisible. */
    fun compte(): Identifiants? = comptes().firstOrNull()

    /**
     * Garde [ident]. S'il s'agit d'un compte déjà connu (même serveur, même utilisateur), son mot de
     * passe est remplacé. [seul] : pour une app à un seul compte, les autres comptes sont oubliés.
     */
    @Synchronized
    fun garderCompte(ident: Identifiants, seul: Boolean = false) {
        val autres = if (seul) emptyList() else comptes().filterNot { it.memeCompte(ident) }
        val connu = !seul && comptes().any { it.memeCompte(ident) }
        // Un compte déjà connu garde sa place dans la liste.
        ecrireComptes(if (connu) comptes().map { if (it.memeCompte(ident)) ident else it } else autres + ident)
    }

    /** Déconnexion d'un compte : il est oublié. */
    @Synchronized
    fun oublierCompte(ident: Identifiants) {
        ecrireComptes(comptes().filterNot { it.memeCompte(ident) })
    }

    /** La demande de connexion en attente et son heure limite (en millisecondes) ; null s'il n'y en a pas ou si elle a expiré. */
    @Synchronized
    fun demande(): Pair<DemandeConnexion, Long>? {
        val gardee = demandeEnMemoire ?: lire(DEMANDE)?.let { objet(it) }?.let { json ->
            val page = json.optString("urlPage")
            val jeton = json.optString("jeton")
            val sondage = json.optString("urlSondage")
            val expireA = json.optLong("expireA")
            if (page.isEmpty() || jeton.isEmpty() || sondage.isEmpty()) null else DemandeConnexion(page, jeton, sondage) to expireA
        }
        if (gardee == null) return null
        if (gardee.second <= horloge()) {
            oublierDemande()
            return null
        }
        demandeEnMemoire = gardee
        return gardee
    }

    @Synchronized
    fun garderDemande(demande: DemandeConnexion, expireA: Long) {
        demandeEnMemoire = demande to expireA
        ecrire(
            DEMANDE,
            JSONObject().put("urlPage", demande.urlPage).put("jeton", demande.jeton).put("urlSondage", demande.urlSondage)
                .put("expireA", expireA).toString(),
        )
    }

    @Synchronized
    fun oublierDemande() {
        demandeEnMemoire = null
        rangement.ecrire(DEMANDE, null)
    }

    /** Tous les comptes et la demande en cours sont oubliés. */
    @Synchronized
    fun toutOublier() {
        comptesEnMemoire = emptyList()
        demandeEnMemoire = null
        for (cle in listOf(COMPTES, COMPTE, DEMANDE)) rangement.ecrire(cle, null)
    }

    private fun ecrireComptes(liste: List<Identifiants>) {
        comptesEnMemoire = liste
        rangement.ecrire(COMPTE, null)
        if (liste.isEmpty()) {
            rangement.ecrire(COMPTES, null)
            return
        }
        val tableau = JSONArray()
        liste.forEach { tableau.put(JSONObject().put("serveur", it.serveur).put("utilisateur", it.utilisateur).put("motDePasse", it.motDePasse)) }
        ecrire(COMPTES, tableau.toString())
    }

    private fun identifiants(json: JSONObject?): Identifiants? {
        val serveur = json?.optString("serveur").orEmpty()
        val utilisateur = json?.optString("utilisateur").orEmpty()
        val motDePasse = json?.optString("motDePasse").orEmpty()
        return if (serveur.isEmpty() || utilisateur.isEmpty() || motDePasse.isEmpty()) null else Identifiants(serveur, utilisateur, motDePasse)
    }

    private fun objet(texte: String): JSONObject? = try {
        JSONObject(texte)
    } catch (e: Exception) {
        null
    }

    /** Jamais en clair : si le chiffrement échoue, on n'écrit rien du tout. */
    private fun ecrire(cle: String, clair: String) = rangement.ecrire(cle, chiffre.chiffrer(clair))

    private fun lire(cle: String): String? = try {
        rangement.lire(cle)?.let { chiffre.dechiffrer(it) }
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val COMPTES = "comptes"
        const val COMPTE = "compte"
        const val DEMANDE = "demande"
    }
}
