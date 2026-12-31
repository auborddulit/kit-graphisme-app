package io.github.auborddulit.kit

import androidx.annotation.StringRes
import io.github.auborddulit.kit.base.R

/**
 * Thème choisi dans les réglages : Système (suit le téléphone), Clair ou Sombre.
 * [cle] est la valeur à enregistrer dans les préférences de l'app : elle ne change jamais.
 */
enum class ModeTheme(val cle: String, @StringRes val nom: Int) {
    SYSTEME("systeme", R.string.kit_theme_systeme),
    CLAIR("clair", R.string.kit_theme_clair),
    SOMBRE("sombre", R.string.kit_theme_sombre);

    companion object {
        /** Valeur enregistrée → choix. Une valeur inconnue ou absente donne Système. */
        fun depuisCle(cle: String?): ModeTheme = entries.firstOrNull { it.cle == cle } ?: SYSTEME
    }
}

/**
 * Couleur d'accent choisie dans les réglages. Système = la couleur du téléphone (Material You),
 * ou Torrent sur Android 10 et 11, qui n'en donnent pas.
 * [cle] est la valeur à enregistrer dans les préférences de l'app : elle ne change jamais.
 */
enum class Accent(val cle: String, @StringRes val nom: Int) {
    SYSTEME("systeme", R.string.kit_accent_systeme),
    GRENAT("grenat", R.string.kit_accent_grenat),
    ABRICOT("abricot", R.string.kit_accent_abricot),
    GENET("genet", R.string.kit_accent_genet),
    SAPIN("sapin", R.string.kit_accent_sapin),
    TORRENT("torrent", R.string.kit_accent_torrent),
    GENTIANE("gentiane", R.string.kit_accent_gentiane);

    companion object {
        /**
         * Valeur enregistrée → choix. Un accent de l'ancienne palette donne celui qui le remplace :
         * les réglages et les catégories déjà enregistrés gardent chacun leur couleur.
         * Une valeur inconnue ou absente donne Système, sans plantage.
         */
        fun depuisCle(cle: String?): Accent = entries.firstOrNull { it.cle == cle } ?: anciennes[cle] ?: SYSTEME

        /** Clés de la palette d'avant Conflent → accent qui les remplace. À garder : des téléphones les ont enregistrées. */
        private val anciennes = mapOf(
            "sarcelle" to TORRENT,
            "bleu" to GENTIANE,
            "prune" to GRENAT,
            "cuivre" to ABRICOT,
            "ocre" to GENET,
            "vert" to SAPIN,
        )

        // Anciens noms, gardés pour que les apps qui les citent encore compilent. À retirer quand toutes auront changé.
        @Deprecated("Remplacé par TORRENT", ReplaceWith("Accent.TORRENT"))
        val SARCELLE: Accent get() = TORRENT
        @Deprecated("Remplacé par GENTIANE", ReplaceWith("Accent.GENTIANE"))
        val BLEU: Accent get() = GENTIANE
        @Deprecated("Remplacé par GRENAT", ReplaceWith("Accent.GRENAT"))
        val PRUNE: Accent get() = GRENAT
        @Deprecated("Remplacé par ABRICOT", ReplaceWith("Accent.ABRICOT"))
        val CUIVRE: Accent get() = ABRICOT
        @Deprecated("Remplacé par GENET", ReplaceWith("Accent.GENET"))
        val OCRE: Accent get() = GENET
        @Deprecated("Remplacé par SAPIN", ReplaceWith("Accent.SAPIN"))
        val VERT: Accent get() = SAPIN
    }
}
