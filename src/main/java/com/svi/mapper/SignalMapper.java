package com.svi.mapper;

import com.svi.enums.ResponseMessage;
import com.svi.dto.response.signal.SignalResponse;
import com.svi.model.SignalState;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class SignalMapper {
    public SignalResponse toResponse(String key, int round, SignalState state, ResponseMessage message) {
        return new SignalResponse(key, round, List.copyOf(state.rematch()), List.copyOf(state.leave()),
                message.text());
    }
}
