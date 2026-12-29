package com.svi.mapper;

import com.svi.constant.ResponseMessage;
import com.svi.dto.response.DiceRollResponse;
import com.svi.model.RollState;
import com.svi.model.RollStatus;
import org.springframework.stereotype.Component;

@Component
public class DiceRollMapper {
    public DiceRollResponse toResponse(String key, String tile, int round, RollState state, long delayMs) {
        RollStatus status = state.xReady() && state.oReady() ? RollStatus.GO : RollStatus.WAIT;
        ResponseMessage message = status == RollStatus.GO
                ? ResponseMessage.DICE_READY : ResponseMessage.DICE_WAITING;
        return new DiceRollResponse(key, tile, round, status, state.xReady(), state.oReady(),
                delayMs, state.startAtMillis(), message.text());
    }
}
