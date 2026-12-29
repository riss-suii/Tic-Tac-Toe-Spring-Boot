package com.svi.service;

import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.MoveListResponse;
import com.svi.dto.response.SaveMoveResponse;

public interface GameService {
    SaveMoveResponse saveMove(SaveMoveRequest request);

    MoveListResponse getMoves(String gameId, int page, int size);
}
