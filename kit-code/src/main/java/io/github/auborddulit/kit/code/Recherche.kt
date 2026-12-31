package io.github.auborddulit.kit.code

import java.text.Normalizer
import java.util.Locale

/** Chercher sans se soucier des majuscules ni des accents : « creme » trouve « Crème », « oeuf » trouve « œuf ». */
object Recherche {
    private val SEPARATEURS = Regex("[\\s,;]+")

    /** Un texte sans majuscules ni accents, pour comparer. Ses longueurs peuvent changer : voir [passages] pour surligner. */
    fun simplifier(texte: String): String = plier(texte).first

    /** Les mots cherchés, simplifiés et sans doublon. Vide si rien n'est écrit. */
    fun mots(saisie: String): List<String> = simplifier(saisie).split(SEPARATEURS).filter { it.isNotEmpty() }.distinct()

    /** Vrai si chaque mot de [mots] se trouve dans l'un des [textes] (le titre, le lieu…), dans n'importe quel ordre. */
    fun correspond(mots: List<String>, vararg textes: String): Boolean {
        val simples = textes.map(::simplifier)
        return mots.isNotEmpty() && mots.all { mot -> simples.any { mot in it } }
    }

    /**
     * Où se trouvent les [mots] dans [texte], pour les surligner : des positions dans le texte d'origine, dans
     * l'ordre. Les passages qui se touchent sont réunis.
     */
    fun passages(texte: String, mots: List<String>): List<IntRange> {
        val (simple, origines) = plier(texte)
        val trouves = ArrayList<IntRange>()
        for (mot in mots) {
            if (mot.isEmpty()) continue
            var i = simple.indexOf(mot)
            while (i >= 0) {
                var fin = origines[i + mot.length - 1]
                // Un accent écrit à part (« e » suivi de « ´ ») suit sa lettre.
                while (fin + 1 < texte.length && estAccent(texte[fin + 1])) fin++
                trouves.add(origines[i]..fin)
                i = simple.indexOf(mot, i + mot.length)
            }
        }
        trouves.sortBy { it.first }
        val reunis = ArrayList<IntRange>()
        for (p in trouves) {
            val dernier = reunis.lastOrNull()
            if (dernier != null && p.first <= dernier.last + 1) reunis[reunis.lastIndex] = dernier.first..maxOf(dernier.last, p.last)
            else reunis.add(p)
        }
        return reunis
    }

    /** Le texte simplifié et, pour chacune de ses lettres, sa place dans le texte d'origine. */
    private fun plier(texte: String): Pair<String, IntArray> {
        val simple = StringBuilder(texte.length)
        val origines = IntArray(texte.length * LETTRES_AU_PLUS)
        texte.forEachIndexed { place, lettre ->
            val pliee = when {
                lettre.code < 128 -> { ajouter(simple, origines, lettre.lowercaseChar(), place); return@forEachIndexed }
                lettre == 'œ' || lettre == 'Œ' -> "oe"
                lettre == 'æ' || lettre == 'Æ' -> "ae"
                lettre == '’' -> "'"
                Character.isSurrogate(lettre) -> lettre.toString()
                else -> Normalizer.normalize(lettre.toString(), Normalizer.Form.NFD).filterNot(::estAccent).lowercase(Locale.ROOT)
            }
            for (l in pliee.take(LETTRES_AU_PLUS)) ajouter(simple, origines, l, place)
        }
        return simple.toString() to origines.copyOf(simple.length)
    }

    private fun ajouter(simple: StringBuilder, origines: IntArray, lettre: Char, place: Int) {
        origines[simple.length] = place
        simple.append(lettre)
    }

    private fun estAccent(lettre: Char): Boolean = Character.getType(lettre) == Character.NON_SPACING_MARK.toInt()

    /** Une lettre en donne trois au plus (une syllabe coréenne décomposée). */
    private const val LETTRES_AU_PLUS = 3
}
