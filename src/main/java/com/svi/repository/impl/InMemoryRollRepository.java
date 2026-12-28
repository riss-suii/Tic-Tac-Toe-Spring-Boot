package com.svi.repository.impl;

import com.svi.model.RollState;
import com.svi.repository.RollRepository;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import org.springframework.stereotype.Repository;

/** Short-lived sync data, kept in memory only. */
@Repository
public class InMemoryRollRepository implements RollRepository {
    private final Map<String, RollState> values = new ConcurrentHashMap<>();

    @Override
    public Optional<RollState> findById(String id) {
        return Optional.ofNullable(values.get(id));
    }

    @Override
    public void save(String id, RollState state) {
        values.put(id, state);
    }

    @Override
    public void deleteIf(Predicate<RollState> condition) {
        values.values().removeIf(condition);
    }
}
