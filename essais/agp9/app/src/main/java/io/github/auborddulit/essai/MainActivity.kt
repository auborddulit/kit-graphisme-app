package io.github.auborddulit.essai

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import io.github.auborddulit.kit.Accent
import io.github.auborddulit.kit.ActionPanneau
import io.github.auborddulit.kit.Aide
import io.github.auborddulit.kit.Bibliotheque
import io.github.auborddulit.kit.BoiteConfirmation
import io.github.auborddulit.kit.BoiteDeconnexion
import io.github.auborddulit.kit.BoutonFlottant
import io.github.auborddulit.kit.BoutonTexte
import io.github.auborddulit.kit.CadreEcran
import io.github.auborddulit.kit.Carte
import io.github.auborddulit.kit.CarteReconnexion
import io.github.auborddulit.kit.ChampDeSaisie
import io.github.auborddulit.kit.Credit
import io.github.auborddulit.kit.EcranAPropos
import io.github.auborddulit.kit.EcranConnexion
import io.github.auborddulit.kit.EcranQuoiDeNeuf
import io.github.auborddulit.kit.EcranVide
import io.github.auborddulit.kit.EnTeteAccueil
import io.github.auborddulit.kit.Encadre
import io.github.auborddulit.kit.EnvoiInternet
import io.github.auborddulit.kit.ErreurConnexion
import io.github.auborddulit.kit.EtatConnexion
import io.github.auborddulit.kit.FicheAPropos
import io.github.auborddulit.kit.Filtre
import io.github.auborddulit.kit.Kit
import io.github.auborddulit.kit.KitIcones
import io.github.auborddulit.kit.KitTheme
import io.github.auborddulit.kit.LangueAppli
import io.github.auborddulit.kit.LigneInterrupteur
import io.github.auborddulit.kit.LigneReglage
import io.github.auborddulit.kit.ModeTheme
import io.github.auborddulit.kit.PanneauActions
import io.github.auborddulit.kit.PanneauChoix
import io.github.auborddulit.kit.Pastille
import io.github.auborddulit.kit.RangeeFiltres
import io.github.auborddulit.kit.SectionApparence
import io.github.auborddulit.kit.SectionCompte
import io.github.auborddulit.kit.SectionLangue
import io.github.auborddulit.kit.code.Dates
import io.github.auborddulit.kit.montrer
import io.github.auborddulit.kit.rememberDemandeNotifications
import io.github.auborddulit.kit.nextcloud.Adresse
import io.github.auborddulit.kit.nextcloud.Coffre
import io.github.auborddulit.kit.nextcloud.EchecConnexion
import io.github.auborddulit.kit.nextcloud.EcranConnexionNextcloud
import io.github.auborddulit.kit.nextcloud.HttpJava
import io.github.auborddulit.kit.nextcloud.PiloteConnexion
import kotlinx.coroutines.launch

