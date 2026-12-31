package io.github.auborddulit.kit.code

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Ce qui chiffre et déchiffre. Séparé du rangement pour pouvoir l'essayer sans téléphone. */
interface Chiffre {
    /**
     * Rend le texte chiffré, ou null si le téléphone ne peut pas chiffrer. [nom] : le nom du secret, lié à son
     * contenu ; un texte chiffré sous un nom ne se relit pas sous un autre. Vide : pas de lien.
     */
    fun chiffrer(clair: String, nom: String = ""): String?

    /** Rend le texte d'origine, ou null s'il est illisible (clé perdue, texte abîmé, autre nom). */
    fun dechiffrer(chiffre: String, nom: String = ""): String?
}

/** AES-GCM avec la clé que donne [cle]. */
internal class ChiffreAes(private val cle: () -> SecretKey) : Chiffre {

    @Synchronized
    override fun chiffrer(clair: String, nom: String): String? = try {
        val chiffreur = Cipher.getInstance(TRANSFORMATION)
        chiffreur.init(Cipher.ENCRYPT_MODE, cle())
        if (nom.isNotEmpty()) chiffreur.updateAAD(nom.toByteArray(Charsets.UTF_8))
        val vecteur = chiffreur.iv
        val donnees = chiffreur.doFinal(clair.toByteArray(Charsets.UTF_8))
        // Le vecteur d'initialisation (pas secret) est rangé devant le texte chiffré.
        Base64.encodeToString(byteArrayOf(vecteur.size.toByte()) + vecteur + donnees, Base64.NO_WRAP)
    } catch (e: Exception) {
        null
    }

    @Synchronized
    override fun dechiffrer(chiffre: String, nom: String): String? = try {
        val tout = Base64.decode(chiffre, Base64.NO_WRAP)
        val taille = tout[0].toInt()
        val chiffreur = Cipher.getInstance(TRANSFORMATION)
        chiffreur.init(Cipher.DECRYPT_MODE, cle(), GCMParameterSpec(128, tout, 1, taille))
        if (nom.isNotEmpty()) chiffreur.updateAAD(nom.toByteArray(Charsets.UTF_8))
        String(chiffreur.doFinal(tout, 1 + taille, tout.size - 1 - taille), Charsets.UTF_8)
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}

/**
 * Chiffrement avec une clé gardée par Android (« Android Keystore ») : la clé ne sort jamais du téléphone et
 * l'app elle-même ne peut pas la lire, seulement s'en servir. [alias] : le nom de la clé dans le téléphone.
 * La clé ne demande pas de déverrouiller l'écran : une tâche de fond peut s'en servir.
 */
class ChiffreAndroid(alias: String) : Chiffre by ChiffreAes({ cleDuTelephone(alias) })

private fun cleDuTelephone(alias: String): SecretKey {
    val magasin = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    (magasin.getKey(alias, null) as? SecretKey)?.let { return it }
    val generateur = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
    generateur.init(
        KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build(),
    )
    return generateur.generateKey()
}

/** Là où les textes chiffrés sont écrits. Séparé pour pouvoir l'essayer sans téléphone. */
interface Rangement {
    fun lire(cle: String): String?

    /** Écrit [valeur], ou efface [cle] si [valeur] est null. */
    fun ecrire(cle: String, valeur: String?)
}

/** Le rangement d'un téléphone : un fichier de préférences privé à l'app. */
class RangementPrefs(private val prefs: SharedPreferences) : Rangement {
    override fun lire(cle: String): String? = prefs.getString(cle, null)
    override fun ecrire(cle: String, valeur: String?) {
        if (valeur == null) prefs.edit().remove(cle).apply() else prefs.edit().putString(cle, valeur).apply()
    }
}

/**
 * Les secrets d'une app, chiffrés avant d'être écrits : une clé d'accès, un mot de passe, un jeton. Pour un
 * compte Nextcloud, `Coffre` (kit-nextcloud) fait déjà tout.
 *
 *     val secrets = Secrets(context)
 *     secrets.ecrire("cle-sncf", saisie)
 *     val cle = secrets.lire("cle-sncf")   // null : pas de clé, ou illisible → la redemander
 *
 * Un secret ne se relit que sur ce téléphone : l'exclure des sauvegardes d'Android (BRANCHER-LE-KIT.md, § 12).
 */
class Secrets(private val rangement: Rangement, private val chiffre: Chiffre) {
    constructor(contexte: Context, fichier: String = "kit_secrets", alias: String = "kit_secrets") : this(
        RangementPrefs(contexte.applicationContext.getSharedPreferences(fichier, Context.MODE_PRIVATE)),
        ChiffreAndroid(alias),
    )

    /** Garde [secret] sous [nom]. Rend faux, sans rien écrire en clair, si le téléphone ne sait pas chiffrer : l'ancien est alors gardé. */
    fun ecrire(nom: String, secret: String): Boolean {
        val texte = chiffre.chiffrer(secret, nom) ?: return false
        rangement.ecrire(nom, texte)
        return true
    }

    /** Le secret, ou null s'il n'y en a pas ou s'il est illisible (voir [illisible]). */
    fun lire(nom: String): String? = brut(nom)?.let { chiffre.dechiffrer(it, nom) }

    /** Vrai si un secret est écrit mais ne se relit plus, par exemple après une restauration : il faut le redemander. */
    fun illisible(nom: String): Boolean = brut(nom)?.let { chiffre.dechiffrer(it, nom) == null } ?: false

    fun effacer(nom: String) = rangement.ecrire(nom, null)

    private fun brut(nom: String): String? = try {
        rangement.lire(nom)
    } catch (e: ClassCastException) {
        null // une ancienne préférence du même nom, qui n'était pas un texte
    }
}
