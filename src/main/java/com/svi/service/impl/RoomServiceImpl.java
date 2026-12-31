package com.svi.service.impl;

import com.svi.enums.ErrorMessage;
import com.svi.enums.ResponseMessage;
import com.svi.dto.request.RoomMoveRequest;
import com.svi.dto.response.room.RoomDto;
import com.svi.dto.response.room.RoomListResponse;
import com.svi.dto.response.room.RoomResponse;
import com.svi.dto.response.room.SeatResponse;
import com.svi.exception.GameRuleException;
import com.svi.exception.RecordNotFoundException;
import com.svi.mapper.RoomMapper;
import com.svi.enums.GameStatus;
import com.svi.config.LobbySubscriptionTracker;
import com.svi.enums.Symbol;
import com.svi.model.Room;
import com.svi.repository.RoomRepository;
import com.svi.service.support.BoardRules;
import com.svi.service.support.GameKeys;
import com.svi.service.support.KeyedLocks;
import com.svi.service.support.Page;
import com.svi.service.RoomService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class RoomServiceImpl implements RoomService {
    private static final String LOBBY_TOPIC = "/topic/rooms";
    private static final String ROOM_TOPIC = "/topic/rooms/";

    private final KeyedLocks locks = new KeyedLocks();
    private final Object lobbyLock = new Object();
    private final RoomRepository repository;
    private final RoomMapper mapper;
    private final BoardRules rules;
    private final SimpMessagingTemplate broker;
    private final LobbySubscriptionTracker lobbySubscribers;

    public RoomServiceImpl(RoomRepository repository, RoomMapper mapper, BoardRules rules,
                           SimpMessagingTemplate broker, LobbySubscriptionTracker lobbySubscribers) {
        this.repository = repository;
        this.mapper = mapper;
        this.rules = rules;
        this.broker = broker;
        this.lobbySubscribers = lobbySubscribers;
    }

    @Override
    public SeatResponse join(String key) {
        String id = GameKeys.normalise(key);
        synchronized (locks.lockFor(id)) {
            Room room = repository.findByKey(id).orElse(null);
            if (room == null) {
                Room created = new Room(id, false, null, rules.emptyCells());
                repository.save(created);
                publishRoom(created);
                publishLobby();
                return mapper.toSeatResponse(id, Symbol.X);
            }
            if (room.started()) {
                throw new GameRuleException(ErrorMessage.ROOM_FULL);
            }
            Room started = new Room(id, true, room.lastTile(), room.cells());
            repository.save(started);
            publishRoom(started);
            publishLobby();
            return mapper.toSeatResponse(id, Symbol.O);
        }
    }

    @Override
    public RoomListResponse list(int page, int size) {
        List<RoomDto> rooms = allRoomDtos();
        return mapper.toRoomListResponse(Page.slice(rooms, page, size), page, size, rooms.size());
    }

    @Override
    public RoomResponse get(String key) {
        return mapper.toRoomResponse(toDto(find(key)), ResponseMessage.FOUND);
    }

    @Override
    public RoomResponse move(String key, RoomMoveRequest request) {
        synchronized (locks.lockFor(GameKeys.normalise(key))) {
            Room room = find(key);
            int index = rules.indexOf(request.row(), request.column());
            checkRules(room, index, request.tile());
            List<Symbol> cells = new ArrayList<>(room.cells());
            cells.set(index, request.tile());
            Room updated = new Room(room.key(), true, request.tile(), Collections.unmodifiableList(cells));
            repository.save(updated);
            publishRoom(updated);
            publishLobby();
            return mapper.toRoomResponse(toDto(updated), ResponseMessage.MOVE_ACCEPTED);
        }
    }

    @Override
    public void delete(String key) {
        String id = GameKeys.normalise(key);
        synchronized (locks.lockFor(id)) {
            if (!repository.delete(id)) {
                throw new RecordNotFoundException();
            }
            broker.convertAndSend(ROOM_TOPIC + id, mapper.toRoomDeletedResponse());
            publishLobby();
        }
    }

    private void checkRules(Room room, int index, Symbol tile) {
        if (!room.started()) {
            throw new GameRuleException(ErrorMessage.ROOM_NOT_STARTED);
        }
        if (rules.status(room.cells()) != GameStatus.IN_PROGRESS) {
            throw new GameRuleException(ErrorMessage.GAME_OVER);
        }
        if (room.cells().get(index) != null) {
            throw new GameRuleException(ErrorMessage.CELL_OCCUPIED);
        }
        if (room.lastTile() == tile) {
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

    private List<RoomDto> allRoomDtos() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    private void publishLobby() {
        if (!lobbySubscribers.hasLobbySubscribers()) {
            return;
        }
        synchronized (lobbyLock) {
            List<RoomDto> rooms = allRoomDtos();
            broker.convertAndSend(LOBBY_TOPIC, mapper.toRoomListResponse(rooms, 0, rooms.size(), rooms.size()));
        }
    }
}
