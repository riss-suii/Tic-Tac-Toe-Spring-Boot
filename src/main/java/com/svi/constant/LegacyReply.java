package com.svi.constant;

/** Plain-text replies of the old multiplayer endpoints. */
public enum LegacyReply {
    NOT_STARTED("[GAME NOT YET STARTED]"),
    ALREADY_STARTED("[GAME ALREADY STARTED]"),
    TAKEN("[TAKEN]"),
    MOVED("[MOVED]"),
    EXIT("[EXIT]"),
    NO_GAME("[NO GAME TO RESET]");

    private final String text;

    LegacyReply(String text) {
        this.text = text;
    }

    public String text() {
        return text;
    }
}
