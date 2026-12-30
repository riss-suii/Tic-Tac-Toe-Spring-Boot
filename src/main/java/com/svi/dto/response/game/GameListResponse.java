package com.svi.dto.response.game;

import java.util.List;

public record GameListResponse(List<GameIdDto> list, String msg, int page, int size, long total) {
}
