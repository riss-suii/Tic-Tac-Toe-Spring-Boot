package com.svi.service.impl;

import com.svi.constant.ErrorMessage;
import com.svi.constant.LegacyReply;
import com.svi.dto.request.RoomMoveRequest;
import com.svi.dto.response.RoomDto;
import com.svi.exception.GameRuleException;
import com.svi.exception.RecordNotFoundException;
import com.svi.service.MultiplayerService;
import com.svi.service.RoomService;
import org.springframework.stereotype.Service;

@Service
public class MultiplayerServiceImpl implements MultiplayerService {
    private final RoomService rooms;

    public MultiplayerServiceImpl(RoomService rooms) {
        this.rooms = rooms;
    }

    @Override
    public String createGame(String key) {
        try {
            return rooms.join(key).tile();
        } catch (GameRuleException e) {
            return LegacyReply.ALREADY_STARTED.text();
        }
    }

    @Override
    public String move(String key, String tile, int y, int x) {
        try {
            rooms.move(key, new RoomMoveRequest(tile, y, x));
            return LegacyReply.MOVED.text();
        } catch (RecordNotFoundException e) {
            return LegacyReply.NOT_STARTED.text();
        } catch (GameRuleException e) {
            return e.reason() == ErrorMessage.ROOM_NOT_STARTED
                    ? LegacyReply.NOT_STARTED.text() : LegacyReply.TAKEN.text();
        }
    }

    @Override
    public String reset(String key) {
        try {
            rooms.delete(key);
            return LegacyReply.EXIT.text();
        } catch (RecordNotFoundException e) {
            return LegacyReply.NO_GAME.text();
        }
    }

    @Override
    public String check(String key) {
        try {
            return String.valueOf(rooms.get(key).room().started());
        } catch (RecordNotFoundException e) {
            return String.valueOf(false);
        }
    }

    @Override
    public String board(String key) {
        try {
            RoomDto room = rooms.get(key).room();
            return room.started() ? String.join(":", room.cells()) : LegacyReply.NOT_STARTED.text();
        } catch (RecordNotFoundException e) {
            return LegacyReply.NOT_STARTED.text();
        }
    }
}
