package io.github.auborddulit.kit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.auborddulit.kit.base.R

// ----- En-têtes

/**
 * En-tête de l'écran d'accueil : l'icône au trait et le nom de l'app à gauche, la ⚙ des réglages à droite.
 * Le nom s'écrit en Outfit : [debutNom] fin et gris, [finNom] gras et couleur d'accent
 * (« The French » + « Tchou »). [actions] : un ou deux boutons à icône, placés avant la ⚙.
 */
@Composable
fun EnTeteAccueil(
    icone: Painter,
    debutNom: String,
    finNom: String,
    onReglages: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val c = Kit.couleurs
    Row(
        modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Icon(icone, contentDescription = null, tint = c.texte, modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontFamily = Outfit, fontWeight = FontWeight.Light, color = c.texteSecondaire)) { append(debutNom) }
                    withStyle(SpanStyle(fontFamily = Outfit, fontWeight = FontWeight.Bold, color = c.accent)) { append(finNom) }
                },
                fontSize = 25.sp, letterSpacing = (-0.2).sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { contentDescription = debutNom + finNom; heading() },
            )
        }
        actions()
        BoutonRond(KitIcones.Reglages, stringResource(R.string.kit_reglages), onReglages)
    }
}

/** En-tête d'un écran secondaire, sur une seule ligne : flèche de retour, titre, puis [actions] (boutons à icône, menu ⋮). */
@Composable
fun EnTeteSecondaire(
    titre: String,
    onRetour: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val c = Kit.couleurs
    Row(
        modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 4.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onRetour) {
            Icon(KitIcones.Retour, contentDescription = stringResource(R.string.kit_retour), tint = c.texte)
        }
        Text(
            titre, style = MaterialTheme.typography.titleLarge, color = c.texte,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 4.dp).semantics { heading() },
        )
        actions()
    }
}

/** Bouton rond à icône sur fond de carte (la ⚙ de l'accueil). Zone à toucher de 48 dp. */
@Composable
fun BoutonRond(icone: ImageVector, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Kit.couleurs
    IconButton(onClick = onClick, modifier = modifier.size(48.dp)) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(c.carte), contentAlignment = Alignment.Center) {
            Icon(icone, contentDescription = description, tint = c.texte)
        }
    }
}

// ----- Sections et cartes

/** Petit titre gris au-dessus d'une carte (« Apparence », « L'appli »…). */
@Composable
fun TitreSection(texte: String, modifier: Modifier = Modifier) {
    Text(
        texte, style = MaterialTheme.typography.labelMedium, color = Kit.couleurs.texteSecondaire,
        modifier = modifier.padding(start = 10.dp, top = 20.dp, bottom = 8.dp).semantics { heading() },
    )
}

/**
 * Carte grise aux coins arrondis, sans bordure. Pour une liste de lignes (réglages, À propos),
 * passer `interieur = PaddingValues(0.dp)` et `espacement = 0.dp`, avec un [Separateur] entre les lignes.
 *
 * Avec un [accent], la carte prend le fond doux de cet accent, pour montrer une catégorie choisie par
 * l'utilisateur (guide, § 5). Le texte et le texte secondaire du kit y restent lisibles.
 */
@Composable
fun Carte(
    modifier: Modifier = Modifier,
    interieur: PaddingValues = PaddingValues(16.dp),
    espacement: Dp = 12.dp,
    accent: Accent? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val fond = if (accent == null) Kit.couleurs.carte else Kit.teintes(accent).doux
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(fond).padding(interieur),
        verticalArrangement = Arrangement.spacedBy(espacement),
        content = content,
    )
}

/** Trait fin entre deux lignes d'une carte. */
@Composable
fun Separateur(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier.padding(horizontal = 16.dp), thickness = 1.dp, color = Kit.couleurs.separateur)
}

/** Phrase d'explication grise sous un réglage qui n'est pas évident. */
@Composable
fun Aide(texte: String, modifier: Modifier = Modifier) {
    Text(texte, style = MaterialTheme.typography.bodySmall, color = Kit.couleurs.texteSecondaire, modifier = modifier)
}

/** Ligne tout en bas des réglages : « Nom de l'app 1.2.3 · licence ». */
@Composable
fun PiedDeVersion(texte: String, modifier: Modifier = Modifier) {
    Text(
        texte, style = MaterialTheme.typography.labelSmall, color = Kit.couleurs.texteSecondaire,
        textAlign = TextAlign.Center, modifier = modifier.fillMaxWidth().padding(top = 16.dp, bottom = 24.dp),
    )
}

// ----- Boutons

/** Bouton principal pleine largeur (fin d'un parcours : « Ajouter le widget »). Un seul par écran. */
@Composable
fun BoutonPrincipal(
    texte: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icone: ImageVector? = null,
    actif: Boolean = true,
) {
    val c = Kit.couleurs
    Button(
        onClick = onClick, enabled = actif,
        modifier = modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.surAccent),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        if (icone != null) { Icon(icone, null, Modifier.size(20.dp)); Spacer(Modifier.width(10.dp)) }
        Text(texte, style = MaterialTheme.typography.labelLarge, fontSize = 16.sp)
    }
}

