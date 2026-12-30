package io.github.auborddulit.essai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import io.github.auborddulit.kit.Accent
import io.github.auborddulit.kit.BoutonFlottant
import io.github.auborddulit.kit.Carte
import io.github.auborddulit.kit.EnTeteAccueil
import io.github.auborddulit.kit.Kit
import io.github.auborddulit.kit.KitIcones
import io.github.auborddulit.kit.KitTheme
import io.github.auborddulit.kit.LigneInterrupteur
import io.github.auborddulit.kit.LigneReglage
import io.github.auborddulit.kit.ModeTheme
import io.github.auborddulit.kit.Pastille
import io.github.auborddulit.kit.SectionApparence

/** Écran d'essai : utilise chaque composant du kit, pour vérifier qu'il compile avec ces outils. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var mode by remember { mutableStateOf(ModeTheme.SYSTEME) }
            var accent by remember { mutableStateOf(Accent.SYSTEME) }
            var interrupteur by remember { mutableStateOf(true) }
            KitTheme(mode = mode, accent = accent) {
                Scaffold(floatingActionButton = { BoutonFlottant("Essai", onClick = {}) }) { marges ->
                    Column(Modifier.padding(marges).padding(horizontal = 16.dp)) {
                        EnTeteAccueil(rememberVectorPainter(KitIcones.Palette), "Essai ", "Kit", onReglages = {})
                        Carte {
                            Pastille("aujourd'hui")
                            LigneInterrupteur("Interrupteur", interrupteur, { interrupteur = it })
                            LigneReglage("Ligne", valeur = "Valeur", onClick = {})
                        }
                        Carte(accent = Accent.PRUNE) {
                            Text("Note d'essai", color = Kit.couleurs.texte)
                            Text("Lecture", color = Kit.teintes(Accent.PRUNE).texteDoux)
                        }
                        Carte { Pastille("Jardin", accent = Accent.VERT) }
                        SectionApparence(mode, { mode = it }, accent, { accent = it })
                    }
                }
            }
        }
    }
}
