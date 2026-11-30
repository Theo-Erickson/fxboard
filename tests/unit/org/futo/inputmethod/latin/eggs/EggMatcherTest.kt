package org.futo.inputmethod.latin.eggs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EggMatcherTest {
    private fun id(text: String?) = EggMatcher.match(text)?.egg?.id

    @Test fun matchesPhraseAtEnd() = assertEquals("bases", id("all your bases"))

    @Test fun ignoresCase() = assertEquals("bases", id("ALL YOUR BASES"))

    @Test fun matchesAfterOtherWords() = assertEquals("bases", id("lol all your bases"))

    @Test fun ignoresTrailingSpaceAndPunctuation() = assertEquals("creeper", id("Creeper! "))

    @Test fun ignoresApostrophes() {
        assertEquals("duel", id("It's time to"))
        assertEquals("duel", id("its time to"))
        assertEquals("duel", id("It’s time to"))
    }

    @Test fun collapsesSpaces() = assertEquals("bases", id("all  your   bases"))

    @Test fun needsWordStart() {
        assertNull(id("stuff"))
        assertNull(id("unfus"))
    }

    @Test fun shortTriggerOnlyAtSentenceStart() {
        assertEquals("ff", id("ff"))
        assertEquals("gg", id("ok. gg"))
        assertEquals("gg", id("ok\ngg"))
        assertNull(id("i said gg"))
    }

    @Test fun longestTriggerWins() {
        val sudo = EggMatcher.match("sudo make me a sandwich")!!
        assertEquals("okay.", sudo.trigger.typed)
        val plain = EggMatcher.match("make me a sandwich")!!
        assertEquals("what? make it yourself.", plain.trigger.typed)
    }

    @Test fun rawLengthCoversTypedPhraseAndTrailingSpace() {
        assertEquals("Rm  -rf / ".length, EggMatcher.match("ok Rm  -rf / ")!!.rawLength)
        assertEquals("/settings".length, EggMatcher.match("/settings")!!.rawLength)
        assertEquals("It's time to".length, EggMatcher.match("so It's time to")!!.rawLength)
    }

    @Test fun nothingForEmptyText() {
        assertNull(id(null))
        assertNull(id(""))
        assertNull(id("   "))
    }

    @Test fun everyPhraseIsAlreadyNormalized() {
        for (egg in EGGS) for (t in egg.triggers) {
            assertEquals("phrase not normalized", t.phrase, EggMatcher.normalize(t.phrase).first)
        }
    }

    @Test fun idsAreUnique() = assertEquals(EGGS.size, EGGS.map { it.id }.toSet().size)
}
