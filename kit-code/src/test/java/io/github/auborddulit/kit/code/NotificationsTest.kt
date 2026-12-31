package io.github.auborddulit.kit.code

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class NotificationsTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val gestion = app.getSystemService(NotificationManager::class.java)

    @Test fun `il faut l'autorisation, l'app et le canal`() {
        assertTrue(Notifications.permissionADemander(app))
        assertFalse(Notifications.autorisees(app))
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertFalse(Notifications.permissionADemander(app))
        assertTrue(Notifications.autorisees(app))
        assertTrue("Un canal pas encore créé n'est pas coupé", Notifications.autorisees(app, "rappels"))
        shadowOf(gestion).setNotificationsEnabled(false)
        assertFalse(Notifications.autorisees(app))
    }

    @Test fun `le canal se cree, et change de nom avec la langue`() {
        Notifications.canal(app, "rappels", "Rappels", "Avant un événement", importante = true)
        val canal = gestion.getNotificationChannel("rappels")
        assertEquals("Rappels" to "Avant un événement", canal.name.toString() to canal.description)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, canal.importance)
        Notifications.canal(app, "rappels", "Reminders", importante = true)
        assertEquals("Reminders", gestion.getNotificationChannel("rappels").name.toString())
    }

    @Test @Config(sdk = [31]) fun `avant Android 13, rien a demander`() {
        assertFalse(Notifications.permissionADemander(app))
        assertTrue(Notifications.autorisees(app))
    }

    @Test fun `la page des reglages est celle de l'app`() {
        Notifications.ouvrirReglages(app)
        val page = shadowOf(app).nextStartedActivity
        assertEquals(Settings.ACTION_APP_NOTIFICATION_SETTINGS, page.action)
        assertEquals(app.packageName, page.getStringExtra(Settings.EXTRA_APP_PACKAGE))
    }
}
