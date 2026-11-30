package org.futo.inputmethod.latin.eggs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// FXboard: tests the checks a tap on the egg slot makes before it acts, see EggSuggestions.pick
class EggPickTest {
    @Test fun boundaryWhenNothingAfterCursor() = assertTrue(EggMatcher.isBoundaryAfterCursor(-1))

    @Test fun boundaryBeforeWhitespace() {
        assertTrue(EggMatcher.isBoundaryAfterCursor(' '.code))
        assertTrue(EggMatcher.isBoundaryAfterCursor('\n'.code))
    }

    @Test fun noBoundaryInsideWord() {
        assertFalse(EggMatcher.isBoundaryAfterCursor('x'.code))
        assertFalse(EggMatcher.isBoundaryAfterCursor('.'.code))
    }

    @Test fun confirmsSameSlotWithFreshLength() {
        // The bar showed the teemo egg for "teemo", then a space was typed before the tap
        val fresh = EggMatcher.match("teemo ")
        val confirmed = EggMatcher.confirmPick(fresh, "Captain Teemo on duty!")
        assertEquals(6, confirmed?.rawLength)
    }

    @Test fun rejectsWhenTextChanged() {
        // "/time set night" was offered, then the text was edited to "/time set day" before the
        // tap. The fresh text still matches an egg, but a different trigger with a different slot.
        val fresh = EggMatcher.match("/time set day")
        assertNotNull(fresh)
        assertEquals("☀️ set day", fresh?.trigger?.slot)
        assertNull(EggMatcher.confirmPick(fresh, "🌙 set night"))
    }

    @Test fun rejectsADifferentEgg() {
        assertNull(EggMatcher.confirmPick(EggMatcher.match("creeper"), "ro dah"))
    }

    @Test fun rejectsMissingSlot() = assertNull(EggMatcher.confirmPick(EggMatcher.match("fus"), null))
}
