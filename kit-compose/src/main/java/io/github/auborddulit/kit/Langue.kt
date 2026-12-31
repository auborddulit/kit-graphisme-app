package io.github.auborddulit.kit

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import io.github.auborddulit.kit.base.R
import java.util.Locale

/** Langue choisie dans les réglages. [cle] est la valeur à enregistrer (vide = celle du téléphone) : elle ne change jamais. */
enum class Langue(val cle: String, @StringRes val nom: Int) {
    SYSTEME("", R.string.kit_langue_systeme),
    FRANCAIS("fr", R.string.kit_langue_francais),
    ANGLAIS("en", R.string.kit_langue_anglais);

    companion object {
        /** « fr », « fr-FR », « en-GB,fr »… → choix. La première langue compte ; vide ou inconnue : Système. */
        fun depuisCle(cle: String?): Langue {
            val premiere = cle.orEmpty().substringBefore(',').trim().substringBefore('-').lowercase(Locale.ROOT)
            return entries.firstOrNull { it.cle == premiere } ?: SYSTEME
        }
    }
}

/**
 * La langue de l'app. Android 13 et plus la garde lui-même, et la montre aussi dans ses propres réglages.
 * Avant, le kit la garde dans le téléphone et l'applique à chaque ouverture. Il faut pour cela une ligne
 * dans l'activité de l'app :
 *
 *     override fun attachBaseContext(base: Context) = super.attachBaseContext(LangueAppli.habiller(base))
 */
object LangueAppli {
    private const val FICHIER = "kit_langue"
    private const val CLE = "langue"

    fun actuelle(contexte: Context): Langue = Langue.depuisCle(
        if (Build.VERSION.SDK_INT >= 33) contexte.getSystemService(LocaleManager::class.java).applicationLocales.toLanguageTags()
        else gardee(contexte),
    )

    /** S'applique tout de suite : l'écran se redessine dans la langue choisie. */
    fun choisir(activite: Activity, langue: Langue) {
        if (langue == actuelle(activite)) return
        if (Build.VERSION.SDK_INT >= 33) {
            activite.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags(langue.cle)
        } else {
            garder(activite, langue)
            activite.recreate()
        }
    }

    /**
     * Avant Android 13 : donne la langue choisie à un écran, ou au contexte d'une notification ou d'un widget.
     * À partir d'Android 13, rend le contexte tel quel.
     */
    fun habiller(base: Context): Context {
        if (Build.VERSION.SDK_INT >= 33) return base
        val langue = Langue.depuisCle(gardee(base))
        if (langue == Langue.SYSTEME) return base
        val reglage = Configuration(base.resources.configuration).apply { setLocales(LocaleList(Locale.forLanguageTag(langue.cle))) }
        return base.createConfigurationContext(reglage)
    }

    /** Garde un choix sans redessiner l'écran : pour reprendre celui qu'une app enregistrait elle-même avant Android 13. */
    fun garder(contexte: Context, langue: Langue) {
        contexte.getSharedPreferences(FICHIER, Context.MODE_PRIVATE).edit().putString(CLE, langue.cle).apply()
    }

    private fun gardee(contexte: Context): String? = contexte.getSharedPreferences(FICHIER, Context.MODE_PRIVATE).getString(CLE, null)
}

/** La section « Langue » des réglages, déjà reliée à [LangueAppli] : rien d'autre à brancher. */
@Composable
fun SectionLangue(modifier: Modifier = Modifier) {
    val contexte = LocalContext.current
    // Relue quand l'app revient au premier plan : elle a pu changer dans les réglages d'Android.
    val devant = LocalWindowInfo.current.isWindowFocused
    var choisie by remember(contexte, devant) { mutableStateOf(LangueAppli.actuelle(contexte)) }
    SectionLangue(
        choisie,
        { langue ->
            // Cochée tout de suite : l'écran ne se redessine pas si le téléphone est déjà dans cette langue.
            choisie = langue
            contexte.activite()?.let { LangueAppli.choisir(it, langue) }
        },
        modifier,
    )
}

/** La même section, pour une app qui garde la langue à sa façon (AppCompat, par exemple). */
@Composable
fun SectionLangue(langue: Langue, onLangue: (Langue) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        TitreSection(stringResource(R.string.kit_section_langue))
        Carte { Selecteur(Langue.entries.map { it to stringResource(it.nom) }, langue, onLangue) }
    }
}

private tailrec fun Context.activite(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activite()
    else -> null
}
