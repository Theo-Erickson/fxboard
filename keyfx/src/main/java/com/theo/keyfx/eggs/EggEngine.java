package com.theo.keyfx.eggs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * The egg rules, shared by every host. Hosts with a suggestion bar call text() as they draw it and
 * tapped() when the egg is picked, then apply the returned edit. Every host also feeds typed events
 * (EggFx does this), so effect eggs fire when their word is finished. Thread-safe.
 */
public final class EggEngine {
    /** A normal bar update. */
    public static final int STYLE_NORMAL = 0;
    /** A swipe is still being drawn: no egg. */
    public static final int STYLE_SWIPE_UPDATE = 1;
    /** A swipe ended but its word isn't in the text yet: no egg. */
    public static final int STYLE_SWIPE_PENDING = 2;

    public static final long TELL_MS = 3000;
    public static final String TELL_GLYPH = "🥚";

    private static final int BUFFER_MAX = 64;
    private static final String SEPARATORS = " \n.,!?;:";

    private final EggEnv env;
    private final EggStore store;
    private volatile EggCatalog catalog = EggCatalog.empty();
    // Guarded by this: the tell and the typed buffer
    private String lastSlot;
    private long tellUntil;
    private final StringBuilder typed = new StringBuilder();
    // True once an effect egg fired for the current word; any edit clears it.
    private boolean firedSinceEdit;

    public EggEngine(EggEnv env, EggStore store) {
        if (env == null || store == null) throw new IllegalArgumentException("env and store are required");
        this.env = env;
        this.store = store;
    }

    public void setCatalog(EggCatalog c) {
        catalog = c != null ? c : EggCatalog.empty();
    }

    public EggCatalog catalog() {
        return catalog;
    }

    public EggStore store() {
        return store;
    }

    // region Offers and taps

    /**
     * The egg to show for this text, or null. Also starts the tell when a new egg appears. Reads
     * the text without holding the engine's lock, so call it from one thread (the suggestion
     * thread); results from two threads could land out of order and restart the tell.
     */
    public EggOffer text(EggText t, int style) {
        EggOffer offer = null;
        if (style == STYLE_NORMAL && t != null && open() && !t.hasSelection()) {
            final EggMatch m = EggMatcher.match(t.before(), catalog);
            // The cached text first: the uncached read after the cursor only happens on a match
            if (m != null && EggMatcher.isBoundaryAfterCursor(t.codePointAfter())) {
                offer = new EggOffer(m.egg.id, m.trigger.slot, false);
            }
        }
        noteOffered(offer == null ? null : offer.slot);
        return offer;
    }

    /** The bar is showing no egg (for example a punctuation strip the host can't copy). */
    public void noOffer() {
        noteOffered(null);
    }

    /**
     * What a tap on the offered egg does, or null to do nothing. Checks the field and the text
     * again, since the bar may have been drawn before the text changed.
     */
    public EggEdit tapped(EggOffer offer, EggText now) {
        if (offer == null || offer.message || now == null || !open() || now.hasSelection()) return null;
        final CharSequence before = now.before();
        final EggMatch m = EggMatcher.confirmPick(EggMatcher.match(before, catalog), offer.slot);
        if (m == null || !EggMatcher.isBoundaryAfterCursor(now.codePointAfter())) return null;

        final EggTrigger t = m.trigger;
        final int delete = t.deletesTrigger() ? m.rawLength : 0;
        String text = null;
        if (t.typesText()) {
            // A space before the reply unless the text left after deleting already ends in one
            final int left = before.length() - delete;
            final boolean spaced = left == 0 || Character.isWhitespace(before.charAt(left - 1));
            text = (spaced ? "" : " ") + t.text;
        }
        store.markFound(m.egg.id);
        final String fx = t.fx != null ? t.fx : m.egg.tapFx;
        if (fx != null) env.playFx(fx);
        return new EggEdit(m.egg.id, delete, text, t.action, t.toast);
    }

    private boolean open() {
        return env.eggsOn() && !env.privateField();
    }

    // endregion

    // region The tell

    private void noteOffered(String slot) {
        boolean started = false;
        synchronized (this) {
            if (slot == null) {
                lastSlot = null;
                return;
            }
            if (!slot.equals(lastSlot)) {
                lastSlot = slot;
                // No tell timer when the tell is off, so it can't linger if switched on mid way
                if (env.tellOn()) {
                    tellUntil = env.now() + TELL_MS;
                    started = true;
                }
            }
        }
        // Outside the lock
        if (started) env.tellStarted();
    }

