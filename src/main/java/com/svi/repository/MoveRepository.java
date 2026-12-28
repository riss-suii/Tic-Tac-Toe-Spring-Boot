package com.svi.repository;

import com.svi.model.Move;
import java.util.List;

public interface MoveRepository {
    boolean isAvailable();

    void save(Move move);

    List<Move> findByGame(String gameId);

    List<String> findGameIdsByPlayer(String playerId);
}
