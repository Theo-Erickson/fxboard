package com.theo.keyfx.eggs;

import java.util.Collections;
import java.util.List;

/** One category of the menu, its eggs in catalog order. */
public final class EggSection {
    public final EggCategory category;
    public final List<EggEntry> entries;

    EggSection(EggCategory category, List<EggEntry> entries) {
        this.category = category;
        this.entries = Collections.unmodifiableList(entries);
    }
}
