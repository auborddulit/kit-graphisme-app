package io.github.auborddulit.kit.nextcloud

import java.net.IDN
import java.net.URI

/** Mise en forme de l'adresse du serveur tapée par l'utilisateur. */
object Adresse {
    /** Morceaux d'adresse qui appartiennent à Nextcloud, pas au dossier où il est installé. */
    private val PAGES_NEXTCLOUD = setOf("index.php", "remote.php", "status.php")
    private val SCHEMA = Regex("^([A-Za-z][A-Za-z0-9+.-]*)://")

    /**
     * Rend l'adresse de base du serveur, sans / final (« https://cloud.exemple.org » ou
     * « https://exemple.org/nextcloud »), ou null si elle n'est pas utilisable.
     *
     * - Sans « https:// », il est ajouté. Toute autre sorte d'adresse (« http:// »…) est refusée :
     *   le mot de passe d'application ne doit pas voyager en clair.
     * - Une adresse copiée depuis le navigateur est acceptée : « /index.php » et ce qui suit sont retirés.
     *   Un sous-dossier (« exemple.org/nextcloud ») est gardé.
     */
    fun normaliser(saisie: String): String? {
        var texte = saisie.filterNot { it.isWhitespace() }
        if (texte.isEmpty()) return null
        val schema = SCHEMA.find(texte)
        if (schema == null) texte = "https://$texte"
        else if (!schema.groupValues[1].equals("https", ignoreCase = true)) return null
        val uri = try {
            URI(enAscii(texte))
        } catch (e: Exception) {
            return null
        }
        val hote = uri.host?.lowercase()?.takeIf { it.isNotEmpty() } ?: return null
        // Pas d'identifiants dans l'adresse : ils passent par la page de connexion.
        if (uri.rawUserInfo != null) return null
        if (!hote.any { it.isLetterOrDigit() }) return null
        val morceaux = (uri.rawPath ?: "").split('/').filter { it.isNotEmpty() }
        val dossier = morceaux.takeWhile { it !in PAGES_NEXTCLOUD }
        val port = if (uri.port >= 0 && uri.port != 443) ":${uri.port}" else ""
        return "https://$hote$port" + dossier.joinToString("") { "/$it" }
    }

    /** Vrai si l'adresse tapée commence par autre chose que « https:// » (« http:// », « ftp:// »…). */
    fun autreQueHttps(saisie: String): Boolean {
        val schema = SCHEMA.find(saisie.filterNot { it.isWhitespace() }) ?: return false
        return !schema.groupValues[1].equals("https", ignoreCase = true)
    }

    /** Le nom du serveur à montrer à l'utilisateur, sans « https:// » (« cloud.exemple.org », « exemple.org/nextcloud »). */
    fun nomAffiche(adresse: String): String = adresse.substringAfter("://").trimEnd('/')

    /** Le serveur d'une adresse complète (« https://cloud.exemple.org/login/v2/… » donne « cloud.exemple.org »). */
    fun hote(adresse: String): String = try {
        URI(adresse).host?.lowercase() ?: nomAffiche(adresse)
    } catch (e: Exception) {
        nomAffiche(adresse)
    }

    /** Un nom de serveur avec des accents (« nuage.bibliothèque.example ») prend sa forme sans accents, celle du réseau. */
    private fun enAscii(adresse: String): String {
        val debut = adresse.indexOf("://") + 3
        val fin = adresse.indexOfAny(charArrayOf('/', '?', '#'), debut).let { if (it < 0) adresse.length else it }
        val autorite = adresse.substring(debut, fin)
        if (autorite.all { it.code < 128 }) return adresse
        val deuxPoints = autorite.lastIndexOf(':')
        val aUnPort = deuxPoints > 0 && autorite.substring(deuxPoints + 1).all { it.isDigit() }
        val hote = if (aUnPort) autorite.substring(0, deuxPoints) else autorite
        val port = if (aUnPort) autorite.substring(deuxPoints) else ""
        return adresse.substring(0, debut) + IDN.toASCII(hote) + port + adresse.substring(fin)
    }
}
