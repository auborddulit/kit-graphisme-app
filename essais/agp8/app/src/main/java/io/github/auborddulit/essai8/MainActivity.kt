package io.github.auborddulit.essai8

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import io.github.auborddulit.kit.code.Dates
import io.github.auborddulit.kit.code.Notifications
import io.github.auborddulit.kit.code.Recherche
import io.github.auborddulit.kit.code.Secrets
import java.time.LocalDate

/** Une app sans Compose : elle se sert de kit-code, pour vérifier qu'il compile avec ces outils. */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val journal = assets.open("CHANGELOG.md").bufferedReader().use { it.readLine() }
        val secrets = Secrets(this).apply { ecrire("essai", journal) }
        val lignes = listOf(
            getString(R.string.phrase, BuildConfig.VERSION_NAME, journal),
            Dates.jour(this, LocalDate.now(), majuscule = true),
            Recherche.passages(journal, Recherche.mots("essai")).toString(),
            secrets.lire("essai").orEmpty(),
            Notifications.autorisees(this).toString(),
        )
        setContentView(TextView(this).apply { text = lignes.joinToString("\n") })
    }
}
