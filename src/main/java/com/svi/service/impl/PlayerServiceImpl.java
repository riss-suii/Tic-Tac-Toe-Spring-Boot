package com.svi.service.impl;

import com.svi.dto.response.GameListResponse;
import com.svi.exception.RecordNotFoundException;
import com.svi.mapper.MoveMapper;
import com.svi.model.Move;
import com.svi.repository.MoveRepository;
import com.svi.service.Page;
import com.svi.service.PlayerService;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class PlayerServiceImpl implements PlayerService {
    private final MoveRepository repository;
    private final MoveMapper mapper;

    public PlayerServiceImpl(MoveRepository repository, MoveMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public GameListResponse getGames(String playerId, int page, int size) {
        List<String> gameIds = repository.findGameIdsByPlayer(playerId.toLowerCase(Locale.ROOT));
        if (gameIds.isEmpty()) {
            throw new RecordNotFoundException();
        }
        Map<String, String> startDates = gameIds.stream()
                .distinct()
                .collect(Collectors.toMap(Function.identity(), this::startDate));
        List<String> ordered = startDates.keySet().stream()
                .sorted(Comparator.<String, String>comparing(startDates::get)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
        return mapper.toGameListResponse(Page.slice(ordered, page, size), page, size, ordered.size());
    }

    private String startDate(String gameId) {
        return repository.findByGame(gameId).stream()
                .map(Move::dateSave)
                .min(Comparator.naturalOrder())
                .orElse("");
    }
}
