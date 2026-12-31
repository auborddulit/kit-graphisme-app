package io.github.auborddulit.essai8

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

/** Une app sans Compose : elle montre sa version et la première ligne de son journal. */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val journal = assets.open("CHANGELOG.md").bufferedReader().use { it.readLine() }
        setContentView(TextView(this).apply { text = getString(R.string.phrase, BuildConfig.VERSION_NAME, journal) })
    }
}