/** Bouton secondaire : même forme que le principal, avec un contour fin et sans remplissage. */
@Composable
fun BoutonSecondaire(texte: String, onClick: () -> Unit, modifier: Modifier = Modifier, icone: ImageVector? = null) {
    val c = Kit.couleurs
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, c.separateur),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = c.texte),
    ) {
        if (icone != null) { Icon(icone, null, Modifier.size(20.dp)); Spacer(Modifier.width(10.dp)) }
        Text(texte, style = MaterialTheme.typography.labelLarge)
    }
}

/** Bouton sans fond ni contour, pour une action discrète (« Annuler »). Zone à toucher de 48 dp. */
@Composable
fun BoutonTexte(texte: String, onClick: () -> Unit, modifier: Modifier = Modifier, couleur: Color = Kit.couleurs.accent) {
    TextButton(
        onClick = onClick, modifier = modifier.heightIn(min = 48.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = couleur),
    ) {
        Text(texte, style = MaterialTheme.typography.labelLarge)
    }
}

/** L'action principale d'un écran avec liste : bouton flottant en bas à droite, une icône et un verbe (« + Importer »). */
@Composable
fun BoutonFlottant(texte: String, onClick: () -> Unit, modifier: Modifier = Modifier, icone: ImageVector = KitIcones.Ajouter) {
    val c = Kit.couleurs
    ExtendedFloatingActionButton(
        onClick = onClick, modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        containerColor = c.accent, contentColor = c.surAccent,
        // Material cache le texte de ce bouton au lecteur d'écran : c'est l'icône qui le porte.
        icon = { Icon(icone, contentDescription = texte) },
        text = { Text(texte, style = MaterialTheme.typography.labelLarge) },
    )
}

// ----- Petits éléments

/**
 * Pastille en forme de gélule (« aujourd'hui », « Plat »). Elle suit l'accent de l'app ; avec un [accent],
 * elle prend les teintes de cet accent, pour montrer une catégorie choisie par l'utilisateur.
 * À poser sur le fond de l'écran ou sur une carte grise, pas sur une carte teintée du même accent.
 */
