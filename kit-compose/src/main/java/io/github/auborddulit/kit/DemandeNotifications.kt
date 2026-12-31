package io.github.auborddulit.kit

import android.Manifest
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import io.github.auborddulit.kit.code.Notifications

/** En dessous de ce temps, personne n'a pu répondre : Android n'a pas montré sa question. */
private const val SANS_QUESTION_MS = 400L

/**
 * Demande l'autorisation d'envoyer des notifications, par exemple quand l'utilisateur active « Me prévenir ».
 * Rend l'action à lancer ; [onReponse] reçoit vrai si les notifications s'afficheront.
 *
 *     val demander = rememberDemandeNotifications { oui -> reglages.prevenir = oui }
 *     LigneInterrupteur(titre, prevenir, { oui -> if (oui) demander() else reglages.prevenir = false })
 *
 * Déjà autorisées : la réponse est immédiate. Coupées dans les réglages du téléphone, ou refusées pour de bon
 * (Android ne pose alors plus la question) : la page des réglages s'ouvre, et la réponse est « non » en attendant.
 * [canal] : la catégorie à vérifier, si l'app l'a déjà créée.
 */
@Composable
fun rememberDemandeNotifications(canal: String? = null, onReponse: (Boolean) -> Unit): () -> Unit {
    val contexte = LocalContext.current
    val reponse = rememberUpdatedState(onReponse)
    val demandeeA = remember { mutableLongStateOf(0L) }
    fun reglages() {
        Notifications.ouvrirReglages(contexte)
        reponse.value(false)
    }
    val question = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { accordee ->
        when {
            accordee && Notifications.autorisees(contexte, canal) -> reponse.value(true)
            accordee || SystemClock.elapsedRealtime() - demandeeA.longValue < SANS_QUESTION_MS -> reglages()
            else -> reponse.value(false)
        }
    }
    return {
        when {
            Notifications.autorisees(contexte, canal) -> reponse.value(true)
            Notifications.permissionADemander(contexte) -> {
                demandeeA.longValue = SystemClock.elapsedRealtime()
                question.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            else -> reglages()
        }
    }
}
