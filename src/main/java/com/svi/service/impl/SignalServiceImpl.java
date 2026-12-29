package com.svi.service.impl;

import com.svi.constant.ResponseMessage;
import com.svi.dto.request.SignalRequest;
import com.svi.dto.response.SignalResponse;
import com.svi.mapper.SignalMapper;
import com.svi.model.SignalState;
import com.svi.repository.SignalRepository;
import com.svi.service.GameKeys;
import com.svi.service.KeyedLocks;
import com.svi.service.SignalService;
import java.time.Duration;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import org.springframework.stereotype.Service;

@Service
public class SignalServiceImpl implements SignalService {
    private static final long SIGNAL_TTL_MS = Duration.ofMinutes(10).toMillis();

    private final KeyedLocks locks = new KeyedLocks();
    private final SignalRepository repository;
    private final SignalMapper mapper;

    public SignalServiceImpl(SignalRepository repository, SignalMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public SignalResponse rematch(String key, SignalRequest request) {
        synchronized (locks.lockFor(GameKeys.roundId(key, request.round()))) {
            return addSignal(key, request, SignalState::rematch);
        }
    }

    @Override
    public SignalResponse leave(String key, SignalRequest request) {
        synchronized (locks.lockFor(GameKeys.roundId(key, request.round()))) {
            return addSignal(key, request, SignalState::leave);
        }
    }

    @Override
    public SignalResponse signals(String key, int round) {
        synchronized (locks.lockFor(GameKeys.roundId(key, round))) {
            return mapper.toResponse(GameKeys.normalise(key), round, current(key, round), ResponseMessage.SIGNALS_FOUND);
        }
    }

    private SignalState current(String key, int round) {
        long now = System.currentTimeMillis();
        repository.deleteIf(state -> now - state.touchedAtMillis() > SIGNAL_TTL_MS);
        return repository.findById(GameKeys.roundId(key, round))
                .orElseGet(() -> new SignalState(copy(Set.of()), copy(Set.of()), now));
    }

    private SignalResponse addSignal(String key, SignalRequest request,
                                  Function<SignalState, Set<String>> signal) {
        SignalState state = current(key, request.round());
        SignalState saved = new SignalState(copy(state.rematch()), copy(state.leave()), System.currentTimeMillis());
        signal.apply(saved).add(request.playerid().toLowerCase(Locale.ROOT));
        repository.save(GameKeys.roundId(key, request.round()), saved);
        return mapper.toResponse(GameKeys.normalise(key), request.round(), saved, ResponseMessage.SIGNAL_SAVED);
    }

    private static Set<String> copy(Set<String> source) {
        return new TreeSet<>(source);
    }
}
