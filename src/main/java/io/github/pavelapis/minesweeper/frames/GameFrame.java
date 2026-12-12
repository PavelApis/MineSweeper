package io.github.pavelapis.minesweeper.frames;

import io.github.pavelapis.minesweeper.gameclasses.Cell;
import io.github.pavelapis.minesweeper.gameclasses.Minesweeper;

import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.Serial;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/** Displays the board and forwards button clicks to the game model. */
public final class GameFrame extends JFrame {

    @Serial
    private static final long serialVersionUID = 2L;
    private static final Color CLOSED_CELL_COLOR = Color.decode("#E4E4E4");
    private static final String COUNTER_PREFIX = "Mines left: ";

    private transient Minesweeper game;
    private final JPanel board;
    @SuppressWarnings("PMD.BeanMembersShouldSerialize")
    private final JLabel mineCounter = new JLabel("", SwingConstants.TRAILING);
    @SuppressWarnings("PMD.BeanMembersShouldSerialize")
    private final JButton[][] buttons;

    public GameFrame(final Minesweeper game) {
        this(game, null);
        showPreset(CustomBoardLimits.usableArea(getGraphicsConfiguration()));
    }

    GameFrame(final Minesweeper game, final GraphicsConfiguration display) {
        super(display);
        this.game = game;
        final int rows = game.getRows();
        final int columns = game.getColumns();
        buttons = new JButton[rows][columns];

        // Keep tiles at their preferred size when the menu or window decorations widen the frame.
        setLayout(new GridBagLayout());
        board = new JPanel(new GridLayout(rows, columns));
        board.setPreferredSize(new Dimension(CustomBoardLimits.CELL_SIZE * columns,
                CustomBoardLimits.CELL_SIZE * rows));
        add(board);
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                addCellButton(row, column);
            }
        }

        setResizable(false);
        setBackground(Color.LIGHT_GRAY);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("Minesweeper");
        installMenuBar();
        pack();
    }

    JPanel getBoard() {
        return board;
    }

    void showPreset(final Rectangle usableArea) {
        if (getWidth() > usableArea.width || getHeight() > usableArea.height) {
            final Container boardContainer = getContentPane();
            final JScrollPane scrollPane = new JScrollPane();
            setContentPane(scrollPane);
            scrollPane.setViewportView(boardContainer);
            pack();
            setSize(Math.min(getWidth(), usableArea.width), Math.min(getHeight(), usableArea.height));
        }
        showCentered(usableArea);
    }

    void showCentered(final Rectangle usableArea) {
        setLocation(usableArea.x + (usableArea.width - getWidth()) / 2,
                usableArea.y + (usableArea.height - getHeight()) / 2);
        setVisible(true);
    }

    private void installMenuBar() {
        final JMenuBar menuBar = new JMenuBar();
        final JMenu gameMenu = new JMenu("Game");
        final JMenuItem newGame = new JMenuItem("New Game");
        newGame.addActionListener(event -> restartGame());
        final JMenuItem selectMode = new JMenuItem("Select Mode");
        selectMode.addActionListener(event -> {
            new WelcomeFrame();
            dispose();
        });
        gameMenu.add(newGame);
        gameMenu.add(selectMode);
        menuBar.add(gameMenu);
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(mineCounter);

        // Reserve room for a minus sign and as many digits as the total number of cells.
        final int digits = Integer.toString(game.getRows() * game.getColumns()).length();
        mineCounter.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        mineCounter.setText(COUNTER_PREFIX + "-" + "0".repeat(digits));
        final Dimension labelSize = mineCounter.getPreferredSize();
        mineCounter.setPreferredSize(labelSize);
        mineCounter.setMaximumSize(labelSize);
        refreshRemainingMines();
        setJMenuBar(menuBar);
    }

    private void refreshRemainingMines() {
        mineCounter.setText(COUNTER_PREFIX + game.getRemainingMines());
    }

    void replayAfterResult(final Window result) {
        restartGame();
        toFront();
        result.dispose();
    }

    private void restartGame() {
        game = new Minesweeper(game.getColumns(), game.getRows(), game.getNumberOfMines());
        refreshRemainingMines();
        for (int row = 0; row < game.getRows(); row++) {
            for (int column = 0; column < game.getColumns(); column++) {
                renderCell(game.getCell(row, column));
            }
        }
        setEnabled(true);
    }

    private void addCellButton(final int row, final int column) {
        final JButton button = new JButton();
        button.addActionListener(event -> reveal(row, column));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(final MouseEvent event) {
                if (SwingUtilities.isRightMouseButton(event) && game.cycleMark(row, column)) {
                    renderCell(game.getCell(row, column));
                    refreshRemainingMines();
                }
            }
        });
        buttons[row][column] = button;
        renderCell(game.getCell(row, column));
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
        if (!cell.isOpened()) {
            button.setBackground(CLOSED_CELL_COLOR);
            final Icon icon = switch (cell.getMark()) {
                case UNMARKED -> null;
                case FLAGGED -> IconManager.get("flag");
                case QUESTIONED -> IconManager.get("question");
            };
            button.setIcon(icon);
            return;
        }
        if (cell.isMined()) {
            button.setIcon(IconManager.get("mine"));
        } else if (cell.getValue() == 0) {
            button.setIcon(null);
            button.setBackground(Color.LIGHT_GRAY);
        } else {
            button.setIcon(IconManager.get(Integer.toString(cell.getValue())));
        }
    }
}
