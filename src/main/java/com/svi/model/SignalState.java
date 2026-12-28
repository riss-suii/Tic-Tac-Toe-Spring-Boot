package com.svi.model;

import java.util.Set;

public record SignalState(Set<String> rematch, Set<String> leave, long touchedAtMillis) {
}
