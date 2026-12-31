package io.github.auborddulit.kit

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Les icônes communes, dessinées au trait (24 × 24, trait de 1,8, bouts ronds), comme les maquettes.
 * Elles prennent la couleur qu'on leur donne (`tint`). Pas de bibliothèque d'icônes à ajouter.
 */
object KitIcones {
    val Reglages: ImageVector by lazy {
        icone("Reglages", cercle(12f, 12f, 3.2f), cercle(12f, 12f, 6.6f),
            "M12 2.8v2.4M12 18.8v2.4M2.8 12h2.4M18.8 12h2.4M5.5 5.5l1.7 1.7M16.8 16.8l1.7 1.7M5.5 18.5l1.7-1.7M16.8 7.2l1.7-1.7")
    }
    val Retour: ImageVector by lazy { icone("Retour", "M19 12H5M11 6l-6 6 6 6", autoMirrored = true) }
    val Chevron: ImageVector by lazy { icone("Chevron", "M9 6l6 6-6 6", autoMirrored = true) }
    val Ajouter: ImageVector by lazy { icone("Ajouter", "M12 5v14M5 12h14") }
    val Fait: ImageVector by lazy { icone("Fait", "M5 12.5l4.5 4.5L19 7.5") }
    val Chercher: ImageVector by lazy { icone("Chercher", cercle(11f, 11f, 6.5f), "M16 16l4.5 4.5") }
    val Palette: ImageVector by lazy {
        icone("Palette",
            "M12 3a9 9 0 1 0 0 18c1.2 0 1.8-.9 1.4-2-.5-1.2.3-2.4 1.6-2.4H18a3 3 0 0 0 3-3A9 9 0 0 0 12 3z",
            cercle(7.5f, 11f, 1f), cercle(10f, 7f, 1f), cercle(14.5f, 7f, 1f))
    }
    val Crayon: ImageVector by lazy { icone("Crayon", "M4 20h4L19 9l-4-4L4 16z") }
    val Bas: ImageVector by lazy { icone("Bas", "M6 9l6 6 6-6") }
    val Haut: ImageVector by lazy { icone("Haut", "M6 15l6-6 6 6") }
    val Etiquette: ImageVector by lazy { icone("Etiquette", "M3.5 12.5V4.5h8l9 9-8 8z", cercle(7.8f, 8.8f, 1.2f)) }
    val Etoile: ImageVector by lazy {
        icone("Etoile", "M12 4l2.4 5 5.4.7-4 3.8 1 5.5-4.8-2.7-4.8 2.7 1-5.5-4-3.8 5.4-.7z")
    }
    val Partager: ImageVector by lazy { icone("Partager", "M12 15V4M8 8l4-4 4 4M5 13v6.5h14V13") }
    val Supprimer: ImageVector by lazy { icone("Supprimer", "M4 7h16M9 7V4.5h6V7M6.5 7l1 12.5h9L17.5 7M10 11v5M14 11v5") }
    val PlusDOptions: ImageVector by lazy {
        // Trois points pleins (menu ⋮).
        ImageVector.Builder("PlusDOptions", 24.dp, 24.dp, 24f, 24f).apply {
            listOf(5f, 12f, 19f).forEach { y ->
                addPath(pathData = addPathNodes(cercle(12f, y, 1.6f)), fill = SolidColor(Color.Black))
            }
        }.build()
    }

    private fun cercle(cx: Float, cy: Float, r: Float) =
        "M${cx - r} ${cy}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0z"

    private fun icone(nom: String, vararg chemins: String, autoMirrored: Boolean = false): ImageVector =
        ImageVector.Builder(nom, 24.dp, 24.dp, 24f, 24f, autoMirror = autoMirrored).apply {
            chemins.forEach { d ->
                addPath(
                    pathData = addPathNodes(d),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()
}
