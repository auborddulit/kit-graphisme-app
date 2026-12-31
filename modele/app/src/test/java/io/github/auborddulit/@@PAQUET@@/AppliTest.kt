package io.github.auborddulit.@@PAQUET@@

import android.Manifest
import android.app.Application
import android.content.ComponentName
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import io.github.auborddulit.kit.Accent
import io.github.auborddulit.kit.Journal
import io.github.auborddulit.kit.KitTheme
import io.github.auborddulit.kit.ModeTheme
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

/** L'app essayée comme sur un téléphone : on appuie, et on regarde ce qui s'affiche. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "fr-w412dp-h915dp-xhdpi")
class AppliTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    @get:Rule(order = 0)
    val activite = object : TestWatcher() {
        override fun starting(description: Description?) {
            shadowOf(app.packageManager).addActivityIfNotPresent(ComponentName(app.packageName, ComponentActivity::class.java.name))
        }
    }

    @get:Rule(order = 1)
    val regle = createComposeRule()

    @Test fun `on va de l'accueil a Quoi de neuf, et on revient`() {
        val reglages = Reglages(app)
        regle.setContent { KitTheme(reglages.theme, reglages.accent) { Appli(reglages) } }
        regle.onNodeWithText(app.getString(R.string.vide_titre)).assertIsDisplayed()
        regle.onNodeWithContentDescription("Réglages").performClick()
        regle.onNodeWithText("Sombre").performClick()
        assertEquals(ModeTheme.SOMBRE, Reglages(app).theme)
        regle.onNodeWithText("À propos").performScrollTo().performClick()
        regle.onNodeWithText(app.getString(R.string.signature)).assertIsDisplayed()
        regle.onNodeWithText("Quoi de neuf").performClick()
        regle.onNodeWithText("0.1", substring = true).assertIsDisplayed()
        repeat(3) { regle.onNodeWithContentDescription("Retour").performClick() }
        regle.onNodeWithText(app.getString(R.string.vide_titre)).assertIsDisplayed()
    }

    @Test fun `les reglages se retrouvent`() {
        Reglages(app).choisirAccent(Accent.SAPIN)
        assertEquals(Accent.SAPIN, Reglages(app).accent)
    }

    /** « À propos » ne peut pas dire « Rien » si l'app a accès à Internet, ni l'inverse. */
    @Test fun `A propos dit vrai sur Internet`() {
        val permissions = app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions.orEmpty()
        assertEquals(Manifest.permission.INTERNET in permissions, FICHE.envois.isNotEmpty())
    }

    @Test fun `le journal a les memes lignes dans les deux langues`() {
        val texte = app.assets.open(Journal.FICHIER).bufferedReader().use { it.readText() }
        val (fr, en) = Journal.lire(texte, francais = true) to Journal.lire(texte, francais = false)
        assertTrue(fr.isNotEmpty())
        assertEquals(fr.map { it.changements.size }, en.map { it.changements.size })
    }
}
