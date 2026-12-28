package com.svi.dto.response;

import com.svi.model.GameStatus;

public record SaveMoveResponse(GameStatus status, String msg) {
}
