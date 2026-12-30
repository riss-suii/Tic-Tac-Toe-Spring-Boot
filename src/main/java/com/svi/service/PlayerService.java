package com.svi.service;

import com.svi.dto.response.game.GameListResponse;
import java.util.UUID;

public interface PlayerService {
    GameListResponse getGames(UUID playerId, int page, int size);
}
