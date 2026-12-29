package com.svi.repository.impl;

import java.nio.file.Path;
import java.util.concurrent.ConcurrentHashMap;

final class FileLocks {
    private final ConcurrentHashMap<String, Object> locks = new ConcurrentHashMap<>();

    Object forFile(Path file) {
        return locks.computeIfAbsent(file.toString(), path -> new Object());
    }
}
