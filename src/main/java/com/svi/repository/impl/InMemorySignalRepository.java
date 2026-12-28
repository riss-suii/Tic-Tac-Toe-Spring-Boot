package com.svi.repository.impl;

import com.svi.model.SignalState;
import com.svi.repository.SignalRepository;
import org.springframework.stereotype.Repository;

@Repository
public class InMemorySignalRepository extends InMemoryStore<SignalState> implements SignalRepository {
}
