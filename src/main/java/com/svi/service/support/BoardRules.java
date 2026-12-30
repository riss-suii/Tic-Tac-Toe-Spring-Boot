package com.svi.service.support;

import com.svi.enums.GameStatus;
import com.svi.enums.Symbol;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class BoardRules {
    private static final int SIZE = 3;
    private static final int CELL_COUNT = SIZE * SIZE;
    private static final int[][] LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    public List<Symbol> emptyCells() {
        return Collections.nCopies(CELL_COUNT, null);
    }

    public int indexOf(int row, int column) {
        return row * SIZE + column;
    }

    public GameStatus status(List<Symbol> cells) {
        for (int[] line : LINES) {
            Symbol first = cells.get(line[0]);
            if (first != null && first == cells.get(line[1]) && first == cells.get(line[2])) {
                return first == Symbol.X ? GameStatus.X_WINS : GameStatus.O_WINS;
            }
        }
        return cells.contains(null) ? GameStatus.IN_PROGRESS : GameStatus.DRAW;
    }
}