@Composable
fun Pastille(texte: String, modifier: Modifier = Modifier, accent: Accent? = null) {
    val t = Kit.teintes(accent ?: Accent.SYSTEME)
    Text(
        texte, style = MaterialTheme.typography.labelMedium, color = t.texteDoux,
        modifier = modifier.clip(RoundedCornerShape(50)).background(t.doux).padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

/** Sélecteur à cases, pour 2 ou 3 choix (Système · Clair · Sombre). */
@Composable
fun <T> Selecteur(
    options: List<Pair<T, String>>,
    choisi: T,
    onChoix: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Kit.couleurs
    val cadre = RoundedCornerShape(12.dp)
    // Tailles de la maquette 02-reglages : un cadre de 40 dp, des cases de 32 dp, un texte de 14 sp.
    // Le cadre n'est pas rogné (pas de clip), pour que la zone à toucher puisse en dépasser.
    Row(
        modifier.fillMaxWidth().background(c.fond, cadre).border(1.dp, c.separateur, cadre).padding(4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (valeur, libelle) ->
            val oui = valeur == choisi
            val source = remember { MutableInteractionSource() }
            // La zone à toucher fait 48 dp de haut (guide, § 11) : elle dépasse de 8 dp au-dessus et en
            // dessous de la case, sans prendre de place dans l'écran.
            Box(
                Modifier.weight(1f)
                    .layout { mesurable, contraintes ->
                        val depasse = 8.dp.roundToPx()
                        val place = mesurable.measure(contraintes)
                        layout(place.width, place.height - 2 * depasse) { place.place(0, -depasse) }
                    }
                    .height(48.dp)
                    .selectable(
                        selected = oui, interactionSource = source, indication = null,
                        role = Role.RadioButton, onClick = { onChoix(valeur) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.fillMaxWidth().height(32.dp).clip(RoundedCornerShape(9.dp))
                        .background(if (oui) c.accent else Color.Transparent)
                        .indication(source, LocalIndication.current),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        libelle, color = if (oui) c.surAccent else c.texteSecondaire,
                        style = MaterialTheme.typography.labelLarge, fontSize = 14.sp,
                        fontWeight = if (oui) FontWeight.Medium else FontWeight.Normal,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
            }
        }
    }
}

// ----- Saisie et confirmation

/**
 * Champ de saisie d'une ligne, sur fond de carte : un [titre] gris au-dessus, un [exemple] grisé tant que
 * le champ est vide, et une [erreur] en rouge dessous (le champ prend alors un contour rouge).
 * [clavier] et [actionsClavier] règlent le clavier (adresse, chiffres, touche « Aller »…).
 */
@Composable
fun ChampDeSaisie(
    valeur: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    titre: String? = null,
    exemple: String? = null,
    erreur: String? = null,
    actif: Boolean = true,
    clavier: KeyboardOptions = KeyboardOptions.Default,
    actionsClavier: KeyboardActions = KeyboardActions.Default,
) {
    val c = Kit.couleurs
    val forme = RoundedCornerShape(16.dp)
    Column(modifier.fillMaxWidth()) {
        if (titre != null) {
            Text(
                titre, style = MaterialTheme.typography.labelMedium, color = c.texteSecondaire,
                modifier = Modifier.padding(start = 10.dp, bottom = 8.dp),
            )
        }
        BasicTextField(
            value = valeur, onValueChange = onChange, enabled = actif, singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = if (actif) c.texte else c.texteSecondaire),
            cursorBrush = SolidColor(c.accent),
            keyboardOptions = clavier, keyboardActions = actionsClavier,
            modifier = Modifier.fillMaxWidth().semantics {
                if (titre != null) contentDescription = titre
                if (erreur != null) error(erreur)
            },
            decorationBox = { champ ->
                Box(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(forme).background(c.carte)
                        .then(if (erreur != null) Modifier.border(1.5.dp, c.erreur, forme) else Modifier)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (valeur.isEmpty() && exemple != null) {
                        Text(exemple, style = MaterialTheme.typography.bodyLarge, color = c.texteAttenue, maxLines = 1)
                    }
                    champ()
                }
            },
        )
        if (erreur != null) {
            Text(
                erreur, style = MaterialTheme.typography.labelMedium, color = c.erreur,
                modifier = Modifier.padding(start = 10.dp, top = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

/**
 * Boîte de confirmation (guide, § 9) : une question ([titre]), puis la conséquence ([texte]).
 * Le bouton [confirmer] reprend le verbe (« Supprimer »), jamais « OK ». [alerte] : une phrase en rouge
 * pour ce qui serait perdu. [efface] : le bouton s'écrit en rouge quand l'action efface quelque chose.
 */
@Composable
fun BoiteConfirmation(
    titre: String,
    texte: String,
    confirmer: String,
    onConfirmer: () -> Unit,
    onAnnuler: () -> Unit,
    alerte: String? = null,
    efface: Boolean = false,
) {
    val c = Kit.couleurs
    AlertDialog(
        onDismissRequest = onAnnuler,
        confirmButton = { BoutonTexte(confirmer, onConfirmer, couleur = if (efface) c.erreur else c.accent) },
        dismissButton = { BoutonTexte(stringResource(R.string.kit_renoncer), onAnnuler) },
        title = { Text(titre, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(texte, style = MaterialTheme.typography.bodyMedium)
                if (alerte != null) {
                    Text(alerte, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = c.erreur)
                }
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = c.carte, titleContentColor = c.texte, textContentColor = c.texteSecondaire,
        tonalElevation = 0.dp,
    )
}

// ----- Lignes de réglage

/**
 * Ligne d'une carte de réglages ou d'À propos : un titre, une explication facultative,
 * une valeur à droite, et un chevron si la ligne ouvre quelque chose.
 */
@Composable
fun LigneReglage(
    titre: String,
    modifier: Modifier = Modifier,
    sousTitre: String? = null,
    valeur: String? = null,
    onClick: (() -> Unit)? = null,
    chevron: Boolean = onClick != null,
    couleurTitre: Color = Kit.couleurs.texte,
) {
    val c = Kit.couleurs
    Row(
        modifier.fillMaxWidth().heightIn(min = 56.dp)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(titre, style = MaterialTheme.typography.bodyLarge, color = couleurTitre)
            if (sousTitre != null) Text(sousTitre, style = MaterialTheme.typography.bodySmall, color = c.texteSecondaire)
        }
        if (valeur != null) {
            Text(valeur, style = MaterialTheme.typography.bodyMedium, color = c.texteSecondaire, modifier = Modifier.padding(start = 12.dp))
        }
        if (chevron) {
            Icon(KitIcones.Chevron, contentDescription = null, tint = c.texteAttenue, modifier = Modifier.padding(start = 4.dp).size(22.dp))
        }
    }
}

/** Ligne avec un interrupteur, pour un réglage oui ou non. Toute la ligne se touche. */
@Composable
fun LigneInterrupteur(
    titre: String,
    coche: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    sousTitre: String? = null,
) {
    val c = Kit.couleurs
    Row(
        modifier.fillMaxWidth().heightIn(min = 56.dp)
            .toggleable(value = coche, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(titre, style = MaterialTheme.typography.bodyLarge, color = c.texte)
            if (sousTitre != null) Text(sousTitre, style = MaterialTheme.typography.bodySmall, color = c.texteSecondaire)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = coche, onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedTrackColor = c.accent, checkedThumbColor = c.surAccent,
                uncheckedTrackColor = c.fond, uncheckedThumbColor = c.texteAttenue, uncheckedBorderColor = c.texteAttenue,
            ),
        )
    }
}
