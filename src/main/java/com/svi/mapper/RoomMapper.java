package com.svi.mapper;

import com.svi.constant.ResponseMessage;
import com.svi.dto.response.MessageResponse;
import com.svi.dto.response.RoomDto;
import com.svi.dto.response.RoomListResponse;
import com.svi.dto.response.RoomResponse;
import com.svi.dto.response.SeatResponse;
import com.svi.model.GameStatus;
import com.svi.model.Room;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RoomMapper {
    public RoomDto toDto(Room room, GameStatus status) {
        return new RoomDto(room.key(), room.started(), status, room.cells());
    }

    public SeatResponse toSeatResponse(String key, String tile) {
        return new SeatResponse(key, tile, ResponseMessage.ROOM_JOINED.text());
    }

    public RoomResponse toRoomResponse(RoomDto room, ResponseMessage message) {
        return new RoomResponse(room, message.text());
    }

    public RoomListResponse toRoomListResponse(List<RoomDto> rooms, int page, int size, long total) {
        return new RoomListResponse(rooms, ResponseMessage.FOUND.text(), page, size, total);
    }

    public MessageResponse toRoomDeletedResponse() {
        return new MessageResponse(ResponseMessage.ROOM_DELETED.text(), ResponseMessage.ROOM_DELETED.name());
    }
}