    /** True while the enter key should show the egg. */
    public boolean tellActive() {
        final long until;
        synchronized (this) {
            until = tellUntil;
        }
        return env.tellOn() && open() && env.now() < until;
    }

    // endregion

    // region Typed buffer, for effect eggs in every host

    /** Text typed, as UTF-16 chars. A glyph ending in a separator ends the word. */
    public void typed(String glyph) {
        if (glyph == null || glyph.isEmpty()) return;
        final EggMatch m;
        synchronized (this) {
            if (!openOrClear()) return;
            boolean hasWordChar = false;
            for (int i = 0; i < glyph.length(); i++) {
                if (SEPARATORS.indexOf(glyph.charAt(i)) < 0) hasWordChar = true;
            }
            if (hasWordChar) firedSinceEdit = false;
            append(glyph);
            m = SEPARATORS.indexOf(glyph.charAt(glyph.length() - 1)) >= 0 ? wordEnded() : null;
        }
        fire(m);
    }

    /** Text deleted, counted in UTF-16 chars. Half an emoji is never left behind. */
    public synchronized void deleted(int count) {
        int len = Math.max(0, typed.length() - Math.max(0, count));
        if (len > 0 && Character.isHighSurrogate(typed.charAt(len - 1))) len--;
        typed.setLength(len);
        firedSinceEdit = false;
    }

    public void swiped(String word) {
        if (word == null || word.isEmpty()) return;
        final EggMatch m;
        synchronized (this) {
            if (!openOrClear()) return;
            if (typed.length() > 0 && !Character.isWhitespace(typed.charAt(typed.length() - 1))) append(" ");
            firedSinceEdit = false;
            append(word);
            append(" ");
            m = wordEnded();
        }
        fire(m);
    }

    /** The cursor moved somewhere the buffer can't follow. */
    public synchronized void cursorMoved() {
        reset();
    }

    /** Forget the typed text. Hosts call this when input starts or the field changes. */
    public synchronized void reset() {
        typed.setLength(0);
        firedSinceEdit = false;
    }

    // Call under the lock. Keeps nothing while eggs are off or the field is private.
    private boolean openOrClear() {
        if (open()) return true;
        reset();
        return false;
    }

    private void append(String s) {
        typed.append(s);
        final int extra = typed.length() - BUFFER_MAX;
        if (extra <= 0) return;
        typed.delete(0, extra);
        // Start on a whole word: drop up to and including the first whitespace
        int i = 0;
        while (i < typed.length() && !Character.isWhitespace(typed.charAt(i))) i++;
        typed.delete(0, Math.min(typed.length(), i + 1));
    }

    // Call under the lock. The effect egg to fire, or null.
    private EggMatch wordEnded() {
        if (firedSinceEdit) return null;
        final EggMatch m = EggMatcher.match(typed, catalog);
        if (m == null || m.trigger.kind != EggTrigger.EFFECT) return null;
        firedSinceEdit = true;
        return m;
    }

    // Call outside the lock
    private void fire(EggMatch m) {
        if (m == null) return;
        store.markFound(m.egg.id);
        env.playFx(m.trigger.fx);
    }

    // endregion

    // region Menu model

    /** The menu: categories in order, each with its eggs and their state. */
    public List<EggSection> sections() {
        final EggCatalog cat = catalog;
        final ArrayList<EggCategory> cats = new ArrayList<>();
        for (Egg e : cat.eggs()) {
            boolean seen = false;
            for (EggCategory c : cats) if (c.id.equals(e.category.id)) seen = true;
            if (!seen) cats.add(e.category);
        }
        // Stable, so categories with the same order keep their first appearance
        Collections.sort(cats, new Comparator<EggCategory>() {
            @Override
            public int compare(EggCategory a, EggCategory b) {
                return Integer.compare(a.order, b.order);
            }
        });
        final Set<String> found = store.found();
        final Set<String> revealed = store.revealed();
        final ArrayList<EggSection> out = new ArrayList<>();
        for (EggCategory c : cats) {
            final ArrayList<EggEntry> entries = new ArrayList<>();
            for (Egg e : cat.eggs()) {
                if (e.category.id.equals(c.id)) entries.add(new EggEntry(e, found.contains(e.id), revealed.contains(e.id)));
            }
            out.add(new EggSection(c, entries));
        }
        return out;
    }

    // endregion
}
