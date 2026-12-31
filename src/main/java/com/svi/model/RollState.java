package com.svi.model;

import com.svi.enums.Symbol;

public record RollState(boolean xReady, boolean oReady, long startAtMillis, long touchedAtMillis, Symbol first) {
}
