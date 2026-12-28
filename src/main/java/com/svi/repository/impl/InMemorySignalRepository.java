package com.svi.repository.impl;

import com.svi.model.SignalState;
import com.svi.repository.SignalRepository;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import org.springframework.stereotype.Repository;

/** Short-lived sync data, kept in memory only. */
@Repository
public class InMemorySignalRepository implements SignalRepository {
    private final Map<String, SignalState> values = new ConcurrentHashMap<>();

    @Override
    public Optional<SignalState> findById(String id) {
        return Optional.ofNullable(values.get(id));
    }

    @Override
    public void save(String id, SignalState state) {
        values.put(id, state);
    }

    @Override
    public void deleteIf(Predicate<SignalState> condition) {
        values.values().removeIf(condition);
    }
}
