package com.theo.keyfx;

import android.content.SharedPreferences;

import com.theo.keyfx.eggs.EggStore;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Found and revealed eggs in keyfx's preferences, next to its settings. */
final class PrefsEggStore implements EggStore {
    static final String FOUND = "eggs.found";
    static final String REVEALED = "eggs.revealed";
    private final SharedPreferences prefs;

    PrefsEggStore(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    private Set<String> read(String key) {
        return new HashSet<>(prefs.getStringSet(key, Collections.<String>emptySet()));
    }

    @Override public Set<String> found() { return read(FOUND); }
    @Override public Set<String> revealed() { return read(REVEALED); }

    @Override public synchronized void markFound(String id) {
        final Set<String> s = found();
        if (s.add(id)) prefs.edit().putStringSet(FOUND, s).apply();
    }

    @Override public synchronized void reveal(String id) {
        final Set<String> s = revealed();
        if (s.add(id)) prefs.edit().putStringSet(REVEALED, s).apply();
    }

    @Override public synchronized void hideAll() {
        prefs.edit().remove(REVEALED).apply();
    }

    @Override public synchronized void reset() {
        prefs.edit().remove(FOUND).remove(REVEALED).apply();
    }
}
