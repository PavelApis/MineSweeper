package io.github.pavelapis.minesweeper.gameclasses;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MinesweeperTest {

    @Test
    void testIllegalConstructorArguments() {
        assertThatThrownBy(() -> new Minesweeper(-1, 2, 2)).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Number of columns must be more than 0.");
        assertThatThrownBy(() -> new Minesweeper(2, -1, -1)).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Number of rows must be more than 0.");
        assertThatThrownBy(() -> new Minesweeper(2, 3, -10)).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Number of mines cannot be negative.");
        assertThatThrownBy(() -> new Minesweeper(5, 5, 1000)).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Number of mines cannot be more than number of cells.");
    }

    @Test
    void testRevealAndSpread() {
        final Minesweeper minesweeper = new Minesweeper(5, 3, 0);
        assertThat(minesweeper.getRows()).isEqualTo(3);
        assertThat(minesweeper.getColumns()).isEqualTo(5);
        assertThat(minesweeper.getNumberOfMines()).isZero();

        assertThat(minesweeper.reveal(0, 1)).hasSize(15).doesNotHaveDuplicates().allMatch(Cell::isOpened);
        assertThat(minesweeper.getCell(2, 4).isOpened()).isTrue();
        assertThat(minesweeper.getLeftCellsToOpen()).isZero();
    }

    @Test
    void testSpreadOpensNumberedCellsAndLeavesMineClosed() {
        final Minesweeper minesweeper = new Minesweeper(5, 1, 1);
        for (int column = 0; column < minesweeper.getColumns(); column++) {
            if (minesweeper.getCell(0, column).getValue() == 0) {
                final List<Cell> openedCells = minesweeper.reveal(0, column);
                assertThat(openedCells).allMatch(Cell::isNotMined).anyMatch(cell -> cell.getValue() == 1);
                return;
            }
        }
        throw new AssertionError("A five-cell row with one mine must contain a zero.");
    }

    @Test
    void testWin() {
        final Minesweeper minesweeper = new Minesweeper(2, 1, 1);
        final int mineColumn = minesweeper.getCell(0, 0).isMined() ? 0 : 1;
        final Cell safeCell = minesweeper.getCell(0, 1 - mineColumn);
        minesweeper.cycleMark(0, safeCell.getColumn());
        minesweeper.cycleMark(0, safeCell.getColumn());
        assertThat(minesweeper.reveal(0, safeCell.getColumn())).containsExactly(safeCell);
        assertThat(safeCell.getMark()).isEqualTo(CellMark.UNMARKED);
        assertThat(minesweeper.cycleMark(0, mineColumn)).isFalse();
        assertThat(minesweeper.getCell(0, mineColumn).getMark()).isEqualTo(CellMark.UNMARKED);
        assertThat(minesweeper.isGameInProgress()).isFalse();
        assertThat(minesweeper.isGameWon()).isTrue();
        assertThat(minesweeper.reveal(0, mineColumn)).isEmpty();
        assertThat(minesweeper.getCell(0, mineColumn).isOpened()).isFalse();
    }

    @Test
    void testLose() {
        final Minesweeper minesweeper = new Minesweeper(2, 1, 1);
        final int mineColumn = minesweeper.getCell(0, 0).isMined() ? 0 : 1;
        final Cell mine = minesweeper.getCell(0, mineColumn);
        minesweeper.cycleMark(0, mineColumn);
        assertThat(minesweeper.reveal(0, mineColumn)).isEmpty();
        assertThat(minesweeper.isGameInProgress()).isTrue();
        minesweeper.cycleMark(0, mineColumn);
        assertThat(minesweeper.reveal(0, mineColumn)).containsExactly(mine);
        assertThat(mine.getMark()).isEqualTo(CellMark.UNMARKED);
        assertThat(minesweeper.cycleMark(0, 1 - mineColumn)).isFalse();
        assertThat(minesweeper.getCell(0, 1 - mineColumn).getMark()).isEqualTo(CellMark.UNMARKED);
        assertThat(mine.isOpened()).isTrue();
        assertThat(minesweeper.isGameInProgress()).isFalse();
        assertThat(minesweeper.isGameWon()).isFalse();
        assertThat(minesweeper.reveal(0, 1 - mineColumn)).isEmpty();
        assertThat(minesweeper.getLeftCellsToOpen()).isEqualTo(1);
    }

    @Test
    void testRepeatedRevealDoesNotChangeProgress() {
        final Minesweeper minesweeper = new Minesweeper(3, 1, 1);
        final int numberedColumn = minesweeper.getCell(0, 1).isMined() ? 0 : 1;
        final Cell numberedCell = minesweeper.getCell(0, numberedColumn);
        assertThat(minesweeper.reveal(0, numberedColumn)).containsExactly(numberedCell);
        assertThat(minesweeper.reveal(0, numberedColumn)).isEmpty();
        assertThat(minesweeper.cycleMark(0, numberedColumn)).isFalse();
        assertThat(numberedCell.getMark()).isEqualTo(CellMark.UNMARKED);
        assertThat(minesweeper.isGameInProgress()).isTrue();
        assertThat(minesweeper.getLeftCellsToOpen()).isEqualTo(1);
    }

    @Test
    void cyclesMarksWithoutOpeningCell() {
        final Minesweeper game = new Minesweeper(1, 1, 0);
        final Cell cell = game.getCell(0, 0);
        assertThat(cell.getMark()).isEqualTo(CellMark.UNMARKED);
        assertThat(game.getRemainingMines()).isZero();
        for (final CellMark expected : List.of(CellMark.FLAGGED, CellMark.QUESTIONED, CellMark.UNMARKED)) {
            assertThat(game.cycleMark(0, 0)).isTrue();
            assertThat(cell.getMark()).isEqualTo(expected);
            assertThat(cell.isOpened()).isFalse();
            assertThat(game.getLeftCellsToOpen()).isEqualTo(1);
            assertThat(game.getRemainingMines()).isEqualTo(expected == CellMark.FLAGGED ? -1 : 0);
        }
    }

    @Test
    void countsAllFlagsAndKeepsTheCountDuringReveals() {
        final Minesweeper game = new Minesweeper(3, 1, 1);
        final int safeColumn = game.getCell(0, 1).isMined() ? 0 : 1;
        assertThat(game.getRemainingMines()).isEqualTo(1);

        assertThat(game.cycleMark(0, safeColumn)).isTrue();
        assertThat(game.getRemainingMines()).isZero();
        assertThat(game.cycleMark(0, safeColumn + 1)).isTrue();
        assertThat(game.getRemainingMines()).isEqualTo(-1);
        assertThat(game.cycleMark(0, safeColumn)).isTrue();
        assertThat(game.getRemainingMines()).isZero();
        assertThat(game.cycleMark(0, safeColumn)).isTrue();
        assertThat(game.getRemainingMines()).isZero();

        assertThat(game.reveal(0, safeColumn)).containsExactly(game.getCell(0, safeColumn));
        assertThat(game.getRemainingMines()).isZero();
        assertThat(game.cycleMark(0, safeColumn)).isFalse();
        assertThat(game.getRemainingMines()).isZero();
    }

    @Test
    void spreadSkipsFlagAndOpensQuestionedCell() {
        final Minesweeper game = new Minesweeper(3, 1, 0);
        final Cell flagged = game.getCell(0, 0);
        final Cell questioned = game.getCell(0, 2);
        game.cycleMark(0, 0);
        game.cycleMark(0, 2);
        game.cycleMark(0, 2);
        assertThat(game.getRemainingMines()).isEqualTo(-1);

        final List<Cell> opened = game.reveal(0, 1);
        assertThat(opened).hasSize(2).contains(questioned).contains(game.getCell(0, 1));
        assertThat(questioned.isOpened()).isTrue();
        assertThat(questioned.getMark()).isEqualTo(CellMark.UNMARKED);
        assertThat(flagged.isOpened()).isFalse();
        assertThat(flagged.getMark()).isEqualTo(CellMark.FLAGGED);
        assertThat(game.getRemainingMines()).isEqualTo(-1);
        assertThat(game.getLeftCellsToOpen()).isEqualTo(1);
        assertThat(game.isGameInProgress()).isTrue();
    }
}
