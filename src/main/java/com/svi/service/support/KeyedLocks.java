package com.svi.service.support;

import java.util.concurrent.ConcurrentHashMap;

public final class KeyedLocks {
    private final ConcurrentHashMap<String, Object> locks = new ConcurrentHashMap<>();

    public Object lockFor(String key) {
        return locks.computeIfAbsent(key, name -> new Object());
    }
}
