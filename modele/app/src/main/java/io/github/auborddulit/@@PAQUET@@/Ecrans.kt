package io.github.auborddulit.@@PAQUET@@

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.auborddulit.kit.Carte
import io.github.auborddulit.kit.EcranAPropos
import io.github.auborddulit.kit.EcranQuoiDeNeuf
import io.github.auborddulit.kit.EcranVide
import io.github.auborddulit.kit.EnTeteAccueil
import io.github.auborddulit.kit.EnTeteSecondaire
import io.github.auborddulit.kit.FicheAPropos
import io.github.auborddulit.kit.Kit
import io.github.auborddulit.kit.LigneReglage
import io.github.auborddulit.kit.PiedDeVersion
import io.github.auborddulit.kit.SectionApparence
import io.github.auborddulit.kit.SectionLangue
import io.github.auborddulit.kit.TitreSection
import io.github.auborddulit.kit.base.R as KitR

/** Ce que dit « À propos ». [FicheAPropos.envois] : toutes les connexions à Internet, sans exception ; un essai le vérifie. */
val FICHE = FicheAPropos(
    version = BuildConfig.VERSION_NAME,
    licence = "GPL-3.0",
    codeSource = "https://github.com/auborddulit/@@DEPOT@@",
    envois = emptyList(),
)

/** Les écrans, et celui sur lequel ramène le retour. */
enum class Ecran(val avant: Ecran?) { ACCUEIL(null), REGLAGES(ACCUEIL), A_PROPOS(REGLAGES), QUOI_DE_NEUF(A_PROPOS) }

@Composable
fun Appli(reglages: Reglages) {
    var ecran by rememberSaveable { mutableStateOf(Ecran.ACCUEIL) }
    val retour = { ecran = ecran.avant ?: Ecran.ACCUEIL }
    BackHandler(enabled = ecran.avant != null, onBack = retour)
    Box(Modifier.fillMaxSize().background(Kit.couleurs.fond).windowInsetsPadding(WindowInsets.safeDrawing)) {
        when (ecran) {
            Ecran.ACCUEIL -> EcranAccueil(onReglages = { ecran = Ecran.REGLAGES })
            Ecran.REGLAGES -> EcranReglages(reglages, onAPropos = { ecran = Ecran.A_PROPOS }, onRetour = retour)
            Ecran.A_PROPOS -> EcranAPropos(
                painterResource(R.drawable.ic_trait), stringResource(R.string.nom_debut), stringResource(R.string.nom_fin),
                stringResource(R.string.signature), FICHE, onRetour = retour, onQuoiDeNeuf = { ecran = Ecran.QUOI_DE_NEUF },
            )
            Ecran.QUOI_DE_NEUF -> EcranQuoiDeNeuf(onRetour = retour)
        }
    }
}

/** L'accueil. Pour un bouton flottant ou un bandeau : `CadreEcran` du kit. */
@Composable
fun EcranAccueil(onReglages: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        EnTeteAccueil(painterResource(R.drawable.ic_trait), stringResource(R.string.nom_debut), stringResource(R.string.nom_fin), onReglages)
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            EcranVide(painterResource(R.drawable.ic_trait), stringResource(R.string.vide_titre), texte = stringResource(R.string.vide_texte))
        }
    }
}

/** Les réglages, dans l'ordre du guide (§ 7). Ceux de l'app se placent avant « Apparence ». */
@Composable
fun EcranReglages(reglages: Reglages, onAPropos: () -> Unit, onRetour: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        EnTeteSecondaire(stringResource(KitR.string.kit_reglages), onRetour)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            SectionApparence(reglages.theme, reglages::choisirTheme, reglages.accent, reglages::choisirAccent)
            SectionLangue()
            TitreSection(stringResource(KitR.string.kit_section_l_appli))
            Carte(interieur = PaddingValues(0.dp), espacement = 0.dp) {
                LigneReglage(stringResource(KitR.string.kit_a_propos), onClick = onAPropos)
            }
            PiedDeVersion(stringResource(R.string.pied, stringResource(R.string.app_name), FICHE.version, FICHE.licence))
        }
    }
}
