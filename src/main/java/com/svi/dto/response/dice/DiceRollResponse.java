package com.svi.dto.response.dice;

import com.svi.enums.RollStatus;
import com.svi.enums.Symbol;

public record DiceRollResponse(String key, Symbol tile, int round, RollStatus status, boolean xReady,
                               boolean oReady, long delayMs, long startAt, Symbol first, String msg) {
}
