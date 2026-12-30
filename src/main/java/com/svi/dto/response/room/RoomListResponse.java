package com.svi.dto.response.room;

import java.util.List;

public record RoomListResponse(List<RoomDto> list, String msg, int page, int size, long total) {
}
