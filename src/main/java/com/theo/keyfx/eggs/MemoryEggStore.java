package com.theo.keyfx.eggs;

import java.util.LinkedHashSet;
import java.util.Set;

/** An EggStore that forgets on restart, for tests and hosts without storage. */
public final class MemoryEggStore implements EggStore {
    private final LinkedHashSet<String> found = new LinkedHashSet<>();
    private final LinkedHashSet<String> revealed = new LinkedHashSet<>();

    public synchronized Set<String> found() { return new LinkedHashSet<>(found); }
    public synchronized Set<String> revealed() { return new LinkedHashSet<>(revealed); }
    public synchronized void markFound(String id) { found.add(id); }
    public synchronized void reveal(String id) { revealed.add(id); }
    public synchronized void hideAll() { revealed.clear(); }
    public synchronized void reset() { found.clear(); revealed.clear(); }
}
