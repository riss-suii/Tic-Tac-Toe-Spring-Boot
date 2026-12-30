package com.svi.service.support;

import java.util.Locale;

public final class GameKeys {
    private GameKeys() {
    }

    public static String normalise(String key) {
        return key.toUpperCase(Locale.ROOT);
    }

    public static String roundId(String key, int round) {
        return normalise(key) + "#" + round;
    }
}
