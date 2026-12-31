package io.github.auborddulit.kit

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.Canvas
import android.provider.Settings
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Les écrans communs, essayés comme sur un téléphone : on appuie, on attend, et on regarde ce qui s'affiche. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "fr-w412dp-h915dp-xhdpi")
class EcransTest {

    @get:Rule(order = 0)
    val activite = object : TestWatcher() {
        override fun starting(description: Description?) {
            val app = ApplicationProvider.getApplicationContext<Application>()
            shadowOf(app.packageManager).addActivityIfNotPresent(ComponentName(app.packageName, ComponentActivity::class.java.name))
        }
    }

    @get:Rule(order = 1)
    val regle = createComposeRule()

    private lateinit var vue: View

    private fun afficher(sombre: Boolean = false, contenu: @Composable () -> Unit) {
        regle.setContent {
            vue = LocalView.current
            KitTheme(if (sombre) ModeTheme.SOMBRE else ModeTheme.CLAIR, Accent.TORRENT) { contenu() }
        }
        regle.waitForIdle()
    }

    private fun present(texte: String) = regle.onAllNodes(androidx.compose.ui.test.hasText(texte)).fetchSemanticsNodes().isNotEmpty()

    // ----- Bandeau

    private val bandeau = SnackbarHostState()
    private lateinit var portee: CoroutineScope

    private fun ecranAvecBandeau() {
        // L'horloge est tenue à la main, pour mesurer la durée du bandeau.
        regle.mainClock.autoAdvance = false
        regle.setContent {
            portee = rememberCoroutineScope()
            KitTheme(ModeTheme.CLAIR, Accent.TORRENT) { CadreEcran(bandeau = bandeau, boutonFlottant = { BoutonFlottant("Écrire", {}) }) {} }
        }
        regle.mainClock.advanceTimeBy(500)
    }

    @Test fun `une information reste 4 secondes`() {
        ecranAvecBandeau()
        regle.runOnUiThread { portee.launch { bandeau.montrer("Note enregistrée") } }
        regle.mainClock.advanceTimeBy(3_500)
        assertTrue(present("Note enregistrée"))
        regle.mainClock.advanceTimeBy(1_500)
        assertTrue(!present("Note enregistrée"))
    }

    @Test fun `avec Annuler, 8 secondes, et le bouton remonte au-dessus`() {
        ecranAvecBandeau()
        val avant = regle.onNodeWithContentDescription("Écrire").getUnclippedBoundsInRoot()
        regle.runOnUiThread { portee.launch { bandeau.montrer("Note supprimée", action = "Annuler") } }
        regle.mainClock.advanceTimeBy(7_000)
        val message = regle.onNodeWithText("Note supprimée").getUnclippedBoundsInRoot()
        val bouton = regle.onNodeWithContentDescription("Écrire").getUnclippedBoundsInRoot()
        assertTrue("le bouton remonte", bouton.bottom < avant.bottom)
        assertTrue("le bouton est au-dessus du bandeau", bouton.bottom < message.top)
        regle.mainClock.advanceTimeBy(2_500)
        assertTrue(!present("Note supprimée"))
        assertEquals(avant.bottom.value, regle.onNodeWithContentDescription("Écrire").getUnclippedBoundsInRoot().bottom.value, 1f)
    }

    @Test fun `Annuler rend vrai, un nouveau message remplace l'ancien`() {
        ecranAvecBandeau()
        val resultats = ArrayList<Pair<String, Boolean>>()
        regle.runOnUiThread { portee.launch { resultats += "un" to bandeau.montrer("Un", action = "Annuler") } }
        regle.mainClock.advanceTimeBy(1_000)
        regle.runOnUiThread { portee.launch { resultats += "deux" to bandeau.montrer("Deux", action = "Annuler") } }
        regle.mainClock.advanceTimeBy(1_000)
        assertTrue(!present("Un") && present("Deux"))
        regle.onNodeWithText("Annuler").performClick()
        regle.mainClock.advanceTimeBy(1_000)
        assertEquals(listOf("un" to false, "deux" to true), resultats)
    }

    @Test fun `le bandeau se chasse du doigt`() {
        ecranAvecBandeau()
        regle.runOnUiThread { portee.launch { bandeau.montrer("Note supprimée", action = "Annuler") } }
        regle.mainClock.advanceTimeBy(1_000)
        regle.onNodeWithText("Note supprimée").performTouchInput { swipeRight() }
        regle.mainClock.advanceTimeBy(1_000)
        assertTrue(!present("Note supprimée"))
    }

    // ----- Filtres

