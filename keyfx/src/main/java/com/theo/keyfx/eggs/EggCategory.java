package com.theo.keyfx.eggs;

/** A section of the egg menu. A class rather than an enum so hosts can add their own. */
public final class EggCategory {
    public static final EggCategory VIDEO_GAMES = new EggCategory("video_games", "Video games", 0);
    public static final EggCategory TECHNOLOGY = new EggCategory("technology", "Technology", 1);
    public static final EggCategory MAKER = new EggCategory("maker", "Maker and crafting", 2);
    public static final EggCategory MEDIA = new EggCategory("media", "Popular media", 3);

    public final String id;
    public final String title;
    /** Lower sorts first in the menu. */
    public final int order;

    public EggCategory(String id, String title, int order) {
        if (id == null || title == null) throw new IllegalArgumentException("id and title");
        this.id = id;
        this.title = title;
        this.order = order;
    }
}
