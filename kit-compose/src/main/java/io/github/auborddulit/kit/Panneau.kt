package io.github.auborddulit.kit

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

// Le panneau qui monte du bas (guide, § 6) : les actions d'un élément, ou un choix dans une liste.

/** Une action d'un [PanneauActions]. [efface] : l'action supprime quelque chose, elle s'écrit en rouge et vient en dernier. */
class ActionPanneau(val nom: String, val icone: ImageVector? = null, val efface: Boolean = false, val onClick: () -> Unit)

/** Les actions dans l'ordre donné, celles qui effacent à la fin (guide, § 6). */
internal fun List<ActionPanneau>.enOrdre(): List<ActionPanneau> = sortedBy { it.efface }

/**
 * Le panneau, avec un contenu libre. Le contenu reçoit `refermer`, qui descend le panneau puis fait
 * l'action donnée : `Ligne(onClick = { refermer { supprimer() } })`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Panneau(
    titre: String,
    onFermer: () -> Unit,
    modifier: Modifier = Modifier,
    sousTitre: String? = null,
    contenu: @Composable ColumnScope.(refermer: (ensuite: () -> Unit) -> Unit) -> Unit,
) {
    val c = Kit.couleurs
    val etat = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val portee = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onFermer, modifier = modifier, sheetState = etat,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        // En sombre, le gris des cartes : le panneau se détache de l'écran noir.
        containerColor = if (c.sombre) c.carte else c.fond, contentColor = c.texte,
        dragHandle = { BottomSheetDefaults.DragHandle(color = c.texteAttenue) },
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 8.dp).padding(bottom = 16.dp)) {
            Text(
                titre, style = MaterialTheme.typography.titleLarge, color = c.texte, maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 16.dp).semantics { heading() },
            )
            if (sousTitre != null) Aide(sousTitre, Modifier.padding(horizontal = 16.dp).padding(top = 2.dp))
            Column(Modifier.padding(top = 8.dp)) {
                contenu { ensuite ->
                    portee.launch { etat.hide() }.invokeOnCompletion {
                        // Si le panneau a été rouvert du doigt entre-temps, on ne fait rien.
                        if (it == null) { onFermer(); ensuite() }
                    }
                }
            }
        }
    }
}

/** Les actions possibles sur un élément, ouvertes par un appui long ou un bouton. [titre] : le nom de l'élément. */
@Composable
fun PanneauActions(titre: String, actions: List<ActionPanneau>, onFermer: () -> Unit, modifier: Modifier = Modifier, sousTitre: String? = null) {
    val c = Kit.couleurs
    Panneau(titre, onFermer, modifier, sousTitre) { refermer ->
        actions.enOrdre().forEachIndexed { i, action ->
            if (i > 0) Separateur()
            Row(
                Modifier.fillMaxWidth().heightIn(min = 60.dp)
                    .clickable(role = Role.Button, onClick = { refermer(action.onClick) })
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (action.icone != null) {
                    Icon(action.icone, contentDescription = null, tint = if (action.efface) c.erreur else c.texteSecondaire, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(16.dp))
                }
                Text(action.nom, style = MaterialTheme.typography.bodyLarge, color = if (action.efface) c.erreur else c.texte)
            }
        }
    }
}

/** Un choix parmi 4 ou plus (guide, § 7) : la ligne choisie a une coche. Le choix s'applique tout de suite. */
@Composable
fun <T> PanneauChoix(
    titre: String,
    options: List<Pair<T, String>>,
    choisi: T,
    onChoix: (T) -> Unit,
    onFermer: () -> Unit,
    modifier: Modifier = Modifier,
    sousTitre: String? = null,
) {
    Panneau(titre, onFermer, modifier, sousTitre) { refermer ->
        Column(Modifier.selectableGroup()) {
            options.forEachIndexed { i, (valeur, nom) ->
                if (i > 0) Separateur()
                val oui = valeur == choisi
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp)
                        .selectable(selected = oui, role = Role.RadioButton, onClick = { refermer { onChoix(valeur) } })
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(nom, style = MaterialTheme.typography.bodyLarge, color = Kit.couleurs.texte, modifier = Modifier.weight(1f))
                    if (oui) Icon(KitIcones.Fait, contentDescription = null, tint = Kit.couleurs.accent, modifier = Modifier.padding(start = 12.dp).size(22.dp))
                }
            }
        }
    }
}
