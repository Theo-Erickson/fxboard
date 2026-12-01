package com.theo.keyfx.eggs;

import java.util.Set;

/** Which eggs were found and which were revealed from the menu. Implementations return copies. */
public interface EggStore {
    Set<String> found();
    Set<String> revealed();
    void markFound(String id);
    void reveal(String id);
    /** Clears revealed, keeps found. */
    void hideAll();
    /** Clears both. */
    void reset();
}
