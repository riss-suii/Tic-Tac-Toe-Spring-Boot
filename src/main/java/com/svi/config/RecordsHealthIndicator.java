package com.svi.config;

import com.svi.repository.MoveRepository;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class RecordsHealthIndicator implements HealthIndicator {
    private final MoveRepository repository;

    public RecordsHealthIndicator(MoveRepository repository) {
        this.repository = repository;
    }

    @Override
    public Health health() {
        return repository.isAvailable() ? Health.up().build() : Health.down().build();
    }
}
