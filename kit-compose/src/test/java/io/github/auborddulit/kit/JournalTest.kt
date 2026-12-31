package io.github.auborddulit.kit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JournalTest {
    private val journal = """
        # Quoi de neuf · What's new

        Une phrase d'introduction.
        - Une ligne qui n'est dans aucune version.

        ## 0.2 — janvier 2027

        ### Français

        - Une **nouveauté** avec un [lien](https://example.org).
        - Une phrase
          sur deux lignes.

        ### English

        - Something `new`.

        ## 0.1 — 2026-12-01 · étape 1
        ### Français
        - Première version.

        ## Versions précédentes · Earlier versions

        Rien.
    """.trimIndent()

    @Test fun `en francais`() {
        val versions = Journal.lire(journal, francais = true)
        assertEquals(listOf("0.2 · janvier 2027", "0.1 · 1er décembre 2026 · étape 1"), versions.map { it.titre })
        assertEquals(listOf("Une nouveauté avec un lien.", "Une phrase sur deux lignes."), versions[0].changements)
    }

    @Test fun `en anglais, avec le mois traduit`() {
        val versions = Journal.lire(journal, francais = false)
        assertEquals(listOf("0.2 · January 2027", "0.1 · 1 December 2026 · étape 1"), versions.map { it.titre })
        assertEquals(listOf("Something new."), versions[0].changements)
        // Une version écrite dans une seule langue est donnée dans celle-là.
        assertEquals(listOf("Première version."), versions[1].changements)
    }

    @Test fun `titre sans numero, une moitie par langue`() {
        assertEquals("À venir", Journal.titre("À venir · Unreleased", francais = true))
        assertEquals("Unreleased", Journal.titre("À venir · Unreleased", francais = false))
        assertEquals("0.1 · en cours", Journal.titre("0.1 — en cours", francais = true))
    }

    /** La forme de Task Norris : « Ajouté », « Corrigé »…, en français seulement. */
    @Test fun `journal sans partie par langue`() {
        val versions = Journal.lire("## [0.4.43] - 2026-12-28\n### Ajouté\n- Un.\n### Corrigé\n- Deux.", francais = false)
        assertEquals(listOf(VersionDuJournal("0.4.43 · 28 December 2026", listOf("Un.", "Deux."))), versions)
    }

    @Test fun `un fichier mal forme ne plante pas`() {
        assertTrue(Journal.lire("", true).isEmpty())
        assertTrue(Journal.lire("- sans titre\n### Français\n- rien\n  suite", true).isEmpty())
        assertEquals("0.1 · 2026-13-45", Journal.titre("0.1 — 2026-13-45", true))
    }
}
