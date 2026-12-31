package io.github.auborddulit.kit.code

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, qualifiers = "fr")
class DatesTest {
    private val contexte get() = ApplicationProvider.getApplicationContext<Application>()
    private val paris = ZoneId.of("Europe/Paris")
    private val jeudi = LocalDate.of(2026, 12, 31)
    private fun ms(a: Int, m: Int, j: Int, h: Int, min: Int = 0) = LocalDateTime.of(a, m, j, h, min).atZone(paris).toInstant().toEpochMilli()

    @Test fun `la proximite passe le changement d'annee`() {
        fun p(ecart: Long) = Dates.proximite(jeudi.plusDays(ecart), jeudi)
        assertEquals(
            listOf(Proximite.AVANT, Proximite.SEMAINE_PASSEE, Proximite.SEMAINE_PASSEE, Proximite.HIER, Proximite.AUJOURDHUI, Proximite.DEMAIN, Proximite.SEMAINE_QUI_VIENT, Proximite.SEMAINE_QUI_VIENT, Proximite.APRES),
            listOf(-7L, -6L, -2L, -1L, 0L, 1L, 2L, 6L, 7L).map(::p),
        )
    }

    @Test fun `un jour en francais`() {
        fun j(jour: LocalDate, nom: Boolean = true) = Dates.jour(contexte, jour, jeudi, nomDuJour = nom)
        assertEquals("aujourd'hui", j(jeudi))
        assertEquals("hier", j(jeudi.minusDays(1)))
        assertEquals("demain", j(jeudi.plusDays(1)))
        assertEquals("lundi", j(LocalDate.of(2026, 12, 28)))
        assertEquals("28 déc.", j(LocalDate.of(2026, 12, 28), nom = false))
        assertEquals("15 déc.", j(LocalDate.of(2026, 12, 15)))
        assertEquals("15 janv. 2027", j(LocalDate.of(2027, 1, 15)))
        assertEquals("Demain", Dates.jour(contexte, jeudi.plusDays(1), jeudi, majuscule = true))
        assertEquals("mardi 15 décembre", Dates.jourLong(contexte, LocalDate.of(2026, 12, 15), jeudi))
    }

    @Test fun `l'heure et le moment en francais`() {
        assertEquals("10\u00A0h", Dates.heure(contexte, LocalTime.of(10, 0)))
        assertEquals("18\u00A0h\u00A005", Dates.heure(contexte, LocalTime.of(18, 5)))
        val maintenant = ms(2026, 12, 31, 14, 30)
        fun q(quand: Long) = Dates.quand(contexte, quand, maintenant, paris)
        assertEquals("aujourd'hui à 10\u00A0h", q(ms(2026, 12, 31, 10)))
        assertEquals("hier à 23\u00A0h\u00A059", q(ms(2026, 12, 30, 23, 59)))
        assertEquals("demain à 9\u00A0h", q(ms(2027, 1, 1, 9)))
        assertEquals("le 23 déc. à 9\u00A0h", q(ms(2026, 12, 23, 9)))
    }

    @Test fun `il y a`() {
        val maintenant = ms(2026, 12, 31, 14, 30)
        fun i(quand: Long) = Dates.ilYA(contexte, quand, maintenant, paris)
        assertEquals("à l'instant", i(maintenant - 59_000))
        assertEquals("à l'instant", i(maintenant + 120_000))
        assertEquals("il y a 5\u00A0min", i(maintenant - 5 * 60_000))
        assertEquals("il y a 2\u00A0h", i(maintenant - 150 * 60_000))
        assertEquals("hier à 14\u00A0h", i(ms(2026, 12, 30, 14)))
    }

    @Test @Config(qualifiers = "en-rGB") fun `en anglais, avec l'ordre du pays`() {
        assertEquals("yesterday", Dates.jour(contexte, jeudi.minusDays(1), jeudi))
        assertEquals("15 Dec", Dates.jour(contexte, LocalDate.of(2026, 12, 15), jeudi))
    }

    /** Les textes sont alors en anglais : les dates aussi. */
    @Test @Config(qualifiers = "es") fun `un telephone en espagnol ne melange pas les langues`() {
        assertEquals("Tuesday, December 15", Dates.jourLong(contexte, LocalDate.of(2026, 12, 15), jeudi))
    }
}
