package com.svi.repository.impl;

import com.svi.model.RollState;
import com.svi.repository.RollRepository;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryRollRepository extends InMemoryStore<RollState> implements RollRepository {
}