    @Test fun `la pastille choisie prend la couleur de sa categorie`() {
        var choisi by mutableStateOf("toutes")
        var appuiLong = ""
        afficher {
            RangeeFiltres(
                listOf(Filtre("toutes", "Toutes"), Filtre("jardin", "Jardin", Accent.SAPIN, "Modifier") { appuiLong = "jardin" }), choisi, { choisi = it },
            )
        }
        regle.onNodeWithText("Toutes").assertIsSelected()
        assertEquals(teintesFixes(Accent.TORRENT, sombre = false).accent, fondDe("Toutes"))
        regle.onNodeWithText("Jardin").assertIsNotSelected().performClick()
        regle.onNodeWithText("Jardin").assertIsSelected()
        assertEquals(teintesFixes(Accent.SAPIN, sombre = false).accent, fondDe("Jardin"))
        regle.onNodeWithText("Jardin").performTouchInput { longClick() }
        assertEquals("jardin", appuiLong)
    }

    /** La couleur de la pastille, juste au-dessus du texte. */
    private fun fondDe(nom: String): Color {
        regle.waitForIdle()
        val place = regle.onNodeWithText(nom).fetchSemanticsNode().boundsInRoot
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        regle.runOnUiThread { vue.draw(Canvas(image)) }
        return Color(image.getPixel(place.center.x.toInt(), place.center.y.toInt() - 34))
    }

    // ----- Panneau

    @Test fun `une action referme le panneau puis se fait`() {
        val fait = ArrayList<String>()
        afficher {
            var ouvert by remember { mutableStateOf(true) }
            if (ouvert) {
                PanneauActions(
                    "Liste de courses", listOf(ActionPanneau("Supprimer", KitIcones.Supprimer, efface = true) { fait += "supprimer" }, ActionPanneau("Modifier") {}),
                    onFermer = { fait += "fermer"; ouvert = false },
                )
            }
        }
        val modifier = regle.onNodeWithText("Modifier").getUnclippedBoundsInRoot()
        assertTrue("Supprimer vient en dernier", modifier.top < regle.onNodeWithText("Supprimer").getUnclippedBoundsInRoot().top)
        regle.onNodeWithText("Supprimer").performClick()
        regle.waitForIdle()
        assertEquals(listOf("fermer", "supprimer"), fait)
        assertTrue(!present("Liste de courses"))
    }

    @Test fun `le panneau de choix montre la ligne choisie`() {
        var choisi = "b"
        afficher { PanneauChoix("Tri", listOf("a" to "Par date", "b" to "Par nom"), "b", { choisi = it }, {}) }
        regle.onNodeWithText("Par nom").assertIsSelected()
        regle.onNodeWithText("Par date").assertIsNotSelected().performClick()
        regle.waitForIdle()
        assertEquals("a", choisi)
    }

    // ----- À propos, Quoi de neuf, langue, écran vide

    private fun fiche(envois: List<EnvoiInternet>) = FicheAPropos(
        version = "0.1.14", licence = "GPL-3.0", codeSource = "https://github.com/auborddulit/essai", envois = envois,
        bibliotheques = listOf(Bibliotheque("jsoup", "MIT")), credits = listOf(Credit("Nextcloud Notes", "L'app d'origine")),
        encadre = Encadre("Une appli non officielle", "Elle n'est faite ni par ta mairie ni par l'État."),
    )

    @Test fun `A propos dit tout, et les bibliotheques se deplient sur place`() {
        var nouveautes = 0
        afficher {
            EcranAPropos(
                rememberVectorPainter(KitIcones.Crayon), "Indiana ", "Notes", "Sa place est dans un carnet !",
                fiche(listOf(EnvoiInternet("Ton serveur Nextcloud", "Pour ranger tes notes."))), {}, onQuoiDeNeuf = { nouveautes++ },
            )
        }
        regle.onNodeWithText("0.1.14").assertIsDisplayed()
        regle.onNodeWithText("Quoi de neuf").performClick()
        assertEquals(1, nouveautes)
        regle.onNodeWithText("Une appli non officielle").assertIsDisplayed()
        assertTrue(present("Ton serveur Nextcloud") && present("Rien d'autre ne sort de ton téléphone."))
        assertTrue(!present("jsoup"))
        regle.onNodeWithText("Bibliothèques").performScrollTo().performClick()
        regle.waitForIdle()
        regle.onNodeWithText("jsoup").performScrollTo().assertIsDisplayed()
        regle.onNodeWithText("Kit graphisme").performScrollTo().assertIsDisplayed()
        regle.onNodeWithText("Nextcloud Notes").performScrollTo().assertIsDisplayed()
    }

