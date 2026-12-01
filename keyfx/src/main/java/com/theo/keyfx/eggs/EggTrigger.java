package com.theo.keyfx.eggs;

/** One phrase that shows an egg, and what a tap on it does. */
public final class EggTrigger {
    /** A tap types the reply after what was typed. */
    public static final int REPLY = 0;
    /** A tap deletes the typed phrase and types the reply in its place. */
    public static final int REPLACE = 1;
    /** A tap deletes the typed phrase and asks the host to run an action. */
    public static final int ACTION = 2;
    /** Plays an effect when the word is finished, and again when tapped. Types nothing. */
    public static final int EFFECT = 3;

    public final int kind;
    /** Lowercase, no apostrophes, single spaces (see EggMatcher.normalize). */
    public final String phrase;
    /** What the suggestion bar shows. */
    public final String slot;
    /** What a tap types (REPLY and REPLACE), or null. */
    public final String text;
    /** The host action id (ACTION), or null. */
    public final String action;
    /** The effect id (EFFECT), or null. */
    public final String fx;
    /** A short message the host shows after a tap, or null. */
    public final String toast;

    private EggTrigger(int kind, String phrase, String slot, String text, String action, String fx, String toast) {
        if (phrase == null || phrase.isEmpty() || !phrase.equals(EggMatcher.normalize(phrase).text)) {
            throw new IllegalArgumentException("phrase must be non-empty and normalized: " + phrase);
        }
        if (slot == null) throw new IllegalArgumentException("slot");
        this.kind = kind;
        this.phrase = phrase;
        this.slot = slot;
        this.text = text;
        this.action = action;
        this.fx = fx;
        this.toast = toast;
    }

    public static EggTrigger reply(String phrase, String slot) {
        return new EggTrigger(REPLY, phrase, slot, slot, null, null, null);
    }

    public static EggTrigger reply(String phrase, String slot, String text) {
        return new EggTrigger(REPLY, phrase, slot, text, null, null, null);
    }

    public static EggTrigger replace(String phrase, String slot) {
        return new EggTrigger(REPLACE, phrase, slot, slot, null, null, null);
    }

    /** actionId may be null for a trigger that only deletes the phrase and shows a toast. */
    public static EggTrigger action(String phrase, String slot, String actionId) {
        return new EggTrigger(ACTION, phrase, slot, null, actionId, null, null);
    }

    public static EggTrigger effect(String phrase, String slot, String fxId) {
        return new EggTrigger(EFFECT, phrase, slot, null, null, fxId, null);
    }

    /** A copy that also shows this toast after a tap. */
    public EggTrigger toast(String message) {
        return new EggTrigger(kind, phrase, slot, text, action, fx, message);
    }

    public boolean typesText() {
        return kind == REPLY || kind == REPLACE;
    }

    public boolean deletesTrigger() {
        return kind == REPLACE || kind == ACTION;
    }
}
