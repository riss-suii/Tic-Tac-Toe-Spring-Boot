package com.svi.service.impl;

import com.svi.constant.ResponseMessage;
import com.svi.dto.response.HealthResponse;
import com.svi.exception.StorageUnavailableException;
import com.svi.repository.MoveRepository;
import com.svi.service.HealthService;
import org.springframework.stereotype.Service;

@Service
public class HealthServiceImpl implements HealthService {
    private final MoveRepository repository;

    public HealthServiceImpl(MoveRepository repository) {
        this.repository = repository;
    }

    @Override
    public HealthResponse check() {
        if (!repository.isAvailable()) {
            throw new StorageUnavailableException();
        }
        return new HealthResponse("UP", ResponseMessage.SERVICE_RUNNING.text());
    }
}
