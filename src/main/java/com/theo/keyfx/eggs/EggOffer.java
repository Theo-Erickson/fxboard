package com.theo.keyfx.eggs;

/** What the suggestion bar should show for an egg. */
public final class EggOffer {
    /** The egg's id, or null when built from a tapped slot. */
    public final String eggId;
    public final String slot;
    /** A message across the bar (for example after a theme egg); taps on it do nothing. */
    public final boolean message;

    public EggOffer(String eggId, String slot, boolean message) {
        this.eggId = eggId;
        this.slot = slot;
        this.message = message;
    }

    /** For hosts that only kept the tapped slot's text. */
    public static EggOffer forSlot(String slot) {
        return new EggOffer(null, slot, false);
    }

    public static EggOffer message(String text) {
        return new EggOffer(null, text, true);
    }
}
