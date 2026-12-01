package com.theo.keyfx;

import android.os.Handler;
import android.os.Looper;

import com.theo.keyfx.eggs.EggEngine;

/**
 * Easter eggs inside keyfx: feeds typed events to the egg engine so effect eggs work in every
 * host, puts the tell on the enter key through KeyLook.label, and plays egg effects. The eggs
 * settings section lives in KeyFx itself.
 */
final class EggFx extends FxModule {
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable redraw = new Runnable() {
        @Override
        public void run() {
            fx.redrawKeys();
        }
    };

    EggFx(KeyFx fx) {
        super(fx);
    }

    static Section[] sections() {
        return new Section[0];
    }

    /** The tell started: draw the egg now, and the normal label once it ends. Any thread. */
    void tellStarted() {
        main.removeCallbacks(redraw);
        main.post(redraw);
        main.postDelayed(redraw, EggEngine.TELL_MS + 50);
    }

    /** Plays an egg effect by id. Effects arrive in a later plan; unknown ids do nothing. */
    void play(String id) {
    }

    @Override
    public void look(FxKey k, KeyLook out, long t) {
        if (k.type == FxKey.ENTER && fx.eggs().tellActive()) out.label = EggEngine.TELL_GLYPH;
    }

    @Override
    public void onKeyTyped(FxKey k, String glyph, float x) {
        fx.eggs().typed(glyph);
    }

    @Override
    public void onDeleteTap(FxKey k, FxLetter[] letters) {
        // The host couldn't say what went, so the buffer can't be trusted any more
        if (letters == null || letters.length == 0) {
            fx.eggs().reset();
            return;
        }
        // The engine counts UTF-16 chars, so add up glyph lengths, not glyphs
        int n = 0;
        for (FxLetter l : letters) n += l.ch != null ? l.ch.length() : 1;
        fx.eggs().deleted(n);
    }

    @Override
    public void onDeleteHoldLetter(FxLetter l) {
        fx.eggs().deleted(l != null && l.ch != null ? l.ch.length() : 1);
    }

    @Override
    public void onSwipeWord(String word) {
        fx.eggs().swiped(word);
    }

    @Override
    public void onCursorMode(boolean on, float x, float y) {
        if (on) fx.eggs().cursorMoved();
    }

    @Override
    public void onCursorStep(int dx, int dy) {
        fx.eggs().cursorMoved();
    }
}
