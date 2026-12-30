package com.svi.model;

import com.svi.enums.Symbol;
import java.util.List;

public record Room(String key, boolean started, Symbol lastTile, List<Symbol> cells) {
}
