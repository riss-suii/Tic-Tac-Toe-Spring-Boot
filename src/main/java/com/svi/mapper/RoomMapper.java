package com.svi.mapper;

import com.svi.enums.ResponseMessage;
import com.svi.dto.response.shared.MessageResponse;
import com.svi.dto.response.room.RoomDto;
import com.svi.dto.response.room.RoomListResponse;
import com.svi.dto.response.room.RoomResponse;
import com.svi.dto.response.room.SeatResponse;
import com.svi.enums.GameStatus;
import com.svi.enums.Symbol;
import com.svi.model.Room;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RoomMapper {
    public RoomDto toDto(Room room, GameStatus status) {
        List<String> cells = room.cells().stream()
                .map(cell -> cell == null ? "" : cell.name())
                .toList();
        return new RoomDto(room.key(), room.started(), status, cells);
    }

    public SeatResponse toSeatResponse(String key, Symbol tile) {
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
