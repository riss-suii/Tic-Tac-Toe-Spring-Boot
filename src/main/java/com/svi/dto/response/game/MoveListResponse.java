package com.svi.dto.response.game;

import com.svi.enums.GameStatus;
import java.util.List;

public record MoveListResponse(List<MoveDto> list, GameStatus status, String msg, int page, int size, long total) {
}
