package io.github.auborddulit.@@PAQUET@@

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.auborddulit.kit.Accent
import io.github.auborddulit.kit.ModeTheme

/** Les réglages, gardés sur le téléphone. Un changement s'affiche et s'enregistre tout de suite. La langue est gardée par le kit. */
class Reglages(contexte: Context) {
    private val prefs = contexte.applicationContext.getSharedPreferences("reglages", Context.MODE_PRIVATE)

    var theme by mutableStateOf(ModeTheme.depuisCle(prefs.getString(THEME, null)))
        private set

    var accent by mutableStateOf(Accent.depuisCle(prefs.getString(ACCENT, null)))
        private set

    fun choisirTheme(choix: ModeTheme) {
        theme = choix
        prefs.edit().putString(THEME, choix.cle).apply()
    }

    fun choisirAccent(choix: Accent) {
        accent = choix
        prefs.edit().putString(ACCENT, choix.cle).apply()
    }

    private companion object {
        const val THEME = "theme"
        const val ACCENT = "accent"
    }
}
