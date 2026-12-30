package com.svi.service;

import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.game.MoveListResponse;
import com.svi.dto.response.game.SaveMoveResponse;
import java.util.UUID;

public interface GameService {
    SaveMoveResponse saveMove(SaveMoveRequest request);

    MoveListResponse getMoves(UUID gameId, int page, int size);
}
