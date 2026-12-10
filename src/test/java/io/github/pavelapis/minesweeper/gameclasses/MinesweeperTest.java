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
        assertThat(minesweeper.reveal(0, safeCell.getColumn())).containsExactly(safeCell);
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
        assertThat(minesweeper.reveal(0, mineColumn)).containsExactly(mine);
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
        assertThat(minesweeper.isGameInProgress()).isTrue();
        assertThat(minesweeper.getLeftCellsToOpen()).isEqualTo(1);
    }
}
