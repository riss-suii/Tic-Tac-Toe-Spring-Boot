package com.svi.mapper;

import com.svi.dto.response.RoomDto;
import com.svi.model.GameStatus;
import com.svi.model.Room;
import org.springframework.stereotype.Component;

@Component
public class RoomMapper {
    public RoomDto toDto(Room room, GameStatus status) {
        return new RoomDto(room.key(), room.started(), status, room.cells());
    }
}
