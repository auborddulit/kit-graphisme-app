package io.github.auborddulit.kit

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Seul fichier du kit Compose qui contient des codes couleur.
// Mêmes valeurs que kit-base (res/values*/kit_couleurs.xml) : changer les deux ensemble.

/** Les 4 teintes d'un accent : l'accent, son fond doux, le texte sur ce fond doux, le texte sur l'accent. */
@Immutable
data class Teintes(val accent: Color, val doux: Color, val texteDoux: Color, val surAccent: Color)

/** Teintes fixes d'un accent. Système n'a pas de teintes fixes : il reçoit celles de Torrent. */
fun teintesFixes(accent: Accent, sombre: Boolean): Teintes {
    fun t(a: Long, d: Long, td: Long, s: Long) = Teintes(Color(a), Color(d), Color(td), Color(s))
    return when (accent) {
        Accent.SYSTEME, Accent.TORRENT ->
            if (sombre) t(0xFF77D2F5, 0xFF11303B, 0xFFA9E5FE, 0xFF001924) else t(0xFF027493, 0xFFDDF1F9, 0xFF00566E, 0xFFFFFFFF)
        Accent.GRENAT ->
            if (sombre) t(0xFFF58CA6, 0xFF402028, 0xFFFBAFBF, 0xFF280B13) else t(0xFF9C144A, 0xFFFFE6EA, 0xFF8F2448, 0xFFFFFFFF)
        Accent.ABRICOT ->
            if (sombre) t(0xFFFFA571, 0xFF3F2313, 0xFFFFC6A7, 0xFF270E01) else t(0xFFB25200, 0xFFFEE8DB, 0xFF813900, 0xFFFFFFFF)
        Accent.GENET ->
            if (sombre) t(0xFFF8D14F, 0xFF342A09, 0xFFFFE79C, 0xFF1D1500) else t(0xFF806704, 0xFFF3EDDA, 0xFF604C01, 0xFFFFFFFF)
        Accent.SAPIN ->
            if (sombre) t(0xFF75D5A0, 0xFF123322, 0xFFA5E6BF, 0xFF001C0D) else t(0xFF09633D, 0xFFE2F1E8, 0xFF185A3A, 0xFFFFFFFF)
        Accent.GENTIANE ->
            if (sombre) t(0xFF9BA1FB, 0xFF262844, 0xFFB5BBFB, 0xFF12132C) else t(0xFF4A38C8, 0xFFE9EBFF, 0xFF463CB1, 0xFFFFFFFF)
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
    /** Fond du bandeau du bas : sombre en thème clair, clair en thème sombre. */
    val fondInverse: Color = texte,
    /** Texte posé sur [fondInverse]. */
    val texteInverse: Color = fond,
    /** L'accent de l'autre thème, pour l'action (« Annuler ») posée sur [fondInverse]. */
    val accentInverse: Color = fond,
)

/** [accentInverse] : le même accent, dans l'autre thème. */
internal fun kitCouleurs(t: Teintes, accentInverse: Color, sombre: Boolean): KitCouleurs = if (sombre) {
    KitCouleurs(
        fond = Color(0xFF000000), carte = Color(0xFF161616), texte = Color(0xFFECEFEE),
        texteSecondaire = Color(0xFFA3ADB0), texteAttenue = Color(0xFF6F7A7E), separateur = Color(0xFF2A3134),
        accent = t.accent, accentDoux = t.doux, texteAccentDoux = t.texteDoux, surAccent = t.surAccent,
        erreur = Color(0xFFF2B8B5),
        fondInverse = Color(0xFFF3F3F3), texteInverse = Color(0xFF14181A), accentInverse = accentInverse, sombre = true,
    )
} else {
    KitCouleurs(
        fond = Color(0xFFFFFFFF), carte = Color(0xFFF3F3F3), texte = Color(0xFF14181A),
        texteSecondaire = Color(0xFF566064), texteAttenue = Color(0xFF798286), separateur = Color(0xFFDFE3E1),
        accent = t.accent, accentDoux = t.doux, texteAccentDoux = t.texteDoux, surAccent = t.surAccent,
        erreur = Color(0xFFB3261E),
        fondInverse = Color(0xFF1E1E1E), texteInverse = Color(0xFFFFFFFF), accentInverse = accentInverse, sombre = false,
    )
}
