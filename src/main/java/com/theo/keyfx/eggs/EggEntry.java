package com.theo.keyfx.eggs;

/** One egg in the menu, with its state. */
public final class EggEntry {
    public final Egg egg;
    public final boolean found;
    public final boolean revealed;

    EggEntry(Egg egg, boolean found, boolean revealed) {
        this.egg = egg;
        this.found = found;
        this.revealed = revealed;
    }

    /** Shown as a hint only, until found or revealed. */
    public boolean locked() {
        return !found && !revealed;
    }
}
