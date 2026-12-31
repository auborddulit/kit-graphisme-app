package io.github.auborddulit.kit

import org.junit.Assert.assertEquals
import org.junit.Test

class ReglesTest {
    @Test fun `la langue enregistree se relit`() {
        assertEquals(Langue.FRANCAIS, Langue.depuisCle("fr"))
        assertEquals(Langue.FRANCAIS, Langue.depuisCle("fr-FR,en-US"))
        assertEquals(Langue.ANGLAIS, Langue.depuisCle("en-GB"))
        assertEquals(Langue.SYSTEME, Langue.depuisCle(""))
        assertEquals(Langue.SYSTEME, Langue.depuisCle(null))
        assertEquals(Langue.SYSTEME, Langue.depuisCle("de"))
    }

    @Test fun `ce qui efface vient en dernier`() {
        val actions = listOf(ActionPanneau("Supprimer", efface = true) {}, ActionPanneau("Modifier") {}, ActionPanneau("Partager") {})
        assertEquals(listOf("Modifier", "Partager", "Supprimer"), actions.enOrdre().map { it.nom })
    }

    @Test fun `les bibliotheques du kit s'ajoutent sans doublon`() {
        val noms = listOf(Bibliotheque("jsoup", "MIT"), Bibliotheque("kit graphisme", "MIT")).avecCellesDuKit("Outfit (police)").map { it.nom }
        assertEquals(listOf("jsoup", "kit graphisme", "Jetpack Compose, AndroidX", "Kotlin, coroutines", "Outfit (police)"), noms)
    }
}
