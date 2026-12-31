package io.github.auborddulit.kit.code

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RechercheTest {
    private fun trouves(texte: String, saisie: String) = Recherche.passages(texte, Recherche.mots(saisie)).map { texte.substring(it) }

    @Test fun `ni majuscules ni accents`() {
        assertEquals("creme brulee, l'oeuf", Recherche.simplifier("Crème BRÛLÉE, l’Œuf"))
        assertEquals("ex aequo", Recherche.simplifier("Ex æquo"))
        assertEquals("ete", Recherche.simplifier("e\u0301te\u0301"))
    }

    @Test fun `les mots cherches`() {
        assertEquals(listOf("creme", "lait"), Recherche.mots("  Crème, lait ; CREME "))
        assertTrue(Recherche.mots(" , ").isEmpty())
    }

    @Test fun `chaque mot doit etre quelque part`() {
        val mots = Recherche.mots("fete ecole")
        assertTrue(Recherche.correspond(mots, "Grande Fête", "À l'école"))
        assertFalse(Recherche.correspond(mots, "Grande Fête", "À la mairie"))
        assertFalse(Recherche.correspond(emptyList(), "Grande Fête"))
    }

    @Test fun `les passages a surligner sont ceux du texte d'origine`() {
        assertEquals(listOf("Crème"), trouves("De la Crème fraîche", "creme"))
        assertEquals(listOf("œuf", "ŒUF"), trouves("Un œuf, deux ŒUFs", "oeuf"))
        // Un accent écrit à part suit sa lettre.
        assertEquals(listOf("cafe\u0301"), trouves("un cafe\u0301 noir", "cafe"))
        // Deux passages qui se touchent n'en font qu'un.
        assertEquals(listOf("porte"), trouves("portemanteau", "por te"))
        assertEquals(listOf("été", "😀"), trouves("un été 😀 !", "ete 😀"))
        assertTrue(trouves("rien", "creme").isEmpty())
        assertTrue(Recherche.passages("", listOf("a")).isEmpty())
    }
}
