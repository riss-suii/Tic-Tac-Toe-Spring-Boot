package com.svi.model;

import java.util.Set;

/** Stored rematch and leave signals of one key and round. */
public record SignalState(Set<String> rematch, Set<String> leave, long touchedAtMillis) {
}
