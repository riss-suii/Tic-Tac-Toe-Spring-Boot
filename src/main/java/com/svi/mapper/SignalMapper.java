package com.svi.mapper;

import com.svi.constant.ResponseMessage;
import com.svi.dto.response.SignalResponse;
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
