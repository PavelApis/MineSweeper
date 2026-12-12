package io.github.pavelapis.minesweeper.gameclasses;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/** A Minesweeper game and its current board state. */
public final class Minesweeper {

    @Getter
    private boolean gameInProgress = true;
    @Getter
    private boolean gameWon;
    @SuppressWarnings("PMD.BeanMembersShouldSerialize")
    private final Field field;
    @Getter
    private int leftCellsToOpen;
    @SuppressWarnings("PMD.BeanMembersShouldSerialize")
    private int flaggedCells;

    public Minesweeper(final int columns, final int rows, final int numberOfMines) {
        this.field = new Field(rows, columns, numberOfMines);
        this.leftCellsToOpen = columns * rows - numberOfMines;
    }

    public int getColumns() {
        return field.getColumns();
    }

    public int getRows() {
        return field.getRows();
    }

    public int getNumberOfMines() {
        return field.getNumberOfMines();
    }

    /** Returns the configured mine total minus the number of flags on the board. */
    public int getRemainingMines() {
        return getNumberOfMines() - flaggedCells;
    }

    public Cell getCell(final int row, final int column) {
        return field.getCell(row, column);
    }

    /** Advances a covered cell's mark while the game is active. */
    public boolean cycleMark(final int row, final int column) {
        boolean changed = false;
        if (gameInProgress) {
            final Cell cell = field.getCell(row, column);
            if (!cell.isOpened()) {
                final int flagBefore = cell.getMark() == CellMark.FLAGGED ? 1 : 0;
                cell.cycleMark();
                final int flagAfter = cell.getMark() == CellMark.FLAGGED ? 1 : 0;
                flaggedCells += flagAfter - flagBefore;
                changed = true;
            }
        }
        return changed;
    }

    /** Opens a cell and returns the cells opened by this move. */
    public List<Cell> reveal(final int row, final int column) {
        List<Cell> openedCells = List.of();
        if (gameInProgress) {
            final Cell cell = field.getCell(row, column);
            if (cell.tryOpen()) {
                openedCells = resolveReveal(cell);
            }
        }
        return openedCells;
    }

    private List<Cell> resolveReveal(final Cell cell) {
        final List<Cell> openedCells = new ArrayList<>();
        openedCells.add(cell);
        if (cell.isMined()) {
            gameInProgress = false;
        } else {
            spread(openedCells);
            leftCellsToOpen -= openedCells.size();
            if (leftCellsToOpen == 0) {
                gameInProgress = false;
                gameWon = true;
            }
        }
        return List.copyOf(openedCells);
    }

    private void spread(final List<Cell> openedCells) {
        int index = 0;
        while (index < openedCells.size()) {
            final Cell openedCell = openedCells.get(index);
            if (openedCell.getValue() == 0) {
                openNeighbours(openedCell, openedCells);
            }
            index++;
        }
    }

    private void openNeighbours(final Cell cell, final List<Cell> openedCells) {
        for (int row = cell.getRow() - 1; row <= cell.getRow() + 1; row++) {
            for (int column = cell.getColumn() - 1; column <= cell.getColumn() + 1; column++) {
                if (field.checkBounds(row, column)) {
                    final Cell neighbour = field.getCell(row, column);
                    if (neighbour.tryOpen()) {
                        openedCells.add(neighbour);
                    }
                }
            }
        }
    }
}
