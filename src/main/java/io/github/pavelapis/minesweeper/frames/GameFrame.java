package io.github.pavelapis.minesweeper.frames;

import io.github.pavelapis.minesweeper.gameclasses.Cell;
import io.github.pavelapis.minesweeper.gameclasses.Minesweeper;

import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.io.Serial;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/** Displays the board and forwards button clicks to the game model. */
public final class GameFrame extends JFrame {

    @Serial
    private static final long serialVersionUID = 2L;
    private static final Color CLOSED_CELL_COLOR = Color.decode("#E4E4E4");

    private final transient Minesweeper game;
    @SuppressWarnings("PMD.BeanMembersShouldSerialize")
    private final JButton[][] buttons;

    public GameFrame(final Minesweeper game) {
        this(game, null);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    GameFrame(final Minesweeper game, final GraphicsConfiguration customDisplay) {
        super(customDisplay);
        this.game = game;
        final int rows = game.getRows();
        final int columns = game.getColumns();
        buttons = new JButton[rows][columns];

        final Dimension boardSize = new Dimension(CustomBoardLimits.CELL_SIZE * columns,
                CustomBoardLimits.CELL_SIZE * rows);
        final Container board;
        if (customDisplay == null) {
            board = getContentPane();
            setPreferredSize(boardSize);
        } else {
            // Keep the tiles at their intended size if the window manager widens a narrow frame.
            board = new JPanel();
            board.setPreferredSize(boardSize);
            setLayout(new GridBagLayout());
            add(board);
        }
        board.setLayout(new GridLayout(rows, columns));
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                addCellButton(board, row, column);
            }
        }

        setResizable(false);
        setBackground(Color.LIGHT_GRAY);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("Minesweeper");
        pack();
    }

    private void addCellButton(final Container board, final int row, final int column) {
        final JButton button = new JButton();
        button.setBackground(CLOSED_CELL_COLOR);
        button.addActionListener(event -> reveal(row, column));
        buttons[row][column] = button;
        board.add(button);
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
            button.setIcon(IconManager.get("mine"));
        } else if (cell.getValue() == 0) {
            button.setBackground(Color.LIGHT_GRAY);
        } else {
            button.setIcon(IconManager.get(Integer.toString(cell.getValue())));
        }
    }
}
