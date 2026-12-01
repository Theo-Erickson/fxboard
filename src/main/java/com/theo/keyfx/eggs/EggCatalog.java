package com.theo.keyfx.eggs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * An ordered list of eggs, in menu order. Immutable: add and remove return a new catalog, so a
 * catalog can be shared between threads. keyfx starts with an empty one; hosts opt in to
 * defaults(), add their own, or both.
 */
public final class EggCatalog {
    private static final EggCatalog EMPTY = new EggCatalog(new ArrayList<Egg>());
    private final List<Egg> eggs;

    private EggCatalog(List<Egg> eggs) {
        this.eggs = Collections.unmodifiableList(eggs);
    }

    public static EggCatalog empty() {
        return EMPTY;
    }

    /** FXboard's eggs. */
    public static EggCatalog defaults() {
        return DefaultEggs.CATALOG;
    }

    /** A catalog with this egg added at the end, or in place of an egg with the same id. */
    public EggCatalog add(Egg egg) {
        if (egg == null) throw new IllegalArgumentException("egg");
        final ArrayList<Egg> out = new ArrayList<>(eggs);
        for (int i = 0; i < out.size(); i++) {
            if (out.get(i).id.equals(egg.id)) {
                out.set(i, egg);
                return new EggCatalog(out);
            }
        }
        out.add(egg);
        return new EggCatalog(out);
    }

    /** A catalog without the egg with this id. */
    public EggCatalog remove(String id) {
        final ArrayList<Egg> out = new ArrayList<>();
        for (Egg e : eggs) if (!e.id.equals(id)) out.add(e);
        return new EggCatalog(out);
    }

    public Egg get(String id) {
        for (Egg e : eggs) if (e.id.equals(id)) return e;
        return null;
    }

    public List<Egg> eggs() {
        return eggs;
    }

    public int size() {
        return eggs.size();
    }
}
