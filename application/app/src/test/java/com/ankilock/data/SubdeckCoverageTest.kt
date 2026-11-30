package com.ankilock.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SubdeckCoverageTest {
    private fun deck(id: Long, name: String) = DeckInfo(id, name, 25, 0, 0)

    @Test
    fun parentCoversItsSubdecks() {
        val decks = listOf(
            deck(1, "JLPT Tango"),
            deck(2, "JLPT Tango::JLPT Tango N4"),
            deck(3, "JLPT Tango::JLPT Tango N4::pt 1"),
            deck(4, "JLPT Tango Extra"),
            deck(5, "Kaishi 1.5k")
        )
        assertEquals(listOf(1L, 4L, 5L), decks.withoutCoveredSubdecks().map { it.id })
    }

    @Test
    fun subdecksStayWhenParentNotSelected() {
        val decks = listOf(deck(2, "JLPT Tango::N4 pt 1"), deck(3, "JLPT Tango::N4 pt 2"))
        assertEquals(listOf(2L, 3L), decks.withoutCoveredSubdecks().map { it.id })
    }
}
