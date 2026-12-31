package io.github.auborddulit.@@PAQUET@@

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.auborddulit.kit.KitTheme
import io.github.auborddulit.kit.LangueAppli

class MainActivity : ComponentActivity() {
    /** Avant Android 13, le kit applique lui-même la langue choisie dans les réglages. */
    override fun attachBaseContext(base: Context) = super.attachBaseContext(LangueAppli.habiller(base))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val reglages = Reglages(this)
        setContent {
            KitTheme(mode = reglages.theme, accent = reglages.accent) { Appli(reglages) }
        }
    }
}
