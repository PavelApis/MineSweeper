package io.github.pavelapis.minesweeper.gameclasses;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * A board cell with its position, mine count, and open state.
 */
public final class Cell {

    public static final int MINE_VALUE = -1;

    @Getter
    private boolean opened;
    @Getter
    private CellMark mark = CellMark.UNMARKED;
    @Getter
    private final int row;
    @Getter
    private final int column;
    @Getter
    @Setter(AccessLevel.PACKAGE)
    private int value;

    public Cell(final int row, final int column, final int value) {
        checkPosition(row, column);
        checkValue(value);
        this.row = row;
        this.column = column;
        this.value = value;
    }

    public Cell(final int row, final int column) {
        this(row, column, 0);
    }

    public boolean isNotMined() {
        return !isMined();
    }

    public boolean isMined() {
        return this.value == MINE_VALUE;
    }

    void setMined() {
        this.value = MINE_VALUE;
    }

    void cycleMark() {
        mark = switch (mark) {
            case UNMARKED -> CellMark.FLAGGED;
            case FLAGGED -> CellMark.QUESTIONED;
            case QUESTIONED -> CellMark.UNMARKED;
        };
    }

    boolean tryOpen() {
        final boolean canOpen = !opened && mark != CellMark.FLAGGED;
        if (canOpen) {
            mark = CellMark.UNMARKED;
            opened = true;
        }
        return canOpen;
    }

    public void checkPosition(final int row, final int column) {
        if (row < 0) {
            throw new IllegalArgumentException("Row must be positive.");
        }
        if (column < 0) {
            throw new IllegalArgumentException("Column must be positive");
        }
    }

    public void checkValue(final int value) {
        if (value != MINE_VALUE && (value < 0 || value > 8)) {
            throw new IllegalArgumentException("Value must equals number of mined Neighbours in interval [0, 8] or " +
                    "be -1 which matches to mined cell");
        }
    }
}

