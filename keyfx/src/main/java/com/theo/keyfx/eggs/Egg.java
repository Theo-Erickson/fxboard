package com.theo.keyfx.eggs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** An easter egg: one or more trigger phrases, plus what the egg menu shows. Immutable. */
public final class Egg {
    public final String id;
    public final EggCategory category;
    /** The game or show, shown in the menu as a clue; null when there is none or it would give the trigger away. */
    public final String series;
    public final String name;
    public final String hint;
    public final List<EggTrigger> triggers;
    /** Only match at the start of the text or after a sentence end, for triggers short enough to turn up in chat. */
    public final boolean shortTrigger;
    /** An effect played when a reply is tapped, or null. */
    public final String tapFx;

    private Egg(Builder b) {
        id = b.id;
        category = b.category;
        series = b.series;
        name = b.name;
        hint = b.hint;
        triggers = Collections.unmodifiableList(new ArrayList<>(b.triggers));
        shortTrigger = b.shortTrigger;
        tapFx = b.tapFx;
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }

    public static final class Builder {
        private final String id;
        private EggCategory category;
        private String series, name, hint, tapFx;
        private final ArrayList<EggTrigger> triggers = new ArrayList<>();
        private boolean shortTrigger;

        private Builder(String id) {
            this.id = id;
        }

        public Builder category(EggCategory c) { category = c; return this; }
        public Builder series(String s) { series = s; return this; }
        public Builder name(String n) { name = n; return this; }
        public Builder hint(String h) { hint = h; return this; }
        public Builder trigger(EggTrigger t) { triggers.add(t); return this; }
        public Builder shortTrigger() { shortTrigger = true; return this; }
        public Builder tapFx(String fx) { tapFx = fx; return this; }

        public Egg build() {
            if (id == null || category == null || name == null || hint == null || triggers.isEmpty()) {
                throw new IllegalStateException("Egg " + id + " needs a category, name, hint and a trigger");
            }
            return new Egg(this);
        }
    }
}
