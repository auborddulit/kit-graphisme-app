package io.github.auborddulit.kit.code

import android.app.Application
import android.content.Context
import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Le vrai chiffrement, avec une clé d'essai : celle d'Android (« Keystore ») n'existe que sur un vrai téléphone. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class SecretsTest {
    private fun nouvelleCle(): SecretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    private val cle = nouvelleCle()
    private val prefs = ApplicationProvider.getApplicationContext<Application>().getSharedPreferences("essai", Context.MODE_PRIVATE)
    private val secrets = Secrets(RangementPrefs(prefs), ChiffreAes { cle })

    @Test fun `un secret se relit, et n'est jamais ecrit en clair`() {
        assertNull(secrets.lire("cle"))
        assertFalse(secrets.illisible("cle"))
        assertTrue(secrets.ecrire("cle", "Sésame 😀"))
        assertEquals("Sésame 😀", secrets.lire("cle"))
        assertFalse(prefs.all.values.any { "Sésame" in it.toString() })
        val avant = prefs.getString("cle", null)
        secrets.ecrire("cle", "Sésame 😀")
        assertNotEquals("Le même secret ne s'écrit jamais deux fois pareil", avant, prefs.getString("cle", null))
        secrets.effacer("cle")
        assertNull(secrets.lire("cle"))
    }

    @Test fun `on ne peut pas echanger deux secrets`() {
        secrets.ecrire("a", "un")
        prefs.edit().putString("b", prefs.getString("a", null)).commit()
        assertNull(secrets.lire("b"))
        assertTrue(secrets.illisible("b"))
    }

    @Test fun `apres une restauration, la cle n'est plus la meme`() {
        secrets.ecrire("cle", "Sésame")
        val ailleurs = Secrets(RangementPrefs(prefs), ChiffreAes { nouvelleCle() })
        assertNull(ailleurs.lire("cle"))
        assertTrue(ailleurs.illisible("cle"))
        prefs.edit().putString("cle", "n'importe quoi").commit()
        assertTrue(secrets.illisible("cle"))
    }

    @Test fun `un telephone qui ne sait pas chiffrer garde l'ancien secret`() {
        secrets.ecrire("cle", "ancien")
        val enPanne = Secrets(RangementPrefs(prefs), ChiffreAes { throw IllegalStateException("panne") })
        assertFalse(enPanne.ecrire("cle", "nouveau"))
        assertEquals("ancien", secrets.lire("cle"))
    }

    /** Le format déjà écrit sur les téléphones (Indiana Notes, Harry Popote) : taille du vecteur, vecteur, texte chiffré. */
    @Test fun `le format deja ecrit se relit toujours`() {
        val chiffreur = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, cle) }
        val iv = chiffreur.iv
        val ecrit = Base64.encodeToString(byteArrayOf(iv.size.toByte()) + iv + chiffreur.doFinal("compte".toByteArray()), Base64.NO_WRAP)
        assertEquals("compte", ChiffreAes { cle }.dechiffrer(ecrit))
    }
}
