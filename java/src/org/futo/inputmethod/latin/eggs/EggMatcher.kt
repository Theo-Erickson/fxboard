// FXboard addition: finds the easter egg whose trigger the text before the cursor ends with.
// Plain Kotlin with no Android code, so it runs in JVM unit tests.

package org.futo.inputmethod.latin.eggs

/**
 * @param rawLength how many characters at the end of the raw text belong to the trigger,
 *   including trailing spaces and punctuation, for eggs that delete what was typed
 */
data class EggMatch(val egg: EasterEgg, val trigger: EggTrigger, val rawLength: Int)

object EggMatcher {
    private const val TRAILING = " .,!?;:"
    private const val SENTENCE_END = ".!?"

    /**
     * Lowercases, drops apostrophes, turns newlines into sentence ends, collapses spaces and
     * trims trailing spaces and punctuation. Also returns, for each normalized character, the
     * index of the raw character it came from.
     */
    fun normalize(raw: String): Pair<String, IntArray> {
        val out = StringBuilder()
        val map = ArrayList<Int>()
        fun emit(c: Char, i: Int) { out.append(c); map.add(i) }
        for (i in raw.indices) {
            val c = raw[i].lowercaseChar()
            when {
                c == '\'' || c == '’' -> {}
                c == '\n' -> { emit('.', i); emit(' ', i) }
                c.isWhitespace() -> if (out.isNotEmpty() && out.last() != ' ') emit(' ', i)
                else -> emit(c, i)
            }
        }
        while (out.isNotEmpty() && out.last() in TRAILING) {
            out.setLength(out.length - 1)
            map.removeAt(map.size - 1)
        }
        return out.toString() to map.toIntArray()
    }

    /**
     * True when the character after the cursor ends the trigger's word: there is none
     * ([codePointAfterCursor] is negative) or it is whitespace. A cursor in the middle of a word
     * gets no egg.
     */
    fun isBoundaryAfterCursor(codePointAfterCursor: Int): Boolean =
        codePointAfterCursor < 0 || Character.isWhitespace(codePointAfterCursor)

    /**
     * [fresh], the match for the text at tap time, when it is still the egg the tapped slot
     * showed; null when the text changed since the bar was drawn and the tap must do nothing.
     */
    fun confirmPick(fresh: EggMatch?, pickedSlot: String?): EggMatch? =
        fresh?.takeIf { pickedSlot != null && it.trigger.slot == pickedSlot }

    /** The egg with the longest trigger the text ends with, or null. */
    fun match(textBeforeCursor: CharSequence?): EggMatch? {
        if (textBeforeCursor.isNullOrEmpty()) return null
        val raw = textBeforeCursor.toString()
        val (n, map) = normalize(raw)
        if (n.isEmpty()) return null

        var best: EggMatch? = null
        for (egg in EGGS) for (trigger in egg.triggers) {
            val t = trigger.phrase
            if (!n.endsWith(t)) continue
            val start = n.length - t.length
            // Whole words only, so "stuff" doesn't show the "ff" egg
            if (start > 0 && n[start - 1] != ' ') continue
            if (egg.shortTrigger) {
                val before = n.substring(0, start).trimEnd()
                if (before.isNotEmpty() && before.last() !in SENTENCE_END) continue
            }
            if (best == null || t.length > best.trigger.phrase.length) {
                best = EggMatch(egg, trigger, raw.length - map[start])
            }
        }
        return best
    }
}
