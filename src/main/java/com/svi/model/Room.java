package com.svi.model;

import java.util.List;

/** A live 2-player game. Cells are stored row by row; an empty string is a free cell. */
public record Room(String key, boolean started, String lastTile, List<String> cells) {
}
