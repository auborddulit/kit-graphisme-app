package io.github.auborddulit.kit.nextcloud

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI

/** Une requête vers le serveur. [corps] est du texte (JSON ou formulaire), [typeCorps] son type. */
class Requete(
    val methode: String,
    val url: String,
    val entetes: Map<String, String> = emptyMap(),
    val corps: String? = null,
    val typeCorps: String? = null,
)

/** La réponse du serveur. Les noms des en-têtes sont en minuscules. */
class Reponse(val code: Int, val entetes: Map<String, String>, val corps: String) {
    /** Valeur d'un en-tête, quelle que soit la casse de [nom], ou null. */
    fun entete(nom: String): String? = entetes[nom.lowercase()]
}

/**
 * Ce qui envoie une requête et rend la réponse. L'app passe par [HttpJava], ou par sa propre
 * bibliothèque réseau ; les essais par un faux serveur en mémoire. Une panne de réseau lève une [IOException].
 */
fun interface Http {
    @Throws(IOException::class)
    fun executer(requete: Requete): Reponse
}

/** En-tête « Authorization » pour un nom d'utilisateur et un mot de passe d'application. */
fun authBasic(utilisateur: String, motDePasse: String): String =
    "Basic " + base64("$utilisateur:$motDePasse".toByteArray(Charsets.UTF_8))

private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

/** Écrit des octets en Base64. Fait ici pour marcher sur tous les Android du kit, et dans les essais. */
internal fun base64(octets: ByteArray): String {
    val sortie = StringBuilder((octets.size + 2) / 3 * 4)
    var i = 0
    while (i < octets.size) {
        val reste = octets.size - i
        val a = octets[i].toInt() and 0xFF
        val b = if (reste > 1) octets[i + 1].toInt() and 0xFF else 0
        val c = if (reste > 2) octets[i + 2].toInt() and 0xFF else 0
        sortie.append(ALPHABET[a shr 2])
        sortie.append(ALPHABET[((a and 0x03) shl 4) or (b shr 4)])
        sortie.append(if (reste > 1) ALPHABET[((b and 0x0F) shl 2) or (c shr 6)] else '=')
        sortie.append(if (reste > 2) ALPHABET[c and 0x3F] else '=')
        i += 3
    }
    return sortie.toString()
}

/**
 * Les requêtes réelles, avec ce que Java et Android fournissent déjà (pas de bibliothèque en plus).
 *
 * - Seulement en https : toute autre adresse est refusée, même après une redirection.
 * - Chaque requête dit qui elle est ([agent] : le nom lisible de l'app). C'est aussi le nom
 *   que le serveur Nextcloud montre pour le mot de passe d'application.
 * - Rien n'est écrit dans un journal : ni adresse, ni mot de passe, ni contenu.
 */
class HttpJava(
    private val agent: String,
    private val delaiConnexionMs: Int = 15_000,
    private val delaiLectureMs: Int = 30_000,
) : Http {

    override fun executer(requete: Requete): Reponse {
        var url = requete.url
        val methode = requete.methode.uppercase()
        var entetes = requete.entetes
        val hoteDeDepart = hote(url)
        // Une lecture se suit toujours ; une écriture seulement si le serveur demande de la refaire telle quelle (307, 308).
        val lecture = methode == "GET" || methode == "HEAD"
        repeat(REDIRECTIONS_MAX + 1) {
            val reponse = uneFois(methode, url, entetes, requete.corps, requete.typeCorps)
            val suite = reponse.entete("location")
            if (reponse.code !in REDIRECTIONS || suite == null) return reponse
            if (!lecture && reponse.code != 307 && reponse.code != 308) return reponse
            url = try {
                URI(url).resolve(suite).toString()
            } catch (e: Exception) {
                throw IOException("Redirection illisible", e)
            }
            // Le mot de passe ne suit pas vers un autre serveur.
            if (hote(url) != hoteDeDepart) entetes = entetes.filterKeys { !it.equals("Authorization", ignoreCase = true) }
        }
        throw IOException("Trop de redirections")
    }

    private fun uneFois(methode: String, url: String, entetes: Map<String, String>, corps: String?, typeCorps: String?): Reponse {
        if (!url.startsWith("https://", ignoreCase = true)) throw IOException("Seules les adresses https sont acceptées")
        val connexion = try {
            URI(url).toURL().openConnection() as HttpURLConnection
        } catch (e: IOException) {
            throw e
        } catch (e: Exception) {
            throw IOException("Adresse illisible", e)
        }
        try {
            connexion.requestMethod = methode
            connexion.instanceFollowRedirects = false
            connexion.connectTimeout = delaiConnexionMs
            connexion.readTimeout = delaiLectureMs
            connexion.useCaches = false
            connexion.setRequestProperty("User-Agent", agent)
            entetes.forEach { (nom, valeur) -> connexion.setRequestProperty(nom, valeur) }
            // Le corps est préparé en entier avant de partir : Java sait alors rendre une réponse 401
            // au lieu de lever une erreur.
            if (corps != null) {
                connexion.doOutput = true
                connexion.setRequestProperty("Content-Type", typeCorps ?: "application/json; charset=utf-8")
                connexion.outputStream.use { it.write(corps.toByteArray(Charsets.UTF_8)) }
            } else if (methode == "POST" || methode == "PUT") {
                // Certains serveurs refusent une écriture sans longueur annoncée : ici, zéro.
                connexion.doOutput = true
                connexion.outputStream.use { }
            }
            val code = connexion.responseCode
            val flux = if (code >= 400) connexion.errorStream else runCatching { connexion.inputStream }.getOrNull()
            val texte = flux?.use { it.readBytes().toString(Charsets.UTF_8) } ?: ""
            val recus = HashMap<String, String>()
            connexion.headerFields.forEach { (nom, valeurs) ->
                if (nom != null && valeurs != null) recus[nom.lowercase()] = valeurs.joinToString(", ")
            }
            return Reponse(code, recus, texte)
        } catch (e: IOException) {
            throw e
        } catch (e: Exception) {
            // Par exemple une méthode ou un en-tête refusés par Java : traité comme une panne, sans plantage.
            throw IOException("Requête impossible", e)
        } finally {
            connexion.disconnect()
        }
    }

    private fun hote(url: String): String? = runCatching { URI(url).host?.lowercase() }.getOrNull()

    private companion object {
        const val REDIRECTIONS_MAX = 5
        val REDIRECTIONS = setOf(301, 302, 303, 307, 308)
    }
}
