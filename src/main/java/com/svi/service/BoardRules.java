package com.svi.service;

import com.svi.model.GameStatus;
import com.svi.model.Symbols;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;

/** Win and draw rules of a 3x3 board. */
@Component
public class BoardRules {
    private static final int SIZE = 3;
    private static final int CELL_COUNT = SIZE * SIZE;
    private static final int[][] LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    /** A new board, cells stored row by row; an empty string is a free cell. */
    public List<String> emptyCells() {
        return Collections.nCopies(CELL_COUNT, "");
    }

    public int indexOf(int row, int column) {
        return row * SIZE + column;
    }

    public GameStatus status(List<String> cells) {
        for (int[] line : LINES) {
            String first = cells.get(line[0]);
            if (!first.isEmpty() && first.equals(cells.get(line[1])) && first.equals(cells.get(line[2]))) {
                return Symbols.X.equals(first) ? GameStatus.X_WINS : GameStatus.O_WINS;
            }
        }
        return cells.contains("") ? GameStatus.IN_PROGRESS : GameStatus.DRAW;
    }
}
