package com.svi.dto.response.game;

import com.svi.enums.GameStatus;

public record SaveMoveResponse(GameStatus status, String msg) {
}
