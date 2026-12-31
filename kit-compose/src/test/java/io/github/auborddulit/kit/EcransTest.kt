package io.github.auborddulit.kit

import android.app.Application
import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.Canvas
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
import androidx.compose.ui.unit.dp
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
                listOf(Filtre("toutes", "Toutes"), Filtre("jardin", "Jardin", Accent.SAPIN)), choisi, { choisi = it },
                libelleAppuiLong = "Modifier", onAppuiLong = { appuiLong = it },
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

    @Test fun `ecran vide avec une action`() {
        var ajoute = 0
        afficher(sombre = true) { EcranVide(rememberVectorPainter(KitIcones.Crayon), "Aucune note", texte = "Elles s'afficheront ici.", action = "Écrire", onAction = { ajoute++ }) }
        regle.onNodeWithText("Aucune note").assertIsDisplayed()
        regle.onNodeWithText("Écrire").performClick()
        assertEquals(1, ajoute)
    }

    private fun imprimer(nom: String, v: View) {
        val image = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        regle.runOnUiThread { v.draw(Canvas(image)) }
        val petite = Bitmap.createScaledBitmap(image, v.width * 6 / 10, v.height * 6 / 10, true)
        val o = java.io.ByteArrayOutputStream(); petite.compress(Bitmap.CompressFormat.PNG, 100, o)
        java.util.Base64.getEncoder().encodeToString(o.toByteArray()).chunked(4000).forEach { println("IMG $nom $it") }
    }
    private val toutes = listOf(Filtre("toutes", "Toutes"), Filtre("fav", "Favoris"), Filtre("t", "Travail", Accent.GENTIANE), Filtre("l", "Lecture", Accent.GRENAT), Filtre("j", "Jardin", Accent.SAPIN))
    private fun vueAPropos(sombre: Boolean) {
        afficher(sombre) { androidx.compose.material3.Surface { EcranAPropos(rememberVectorPainter(KitIcones.Crayon), "Indiana ", "Notes", "Sa place est dans un carnet !", fiche(listOf(EnvoiInternet("Ton serveur Nextcloud", "cloud.exemple.org · pour lire et ranger tes notes."))), {}, onQuoiDeNeuf = {}) } }
        imprimer("apropos-$sombre", vue)
        regle.onNodeWithText("Bibliothèques").performScrollTo().performClick(); regle.waitForIdle()
        regle.onNodeWithText("Nextcloud Notes").performScrollTo(); regle.waitForIdle()
        imprimer("biblio-$sombre", vue)
    }
    @Test fun vueA1() = vueAPropos(false)
    @Test fun vueA2() = vueAPropos(true)
    private fun vueNeuf(sombre: Boolean) {
        afficher(sombre) { androidx.compose.material3.Surface { EcranQuoiDeNeuf(listOf(VersionDuJournal("0.3 · janvier 2027", listOf("Les notes s'ouvrent plus vite.", "Un appui long sur une note ouvre ses actions.")), VersionDuJournal("0.2 · 31 décembre 2026", listOf("Nouvelle connexion à ton serveur, avec des messages plus précis."))), {}) } }
        imprimer("neuf-$sombre", vue)
    }
    @Test fun vueN1() = vueNeuf(false)
    @Test fun vueN2() = vueNeuf(true)
    private fun vueBandeau(sombre: Boolean) {
        regle.mainClock.autoAdvance = false
        regle.setContent {
            vue = LocalView.current; portee = rememberCoroutineScope()
            KitTheme(if (sombre) ModeTheme.SOMBRE else ModeTheme.CLAIR, Accent.TORRENT) {
                CadreEcran(bandeau = bandeau, boutonFlottant = { BoutonFlottant("Écrire", {}) }) { m ->
                    Column(Modifier.padding(m)) {
                        EnTeteAccueil(rememberVectorPainter(KitIcones.Crayon), "Indiana ", "Notes", {})
                        RangeeFiltres(toutes, "t", {})
                        EcranVide(rememberVectorPainter(KitIcones.Crayon), "Aucune note pour l'instant", texte = "Tes notes s'afficheront ici, sur ton téléphone et sur ton serveur.")
                        Column(Modifier.padding(androidx.compose.foundation.layout.PaddingValues(16.dp))) { SectionLangue(Langue.FRANCAIS, {}) }
                    }
                }
            }
        }
        regle.mainClock.advanceTimeBy(500)
        regle.runOnUiThread { portee.launch { bandeau.montrer("Note supprimée", action = "Annuler") } }
        regle.mainClock.advanceTimeBy(2000)
        imprimer("bandeau-$sombre", vue)
    }
    @Test fun vueB1() = vueBandeau(false)
    @Test fun vueB2() = vueBandeau(true)
    private fun vuePanneau(sombre: Boolean) {
        var v: View? = null
        afficher(sombre) {
            Panneau("Liste de courses", {}, sousTitre = "Maison · modifiée hier") { v = LocalView.current }
            PanneauActions("Liste de courses", listOf(ActionPanneau("Supprimer", KitIcones.Supprimer, true) {}, ActionPanneau("Modifier", KitIcones.Crayon) {}, ActionPanneau("Mettre en favori", KitIcones.Etoile) {}, ActionPanneau("Changer de catégorie", KitIcones.Etiquette) {}, ActionPanneau("Partager", KitIcones.Partager) {}), {}, sousTitre = "Maison · modifiée hier")
        }
        val racines = org.robolectric.shadows.ShadowDialog.getShownDialogs().mapNotNull { it.window?.decorView }
        racines.forEachIndexed { i, r -> imprimer("panneau$i-$sombre", r) }
        println("RACINES ${racines.size} ${v != null}")
    }
    @Test fun vueP1() = vuePanneau(false)
    @Test fun vueP2() = vuePanneau(true)
}
