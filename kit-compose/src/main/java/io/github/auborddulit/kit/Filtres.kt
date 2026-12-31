package io.github.auborddulit.kit

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Un filtre d'une [RangeeFiltres]. [accent] : la couleur de sa catégorie, s'il en a une.
 * [onAppuiLong] : par exemple pour modifier la catégorie ; [libelleAppuiLong] le dit au lecteur d'écran.
 */
class Filtre<T>(
    val valeur: T,
    val nom: String,
    val accent: Accent? = null,
    val libelleAppuiLong: String? = null,
    val onAppuiLong: (() -> Unit)? = null,
)

/**
 * Une rangée de filtres en pastilles, qui défile de côté : « Toutes », « Favoris », puis les catégories.
 * Un seul filtre actif à la fois. La pastille choisie prend la couleur de sa catégorie, ou l'accent de l'app
 * si elle n'en a pas ; les autres sont grises, avec un point de la couleur de leur catégorie (guide, § 5).
 *
 * La rangée va d'un bord à l'autre de l'écran : [marge] est l'espace avant la première pastille.
 */
@Composable
fun <T> RangeeFiltres(
    filtres: List<Filtre<T>>,
    choisi: T,
    onChoix: (T) -> Unit,
    modifier: Modifier = Modifier,
    marge: Dp = 16.dp,
) {
    Row(
        modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = marge).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        filtres.forEach { f ->
            PastilleFiltre(
                f.nom, f.valeur == choisi, { onChoix(f.valeur) }, accent = f.accent,
                libelleAppuiLong = f.libelleAppuiLong, onAppuiLong = f.onAppuiLong,
            )
        }
    }
}

/** Une pastille de filtre seule : 40 dp de haut, dans une zone à toucher de 48 dp. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PastilleFiltre(
    nom: String,
    choisie: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Accent? = null,
    libelleAppuiLong: String? = null,
    onAppuiLong: (() -> Unit)? = null,
) {
    val c = Kit.couleurs
    // « Système » n'est pas une couleur de catégorie (guide, § 5) : pas de point.
    val categorie = accent?.takeIf { it != Accent.SYSTEME }
    val teintes = Kit.teintes(categorie ?: Accent.SYSTEME)
    val source = remember { MutableInteractionSource() }
    Box(
        modifier.heightIn(min = 48.dp)
            .combinedClickable(
                interactionSource = source, indication = null, role = Role.RadioButton,
                onLongClickLabel = libelleAppuiLong, onLongClick = onAppuiLong, onClick = onClick,
            )
            .semantics { selected = choisie },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.heightIn(min = 40.dp).clip(RoundedCornerShape(50))
                .background(if (choisie) teintes.accent else c.carte)
                .indication(source, LocalIndication.current)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (categorie != null && !choisie) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(teintes.accent))
                Spacer(Modifier.width(8.dp))
            }
            Text(nom, style = MaterialTheme.typography.labelLarge, color = if (choisie) teintes.surAccent else c.texte, maxLines = 1)
        }
    }
}
