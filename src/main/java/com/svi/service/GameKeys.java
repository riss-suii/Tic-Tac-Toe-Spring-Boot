package com.svi.service;

import java.util.Locale;

/** Game keys are case-insensitive. */
public final class GameKeys {
    private GameKeys() {
    }

    public static String normalise(String key) {
        return key.toUpperCase(Locale.ROOT);
    }

    /** Identifies the short-lived data of one round of a game. */
    public static String roundId(String key, int round) {
        return normalise(key) + "#" + round;
    }
}
