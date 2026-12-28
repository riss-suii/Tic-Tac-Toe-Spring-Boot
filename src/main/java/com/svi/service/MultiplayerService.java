package com.svi.service;

/** The old plain-text protocol, served on top of {@link RoomService}. */
public interface MultiplayerService {
    String createGame(String key);

    String move(String key, String tile, int y, int x);

    String reset(String key);

    String check(String key);

    String board(String key);
}
