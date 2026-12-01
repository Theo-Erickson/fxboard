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

    @Test fun newReplyEggsMatch() {
        assertEquals("dracula", id("What is a man"))
        assertEquals("worldends", id("so This is the way the world ends"))
        assertEquals("cowboy", id("Later space cowboy"))
        assertEquals("shepherd", id("30,000 men in the blink of an eye"))
        assertEquals("gravemind", id("a monument to all your sins"))
    }

    @Test fun gravemindFullLineReplacesItself() {
        // The longer trigger wins, so the whole typed line is replaced, not just its tail
        val tail = EggMatcher.match("a monument to all your sins")!!
        assertEquals("monument to all your sins".length, tail.rawLength)
        val full = EggMatcher.match("I am a monument to all your sins")!!
        assertEquals("I am a monument to all your sins".length, full.rawLength)
        assertEquals(true, full.trigger.replace)
    }

    @Test fun cowboyReplacesTheTrigger() =
        assertEquals(true, EggMatcher.match("later space cowboy")!!.trigger.replace)

    @Test fun eggsAreInMenuOrder() {
        val order = EGGS.map { it.category.ordinal }
        assertEquals(order.sorted(), order)
        assertEquals(
            listOf("bases", "creeper", "creative", "time", "fus", "knee", "awake", "ff", "gg",
                "teemo", "salt", "wakeme", "spartans", "dracula", "worldends", "shepherd",
                "gravemind", "settings", "sandwich", "nicetry", "measure", "duel", "cowboy"),
            EGGS.map { it.id }
        )
    }

    @Test fun saltSeriesWouldGiveItAway() = assertEquals(null, EGGS.first { it.id == "salt" }.series)

    @Test fun updatedHints() {
        assertEquals("Salty gaming", EGGS.first { it.id == "salt" }.hint)
        assertEquals(
            "A slash command for the keyboard itself, if you wanted to change things",
            EGGS.first { it.id == "settings" }.hint
        )
    }
}
