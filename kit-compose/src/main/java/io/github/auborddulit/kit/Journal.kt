package io.github.auborddulit.kit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import io.github.auborddulit.kit.base.R

/** Une version du journal : son titre (« 0.1 · décembre 2026 ») et ses changements, dans une seule langue. */
data class VersionDuJournal(val titre: String, val changements: List<String>)

/**
 * Lecture de `CHANGELOG.md`, le journal des versions à la racine du dépôt, copié dans l'APK à la fabrication.
 * Forme du fichier (guide, § 13) :
 *
 *     ## 0.1 — décembre 2026        (ou « 0.1 — 2026-12-31 »)
 *     ### Français
 *     - Une phrase courte.
 *     ### English
 *     - A short sentence.
 *
 * Tout le reste est ignoré. Un fichier mal formé donne une liste plus courte ou vide, jamais une erreur.
 */
object Journal {
    /** Nom de la copie dans les fichiers embarqués de l'APK. */
    const val FICHIER = "CHANGELOG.md"

    private val MOIS_FRANCAIS = listOf(
        "janvier", "février", "mars", "avril", "mai", "juin", "juillet", "août", "septembre", "octobre", "novembre", "décembre",
    )
    private val MOIS_ANGLAIS = listOf(
        "January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December",
    )
    private val TIRET = Regex("""\s+[—–-]\s+""")
    private val JOUR = Regex("""\b(\d{4})-(\d{2})-(\d{2})\b""")
    private val MOIS = Regex("""(\p{L}+)(?=\s+\d{4}\b)""")
    private val LIEN = Regex("""\[([^\]]*)]\([^)]*\)""")
    private val CROCHETS = Regex("""\[([^\]]*)]""")

    /**
     * Les versions de [markdown], dans l'ordre du fichier, avec la liste « Français » si [francais], « English »
     * sinon. Une version écrite dans une seule langue est donnée dans celle-là. Une version sans partie par
     * langue (« ### Ajouté », « ### Corrigé »…) donne toutes ses lignes.
     */
    fun lire(markdown: String, francais: Boolean): List<VersionDuJournal> {
        class Partie(val titre: String) {
            val fr = ArrayList<String>()
            val en = ArrayList<String>()
            val sansLangue = ArrayList<String>()
        }
        val parties = ArrayList<Partie>()
        var liste: ArrayList<String>? = null
        // Vrai juste après une ligne de liste : la suivante, en retrait, en est peut-être la suite.
        var ouverte = false
        for (brute in markdown.lines()) {
            val ligne = brute.trim()
            when {
                ligne.startsWith("### ") -> {
                    val partie = parties.lastOrNull()
                    liste = when (ligne.removePrefix("### ").trim().lowercase()) {
                        "français", "francais" -> partie?.fr
                        "english" -> partie?.en
                        else -> partie?.sansLangue
                    }
                    ouverte = false
                }
                ligne.startsWith("## ") -> {
                    parties += Partie(ligne.removePrefix("## ").trim())
                    liste = null
                    ouverte = false
                }
                ligne.startsWith("# ") -> { liste = null; ouverte = false }
                ligne.startsWith("- ") || ligne.startsWith("* ") -> {
                    val texte = nettoyer(ligne.drop(2))
                    ouverte = liste != null && texte.isNotEmpty()
                    if (ouverte) liste?.add(texte)
                }
                ligne.isEmpty() -> ouverte = false
                ouverte && brute.startsWith(" ") -> liste?.let { it[it.lastIndex] = it.last() + " " + nettoyer(ligne) }
                else -> ouverte = false
            }
        }
        return parties.mapNotNull { p ->
            val voulues = if (francais) listOf(p.fr, p.en, p.sansLangue) else listOf(p.en, p.fr, p.sansLangue)
            voulues.firstOrNull { it.isNotEmpty() }?.let { VersionDuJournal(titre(p.titre, francais), it.toList()) }
        }
    }

    /**
     * Le titre d'une version dans la langue affichée : « 0.1 — 2026-12-31 » devient « 0.1 · 31 décembre 2026 »
     * ou « 0.1 · 31 December 2026 ». « À venir · Unreleased » donne la moitié qui convient.
     */
    fun titre(brut: String, francais: Boolean): String {
        val simple = TIRET.replace(CROCHETS.replace(brut, "$1"), " · ")
        val moities = simple.split(" · ")
        if (moities.size == 2 && simple.none { it.isDigit() }) return if (francais) moities[0] else moities[1]
        val date = JOUR.replace(simple) { m ->
            val (annee, mois, jour) = m.destructured
            val nom = (if (francais) MOIS_FRANCAIS else MOIS_ANGLAIS).getOrNull(mois.toInt() - 1) ?: return@replace m.value
            "${if (francais && jour == "01") "1er" else jour.toInt().toString()} $nom $annee"
        }
        if (francais) return date
        return MOIS.replace(date) { m -> MOIS_ANGLAIS.getOrNull(MOIS_FRANCAIS.indexOf(m.value.lowercase())) ?: m.value }
    }

    private fun nettoyer(texte: String): String = LIEN.replace(texte, "$1").replace("**", "").replace("`", "").trim()
}

/**
 * L'écran « Quoi de neuf » : une carte par version, dans la langue de l'app. Il lit le `CHANGELOG.md` que la
 * fabrication copie dans l'APK (BRANCHER-LE-KIT.md, § 11), sans Internet.
 */
@Composable
fun EcranQuoiDeNeuf(onRetour: () -> Unit, modifier: Modifier = Modifier) {
    val contexte = LocalContext.current
    val francais = stringResource(R.string.kit_code_langue) == "fr"
    val versions = remember(francais) {
        runCatching { contexte.assets.open(Journal.FICHIER).bufferedReader().use { it.readText() } }
            .map { Journal.lire(it, francais) }.getOrDefault(emptyList())
    }
    EcranQuoiDeNeuf(versions, onRetour, modifier)
}

/** Le même écran, avec des versions déjà lues. */
@Composable
fun EcranQuoiDeNeuf(versions: List<VersionDuJournal>, onRetour: () -> Unit, modifier: Modifier = Modifier) {
    val c = Kit.couleurs
    Column(modifier.fillMaxSize()) {
        EnTeteSecondaire(stringResource(R.string.kit_quoi_de_neuf), onRetour)
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
            if (versions.isEmpty()) item { Aide(stringResource(R.string.kit_quoi_de_neuf_vide), Modifier.padding(start = 10.dp, top = 20.dp)) }
            items(versions) { version ->
                TitreSection(version.titre)
                Carte(espacement = 10.dp) {
                    version.changements.forEach { ligne ->
                        Row {
                            Text(
                                "•", style = MaterialTheme.typography.bodyMedium, color = c.texteSecondaire,
                                modifier = Modifier.padding(end = 10.dp).clearAndSetSemantics {},
                            )
                            Text(ligne, style = MaterialTheme.typography.bodyMedium, color = c.texte)
                        }
                    }
                }
            }
        }
    }
}
