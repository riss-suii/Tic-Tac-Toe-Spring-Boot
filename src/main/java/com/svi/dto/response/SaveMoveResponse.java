package com.svi.dto.response;

import com.svi.enums.GameStatus;

public record SaveMoveResponse(GameStatus status, String msg) {
}
