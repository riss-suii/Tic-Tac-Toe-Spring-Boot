package com.svi.model;

/** Stored ROLL presses of one key and round. */
public record RollState(boolean xReady, boolean oReady, long startAtMillis, long touchedAtMillis) {
}
