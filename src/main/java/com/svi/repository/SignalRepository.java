package com.svi.repository;

import com.svi.model.SignalState;
import java.util.Optional;
import java.util.function.Predicate;

public interface SignalRepository {
    Optional<SignalState> findById(String id);

    void save(String id, SignalState state);

    void deleteIf(Predicate<SignalState> condition);
}
