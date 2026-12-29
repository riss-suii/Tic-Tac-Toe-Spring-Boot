package com.svi.dto.response;

import com.svi.model.GameStatus;
import java.util.List;

public record MoveListResponse(List<MoveDto> list, GameStatus status, String msg, int page, int size, long total) {
}
