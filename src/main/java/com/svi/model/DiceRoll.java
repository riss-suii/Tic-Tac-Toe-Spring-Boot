package com.svi.model;

public record DiceRoll(boolean xReady, boolean oReady, long delayMs, long startAtMillis) {
    public RollStatus status() {
        return xReady && oReady ? RollStatus.GO : RollStatus.WAIT;
    }
}
