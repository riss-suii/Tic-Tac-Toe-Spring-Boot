package com.svi.dto.response.game;

import com.svi.enums.Symbol;

public record MoveDto(String gameid, String playerid, String playerName, Symbol symbol, int location,
                      String datesave) {
}
