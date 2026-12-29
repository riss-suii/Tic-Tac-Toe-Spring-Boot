package com.svi.mapper;

import com.svi.constant.ResponseMessage;
import com.svi.dto.request.SaveMoveRequest;
import com.svi.dto.response.GameIdDto;
import com.svi.dto.response.GameListResponse;
import com.svi.dto.response.MoveDto;
import com.svi.dto.response.MoveListResponse;
import com.svi.dto.response.SaveMoveResponse;
import com.svi.model.GameStatus;
import com.svi.model.Move;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class MoveMapper {
    public Move toModel(SaveMoveRequest request) {
        return new Move(
                request.gameid().toLowerCase(Locale.ROOT),
                request.playerid().toLowerCase(Locale.ROOT),
                request.playerName().trim(),
                request.symbol(),
                request.location(),
                request.datesave());
    }

    public SaveMoveResponse toSaveMoveResponse(GameStatus status) {
        return new SaveMoveResponse(status, ResponseMessage.SAVED.text());
    }

    public MoveListResponse toMoveListResponse(List<MoveDto> moves, GameStatus status, int page, int size, long total) {
        return new MoveListResponse(moves, status, ResponseMessage.FOUND.text(), page, size, total);
    }

    public GameListResponse toGameListResponse(List<String> gameIds, int page, int size, long total) {
        return new GameListResponse(toGameIdDtos(gameIds), ResponseMessage.FOUND.text(), page, size, total);
    }

    public List<MoveDto> toDtos(List<Move> moves) {
        return moves.stream()
                .map(move -> new MoveDto(move.gameId(), move.playerId(), move.playerName(), move.symbol(),
                        move.location(), move.dateSave()))
                .toList();
    }

    public List<GameIdDto> toGameIdDtos(List<String> gameIds) {
        return gameIds.stream().map(GameIdDto::new).toList();
    }
}
