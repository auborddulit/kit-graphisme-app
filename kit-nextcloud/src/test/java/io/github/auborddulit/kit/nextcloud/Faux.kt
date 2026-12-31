package io.github.auborddulit.kit.nextcloud

import io.github.auborddulit.kit.code.Chiffre
import io.github.auborddulit.kit.code.Rangement
import java.io.IOException

/** Un chiffrement d'essai : le texte à l'envers avec une marque devant. Le vrai (Android Keystore) n'existe que sur un téléphone. */
class ChiffreDEssai : Chiffre {
    var enPanne = false
    override fun chiffrer(clair: String, nom: String): String? = if (enPanne) null else "chiffré:" + clair.reversed()
    override fun dechiffrer(chiffre: String, nom: String): String? =
        if (enPanne || !chiffre.startsWith("chiffré:")) null else chiffre.removePrefix("chiffré:").reversed()
}

/** Un rangement d'essai, en mémoire. */
class RangementDEssai : Rangement {
    val ecrit = HashMap<String, String>()
    override fun lire(cle: String): String? = ecrit[cle]
    override fun ecrire(cle: String, valeur: String?) {
        if (valeur == null) ecrit.remove(cle) else ecrit[cle] = valeur
    }
}

/**
 * Un faux serveur Nextcloud, en mémoire, à l'adresse [ADRESSE]. Données fictives.
 * Il note toutes les requêtes reçues dans [recues].
 */
class FauxNextcloud : Http {
    val recues = ArrayList<Requete>()

    /** Une panne à lever à la place de la réponse (réseau coupé, certificat refusé…). */
    var panne: IOException? = null

    /** Vrai quand l'utilisateur a accepté la connexion dans le navigateur. */
    var accepte = false

    /** Vrai une fois le mot de passe d'application retiré (déconnexion, ou retrait depuis le serveur). */
    var revoque = false

    /** Les capacités annoncées par le serveur, en JSON. */
    var capacites = """{"notes":{"api_version":["0.2","1.3"]}}"""

    /** Le serveur redirige le début de la connexion vers une adresse en clair. */
    var pageEnClair = false

    override fun executer(requete: Requete): Reponse {
        recues += requete
        panne?.let { throw it }
        val chemin = requete.url.removePrefix(ADRESSE)
        return when {
            !requete.url.startsWith(ADRESSE) -> Reponse(404, emptyMap(), "")
            requete.methode == "POST" && chemin == "/index.php/login/v2" -> {
                val page = if (pageEnClair) "http://nuage.example/login/v2/flow/page-d-essai" else PAGE
                Reponse(200, emptyMap(), """{"poll":{"token":"$JETON","endpoint":"$ADRESSE/login/v2/poll"},"login":"$page"}""")
            }
            requete.methode == "POST" && chemin == "/login/v2/poll" ->
                if (accepte && requete.corps == "token=$JETON") {
                    accepte = false // Le serveur ne donne les identifiants qu'une seule fois.
                    Reponse(200, emptyMap(), """{"server":"$ADRESSE","loginName":"$UTILISATEUR","appPassword":"$MOT_DE_PASSE"}""")
                } else {
                    Reponse(404, emptyMap(), "[]")
                }
            requete.methode == "GET" && chemin.startsWith("/ocs/v2.php/cloud/capabilities") ->
                if (revoque || requete.entetes["Authorization"] != authBasic(UTILISATEUR, MOT_DE_PASSE)) {
                    Reponse(401, emptyMap(), "")
                } else {
                    Reponse(200, emptyMap(), """{"ocs":{"data":{"capabilities":$capacites}}}""")
                }
            requete.methode == "DELETE" && chemin == "/ocs/v2.php/core/apppassword" -> {
                revoque = true
                Reponse(200, emptyMap(), "")
            }
            else -> Reponse(404, emptyMap(), "<html>Page inconnue</html>")
        }
    }

    companion object {
        const val ADRESSE = "https://nuage.example"
        const val PAGE = "https://nuage.example/login/v2/flow/page-d-essai"
        const val JETON = "jeton-d-essai"
        const val UTILISATEUR = "camille"
        const val MOT_DE_PASSE = "mot-de-passe-d-essai"
        val IDENT = Identifiants(ADRESSE, UTILISATEUR, MOT_DE_PASSE)
    }
}
