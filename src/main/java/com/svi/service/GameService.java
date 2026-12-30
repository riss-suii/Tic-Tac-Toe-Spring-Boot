package com.svi.service;

import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.MoveListResponse;
import com.svi.dto.response.SaveMoveResponse;
import java.util.UUID;

public interface GameService {
    SaveMoveResponse saveMove(SaveMoveRequest request);

    MoveListResponse getMoves(UUID gameId, int page, int size);
}
