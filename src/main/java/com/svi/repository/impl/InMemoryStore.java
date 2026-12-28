package com.svi.repository.impl;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/** Short-lived sync data, kept in memory only. */
abstract class InMemoryStore<T> {
    private final Map<String, T> values = new ConcurrentHashMap<>();

    public Optional<T> findById(String id) {
        return Optional.ofNullable(values.get(id));
    }

    public void save(String id, T value) {
        values.put(id, value);
    }

    public void deleteIf(Predicate<T> condition) {
        values.values().removeIf(condition);
    }
}
