package com.svi.dto.response;

import com.svi.model.GameStatus;
import java.util.List;

public record RoomDto(String key, boolean started, GameStatus status, List<String> cells) {
}
