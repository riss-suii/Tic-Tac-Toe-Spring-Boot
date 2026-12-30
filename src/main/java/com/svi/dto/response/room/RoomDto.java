package com.svi.dto.response.room;

import com.svi.enums.GameStatus;
import java.util.List;

public record RoomDto(String key, boolean started, GameStatus status, List<String> cells) {
}
