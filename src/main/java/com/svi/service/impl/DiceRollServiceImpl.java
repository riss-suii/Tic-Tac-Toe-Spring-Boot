package com.svi.service.impl;

import com.svi.dto.request.DiceRollRequest;
import com.svi.dto.response.dice.DiceRollResponse;
import com.svi.mapper.DiceRollMapper;
import com.svi.model.RollState;
import com.svi.enums.Symbol;
import com.svi.repository.RollRepository;
import com.svi.service.DiceRollService;
import com.svi.service.support.GameKeys;
import com.svi.service.support.KeyedLocks;
import java.time.Duration;
import org.springframework.stereotype.Service;

@Service
public class DiceRollServiceImpl implements DiceRollService {
    private static final long GRACE_MS = 1200;
    private static final long WAITING_TTL_MS = Duration.ofMinutes(10).toMillis();
    private static final long GO_HOLD_MS = Duration.ofMinutes(1).toMillis();
    private static final long NOT_SET = 0L;

    private final KeyedLocks locks = new KeyedLocks();
    private final RollRepository repository;
    private final DiceRollMapper mapper;

    public DiceRollServiceImpl(RollRepository repository, DiceRollMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public DiceRollResponse roll(DiceRollRequest request) {
        String key = GameKeys.normalise(request.key());
        String id = GameKeys.roundId(key, request.round());
        synchronized (locks.lockFor(id)) {
            long now = System.currentTimeMillis();
            repository.deleteIf(state -> isExpired(state, now));
            RollState old = repository.findById(id).orElse(new RollState(false, false, NOT_SET, now, null));
            boolean xReady = old.xReady() || request.tile() == Symbol.X;
            boolean oReady = old.oReady() || request.tile() == Symbol.O;
            boolean go = xReady && oReady;
            long startAt = go && old.startAtMillis() == NOT_SET ? now + GRACE_MS : old.startAtMillis();
            Symbol first = old.first();
            if (go && first == null) {
                first = decideFirst(key + '#' + request.round());
            }
            RollState saved = new RollState(xReady, oReady, startAt, now, first);
            repository.save(id, saved);
            long delayMs = go ? Math.max(0, startAt - now) : 0;
            return mapper.toResponse(key, request.tile(), request.round(), saved, delayMs);
        }
    }

    private static Symbol decideFirst(String seed) {
        for (int attempt = 0; attempt < 20; attempt++) {
            int x = face(seed + '#' + attempt, 'X');
            int o = face(seed + '#' + attempt, 'O');
            if (x != o) {
                return x > o ? Symbol.X : Symbol.O;
            }
        }
        return Symbol.X;
    }

    private static int face(String seed, char player) {
        return (int) (hash(seed + '|' + player) % 6) + 1;
    }

    private static long hash(String text) {
        int h = 1779033703 ^ text.length();
        for (int i = 0; i < text.length(); i++) {
            h = (h ^ text.charAt(i)) * (int) 3432918353L;
        }
        h = (h ^ (h >>> 16)) * (int) 2246822507L;
        h = (h ^ (h >>> 13)) * (int) 3266489909L;
        return Integer.toUnsignedLong(h ^ (h >>> 16));
    }

    private static boolean isExpired(RollState state, long now) {
        return state.startAtMillis() != NOT_SET
                ? now > state.startAtMillis() + GO_HOLD_MS
                : now - state.touchedAtMillis() > WAITING_TTL_MS;
    }
}
