package io.github.auborddulit.kit.nextcloud

import io.github.auborddulit.kit.ErreurConnexion
import java.io.IOException
import java.security.cert.CertificateException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class FluxTest {
    private val serveur = FauxNextcloud()
    private val flux = FluxConnexion(serveur)

    private fun erreurDe(bloc: () -> Unit): ErreurConnexion = try {
        bloc()
        fail("Une erreur était attendue")
        throw IllegalStateException()
    } catch (e: EchecConnexion) {
        e.erreur
    }

    @Test fun `la connexion complete rend les identifiants une seule fois`() {
        val demande = flux.demarrer(FauxNextcloud.ADRESSE)
        assertEquals(FauxNextcloud.PAGE, demande.urlPage)
        assertNull(flux.sonder(demande))
        serveur.accepte = true
        assertEquals(FauxNextcloud.IDENT, flux.sonder(demande))
        assertNull(flux.sonder(demande))
    }

    @Test fun `une adresse qui n est pas un nextcloud`() {
        assertEquals(ErreurConnexion.PAS_NEXTCLOUD, erreurDe { flux.demarrer("https://autre.example") })
    }

    @Test fun `une page de connexion en clair est refusee`() {
        serveur.pageEnClair = true
        assertEquals(ErreurConnexion.PAS_NEXTCLOUD, erreurDe { flux.demarrer(FauxNextcloud.ADRESSE) })
    }

    @Test fun `le sondage ne part jamais vers une adresse en clair`() {
        val demande = DemandeConnexion(FauxNextcloud.PAGE, FauxNextcloud.JETON, "http://nuage.example/login/v2/poll")
        assertEquals(ErreurConnexion.PAS_NEXTCLOUD, erreurDe { flux.sonder(demande) })
        assertTrue(serveur.recues.isEmpty())
    }

    @Test fun `sans reseau le serveur est introuvable`() {
        serveur.panne = IOException("Pas de réseau")
        assertEquals(ErreurConnexion.INTROUVABLE, erreurDe { flux.demarrer(FauxNextcloud.ADRESSE) })
    }

    @Test fun `un certificat inconnu a son propre message`() {
        serveur.panne = SSLHandshakeException("Certificat refusé").apply { initCause(CertificateException("Inconnu")) }
        assertEquals(ErreurConnexion.CERTIFICAT, erreurDe { flux.demarrer(FauxNextcloud.ADRESSE) })
    }

    @Test fun `une coupure pendant l echange chiffre n est pas un probleme de certificat`() {
        serveur.panne = SSLException("Connexion coupée")
        assertEquals(ErreurConnexion.INTROUVABLE, erreurDe { flux.demarrer(FauxNextcloud.ADRESSE) })
    }

    @Test fun `les capacites disent ce que le serveur sait faire`() {
        val capacites = flux.capacites(FauxNextcloud.IDENT)
        assertEquals("1.3", capacites.getJSONObject("notes").getJSONArray("api_version").getString(1))
    }

    @Test fun `un mot de passe refuse`() {
        val mauvais = FauxNextcloud.IDENT.copy(motDePasse = "autre-mot-de-passe")
        assertEquals(ErreurConnexion.REFUSE, erreurDe { flux.capacites(mauvais) })
    }

    @Test fun `la deconnexion retire le mot de passe du serveur`() {
        flux.revoquer(FauxNextcloud.IDENT)
        assertTrue(serveur.revoque)
        assertEquals(ErreurConnexion.REFUSE, erreurDe { flux.capacites(FauxNextcloud.IDENT) })
    }

    @Test fun `la deconnexion sans reseau n echoue pas`() {
        serveur.panne = IOException("Pas de réseau")
        flux.revoquer(FauxNextcloud.IDENT)
        assertFalse(serveur.revoque)
    }

    @Test fun `les secrets n apparaissent pas dans un journal`() {
        assertFalse(FauxNextcloud.MOT_DE_PASSE in FauxNextcloud.IDENT.toString())
        assertFalse(FauxNextcloud.JETON in flux.demarrer(FauxNextcloud.ADRESSE).toString())
    }

    @Test fun `l en-tete d identification`() {
        // Exemple de la norme (RFC 7617).
        assertEquals("Basic QWxhZGRpbjpvcGVuIHNlc2FtZQ==", authBasic("Aladdin", "open sesame"))
        assertEquals("", base64(ByteArray(0)))
        assertEquals("YQ==", base64("a".toByteArray()))
        assertEquals("YWI=", base64("ab".toByteArray()))
        assertEquals("w6k=", base64("é".toByteArray(Charsets.UTF_8)))
    }
}
