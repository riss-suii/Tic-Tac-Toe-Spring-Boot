package com.svi.model;

public record RollState(boolean xReady, boolean oReady, long startAtMillis, long touchedAtMillis) {
}
