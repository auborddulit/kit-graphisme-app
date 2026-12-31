package io.github.auborddulit.kit

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

// Le bandeau du bas (guide, § 6) : ce qui vient de se passer, avec « Annuler » quand ça se défait.

/** Durée d'un bandeau qui donne une simple information. */
const val DUREE_BANDEAU_MS = 4_000L

/** Durée d'un bandeau qui propose une action, ou qui dit que quelque chose n'a pas marché. */
const val DUREE_BANDEAU_LONG_MS = 8_000L

/** Le message d'un bandeau. C'est [BandeauHote] qui compte la durée, et non Material (d'où « Indefinite »). */
internal class MessageBandeau(override val message: String, override val actionLabel: String?, val dureeMs: Long) : SnackbarVisuals {
    override val withDismissAction = false
    override val duration = SnackbarDuration.Indefinite
}

/**
 * Montre un bandeau en bas de l'écran. Il remplace celui qui était affiché, et part tout seul après
 * 4 secondes, ou 8 s'il a une [action] ou s'il est [long] (une erreur, par exemple).
 * Rend vrai si l'utilisateur a touché l'action :
 *
 *     portee.launch {
 *         depot.supprimer(note)
 *         if (bandeau.montrer(noteSupprimee, action = annuler)) depot.remettre(note)
 *     }
 */
suspend fun SnackbarHostState.montrer(message: String, action: String? = null, long: Boolean = action != null): Boolean {
    currentSnackbarData?.dismiss()
    val duree = if (long) DUREE_BANDEAU_LONG_MS else DUREE_BANDEAU_MS
    return showSnackbar(MessageBandeau(message, action, duree)) == SnackbarResult.ActionPerformed
}

/**
 * Un écran avec, tout en bas, un bouton flottant et la place du bandeau. Quand un bandeau arrive, le bouton
 * remonte au-dessus de lui : il n'est jamais caché. [barreDuBas] : les onglets de l'app, s'il y en a.
 * Le contenu reçoit les marges à respecter (barres du téléphone, onglets).
 */
@Composable
fun CadreEcran(
    modifier: Modifier = Modifier,
    bandeau: SnackbarHostState = remember { SnackbarHostState() },
    boutonFlottant: (@Composable () -> Unit)? = null,
    barreDuBas: @Composable () -> Unit = {},
    contenu: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        containerColor = Kit.couleurs.fond, contentColor = Kit.couleurs.texte,
        bottomBar = barreDuBas,
        // Material pose son bandeau au-dessus du bouton. Ici, les deux sont dans la même colonne, bouton en haut.
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                if (boutonFlottant != null) Box(Modifier.padding(end = 16.dp)) { boutonFlottant() }
                BandeauHote(bandeau, Modifier.animateContentSize(), ecartAuDessus = if (boutonFlottant != null) 16.dp else 0.dp)
            }
        },
        content = contenu,
    )
}

/**
 * La place du bandeau, sur toute la largeur. [CadreEcran] la pose déjà ; à utiliser seule pour un écran
 * construit autrement, en bas de l'écran et au-dessus des barres du téléphone.
 */
@Composable
fun BandeauHote(etat: SnackbarHostState, modifier: Modifier = Modifier, ecartAuDessus: Dp = 0.dp) {
    val accessibilite = LocalAccessibilityManager.current
    val courant = etat.currentSnackbarData
    LaunchedEffect(courant) {
        if (courant == null) return@LaunchedEffect
        val message = courant.visuals as? MessageBandeau ?: return@LaunchedEffect
        // Le téléphone peut demander plus longtemps, par exemple avec un lecteur d'écran.
        delay(
            accessibilite?.calculateRecommendedTimeoutMillis(
                message.dureeMs, containsIcons = false, containsText = true, containsControls = message.actionLabel != null,
            ) ?: message.dureeMs,
        )
        courant.dismiss()
    }
    // SnackbarHost annonce le message au lecteur d'écran, qui peut aussi le fermer.
    SnackbarHost(etat, modifier.fillMaxWidth()) { donnees ->
        BandeauVue(donnees, Modifier.padding(start = 16.dp, end = 16.dp, top = ecartAuDessus))
    }
}

/** Le bandeau lui-même, aux couleurs inversées. Il se chasse en le faisant glisser sur le côté. */
@Composable
private fun BandeauVue(donnees: SnackbarData, modifier: Modifier = Modifier) {
    val c = Kit.couleurs
    var decalage by remember { mutableFloatStateOf(0f) }
    val seuil = with(LocalDensity.current) { 96.dp.toPx() }
    val action = donnees.visuals.actionLabel
    Row(
        modifier.fillMaxWidth()
            .offset { IntOffset(decalage.roundToInt(), 0) }
            .draggable(
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { decalage += it },
                onDragStopped = {
                    if (abs(decalage) > seuil) donnees.dismiss() else animate(decalage, 0f) { valeur, _ -> decalage = valeur }
                },
            )
            .background(c.fondInverse, RoundedCornerShape(14.dp))
            .heightIn(min = 56.dp)
            .padding(start = 16.dp, end = if (action != null) 4.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            donnees.visuals.message, style = MaterialTheme.typography.bodyMedium, color = c.texteInverse,
            modifier = Modifier.weight(1f).padding(vertical = 14.dp),
        )
        if (action != null) BoutonTexte(action, onClick = { donnees.performAction() }, couleur = c.accentInverse)
    }
}
