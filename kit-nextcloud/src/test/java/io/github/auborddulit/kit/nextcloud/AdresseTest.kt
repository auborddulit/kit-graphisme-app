package io.github.auborddulit.kit.nextcloud

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdresseTest {
    @Test fun `https est ajoute quand il manque`() {
        assertEquals("https://cloud.exemple.org", Adresse.normaliser("cloud.exemple.org"))
        assertEquals("https://cloud.exemple.org", Adresse.normaliser("  Cloud.Exemple.org/ "))
    }

    @Test fun `une adresse copiee du navigateur est acceptee`() {
        assertEquals("https://cloud.exemple.org", Adresse.normaliser("https://cloud.exemple.org/index.php/apps/notes/"))
        assertEquals("https://exemple.org/nextcloud", Adresse.normaliser("https://exemple.org/nextcloud/index.php/login"))
        assertEquals("https://exemple.org/nextcloud", Adresse.normaliser("exemple.org/nextcloud/remote.php/dav"))
    }

    @Test fun `le port est garde sauf le port habituel`() {
        assertEquals("https://cloud.exemple.org:8443", Adresse.normaliser("cloud.exemple.org:8443"))
        assertEquals("https://cloud.exemple.org", Adresse.normaliser("https://cloud.exemple.org:443"))
    }

    @Test fun `toute autre sorte d adresse est refusee`() {
        assertNull(Adresse.normaliser("http://cloud.exemple.org"))
        assertNull(Adresse.normaliser("ftp://cloud.exemple.org"))
        assertTrue(Adresse.autreQueHttps(" http://cloud.exemple.org"))
        assertTrue(Adresse.autreQueHttps("HTTP://cloud.exemple.org"))
        assertFalse(Adresse.autreQueHttps("cloud.exemple.org"))
        assertFalse(Adresse.autreQueHttps("HTTPS://cloud.exemple.org"))
    }

    @Test fun `une adresse vide ou illisible est refusee`() {
        assertNull(Adresse.normaliser(""))
        assertNull(Adresse.normaliser("   "))
        assertNull(Adresse.normaliser("https://"))
        assertNull(Adresse.normaliser("https://..."))
        assertNull(Adresse.normaliser("cloud exemple<org>"))
    }

    @Test fun `pas d identifiants dans l adresse`() {
        assertNull(Adresse.normaliser("https://camille:secret@cloud.exemple.org"))
    }

    @Test fun `un nom avec des accents prend sa forme du reseau`() {
        assertEquals("https://nuage.xn--bibliothque-59a.example", Adresse.normaliser("nuage.bibliothèque.example"))
    }

    @Test fun `le nom montre a l utilisateur n a pas de https`() {
        assertEquals("cloud.exemple.org", Adresse.nomAffiche("https://cloud.exemple.org"))
        assertEquals("exemple.org/nextcloud", Adresse.nomAffiche("https://exemple.org/nextcloud/"))
        assertEquals("cloud.exemple.org", Adresse.hote("https://cloud.exemple.org/login/v2/flow/abc"))
    }
}