/** Écran d'essai : utilise chaque composant du kit, pour vérifier qu'il compile avec ces outils. */
class MainActivity : ComponentActivity() {
    override fun attachBaseContext(base: Context) = super.attachBaseContext(LangueAppli.habiller(base))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var mode by remember { mutableStateOf(ModeTheme.SYSTEME) }
            var accent by remember { mutableStateOf(Accent.SYSTEME) }
            var interrupteur by remember { mutableStateOf(true) }
            var adresse by remember { mutableStateOf("") }
            var filtre by remember { mutableStateOf("toutes") }
            val bandeau = remember { SnackbarHostState() }
            var boite by remember { mutableStateOf(false) }
            val portee = rememberCoroutineScope()
            val pilote = remember {
                PiloteConnexion(
                    Coffre(applicationContext), HttpJava("Essai du kit (Android)"), portee,
                    verifier = { flux, ident ->
                        if (!flux.capacites(ident).has("notes")) throw EchecConnexion(ErreurConnexion.APP_ABSENTE)
                    },
                )
            }
            val comptes by pilote.comptes.collectAsState()
            KitTheme(mode = mode, accent = accent) {
                CadreEcran(
                    bandeau = bandeau,
                    boutonFlottant = { BoutonFlottant("Essai", onClick = { portee.launch { bandeau.montrer("Essai supprimé", action = "Annuler") } }) },
                ) { marges ->
                    Column(Modifier.padding(marges).padding(horizontal = 16.dp)) {
                        EnTeteAccueil(rememberVectorPainter(KitIcones.Palette), "Essai ", "Kit", onReglages = {})
                        Carte {
                            Pastille("aujourd'hui")
                            LigneInterrupteur("Interrupteur", interrupteur, { interrupteur = it })
                            LigneReglage("Ligne", valeur = "Valeur", onClick = {})
                        }
                        Carte(accent = Accent.GENTIANE) {
                            Text("Note d'essai", color = Kit.couleurs.texte)
                            Text("Lecture", color = Kit.teintes(Accent.GENTIANE).texteDoux)
                        }
                        Carte { Pastille("Jardin", accent = Accent.SAPIN) }
                        CarteReconnexion(onReconnecter = {}, sousTitre = "Tes notes restent modifiables")
                        SectionCompte("cloud.exemple.org", "camille", onDeconnecter = { boite = true })
                        ChampDeSaisie(adresse, { adresse = it }, titre = "Essai", exemple = "Exemple")
                        BoutonTexte("Essai", onClick = {})
                        EcranConnexion(
                            icone = rememberVectorPainter(KitIcones.Palette), debutNom = "Essai ", finNom = "Kit",
                            phrase = "Essai range tes essais sur ton serveur Nextcloud.", appServeur = "Notes",
                            etat = if (adresse == "attente") EtatConnexion.Attente("cloud.exemple.org")
                            else EtatConnexion.Saisie(ErreurConnexion.INTROUVABLE.takeIf { adresse == "erreur" }),
                            adresse = adresse, onAdresse = { adresse = it },
                            onConnecter = {}, onRouvrir = {}, onAnnuler = {}, signature = "Pour essayer.",
                        )
                        // La connexion à un Nextcloud, pour de vrai (kit-nextcloud).
                        val compte = comptes.firstOrNull()
                        if (compte == null) {
                            EcranConnexionNextcloud(
                                pilote, rememberVectorPainter(KitIcones.Palette), "Essai ", "Kit",
                                phrase = "Essai range tes essais sur ton serveur Nextcloud.", appServeur = "Notes",
                            )
                        } else {
                            SectionCompte(Adresse.nomAffiche(compte.serveur), compte.utilisateur, onDeconnecter = { pilote.deconnecter(compte) })
                        }
                        if (boite) {
                            BoiteDeconnexion("Tes essais seront effacés de ce téléphone.", { boite = false }, { boite = false }, enAttente = 3)
                        }
                        if (adresse == "confirmer") {
                            BoiteConfirmation("Supprimer cet essai ?", "Il sera effacé du téléphone.", "Supprimer", {}, {}, efface = true)
                        }
                        RangeeFiltres(
                            listOf(Filtre("toutes", "Toutes"), Filtre("jardin", "Jardin", Accent.SAPIN, "Modifier") { adresse = "panneau" }), filtre, { filtre = it },
                        )
                        EcranVide(rememberVectorPainter(KitIcones.Crayon), "Aucun essai", texte = "Tes essais s'afficheront ici.", action = "Ajouter")
                        if (adresse == "panneau") {
                            PanneauActions("Essai", listOf(ActionPanneau("Supprimer", KitIcones.Supprimer, efface = true) {}, ActionPanneau("Modifier", KitIcones.Crayon) {}), { adresse = "" })
                        }
                        if (adresse == "choix") PanneauChoix("Filtre", listOf("toutes" to "Toutes", "jardin" to "Jardin"), filtre, { filtre = it }, { adresse = "" })
                        if (adresse == "nouveautes") EcranQuoiDeNeuf(onRetour = { adresse = "" })
                        if (adresse == "apropos") {
                            EcranAPropos(
                                rememberVectorPainter(KitIcones.Palette), "Essai ", "Kit", "Pour essayer.",
                                FicheAPropos(
                                    version = "0.1.1", licence = "MIT", codeSource = "https://github.com/auborddulit/kit-graphisme-app",
                                    envois = listOf(EnvoiInternet("Ton serveur Nextcloud", "Pour ranger tes essais.")),
                                    bibliotheques = listOf(Bibliotheque("jsoup", "MIT")),
                                    credits = listOf(Credit("Nextcloud Notes", "L'app d'origine")),
                                    encadre = Encadre("Une app d'essai", "Elle ne sert à rien d'autre."),
                                ),
                                onRetour = { adresse = "" }, onQuoiDeNeuf = { adresse = "nouveautes" },
                            )
                        }
                        BoutonTexte("Me prévenir", rememberDemandeNotifications { interrupteur = it })
                        Aide(Dates.ilYA(applicationContext, System.currentTimeMillis()))
                        SectionLangue()
                        SectionApparence(mode, { mode = it }, accent, { accent = it })
                    }
                }
            }
        }
    }
}
