package io.github.auborddulit.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.auborddulit.kit.base.R

/**
 * La section « Apparence » des réglages, identique dans toutes les apps : le thème, puis la couleur d'accent.
 * L'app enregistre les choix (avec `ModeTheme.cle` et `Accent.cle`) et les applique tout de suite,
 * sans bouton « Enregistrer ».
 */
@Composable
fun SectionApparence(
    mode: ModeTheme,
    onMode: (ModeTheme) -> Unit,
    accent: Accent,
    onAccent: (Accent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        TitreSection(stringResource(R.string.kit_section_apparence))
        Carte {
            Text(stringResource(R.string.kit_theme), style = MaterialTheme.typography.titleMedium, color = Kit.couleurs.texte)
            Selecteur(ModeTheme.entries.map { it to stringResource(it.nom) }, mode, onMode)
            Aide(stringResource(R.string.kit_theme_aide))
            Text(
                stringResource(R.string.kit_accent), style = MaterialTheme.typography.titleMedium, color = Kit.couleurs.texte,
                modifier = Modifier.padding(top = 8.dp),
            )
            ChoixAccent(accent, onAccent)
            Aide(
                when {
                    accent != Accent.SYSTEME -> stringResource(accent.nom)
                    couleurSystemeDisponible -> stringResource(R.string.kit_accent_aide_systeme)
                    else -> stringResource(R.string.kit_accent_aide_sans_systeme)
                },
            )
        }
    }
}

/**
 * Les pastilles de couleur : Système (icône de palette) puis les 6 accents.
 * Comme dans la maquette 02-reglages : serrées à gauche, une tous les 46 dp, la première alignée sur le texte.
 * Chaque pastille se touche sur 48 dp de haut, et se resserre un peu sur les petits écrans.
 */
@Composable
fun ChoixAccent(accent: Accent, onAccent: (Accent) -> Unit, modifier: Modifier = Modifier) {
    val c = Kit.couleurs
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val pas = minOf(46.dp, maxWidth / Accent.entries.size)
        Row(Modifier.offset(x = (-5).dp).selectableGroup()) {
            Accent.entries.forEach { a ->
                val oui = a == accent
                val nom = stringResource(a.nom)
                Box(
                    Modifier.size(width = pas, height = 48.dp).clip(CircleShape)
                        .selectable(selected = oui, role = Role.RadioButton, onClick = { onAccent(a) })
                        .semantics { contentDescription = nom },
                    contentAlignment = Alignment.Center,
                ) {
                    if (oui) Box(Modifier.size(pas * 0.92f).border(2.dp, c.texte, CircleShape))
                    if (a == Accent.SYSTEME) {
                        Box(
                            Modifier.size(pas * 0.70f).border(1.5.dp, c.texteAttenue, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(KitIcones.Palette, contentDescription = null, tint = c.texteSecondaire, modifier = Modifier.fillMaxSize(0.62f))
                        }
                    } else {
                        Box(Modifier.size(pas * 0.70f).clip(CircleShape).background(teintesFixes(a, c.sombre).accent))
                    }
                }
            }
        }
    }
}

/** Utile pour un aperçu ou une pastille hors du thème : la couleur d'un accent fixe. */
fun couleurAccent(accent: Accent, sombre: Boolean): Color = teintesFixes(accent, sombre).accent
