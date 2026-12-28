package com.svi.service.impl;

import com.svi.constant.ErrorMessage;
import com.svi.constant.ResponseMessage;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.MoveListResponse;
import com.svi.dto.response.SaveMoveResponse;
import com.svi.exception.GameRuleException;
import com.svi.exception.InvalidRequestException;
import com.svi.exception.RecordNotFoundException;
import com.svi.mapper.MoveMapper;
import com.svi.model.GameStatus;
import com.svi.model.Move;
import com.svi.repository.MoveRepository;
import com.svi.service.BoardRules;
import com.svi.service.GameService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class GameServiceImpl implements GameService {
    private final MoveRepository repository;
    private final MoveMapper mapper;
    private final BoardRules rules;

    public GameServiceImpl(MoveRepository repository, MoveMapper mapper, BoardRules rules) {
        this.repository = repository;
        this.mapper = mapper;
        this.rules = rules;
    }

    @Override
    public synchronized SaveMoveResponse saveMove(SaveMoveRequest request) {
        Move move = mapper.toModel(request);
        if (move.gameId().equals(move.playerId())) {
            throw new InvalidRequestException();
        }
        List<Move> moves = new ArrayList<>(repository.findByGame(move.gameId()));
        checkRules(moves, move);
        repository.save(move);
        moves.add(move);
        return new SaveMoveResponse(statusOf(moves), ResponseMessage.SAVED.text());
    }

    @Override
    public MoveListResponse getMoves(String gameId) {
        List<Move> moves = new ArrayList<>(repository.findByGame(gameId.toLowerCase(Locale.ROOT)));
        if (moves.isEmpty()) {
            throw new RecordNotFoundException();
        }
        moves.sort(Comparator.comparing(Move::dateSave));
        return new MoveListResponse(mapper.toDtos(moves), statusOf(moves), ResponseMessage.FOUND.text());
    }

    /** Either symbol may start (the dice decide), then the two take turns. */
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
        List<String> cells = new ArrayList<>(Collections.nCopies(BoardRules.SIZE * BoardRules.SIZE, ""));
        moves.forEach(move -> cells.set(move.location(), move.symbol()));
        return rules.status(cells);
    }
}
