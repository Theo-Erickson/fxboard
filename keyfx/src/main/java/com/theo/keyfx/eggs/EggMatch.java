package com.theo.keyfx.eggs;

/** An egg whose trigger the text ends with. */
public final class EggMatch {
    public final Egg egg;
    public final EggTrigger trigger;
    /** Characters at the end of the raw text that belong to the trigger, trailing spaces and punctuation included. */
    public final int rawLength;

    EggMatch(Egg egg, EggTrigger trigger, int rawLength) {
        this.egg = egg;
        this.trigger = trigger;
        this.rawLength = rawLength;
    }
}
