package io.github.pavelapis.minesweeper.frames;

import io.github.pavelapis.minesweeper.gameclasses.Cell;
import io.github.pavelapis.minesweeper.gameclasses.Minesweeper;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.Serial;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.WindowConstants;

/** Displays the board and forwards button clicks to the game model. */
public final class GameFrame extends JFrame {

    @Serial
    private static final long serialVersionUID = 2L;
    private static final int CELL_SIZE = 45;
    private static final Color CLOSED_CELL_COLOR = Color.decode("#E4E4E4");

    private final transient Minesweeper game;
    @SuppressWarnings("PMD.BeanMembersShouldSerialize")
    private final JButton[][] buttons;

    public GameFrame(final Minesweeper game) {
        this.game = game;
        final int rows = game.getRows();
        final int columns = game.getColumns();
        buttons = new JButton[rows][columns];
        setLayout(new GridLayout(rows, columns));
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                addCellButton(row, column);
            }
        }

        setPreferredSize(new Dimension(CELL_SIZE * columns, CELL_SIZE * rows));
        setResizable(false);
        pack();
        setBackground(Color.LIGHT_GRAY);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("Minesweeper");
        setVisible(true);
    }

    private void addCellButton(final int row, final int column) {
        final JButton button = new JButton();
        button.setBackground(CLOSED_CELL_COLOR);
        button.addActionListener(event -> reveal(row, column));
        buttons[row][column] = button;
        add(button);
    }

    private void reveal(final int row, final int column) {
        final List<Cell> revealedCells = game.reveal(row, column);
        if (revealedCells.isEmpty()) {
            return;
        }

        revealedCells.forEach(this::renderCell);
        if (!game.isGameInProgress()) {
            setEnabled(false);
            if (game.isGameWon()) {
                new WinFrame(this);
            } else {
                new LoseFrame(this);
            }
        }
    }

    private void renderCell(final Cell cell) {
        final JButton button = buttons[cell.getRow()][cell.getColumn()];
        if (cell.isMined()) {
            button.setIcon(IconMaker.makeIcon("mine"));
        } else if (cell.getValue() == 0) {
            button.setBackground(Color.LIGHT_GRAY);
        } else {
            button.setIcon(IconMaker.makeIcon(Integer.toString(cell.getValue())));
        }
    }
}
