package com.svi.service.impl;

import com.svi.enums.ErrorMessage;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.game.MoveListResponse;
import com.svi.dto.response.game.SaveMoveResponse;
import com.svi.exception.GameRuleException;
import com.svi.exception.InvalidRequestException;
import com.svi.exception.RecordNotFoundException;
import com.svi.mapper.MoveMapper;
import com.svi.enums.GameStatus;
import com.svi.enums.Symbol;
import com.svi.model.Move;
import com.svi.repository.MoveRepository;
import com.svi.service.support.BoardRules;
import com.svi.service.GameService;
import com.svi.service.support.KeyedLocks;
import com.svi.service.support.Page;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class GameServiceImpl implements GameService {
    private final KeyedLocks locks = new KeyedLocks();
    private final MoveRepository repository;
    private final MoveMapper mapper;
    private final BoardRules rules;

    public GameServiceImpl(MoveRepository repository, MoveMapper mapper, BoardRules rules) {
        this.repository = repository;
        this.mapper = mapper;
        this.rules = rules;
    }

    @Override
    public SaveMoveResponse saveMove(SaveMoveRequest request) {
        Move move = mapper.toModel(request);
        if (move.gameId().equals(move.playerId())) {
            throw new InvalidRequestException();
        }
        synchronized (locks.lockFor(move.gameId())) {
            List<Move> moves = new ArrayList<>(repository.findByGame(move.gameId()));
            checkRules(moves, move);
            repository.save(move);
            moves.add(move);
            return mapper.toSaveMoveResponse(statusOf(moves));
        }
    }

    @Override
    public MoveListResponse getMoves(UUID gameId, int page, int size) {
        List<Move> moves = new ArrayList<>(repository.findByGame(gameId.toString()));
        if (moves.isEmpty()) {
            throw new RecordNotFoundException();
        }
        moves.sort(Comparator.comparing(Move::dateSave));
        List<Move> sliced = Page.slice(moves, page, size);
        return mapper.toMoveListResponse(mapper.toDtos(sliced), statusOf(moves), page, size, moves.size());
    }

    private void checkRules(List<Move> moves, Move next) {
        if (statusOf(moves) != GameStatus.IN_PROGRESS) {
            throw new GameRuleException(ErrorMessage.GAME_OVER);
        }
        if (moves.stream().anyMatch(move -> move.location() == next.location())) {
            throw new GameRuleException(ErrorMessage.CELL_OCCUPIED);
        }
        if (!moves.isEmpty() && moves.getLast().symbol().equals(next.symbol())) {
            throw new GameRuleException(ErrorMessage.NOT_YOUR_TURN);
        }
    }

    private GameStatus statusOf(List<Move> moves) {
        List<Symbol> cells = new ArrayList<>(rules.emptyCells());
        moves.forEach(move -> cells.set(move.location(), move.symbol()));
        return rules.status(cells);
    }
}
