package com.svi.service.impl;

import com.svi.constant.ResponseMessage;
import com.svi.dto.request.SignalRequest;
import com.svi.dto.response.SignalResponse;
import com.svi.mapper.SignalMapper;
import com.svi.model.SignalState;
import com.svi.repository.SignalRepository;
import com.svi.service.GameKeys;
import com.svi.service.SignalService;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.stereotype.Service;

@Service
public class SignalServiceImpl implements SignalService {
    private static final long SIGNAL_TTL_MS = 10L * 60 * 1000;

    private final SignalRepository repository;
    private final SignalMapper mapper;

    public SignalServiceImpl(SignalRepository repository, SignalMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public synchronized SignalResponse rematch(String key, SignalRequest request) {
        SignalState state = current(key, request.round());
        state.rematch().add(request.playerid().toLowerCase(Locale.ROOT));
        return store(key, request.round(), state);
    }

    @Override
    public synchronized SignalResponse leave(String key, SignalRequest request) {
        SignalState state = current(key, request.round());
        state.leave().add(request.playerid().toLowerCase(Locale.ROOT));
        return store(key, request.round(), state);
    }

    @Override
    public synchronized SignalResponse signals(String key, int round) {
        return mapper.toResponse(GameKeys.normalise(key), round, current(key, round), ResponseMessage.SIGNALS_FOUND);
    }

    private SignalState current(String key, int round) {
        long now = System.currentTimeMillis();
        repository.deleteIf(state -> now - state.touchedAtMillis() > SIGNAL_TTL_MS);
        return repository.findById(GameKeys.roundId(key, round))
                .orElseGet(() -> new SignalState(copy(Set.of()), copy(Set.of()), now));
    }

    private SignalResponse store(String key, int round, SignalState state) {
        SignalState saved = new SignalState(copy(state.rematch()), copy(state.leave()), System.currentTimeMillis());
        repository.save(GameKeys.roundId(key, round), saved);
        return mapper.toResponse(GameKeys.normalise(key), round, saved, ResponseMessage.SIGNAL_SAVED);
    }

    private static Set<String> copy(Set<String> source) {
        return new TreeSet<>(source);
    }
}
