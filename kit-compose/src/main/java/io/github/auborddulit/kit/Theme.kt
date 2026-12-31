package io.github.auborddulit.kit

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import io.github.auborddulit.kit.base.R

/** Police Outfit (licence SIL OFL), réservée au nom de l'app. Fournie avec le kit, jamais téléchargée. */
val Outfit = FontFamily(
    Font(R.font.kit_outfit_light, FontWeight.Light),
    Font(R.font.kit_outfit_bold, FontWeight.Bold),
)

/** Vrai si le téléphone donne une couleur de fond d'écran (Android 12 et plus). */
val couleurSystemeDisponible: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

private val LocalKitCouleurs = staticCompositionLocalOf {
    kitCouleurs(teintesFixes(Accent.TORRENT, sombre = false), teintesFixes(Accent.TORRENT, sombre = true).accent, sombre = false)
}

/** Accès aux couleurs du kit dans un écran : `Kit.couleurs.accent`, `Kit.couleurs.texteSecondaire`… */
object Kit {
    val couleurs: KitCouleurs
        @Composable @ReadOnlyComposable get() = LocalKitCouleurs.current

    /**
     * Teintes d'un accent précis, en clair ou en sombre selon le thème en cours, quel que soit l'accent
     * choisi dans les réglages. Pour montrer une catégorie choisie par l'utilisateur : par exemple
     * `Text(nom, color = Kit.teintes(accent).texteDoux)` sur une `Carte(accent = accent)`.
     * Le nom de la catégorie est toujours écrit : jamais la couleur seule (guide, § 11).
     * [Accent.SYSTEME] n'a pas de teinte fixe : il donne les teintes de l'accent de l'app.
     */
    @Composable @ReadOnlyComposable
    fun teintes(accent: Accent): Teintes {
        val c = couleurs
        return if (accent == Accent.SYSTEME) Teintes(c.accent, c.accentDoux, c.texteAccentDoux, c.surAccent)
        else teintesFixes(accent, c.sombre)
    }
}

/** Tailles de texte du kit. La police reste celle du téléphone et suit la taille qui y est choisie. */
private val typographie = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 21.sp, fontWeight = FontWeight.Medium),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp),
    bodyMedium = TextStyle(fontSize = 15.sp),
    bodySmall = TextStyle(fontSize = 13.sp),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
)

/**
 * Le thème commun de toutes les apps. À placer tout en haut de l'app :
 *
 *     KitTheme(mode = reglages.theme, accent = reglages.accent) { … }
 *
 * Il règle aussi les icônes des barres du téléphone (sombres en clair, claires en sombre),
 * même quand le thème est forcé à l'inverse de celui du téléphone.
 */
@Composable
fun KitTheme(
    mode: ModeTheme = ModeTheme.SYSTEME,
    accent: Accent = Accent.SYSTEME,
    content: @Composable () -> Unit,
) {
    val sombre = when (mode) {
        ModeTheme.SYSTEME -> isSystemInDarkTheme()
        ModeTheme.CLAIR -> false
        ModeTheme.SOMBRE -> true
    }
    var teintes = teintesFixes(accent, sombre)
    var accentInverse = teintesFixes(accent, !sombre).accent
    if (accent == Accent.SYSTEME && couleurSystemeDisponible) {
        val ctx = LocalContext.current
        val dyn: ColorScheme = if (sombre) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        teintes = Teintes(dyn.primary, dyn.primaryContainer, dyn.onPrimaryContainer, dyn.onPrimary)
        accentInverse = (if (sombre) dynamicLightColorScheme(ctx) else dynamicDarkColorScheme(ctx)).primary
    }
    val c = kitCouleurs(teintes, accentInverse, sombre)

    val base = if (sombre) darkColorScheme() else lightColorScheme()
    val schema = base.copy(
        primary = c.accent, onPrimary = c.surAccent,
        primaryContainer = c.accentDoux, onPrimaryContainer = c.texteAccentDoux,
        secondary = c.accent, onSecondary = c.surAccent,
        secondaryContainer = c.accentDoux, onSecondaryContainer = c.texteAccentDoux,
        tertiary = c.accent, onTertiary = c.surAccent,
        tertiaryContainer = c.accentDoux, onTertiaryContainer = c.texteAccentDoux,
        background = c.fond, onBackground = c.texte,
        surface = c.fond, onSurface = c.texte,
        surfaceVariant = c.carte, onSurfaceVariant = c.texteSecondaire,
        surfaceTint = Color.Transparent,
        surfaceBright = c.fond, surfaceDim = c.carte,
        surfaceContainerLowest = c.fond, surfaceContainerLow = c.carte, surfaceContainer = c.carte,
        surfaceContainerHigh = c.carte, surfaceContainerHighest = c.carte,
        outline = c.texteAttenue, outlineVariant = c.separateur,
        error = c.erreur, onError = c.fond,
        inverseSurface = c.fondInverse, inverseOnSurface = c.texteInverse, inversePrimary = c.accentInverse,
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !sombre
                isAppearanceLightNavigationBars = !sombre
            }
        }
    }

    CompositionLocalProvider(LocalKitCouleurs provides c) {
        MaterialTheme(colorScheme = schema, typography = typographie, content = content)
    }
}
