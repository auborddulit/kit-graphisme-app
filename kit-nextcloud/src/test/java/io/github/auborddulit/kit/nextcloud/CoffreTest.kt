package io.github.auborddulit.kit.nextcloud

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoffreTest {
    private val rangement = RangementDEssai()
    private val chiffre = ChiffreDEssai()
    private var heure = 1_000_000L
    private fun coffre() = Coffre(rangement, chiffre) { heure }

    private val camille = Identifiants("https://nuage.example", "camille", "mot-de-passe-d-essai")
    private val sacha = Identifiants("https://autre.example", "sacha", "autre-mot-de-passe")
    private val demande = DemandeConnexion("https://nuage.example/login/v2/flow/page-d-essai", "jeton-d-essai", "https://nuage.example/login/v2/poll")

    @Test fun `un coffre neuf est vide`() {
        assertNull(coffre().compte())
        assertTrue(coffre().comptes().isEmpty())
        assertNull(coffre().demande())
    }

    @Test fun `le compte se retrouve au lancement suivant`() {
        coffre().garderCompte(camille, seul = true)
        assertEquals(camille, coffre().compte())
    }

    @Test fun `rien n est ecrit en clair`() {
        val coffre = coffre()
        coffre.garderCompte(camille)
        coffre.garderDemande(demande, heure + 1000)
        val ecrit = rangement.ecrit.values.joinToString(" ")
        assertTrue(ecrit.isNotEmpty())
        for (secret in listOf(camille.motDePasse, camille.utilisateur, "nuage.example", demande.jeton)) {
            assertFalse(secret in ecrit)
        }
    }

    @Test fun `si le telephone ne sait pas chiffrer rien n est ecrit`() {
        chiffre.enPanne = true
        val coffre = coffre()
        coffre.garderCompte(camille)
        coffre.garderDemande(demande, heure + 1000)
        assertTrue(rangement.ecrit.isEmpty())
        // Le compte reste en mémoire jusqu'à la fermeture de l'app…
        assertEquals(camille, coffre.compte())
        // … et il faudra se reconnecter à l'ouverture suivante.
        assertNull(coffre().compte())
    }

    @Test fun `un compte illisible vaut pas de compte`() {
        coffre().garderCompte(camille)
        rangement.ecrit["comptes"] = "n'importe quoi"
        assertNull(coffre().compte())
        rangement.ecrit["comptes"] = "chiffré:" + "pas du json".reversed()
        assertNull(coffre().compte())
        rangement.ecrit["comptes"] = "chiffré:" + """[{"serveur":"https://nuage.example"}]""".reversed()
        assertNull(coffre().compte())
    }

    @Test fun `plusieurs comptes gardent leur ordre`() {
        coffre().garderCompte(camille)
        coffre().garderCompte(sacha)
        assertEquals(listOf(camille, sacha), coffre().comptes())
        // Se reconnecter à un compte connu remplace son mot de passe, sans changer sa place.
        val nouveau = camille.copy(utilisateur = "Camille", motDePasse = "nouveau-mot-de-passe")
        coffre().garderCompte(nouveau)
        assertEquals(listOf(nouveau, sacha), coffre().comptes())
    }

    @Test fun `une app a un seul compte remplace l ancien`() {
        coffre().garderCompte(camille, seul = true)
        coffre().garderCompte(sacha, seul = true)
        assertEquals(listOf(sacha), coffre().comptes())
    }

    @Test fun `un compte oublie ne revient pas`() {
        coffre().garderCompte(camille)
        coffre().garderCompte(sacha)
        coffre().oublierCompte(camille)
        assertEquals(listOf(sacha), coffre().comptes())
        coffre().oublierCompte(sacha)
        assertTrue(coffre().comptes().isEmpty())
        assertTrue(rangement.ecrit.isEmpty())
    }

    @Test fun `l ancien format a un seul compte est relu`() {
        rangement.ecrit["compte"] = "chiffré:" +
            """{"serveur":"https://nuage.example","utilisateur":"camille","motDePasse":"mot-de-passe-d-essai"}""".reversed()
        assertEquals(camille, coffre().compte())
        // À la première écriture, il passe au nouveau format.
        coffre().garderCompte(camille, seul = true)
        assertFalse("compte" in rangement.ecrit)
        assertEquals(camille, coffre().compte())
    }

    @Test fun `la demande de connexion se retrouve tant qu elle n a pas expire`() {
        coffre().garderDemande(demande, heure + 1000)
        assertEquals(demande to heure + 1000, coffre().demande())
        heure += 1000
        assertNull(coffre().demande())
        assertFalse("demande" in rangement.ecrit)
    }

    @Test fun `tout oublier ne laisse rien`() {
        val coffre = coffre()
        coffre.garderCompte(camille)
        coffre.garderDemande(demande, heure + 1000)
        coffre.toutOublier()
        assertTrue(rangement.ecrit.isEmpty())
        assertNull(coffre.compte())
        assertNull(coffre.demande())
        assertNull(coffre().compte())
    }
}
