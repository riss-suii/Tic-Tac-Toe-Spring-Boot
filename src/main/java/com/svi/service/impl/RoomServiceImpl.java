package com.svi.service.impl;

import com.svi.constant.ErrorMessage;
import com.svi.constant.ResponseMessage;
import com.svi.dto.request.RoomMoveRequest;
import com.svi.dto.response.MessageResponse;
import com.svi.dto.response.RoomDto;
import com.svi.dto.response.RoomListResponse;
import com.svi.dto.response.RoomResponse;
import com.svi.dto.response.SeatResponse;
import com.svi.exception.GameRuleException;
import com.svi.exception.RecordNotFoundException;
import com.svi.mapper.RoomMapper;
import com.svi.model.GameStatus;
import com.svi.model.Room;
import com.svi.model.Symbols;
import com.svi.repository.RoomRepository;
import com.svi.service.BoardRules;
import com.svi.service.GameKeys;
import com.svi.service.RoomService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class RoomServiceImpl implements RoomService {
    private static final String LOBBY_TOPIC = "/topic/rooms";
    private static final String ROOM_TOPIC = "/topic/rooms/";

    private final RoomRepository repository;
    private final RoomMapper mapper;
    private final BoardRules rules;
    private final SimpMessagingTemplate broker;

    public RoomServiceImpl(RoomRepository repository, RoomMapper mapper, BoardRules rules,
                           SimpMessagingTemplate broker) {
        this.repository = repository;
        this.mapper = mapper;
        this.rules = rules;
        this.broker = broker;
    }

    @Override
    public synchronized SeatResponse join(String key) {
        String id = GameKeys.normalise(key);
        Room room = repository.findByKey(id).orElse(null);
        if (room == null) {
            Room created = new Room(id, false, "", rules.emptyCells());
            repository.save(created);
            publishRoom(created);
            publishLobby();
            return new SeatResponse(id, Symbols.X, ResponseMessage.ROOM_JOINED.text());
        }
        if (room.started()) {
            throw new GameRuleException(ErrorMessage.ROOM_FULL);
        }
        Room started = new Room(id, true, room.lastTile(), room.cells());
        repository.save(started);
        publishRoom(started);
        publishLobby();
        return new SeatResponse(id, Symbols.O, ResponseMessage.ROOM_JOINED.text());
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
        int index = rules.indexOf(request.row(), request.column());
        checkRules(room, index, request.tile());
        List<String> cells = new ArrayList<>(room.cells());
        cells.set(index, request.tile());
        Room updated = new Room(room.key(), true, request.tile(), List.copyOf(cells));
        repository.save(updated);
        publishRoom(updated);
        publishLobby();
        return new RoomResponse(toDto(updated), ResponseMessage.MOVE_ACCEPTED.text());
    }

    @Override
    public synchronized void delete(String key) {
        String id = GameKeys.normalise(key);
        if (!repository.delete(id)) {
            throw new RecordNotFoundException();
        }
        broker.convertAndSend(ROOM_TOPIC + id, new MessageResponse(ResponseMessage.ROOM_DELETED.text()));
        publishLobby();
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
        return repository.findByKey(GameKeys.normalise(key)).orElseThrow(RecordNotFoundException::new);
    }

    private RoomDto toDto(Room room) {
        return mapper.toDto(room, rules.status(room.cells()));
    }

    private void publishRoom(Room room) {
        broker.convertAndSend(ROOM_TOPIC + room.key(), toDto(room));
    }

    private void publishLobby() {
        broker.convertAndSend(LOBBY_TOPIC, list());
    }
}
