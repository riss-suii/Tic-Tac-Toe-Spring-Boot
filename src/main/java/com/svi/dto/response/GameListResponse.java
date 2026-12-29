package com.svi.dto.response;

import java.util.List;

public record GameListResponse(List<GameIdDto> list, String msg, int page, int size, long total) {
}
