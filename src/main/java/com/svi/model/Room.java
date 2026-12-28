package com.svi.model;

import java.util.List;

public record Room(String key, boolean started, String lastTile, List<String> cells) {
}
