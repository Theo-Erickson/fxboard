package com.theo.keyfx.eggs;

import java.util.Arrays;

/** Finds the egg whose trigger the text before the cursor ends with. */
public final class EggMatcher {
    private static final String TRAILING = " .,!?;:";
    private static final String SENTENCE_END = ".!?";

    private EggMatcher() {}

    /** Normalized text, and for each of its characters the index of the raw character it came from. */
    public static final class Normalized {
        public final String text;
        public final int[] map;

        Normalized(String text, int[] map) {
            this.text = text;
            this.map = map;
        }
    }

    /**
     * Lowercases, drops apostrophes, turns newlines into sentence ends, collapses spaces and trims
     * trailing spaces and punctuation.
     */
    public static Normalized normalize(CharSequence raw) {
        if (raw == null) raw = "";
        final StringBuilder out = new StringBuilder();
        final int[] map = new int[raw.length() * 2 + 1];
        int n = 0;
        for (int i = 0; i < raw.length(); i++) {
            final char c = Character.toLowerCase(raw.charAt(i));
            if (c == '\'' || c == '’') continue;
            if (c == '\n') {
                out.append('.');
                map[n++] = i;
                out.append(' ');
                map[n++] = i;
            } else if (Character.isWhitespace(c) || Character.isSpaceChar(c)) {
                if (out.length() > 0 && out.charAt(out.length() - 1) != ' ') {
                    out.append(' ');
                    map[n++] = i;
                }
            } else {
                out.append(c);
                map[n++] = i;
            }
        }
        while (out.length() > 0 && TRAILING.indexOf(out.charAt(out.length() - 1)) >= 0) {
            out.setLength(out.length() - 1);
            n--;
        }
        return new Normalized(out.toString(), Arrays.copyOf(map, n));
    }

    /** The egg with the longest trigger the text ends with, or null. */
    public static EggMatch match(CharSequence before, EggCatalog catalog) {
        if (before == null || before.length() == 0 || catalog == null) return null;
        final Normalized nz = normalize(before);
        final String n = nz.text;
        if (n.isEmpty()) return null;

        EggMatch best = null;
        for (Egg egg : catalog.eggs()) {
            for (EggTrigger t : egg.triggers) {
                final String p = t.phrase;
                if (!n.endsWith(p)) continue;
                final int start = n.length() - p.length();
                // Whole words only, so "stuff" doesn't show the "ff" egg
                if (start > 0 && n.charAt(start - 1) != ' ') continue;
                if (egg.shortTrigger) {
                    int end = start;
                    while (end > 0 && Character.isWhitespace(n.charAt(end - 1))) end--;
                    if (end > 0 && SENTENCE_END.indexOf(n.charAt(end - 1)) < 0) continue;
                }
                if (best == null || p.length() > best.trigger.phrase.length()) {
                    best = new EggMatch(egg, t, before.length() - nz.map[start]);
                }
            }
        }
        return best;
    }

    /** True when the code point after the cursor ends the trigger's word: none (negative) or whitespace. */
    public static boolean isBoundaryAfterCursor(int codePointAfterCursor) {
        return codePointAfterCursor < 0 || Character.isWhitespace(codePointAfterCursor);
    }

    /** fresh, when it is still the egg the tapped slot showed; null when the text changed since. */
    public static EggMatch confirmPick(EggMatch fresh, String pickedSlot) {
        return fresh != null && pickedSlot != null && fresh.trigger.slot.equals(pickedSlot) ? fresh : null;
    }
}
