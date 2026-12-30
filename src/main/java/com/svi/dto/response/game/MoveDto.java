package com.svi.dto.response.game;

public record MoveDto(String gameid, String playerid, String playerName, String symbol, int location,
                      String datesave) {
}
