package io.github.auborddulit.kit.code

import android.content.Context
import android.text.format.DateFormat
import androidx.annotation.RequiresApi
import io.github.auborddulit.kit.base.R
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Où tombe un jour par rapport à aujourd'hui. « Semaine » : à moins de sept jours, donc un jour de la semaine sans ambiguïté. */
enum class Proximite { AVANT, SEMAINE_PASSEE, HIER, AUJOURDHUI, DEMAIN, SEMAINE_QUI_VIENT, APRES }

/**
 * Les dates dites simplement, en français et en anglais, comme dans toutes les apps. Elles suivent la langue
 * des textes de l'app : pour une notification ou un widget, donner un contexte dans la bonne langue
 * (`LangueAppli.habiller(contexte)`).
 *
 * [aujourdhui] et [maintenant] se donnent dans les essais. Demande Android 8 (calendrier d'Android).
 */
@RequiresApi(26)
object Dates {

    fun proximite(jour: LocalDate, aujourdhui: LocalDate = LocalDate.now()): Proximite {
        val ecart = ChronoUnit.DAYS.between(aujourdhui, jour)
        return when {
            ecart <= -7 -> Proximite.AVANT
            ecart <= -2 -> Proximite.SEMAINE_PASSEE
            ecart == -1L -> Proximite.HIER
            ecart == 0L -> Proximite.AUJOURDHUI
            ecart == 1L -> Proximite.DEMAIN
            ecart <= 6 -> Proximite.SEMAINE_QUI_VIENT
            else -> Proximite.APRES
        }
    }

    /**
     * « aujourd'hui », « hier », « demain », « jeudi » à moins de sept jours, sinon « 4 janv. ».
     * [nomDuJour] faux : « 4 janv. » aussi dans la semaine, quand « jeudi » pourrait se comprendre des deux
     * côtés. [majuscule] : « Aujourd'hui », pour un titre.
     */
    fun jour(
        contexte: Context, jour: LocalDate, aujourdhui: LocalDate = LocalDate.now(), nomDuJour: Boolean = true, majuscule: Boolean = false,
    ): String {
        val texte = when (proximite(jour, aujourdhui)) {
            Proximite.AUJOURDHUI -> contexte.getString(R.string.kit_aujourdhui)
            Proximite.HIER -> contexte.getString(R.string.kit_hier)
            Proximite.DEMAIN -> contexte.getString(R.string.kit_demain)
            Proximite.SEMAINE_PASSEE, Proximite.SEMAINE_QUI_VIENT ->
                if (nomDuJour) DateTimeFormatter.ofPattern("EEEE", langue(contexte)).format(jour) else jourCourt(contexte, jour, aujourdhui)
            else -> jourCourt(contexte, jour, aujourdhui)
        }
        return if (majuscule) texte.replaceFirstChar { it.titlecase(langue(contexte)) } else texte
    }

    /** « 15 janv. », avec l'année si ce n'est pas celle en cours. */
    fun jourCourt(contexte: Context, jour: LocalDate, aujourdhui: LocalDate = LocalDate.now()): String =
        ecrire(contexte, jour, if (jour.year == aujourdhui.year) "dMMM" else "dMMMy")

    /** « vendredi 15 janvier », avec l'année si ce n'est pas celle en cours. */
    fun jourLong(contexte: Context, jour: LocalDate, aujourdhui: LocalDate = LocalDate.now()): String =
        ecrire(contexte, jour, if (jour.year == aujourdhui.year) "EEEEdMMMM" else "EEEEdMMMMy")

    /** « 18 h 40 » ou « 10 h » en français (guide, § 9) ; en anglais, l'heure comme le téléphone l'écrit. */
    fun heure(contexte: Context, heure: LocalTime): String {
        val langue = langue(contexte)
        if (langue.language == "fr") return if (heure.minute == 0) "${heure.hour}\u00A0h" else "${heure.hour}\u00A0h\u00A0%02d".format(Locale.ROOT, heure.minute)
        val modele = DateFormat.getBestDateTimePattern(langue, if (DateFormat.is24HourFormat(contexte)) "Hm" else "hma")
        return DateTimeFormatter.ofPattern(modele, langue).format(heure)
    }

    /** « aujourd'hui à 10 h », « hier à 18 h 40 », « demain à 9 h », « le 23 déc. à 9 h ». [quand] : en millisecondes. */
    fun quand(contexte: Context, quand: Long, maintenant: Long = System.currentTimeMillis(), zone: ZoneId = ZoneId.systemDefault()): String {
        val moment = Instant.ofEpochMilli(quand).atZone(zone)
        val aujourdhui = Instant.ofEpochMilli(maintenant).atZone(zone).toLocalDate()
        val heure = heure(contexte, moment.toLocalTime())
        return when (proximite(moment.toLocalDate(), aujourdhui)) {
            Proximite.AUJOURDHUI -> contexte.getString(R.string.kit_quand_aujourdhui, heure)
            Proximite.HIER -> contexte.getString(R.string.kit_quand_hier, heure)
            Proximite.DEMAIN -> contexte.getString(R.string.kit_quand_demain, heure)
            else -> contexte.getString(R.string.kit_quand_jour, jourCourt(contexte, moment.toLocalDate(), aujourdhui), heure)
        }
    }

    /**
     * « à l'instant », « il y a 5 min », « il y a 2 h », puis comme [quand] après un jour. Une date un peu dans le
     * futur (l'horloge d'un serveur en avance) compte pour « à l'instant ».
     */
    fun ilYA(contexte: Context, quand: Long, maintenant: Long = System.currentTimeMillis(), zone: ZoneId = ZoneId.systemDefault()): String {
        val minutes = (maintenant - quand) / 60_000
        return when {
            minutes < 1 -> contexte.getString(R.string.kit_a_l_instant)
            minutes < 60 -> contexte.getString(R.string.kit_il_y_a_min, minutes.toInt())
            minutes < 24 * 60 -> contexte.getString(R.string.kit_il_y_a_h, (minutes / 60).toInt())
            else -> quand(contexte, quand, maintenant, zone)
        }
    }

    private fun ecrire(contexte: Context, jour: LocalDate, champs: String): String {
        val langue = langue(contexte)
        return DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(langue, champs), langue).format(jour)
    }

    /**
     * La langue des textes affichés. Sur un téléphone en espagnol, les textes de l'app sont en anglais : les dates
     * aussi, plutôt qu'un mélange. Le pays choisi (« en-GB ») est gardé quand la langue est la bonne.
     */
    private fun langue(contexte: Context): Locale {
        val desTextes = contexte.getString(R.string.kit_code_langue)
        val choisies = contexte.resources.configuration.locales
        for (i in 0 until choisies.size()) if (choisies[i].language == desTextes) return choisies[i]
        return Locale.forLanguageTag(desTextes)
    }
}