    @Test fun `A propos d'une app sans Internet`() {
        afficher { EcranAPropos(rememberVectorPainter(KitIcones.Crayon), "Data ", "Vador", "Essai.", fiche(emptyList()), {}) }
        assertTrue(regle.onAllNodes(androidx.compose.ui.test.hasText("l'appli n'a pas accès à Internet", substring = true)).fetchSemanticsNodes().isNotEmpty())
        assertTrue(!present("Rien d'autre ne sort de ton téléphone.") && !present("Quoi de neuf"))
    }

    @Test fun `A propos montre la confidentialite et Signaler un probleme seulement si l'app les donne`() {
        val source = "https://github.com/auborddulit/essai"
        var fiche by mutableStateOf(FicheAPropos("0.1.1", "MIT", source, emptyList()))
        afficher { EcranAPropos(rememberVectorPainter(KitIcones.Crayon), "Data ", "Vador", "Essai.", fiche, {}) }
        assertTrue(!present("Politique de confidentialité") && !present("Signaler un problème"))
        fiche = FicheAPropos("0.1.1", "MIT", source, emptyList(), confidentialite = "$source/blob/HEAD/PRIVACY.md", signaler = "$source/issues")
        regle.waitForIdle()
        assertTrue(present("Politique de confidentialité") && present("Signaler un problème"))
    }

    @Test fun `Quoi de neuf, avec et sans journal`() {
        var versions by mutableStateOf(listOf(VersionDuJournal("0.1 · décembre 2026", listOf("Première version."))))
        afficher { EcranQuoiDeNeuf(versions, {}) }
        regle.onNodeWithText("0.1 · décembre 2026").assertIsDisplayed()
        regle.onNodeWithText("Première version.").assertIsDisplayed()
        versions = emptyList()
        regle.waitForIdle()
        regle.onNodeWithText("Le journal des versions est vide.").assertIsDisplayed()
    }

    @Test fun `la langue choisie est gardee`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertEquals(Langue.SYSTEME, LangueAppli.actuelle(app))
        afficher { Column(Modifier.padding()) { SectionLangue() } }
        regle.onNodeWithText("Système").assertIsSelected()
        // Déjà la langue du téléphone : l'écran ne change pas, mais le choix se coche.
        regle.onNodeWithText("Français").performClick()
        regle.waitForIdle()
        regle.onNodeWithText("Français").assertIsSelected()
        assertEquals(Langue.FRANCAIS, LangueAppli.actuelle(app))
        regle.onNodeWithText("English").performClick()
        regle.waitForIdle()
        assertEquals(Langue.ANGLAIS, LangueAppli.actuelle(app))
    }

    @Test @Config(sdk = [31]) fun `la langue choisie est gardee avant Android 13`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertEquals("Réglages", LangueAppli.habiller(app).getString(io.github.auborddulit.kit.base.R.string.kit_reglages))
        LangueAppli.garder(app, Langue.ANGLAIS)
        assertEquals(Langue.ANGLAIS, LangueAppli.actuelle(app))
        assertEquals("Settings", LangueAppli.habiller(app).getString(io.github.auborddulit.kit.base.R.string.kit_reglages))
    }

    // ----- Autorisation des notifications

    @Test fun `des notifications deja autorisees repondent tout de suite`() {
        shadowOf(ApplicationProvider.getApplicationContext<Application>()).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val reponses = ArrayList<Boolean>()
        afficher { BoutonTexte("Me prévenir", rememberDemandeNotifications { reponses += it }) }
        regle.onNodeWithText("Me prévenir").performClick()
        regle.waitForIdle()
        assertEquals(listOf(true), reponses)
    }

    @Test @Config(sdk = [31]) fun `coupees dans le telephone, la page des reglages s'ouvre`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(app.getSystemService(NotificationManager::class.java)).setNotificationsEnabled(false)
        val reponses = ArrayList<Boolean>()
        afficher { BoutonTexte("Me prévenir", rememberDemandeNotifications { reponses += it }) }
        regle.onNodeWithText("Me prévenir").performClick()
        regle.waitForIdle()
        assertEquals(listOf(false), reponses)
        assertEquals(Settings.ACTION_APP_NOTIFICATION_SETTINGS, shadowOf(app).nextStartedActivity.action)
    }

    @Test fun `ecran vide avec une action`() {
        var ajoute = 0
        afficher(sombre = true) { EcranVide(rememberVectorPainter(KitIcones.Crayon), "Aucune note", texte = "Elles s'afficheront ici.", action = "Écrire", onAction = { ajoute++ }) }
        regle.onNodeWithText("Aucune note").assertIsDisplayed()
        regle.onNodeWithText("Écrire").performClick()
        assertEquals(1, ajoute)
    }
}
