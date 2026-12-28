package com.svi.repository;

import com.svi.model.RollState;
import java.util.Optional;
import java.util.function.Predicate;

public interface RollRepository {
    Optional<RollState> findById(String id);

    void save(String id, RollState state);

    void deleteIf(Predicate<RollState> condition);
}
