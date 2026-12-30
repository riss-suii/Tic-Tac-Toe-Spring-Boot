package com.svi.service;

import com.svi.dto.request.RoomMoveRequest;
import com.svi.dto.response.room.RoomListResponse;
import com.svi.dto.response.room.RoomResponse;
import com.svi.dto.response.room.SeatResponse;

public interface RoomService {
    SeatResponse join(String key);

    RoomListResponse list(int page, int size);

    RoomResponse get(String key);

    RoomResponse move(String key, RoomMoveRequest request);

    void delete(String key);
}
