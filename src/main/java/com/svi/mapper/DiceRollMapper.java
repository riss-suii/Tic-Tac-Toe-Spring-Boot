package com.svi.mapper;

import com.svi.enums.ResponseMessage;
import com.svi.dto.response.dice.DiceRollResponse;
import com.svi.model.RollState;
import com.svi.enums.RollStatus;
import com.svi.enums.Symbol;
import org.springframework.stereotype.Component;

@Component
public class DiceRollMapper {
    public DiceRollResponse toResponse(String key, Symbol tile, int round, RollState state, long delayMs) {
        RollStatus status = state.xReady() && state.oReady() ? RollStatus.GO : RollStatus.WAIT;
        ResponseMessage message = status == RollStatus.GO
                ? ResponseMessage.DICE_READY : ResponseMessage.DICE_WAITING;
        return new DiceRollResponse(key, tile, round, status, state.xReady(), state.oReady(),
                delayMs, state.startAtMillis(), state.first(), message.text());
    }
}
