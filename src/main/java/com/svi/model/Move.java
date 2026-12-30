package com.svi.model;

import com.svi.enums.Symbol;

public record Move(String gameId, String playerId, String playerName, Symbol symbol, int location, String dateSave) {
}
