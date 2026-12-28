package com.svi.service.impl;

import com.svi.constant.ErrorMessage;
import com.svi.constant.ResponseMessage;
import com.svi.dto.request.RoomMoveRequest;
import com.svi.dto.response.RoomDto;
import com.svi.dto.response.RoomListResponse;
import com.svi.dto.response.RoomResponse;
import com.svi.dto.response.SeatResponse;
import com.svi.exception.GameRuleException;
import com.svi.exception.RecordNotFoundException;
import com.svi.mapper.RoomMapper;
import com.svi.model.GameStatus;
import com.svi.model.Room;
import com.svi.repository.RoomRepository;
import com.svi.service.BoardRules;
import com.svi.service.RoomService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class RoomServiceImpl implements RoomService {
    private final RoomRepository repository;
    private final RoomMapper mapper;
    private final BoardRules rules;

    public RoomServiceImpl(RoomRepository repository, RoomMapper mapper, BoardRules rules) {
        this.repository = repository;
        this.mapper = mapper;
        this.rules = rules;
    }

    @Override
    public synchronized SeatResponse join(String key) {
        String id = normalise(key);
        Room room = repository.findByKey(id).orElse(null);
        if (room == null) {
            repository.save(new Room(id, false, "",
                    Collections.nCopies(BoardRules.SIZE * BoardRules.SIZE, "")));
            return new SeatResponse(id, "X", ResponseMessage.ROOM_JOINED.text());
        }
        if (room.started()) {
            throw new GameRuleException(ErrorMessage.ROOM_FULL);
        }
        repository.save(new Room(id, true, room.lastTile(), room.cells()));
        return new SeatResponse(id, "O", ResponseMessage.ROOM_JOINED.text());
    }

    @Override
    public RoomListResponse list() {
        List<RoomDto> rooms = repository.findAll().stream().map(this::toDto).toList();
        return new RoomListResponse(rooms, ResponseMessage.FOUND.text());
    }

    @Override
    public RoomResponse get(String key) {
        return new RoomResponse(toDto(find(key)), ResponseMessage.FOUND.text());
    }

    @Override
    public synchronized RoomResponse move(String key, RoomMoveRequest request) {
        Room room = find(key);
        int index = request.row() * BoardRules.SIZE + request.column();
        checkRules(room, index, request.tile());
        List<String> cells = new ArrayList<>(room.cells());
        cells.set(index, request.tile());
        Room updated = new Room(room.key(), true, request.tile(), List.copyOf(cells));
        repository.save(updated);
        return new RoomResponse(toDto(updated), ResponseMessage.MOVE_ACCEPTED.text());
    }

    @Override
    public synchronized void delete(String key) {
        if (!repository.delete(normalise(key))) {
            throw new RecordNotFoundException();
        }
    }

    private void checkRules(Room room, int index, String tile) {
        if (!room.started()) {
            throw new GameRuleException(ErrorMessage.ROOM_NOT_STARTED);
        }
        if (rules.status(room.cells()) != GameStatus.IN_PROGRESS) {
            throw new GameRuleException(ErrorMessage.GAME_OVER);
        }
        if (!room.cells().get(index).isEmpty()) {
            throw new GameRuleException(ErrorMessage.CELL_OCCUPIED);
        }
        if (room.lastTile().equals(tile)) {
            throw new GameRuleException(ErrorMessage.NOT_YOUR_TURN);
        }
    }

    private Room find(String key) {
        return repository.findByKey(normalise(key)).orElseThrow(RecordNotFoundException::new);
    }

    private RoomDto toDto(Room room) {
        return mapper.toDto(room, rules.status(room.cells()));
    }

    private static String normalise(String key) {
        return key.toUpperCase(Locale.ROOT);
    }
}
