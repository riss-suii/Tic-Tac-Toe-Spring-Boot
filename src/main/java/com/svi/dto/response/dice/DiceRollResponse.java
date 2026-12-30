package com.svi.dto.response.dice;

import com.svi.enums.RollStatus;

public record DiceRollResponse(String key, String tile, int round, RollStatus status, boolean xReady,
                               boolean oReady, long delayMs, long startAt, String msg) {
}
