package com.svi.service.impl;

import com.svi.dto.request.DiceRollRequest;
import com.svi.dto.response.DiceRollResponse;
import com.svi.mapper.DiceRollMapper;
import com.svi.model.DiceRoll;
import com.svi.model.RollState;
import com.svi.model.Symbols;
import com.svi.repository.RollRepository;
import com.svi.service.DiceRollService;
import com.svi.service.GameKeys;
import java.time.Duration;
import org.springframework.stereotype.Service;

@Service
public class DiceRollServiceImpl implements DiceRollService {
    private static final long GRACE_MS = 1200;
    private static final long WAITING_TTL_MS = Duration.ofMinutes(10).toMillis();
    private static final long GO_HOLD_MS = Duration.ofMinutes(1).toMillis();
    private static final long NOT_SET = 0L;

    private final RollRepository repository;
    private final DiceRollMapper mapper;

    public DiceRollServiceImpl(RollRepository repository, DiceRollMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public synchronized DiceRollResponse roll(DiceRollRequest request) {
        long now = System.currentTimeMillis();
        repository.deleteIf(state -> isExpired(state, now));
        String key = GameKeys.normalise(request.key());
        String id = GameKeys.roundId(key, request.round());
        RollState old = repository.findById(id).orElse(new RollState(false, false, NOT_SET, now));
        boolean xReady = old.xReady() || Symbols.X.equals(request.tile());
        boolean oReady = old.oReady() || Symbols.O.equals(request.tile());
        boolean go = xReady && oReady;
        long startAt = go && old.startAtMillis() == NOT_SET ? now + GRACE_MS : old.startAtMillis();
        repository.save(id, new RollState(xReady, oReady, startAt, now));
        long delayMs = go ? Math.max(0, startAt - now) : 0;
        return mapper.toResponse(key, request.tile(), request.round(),
                new DiceRoll(xReady, oReady, delayMs, startAt));
    }

    private static boolean isExpired(RollState state, long now) {
        return state.startAtMillis() != NOT_SET
                ? now > state.startAtMillis() + GO_HOLD_MS
                : now - state.touchedAtMillis() > WAITING_TTL_MS;
    }
}
