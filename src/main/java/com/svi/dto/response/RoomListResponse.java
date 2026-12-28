package com.svi.dto.response;

import java.util.List;

public record RoomListResponse(List<RoomDto> list, String msg) {
}
