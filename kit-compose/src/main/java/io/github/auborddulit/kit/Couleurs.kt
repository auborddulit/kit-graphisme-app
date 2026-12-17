package io.github.auborddulit.kit

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Seul fichier du kit Compose qui contient des codes couleur.
// Mêmes valeurs que kit-base (res/values*/kit_couleurs.xml) : changer les deux ensemble.

/** Les 4 teintes d'un accent : l'accent, son fond doux, le texte sur ce fond doux, le texte sur l'accent. */
@Immutable
data class Teintes(val accent: Color, val doux: Color, val texteDoux: Color, val surAccent: Color)

/** Teintes fixes d'un accent. Système n'a pas de teintes fixes : il reçoit celles de Sarcelle. */
fun teintesFixes(accent: Accent, sombre: Boolean): Teintes {
    fun t(a: Long, d: Long, td: Long, s: Long) = Teintes(Color(a), Color(d), Color(td), Color(s))
    return when (accent) {
        Accent.SYSTEME, Accent.SARCELLE ->
            if (sombre) t(0xFF4FD1C1, 0xFF123230, 0xFF7EE3D6, 0xFF06201D) else t(0xFF0F6E66, 0xFFE2F0EE, 0xFF0B5750, 0xFFFFFFFF)
        Accent.BLEU ->
            if (sombre) t(0xFF8AB4F8, 0xFF1A2A44, 0xFFAFCBFA, 0xFF0A1F44) else t(0xFF1D5FC2, 0xFFE3ECFA, 0xFF164A98, 0xFFFFFFFF)
        Accent.PRUNE ->
            if (sombre) t(0xFFD0BCFF, 0xFF2B2340, 0xFFE0D2FF, 0xFF21005D) else t(0xFF6750A4, 0xFFEDE7F6, 0xFF4F378B, 0xFFFFFFFF)
        Accent.CUIVRE ->
            if (sombre) t(0xFFF0A060, 0xFF3A2614, 0xFFFFC896, 0xFF3A1A00) else t(0xFFA3520F, 0xFFFBEBDC, 0xFF7A3A08, 0xFFFFFFFF)
        Accent.OCRE ->
            if (sombre) t(0xFFE8B02E, 0xFF3A2C08, 0xFFF5CF6E, 0xFF2B1D00) else t(0xFF8A6400, 0xFFF8EDD2, 0xFF5C4300, 0xFFFFFFFF)
        Accent.VERT ->
            if (sombre) t(0xFF8FD694, 0xFF1B3020, 0xFFB0E5B3, 0xFF0A2E0F) else t(0xFF2E7D32, 0xFFE4F2E5, 0xFF22602A, 0xFFFFFFFF)
    }
}

/** Toutes les couleurs d'un écran. Les écrans les lisent par `Kit.couleurs`, jamais par un code couleur. */
@Immutable
data class KitCouleurs(
    /** Fond des écrans. */
    val fond: Color,
    /** Cartes, champs, boutons ronds. */
    val carte: Color,
    val texte: Color,
    /** Textes d'aide, valeurs, titres de section. */
    val texteSecondaire: Color,
    /** Chevrons, contours discrets. */
    val texteAttenue: Color,
    val separateur: Color,
    val accent: Color,
    /** Fond doux de l'accent : pastilles, onglet actif, encadrés. */
    val accentDoux: Color,
    /** Texte posé sur [accentDoux]. */
    val texteAccentDoux: Color,
    /** Texte posé sur [accent]. */
    val surAccent: Color,
    /** Erreur, retard, suppression : ne change jamais avec l'accent. */
    val erreur: Color,
    val sombre: Boolean,
)

internal fun kitCouleurs(t: Teintes, sombre: Boolean): KitCouleurs = if (sombre) {
    KitCouleurs(
        fond = Color(0xFF000000), carte = Color(0xFF161616), texte = Color(0xFFECEFEE),
        texteSecondaire = Color(0xFFA3ADB0), texteAttenue = Color(0xFF6F7A7E), separateur = Color(0xFF2A3134),
        accent = t.accent, accentDoux = t.doux, texteAccentDoux = t.texteDoux, surAccent = t.surAccent,
        erreur = Color(0xFFF2B8B5), sombre = true,
    )
} else {
    KitCouleurs(
        fond = Color(0xFFFFFFFF), carte = Color(0xFFF3F3F3), texte = Color(0xFF14181A),
        texteSecondaire = Color(0xFF566064), texteAttenue = Color(0xFF798286), separateur = Color(0xFFDFE3E1),
        accent = t.accent, accentDoux = t.doux, texteAccentDoux = t.texteDoux, surAccent = t.surAccent,
        erreur = Color(0xFFB3261E), sombre = false,
    )
}
