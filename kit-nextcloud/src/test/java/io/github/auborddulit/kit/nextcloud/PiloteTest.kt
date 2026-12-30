package io.github.auborddulit.kit.nextcloud

import io.github.auborddulit.kit.ErreurConnexion
import io.github.auborddulit.kit.EtatConnexion
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PiloteTest {
    private val serveur = FauxNextcloud()
    private val rangement = RangementDEssai()
    private val gardes = ArrayList<Pair<Identifiants, Boolean>>()

    private fun TestScope.coffre() = Coffre(rangement, ChiffreDEssai()) { currentTime }

    /** Un pilote tout neuf, comme au lancement de l'app. */
    private fun TestScope.pilote(
        unSeulCompte: Boolean = true,
        portee: CoroutineScope = backgroundScope,
        verifier: (FluxConnexion, Identifiants) -> Unit = { flux, ident -> flux.capacites(ident) },
    ) = PiloteConnexion(
        coffre(), serveur, portee, unSeulCompte, verifier,
        avantDeGarder = { ident, dejaConnu -> gardes += ident to dejaConnu },
        io = StandardTestDispatcher(testScheduler),
        horloge = { currentTime },
    )

    private val erreur: (PiloteConnexion) -> ErreurConnexion? = { (it.etat.value as? EtatConnexion.Saisie)?.erreur }

    @Test fun `une connexion complete`() = runTest {
        val pilote = pilote()
        assertEquals(EtatConnexion.Saisie(), pilote.etat.value)
        pilote.demarrer("nuage.example")
        assertEquals(EtatConnexion.EnCours, pilote.etat.value)
        runCurrent()
        assertEquals(EtatConnexion.Attente("nuage.example"), pilote.etat.value)
        assertEquals(FauxNextcloud.PAGE, pilote.pageAOuvrir.value)
        assertEquals(FauxNextcloud.PAGE, pilote.page)
        pilote.pageOuverte()
        assertNull(pilote.pageAOuvrir.value)
        // L'utilisateur prend son temps dans le navigateur.
        advanceTimeBy(60_000)
        assertEquals(EtatConnexion.Attente("nuage.example"), pilote.etat.value)
        serveur.accepte = true
        advanceTimeBy(PiloteConnexion.PAUSE_SONDAGE + 1)
        assertEquals(EtatConnexion.Saisie(), pilote.etat.value)
        assertEquals(listOf(FauxNextcloud.IDENT), pilote.comptes.value)
        assertEquals(FauxNextcloud.IDENT, pilote.compte)
        assertEquals(listOf(FauxNextcloud.IDENT to false), gardes)
        assertNull(pilote.page)
        // Au lancement suivant, le compte est toujours là.
        assertEquals(FauxNextcloud.IDENT, pilote().compte)
    }

    @Test fun `une adresse en http est refusee sans rien envoyer`() = runTest {
        val pilote = pilote()
        pilote.demarrer("http://nuage.example")
        assertEquals(ErreurConnexion.PAS_HTTPS, erreur(pilote))
        pilote.demarrer("   ")
        assertEquals(ErreurConnexion.INTROUVABLE, erreur(pilote))
        runCurrent()
        assertTrue(serveur.recues.isEmpty())
    }

    @Test fun `les erreurs du debut reviennent a la saisie`() = runTest {
        val pilote = pilote()
        pilote.demarrer("autre.example")
        runCurrent()
        assertEquals(ErreurConnexion.PAS_NEXTCLOUD, erreur(pilote))
        serveur.panne = IOException("Pas de réseau")
        pilote.demarrer("nuage.example")
        runCurrent()
        assertEquals(ErreurConnexion.INTROUVABLE, erreur(pilote))
        // « Annuler » efface le message.
        pilote.annuler()
        assertEquals(EtatConnexion.Saisie(), pilote.etat.value)
    }

    @Test fun `au bout de vingt minutes l attente s arrete`() = runTest {
        val pilote = pilote()
        pilote.demarrer("nuage.example")
        advanceTimeBy(PiloteConnexion.DUREE_DEMANDE - 5_000)
        assertEquals(EtatConnexion.Attente("nuage.example"), pilote.etat.value)
        advanceTimeBy(10_000)
        assertEquals(ErreurConnexion.DELAI, erreur(pilote))
        assertTrue(rangement.ecrit.isEmpty())
        // Plus aucune question au serveur ensuite.
        val avant = serveur.recues.size
        advanceTimeBy(60_000)
        assertEquals(avant, serveur.recues.size)
    }

    @Test fun `une coupure de reseau pendant l attente ne casse rien`() = runTest {
        val pilote = pilote()
        pilote.demarrer("nuage.example")
        runCurrent()
        serveur.panne = IOException("Pas de réseau")
        advanceTimeBy(30_000)
        assertEquals(EtatConnexion.Attente("nuage.example"), pilote.etat.value)
        serveur.panne = null
        serveur.accepte = true
        advanceTimeBy(PiloteConnexion.PAUSE_SONDAGE + 1)
        assertEquals(FauxNextcloud.IDENT, pilote.compte)
    }

    @Test fun `annuler arrete l attente`() = runTest {
        val pilote = pilote()
        pilote.demarrer("nuage.example")
        runCurrent()
        pilote.annuler()
        assertEquals(EtatConnexion.Saisie(), pilote.etat.value)
        assertNull(pilote.pageAOuvrir.value)
        assertTrue(rangement.ecrit.isEmpty())
        serveur.accepte = true
        val avant = serveur.recues.size
        advanceTimeBy(60_000)
        assertEquals(avant, serveur.recues.size)
        assertNull(pilote.compte)
    }

    @Test fun `l attente reprend si android a ferme l app`() = runTest {
        val avantFermeture = CoroutineScope(backgroundScope.coroutineContext + Job())
        pilote(portee = avantFermeture).demarrer("nuage.example")
        runCurrent()
        advanceTimeBy(5 * 60_000)
        avantFermeture.cancel()
        // L'app est relancée : un nouveau pilote, le même rangement.
        val relance = pilote()
        assertEquals(EtatConnexion.Attente("nuage.example"), relance.etat.value)
        assertEquals(FauxNextcloud.PAGE, relance.page)
        // La page n'est pas rouverte toute seule : l'utilisateur y est déjà.
        assertNull(relance.pageAOuvrir.value)
        serveur.accepte = true
        advanceTimeBy(PiloteConnexion.PAUSE_SONDAGE + 1)
        assertEquals(FauxNextcloud.IDENT, relance.compte)
    }

    @Test fun `une demande expiree ne reprend pas`() = runTest {
        coffre().garderDemande(DemandeConnexion(FauxNextcloud.PAGE, FauxNextcloud.JETON, "${FauxNextcloud.ADRESSE}/login/v2/poll"), currentTime + 1000)
        advanceTimeBy(2000)
        assertEquals(EtatConnexion.Saisie(), pilote().etat.value)
    }

    @Test fun `l app attendue n est pas sur le serveur`() = runTest {
        val pilote = pilote(verifier = { flux, ident ->
            if (!flux.capacites(ident).has("tasks")) throw EchecConnexion(ErreurConnexion.APP_ABSENTE)
        })
        pilote.demarrer("nuage.example")
        runCurrent()
        serveur.accepte = true
        advanceTimeBy(PiloteConnexion.PAUSE_SONDAGE + 1)
        assertEquals(ErreurConnexion.APP_ABSENTE, erreur(pilote))
        assertNull(pilote.compte)
        assertTrue(gardes.isEmpty())
        // Le mot de passe d'application ne servira pas : il est retiré du serveur.
        assertTrue(serveur.revoque)
        assertTrue(rangement.ecrit.isEmpty())
    }

    @Test fun `la verification reessaie si le reseau se coupe`() = runTest {
        var essais = 0
        val pilote = pilote(verifier = { flux, ident ->
            essais++
            if (essais < 3) throw EchecConnexion(ErreurConnexion.INTROUVABLE)
            flux.capacites(ident)
        })
        pilote.demarrer("nuage.example")
        runCurrent()
        serveur.accepte = true
        advanceTimeBy(PiloteConnexion.PAUSE_SONDAGE * 4)
        assertEquals(3, essais)
        assertEquals(FauxNextcloud.IDENT, pilote.compte)
        assertFalse(serveur.revoque)
    }

    @Test fun `se reconnecter au meme compte le garde`() = runTest {
        coffre().garderCompte(FauxNextcloud.IDENT.copy(motDePasse = "ancien-mot-de-passe"), seul = true)
        val pilote = pilote()
        pilote.demarrer(pilote.compte!!.serveur)
        runCurrent()
        serveur.accepte = true
        advanceTimeBy(PiloteConnexion.PAUSE_SONDAGE + 1)
        assertEquals(listOf(FauxNextcloud.IDENT), pilote.comptes.value)
        assertEquals(listOf(FauxNextcloud.IDENT to true), gardes)
    }

    @Test fun `une app a plusieurs comptes les garde tous`() = runTest {
        val sacha = Identifiants("https://autre.example", "sacha", "autre-mot-de-passe")
        coffre().garderCompte(sacha)
        val pilote = pilote(unSeulCompte = false)
        pilote.demarrer("nuage.example")
        runCurrent()
        serveur.accepte = true
        advanceTimeBy(PiloteConnexion.PAUSE_SONDAGE + 1)
        assertEquals(listOf(sacha, FauxNextcloud.IDENT), pilote.comptes.value)
        assertEquals(listOf(FauxNextcloud.IDENT to false), gardes)
        // Déconnecter un compte laisse l'autre.
        pilote.deconnecter(FauxNextcloud.IDENT)
        assertEquals(listOf(sacha), pilote.comptes.value)
        runCurrent()
        assertTrue(serveur.revoque)
    }

    @Test fun `une app a un seul compte remplace l ancien`() = runTest {
        val sacha = Identifiants("https://autre.example", "sacha", "autre-mot-de-passe")
        coffre().garderCompte(sacha, seul = true)
        val pilote = pilote()
        pilote.demarrer("nuage.example")
        runCurrent()
        serveur.accepte = true
        advanceTimeBy(PiloteConnexion.PAUSE_SONDAGE + 1)
        assertEquals(listOf(FauxNextcloud.IDENT), pilote.comptes.value)
        // « Pas déjà connu » : l'app efface les données de l'ancien compte.
        assertEquals(listOf(FauxNextcloud.IDENT to false), gardes)
    }

    @Test fun `la deconnexion oublie le compte meme sans reseau`() = runTest {
        coffre().garderCompte(FauxNextcloud.IDENT, seul = true)
        val pilote = pilote()
        serveur.panne = IOException("Pas de réseau")
        pilote.deconnecter(FauxNextcloud.IDENT)
        assertNull(pilote.compte)
        runCurrent()
        assertFalse(serveur.revoque)
        assertNull(pilote().compte)
        assertTrue(rangement.ecrit.isEmpty())
    }

    @Test fun `annuler pendant la verification retire le mot de passe du serveur`() = runTest {
        val pilote = pilote(verifier = { _, _ -> throw EchecConnexion(ErreurConnexion.INTROUVABLE) })
        pilote.demarrer("nuage.example")
        runCurrent()
        serveur.accepte = true
        advanceTimeBy(PiloteConnexion.PAUSE_SONDAGE + 1)
        assertEquals(EtatConnexion.EnCours, pilote.etat.value)
        pilote.annuler()
        runCurrent()
        assertEquals(EtatConnexion.Saisie(), pilote.etat.value)
        assertTrue(serveur.revoque)
        assertNull(pilote.compte)
    }

    @Test fun `si l app ne peut pas se preparer le compte n est pas garde`() = runTest {
        val pilote = PiloteConnexion(
            coffre(), serveur, backgroundScope,
            avantDeGarder = { _, _ -> throw IllegalStateException("Base illisible") },
            io = StandardTestDispatcher(testScheduler), horloge = { currentTime },
        )
        pilote.demarrer("nuage.example")
        runCurrent()
        serveur.accepte = true
        advanceTimeBy(PiloteConnexion.PAUSE_SONDAGE + 1)
        assertEquals(ErreurConnexion.REFUSE, erreur(pilote))
        assertNull(pilote.compte)
        assertTrue(serveur.revoque)
    }
}
