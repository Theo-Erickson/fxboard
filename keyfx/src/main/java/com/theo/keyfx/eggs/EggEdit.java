package com.theo.keyfx.eggs;

/** What a tap on an egg does to the text. Hosts apply it with their own input code. */
public final class EggEdit {
    public final String eggId;
    /** Characters before the cursor to delete first. */
    public final int deleteBefore;
    /** Text to type after deleting, with any leading space already included, or null. */
    public final String text;
    /** Host action id to run, or null. */
    public final String action;
    /** Short message to show, or null. */
    public final String toast;

    EggEdit(String eggId, int deleteBefore, String text, String action, String toast) {
        this.eggId = eggId;
        this.deleteBefore = deleteBefore;
        this.text = text;
        this.action = action;
        this.toast = toast;
    }

    /** True when text was typed, so hosts can set their space state as after a picked suggestion. */
    public boolean replyCommitted() {
        return text != null;
    }
}
