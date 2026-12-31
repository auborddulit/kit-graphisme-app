package io.github.auborddulit.kit.code

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Ce que toutes les apps qui préviennent ont à faire autour d'une notification. L'app déclare elle-même la
 * permission `POST_NOTIFICATIONS` dans son manifeste, et écrit sa notification. Pour demander l'autorisation
 * depuis un écran : `rememberDemandeNotifications` (kit-compose).
 */
object Notifications {

    /**
     * Crée la catégorie (« canal ») que montrent les réglages d'Android, ou met à jour son nom. À appeler avant
     * chaque notification : si elle existe déjà, le réglage de l'utilisateur est gardé.
     * [importante] : elle s'affiche par-dessus l'écran ; à réserver à ce qui ne peut pas attendre.
     */
    fun canal(contexte: Context, id: String, nom: String, description: String? = null, importante: Boolean = false) {
        val importance = if (importante) NotificationManagerCompat.IMPORTANCE_HIGH else NotificationManagerCompat.IMPORTANCE_DEFAULT
        NotificationManagerCompat.from(contexte).createNotificationChannel(
            NotificationChannelCompat.Builder(id, importance).setName(nom).setDescription(description).build(),
        )
    }

    /** Vrai si une notification s'affichera : autorisation donnée, app non coupée, et [canal] non coupé s'il est donné. */
    fun autorisees(contexte: Context, canal: String? = null): Boolean {
        val gestion = NotificationManagerCompat.from(contexte)
        return !permissionADemander(contexte) && gestion.areNotificationsEnabled() &&
            (canal == null || gestion.getNotificationChannelCompat(canal)?.importance != NotificationManagerCompat.IMPORTANCE_NONE)
    }

    /** Vrai si Android a une question à poser à l'utilisateur (Android 13 et plus). Avant, il n'y a rien à demander. */
    fun permissionADemander(contexte: Context): Boolean = Build.VERSION.SDK_INT >= 33 &&
        ContextCompat.checkSelfPermission(contexte, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED

    /** Ouvre la page « Notifications » de l'app dans les réglages du téléphone : le seul chemin après un refus définitif. */
    fun ouvrirReglages(contexte: Context) {
        val page = if (Build.VERSION.SDK_INT >= 26) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, contexte.packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", contexte.packageName, null))
        }
        try {
            contexte.startActivity(page.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            // Un téléphone sans cette page : rien à ouvrir.
        }
    }
}
