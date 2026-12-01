package org.futo.inputmethod.latin.eggs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EggTellTest {
    private val egg = EggTellState.GLYPH

    @Test fun firstOfferStartsTheTell() {
        val s = EggTellState()
        assertTrue(s.offered("aw man", 1000))
        assertEquals(egg, s.label(1000))
        assertEquals(egg, s.label(1000 + EggTellState.DURATION_MS - 1))
        assertNull(s.label(1000 + EggTellState.DURATION_MS))
    }

    @Test fun sameEggStayingDoesNotRestart() {
        val s = EggTellState()
        s.offered("aw man", 1000)
        assertFalse(s.offered("aw man", 2500))
        assertNull(s.label(1000 + EggTellState.DURATION_MS))
    }

    @Test fun eggLeavingThenReturningRestarts() {
        val s = EggTellState()
        s.offered("aw man", 1000)
        s.offered(null, 1500)
        assertTrue(s.offered("aw man", 5000))
        assertEquals(egg, s.label(5000))
    }

    @Test fun aDifferentEggRestarts() {
        val s = EggTellState()
        s.offered("aw man", 1000)
        assertTrue(s.offered("wp", 2000))
        assertEquals(egg, s.label(2000 + EggTellState.DURATION_MS - 1))
    }

    @Test fun nothingBeforeAnyEgg() = assertNull(EggTellState().label(0))
}
