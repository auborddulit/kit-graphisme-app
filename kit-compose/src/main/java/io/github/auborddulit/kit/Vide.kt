package io.github.auborddulit.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Ce qu'on voit quand il n'y a rien à montrer (guide, § 9) : l'icône au trait, ce qui manque ([titre]) et ce
 * qui s'affichera là, ou comment commencer ([texte]). [action] : un bouton, quand l'écran n'a pas déjà un
 * bouton flottant qui fait la même chose. À centrer dans la place qui reste.
 */
@Composable
fun EcranVide(
    icone: Painter,
    titre: String,
    modifier: Modifier = Modifier,
    texte: String? = null,
    action: String? = null,
    onAction: () -> Unit = {},
) {
    val c = Kit.couleurs
    Column(modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(96.dp).background(c.accentDoux, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icone, contentDescription = null, tint = c.texteAccentDoux, modifier = Modifier.size(44.dp))
        }
        Text(
            titre, style = MaterialTheme.typography.titleMedium, fontSize = 18.sp, fontWeight = FontWeight.Medium,
            color = c.texte, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 24.dp).semantics { heading() },
        )
        if (texte != null) {
            Text(
                texte, style = MaterialTheme.typography.bodyMedium, color = c.texteSecondaire,
                textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp),
            )
        }
        if (action != null) BoutonTexte(action, onAction, Modifier.padding(top = 12.dp))
    }
}
