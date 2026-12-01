package com.theo.keyfx.eggs;

/** The host's view of the text around the cursor, read only when needed. */
public interface EggText {
    /** Up to 64 characters before the cursor, composing text included. */
    CharSequence before();

    /** The code point after the cursor, or a negative number when there is none. May be slow; read only on a match. */
    int codePointAfter();

    boolean hasSelection();
}
