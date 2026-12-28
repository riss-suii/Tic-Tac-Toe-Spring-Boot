package com.svi.mapper;

import com.svi.constant.ResponseMessage;
import com.svi.dto.response.DiceRollResponse;
import com.svi.model.DiceRoll;
import com.svi.model.RollStatus;
import org.springframework.stereotype.Component;

@Component
public class DiceRollMapper {
    public DiceRollResponse toResponse(String key, String tile, int round, DiceRoll roll) {
        ResponseMessage message = roll.status() == RollStatus.GO
                ? ResponseMessage.DICE_READY : ResponseMessage.DICE_WAITING;
        return new DiceRollResponse(key, tile, round, roll.status(), roll.xReady(), roll.oReady(),
                roll.delayMs(), roll.startAtMillis(), message.text());
    }
}
