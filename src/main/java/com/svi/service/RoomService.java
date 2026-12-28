package com.svi.service;

import com.svi.dto.request.RoomMoveRequest;
import com.svi.dto.response.RoomListResponse;
import com.svi.dto.response.RoomResponse;
import com.svi.dto.response.SeatResponse;

public interface RoomService {
    SeatResponse join(String key);

    RoomListResponse list();

    RoomResponse get(String key);

    RoomResponse move(String key, RoomMoveRequest request);

    void delete(String key);
}
