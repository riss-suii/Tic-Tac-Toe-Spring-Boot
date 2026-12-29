package com.svi.service;

import com.svi.dto.response.GameListResponse;

public interface PlayerService {
    GameListResponse getGames(String playerId, int page, int size);
}
