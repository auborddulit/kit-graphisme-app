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
 * ou Sarcelle sur Android 10 et 11, qui n'en donnent pas.
 * [cle] est la valeur à enregistrer dans les préférences de l'app : elle ne change jamais.
 */
enum class Accent(val cle: String, @StringRes val nom: Int) {
    SYSTEME("systeme", R.string.kit_accent_systeme),
    SARCELLE("sarcelle", R.string.kit_accent_sarcelle),
    BLEU("bleu", R.string.kit_accent_bleu),
    PRUNE("prune", R.string.kit_accent_prune),
    CUIVRE("cuivre", R.string.kit_accent_cuivre),
    OCRE("ocre", R.string.kit_accent_ocre),
    VERT("vert", R.string.kit_accent_vert);

    companion object {
        /**
         * Valeur enregistrée → choix. Une valeur inconnue ou absente (par exemple un accent
         * qu'une ancienne version de l'app proposait) donne Système, sans plantage.
         */
        fun depuisCle(cle: String?): Accent = entries.firstOrNull { it.cle == cle } ?: SYSTEME
    }
}
