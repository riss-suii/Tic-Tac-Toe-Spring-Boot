package com.svi.service.support;

import java.util.List;

public final class Page {
    private Page() {
    }

    public static <T> List<T> slice(List<T> all, int page, int size) {
        int from = Math.min(page * size, all.size());
        return all.subList(from, Math.min(from + size, all.size()));
    }
}
