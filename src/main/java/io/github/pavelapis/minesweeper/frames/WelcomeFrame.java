package io.github.pavelapis.minesweeper.frames;

import io.github.pavelapis.minesweeper.gameclasses.Minesweeper;

import java.awt.*;
import java.io.Serial;
import javax.swing.*;

public class WelcomeFrame extends JFrame {

    @Serial
    private static final long serialVersionUID = 3L;

    private enum Difficulty {
        EASY("Easy", 10, 10, 10),
        MEDIUM("Medium", 16, 16, 40),
        HARD("Hard", 16, 30, 99),
        CUSTOM("Custom", 0, 0, 0);

        private final String label;
        private final int rows;
        private final int columns;
        private final int mines;

        Difficulty(final String label, final int rows, final int columns, final int mines) {
            this.label = label;
            this.rows = rows;
            this.columns = columns;
            this.mines = mines;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public WelcomeFrame() {
        setResizable(false);
        final JPanel introPanel = new JPanel(new BorderLayout(0, 12));
        introPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(introPanel);

        final JPanel inputs = new JPanel(new GridLayout(0, 2, 12, 8));
        introPanel.add(inputs, BorderLayout.CENTER);
        final JComboBox<Difficulty> difficultyInput = new JComboBox<>(Difficulty.values());
        addInput(inputs, "Difficulty", difficultyInput);

        final JTextField rowInputField = new JTextField(5);
        addInput(inputs, "Enter number of rows: ", rowInputField);

        final JTextField columnInputField = new JTextField(5);
        addInput(inputs, "Enter number of columns: ", columnInputField);

        final JTextField minesInputField = new JTextField(5);
        addInput(inputs, "Enter number of mines: ", minesInputField);

        final JLabel feedback = new JLabel(" ", SwingConstants.CENTER);
        applyDifficulty(Difficulty.EASY, rowInputField, columnInputField, minesInputField);
        difficultyInput.addActionListener(event -> {
            final Difficulty difficulty = difficultyInput.getItemAt(difficultyInput.getSelectedIndex());
            applyDifficulty(difficulty, rowInputField, columnInputField, minesInputField);
            feedback.setText(" ");
        });

        final JButton startGame = new JButton("Start Game");
        startGame.addActionListener(event -> startGame(difficultyInput.getItemAt(difficultyInput.getSelectedIndex()),
                rowInputField.getText().trim(), columnInputField.getText().trim(), minesInputField.getText().trim(),
                feedback));
        final JPanel actions = new JPanel(new BorderLayout(0, 6));
        final JPanel startPanel = new JPanel();
        startPanel.add(startGame);
        actions.add(startPanel, BorderLayout.CENTER);
        actions.add(feedback, BorderLayout.PAGE_END);
        introPanel.add(actions, BorderLayout.PAGE_END);

        super.pack();
        setTitle("Minesweeper");
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void addInput(final JPanel inputs, final String text, final JComponent input) {
        final JLabel label = new JLabel(text);
        label.setLabelFor(input);
        inputs.add(label);
        inputs.add(input);
    }

    private void applyDifficulty(final Difficulty difficulty, final JTextField rows,
                                 final JTextField columns, final JTextField mines) {
        final boolean custom = difficulty == Difficulty.CUSTOM;
        if (!custom) {
            rows.setText(Integer.toString(difficulty.rows));
            columns.setText(Integer.toString(difficulty.columns));
            mines.setText(Integer.toString(difficulty.mines));
        }
        rows.setEditable(custom);
        columns.setEditable(custom);
        mines.setEditable(custom);
    }

    private void startGame(final Difficulty difficulty, final String rows, final String columns,
                           final String mines, final JLabel feedback) {
        try {
            if (difficulty == Difficulty.CUSTOM) {
                startCustomGame(parseCustomDimension(rows), parseCustomDimension(columns), Integer.parseInt(mines));
            } else {
                final GraphicsConfiguration display = getGraphicsConfiguration();
                final GameFrame frame = new GameFrame(new Minesweeper(difficulty.columns, difficulty.rows,
                        difficulty.mines), display);
                frame.showPreset(CustomBoardLimits.usableArea(display));
            }
            dispose();
        } catch (NumberFormatException exception) {
            showFeedback(feedback, "Enter whole numbers for rows, columns, and mines.");
        } catch (IllegalArgumentException exception) {
            showFeedback(feedback, exception.getMessage());
        }
    }

    private int parseCustomDimension(final String text) {
        int dimension;
        try {
            dimension = Integer.parseInt(text);
        } catch (NumberFormatException exception) {
            final boolean negative = text.startsWith("-");
            final int firstDigit = negative || text.startsWith("+") ? 1 : 0;
            if (text.length() <= firstDigit || !text.substring(firstDigit).chars()
                    .allMatch(character -> Character.digit(character, 10) >= 0)) {
                throw exception;
            }
            dimension = negative ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        }
        return dimension;
    }

    private void startCustomGame(final int rows, final int columns, final int mines) {
        if (rows <= 0) {
            throw new IllegalArgumentException("Number of rows must be more than 0.");
        }
        if (columns <= 0) {
            throw new IllegalArgumentException("Number of columns must be more than 0.");
        }

        final GraphicsConfiguration configuration = getGraphicsConfiguration();
        final Rectangle usableArea = CustomBoardLimits.usableArea(configuration);
        final GameFrame probe = new GameFrame(new Minesweeper(1, 1, 0), configuration);
        final CustomBoardLimits limits = probe.getWidth() > usableArea.width ? new CustomBoardLimits(0, 0) :
                customBoardLimits(probe, usableArea);
        probe.dispose();
        if (!limits.fits(rows, columns)) {
            throw new IllegalArgumentException(limits.sizeMessage());
        }

        showCustomGame(new GameFrame(new Minesweeper(columns, rows, mines), configuration), usableArea);
    }

    private void showCustomGame(final GameFrame frame, final Rectangle usableArea) {
        final Dimension boardSize = frame.getBoard().getSize();
        final Dimension requestedSize = frame.getBoard().getPreferredSize();
        if (frame.getWidth() > usableArea.width || frame.getHeight() > usableArea.height ||
                boardSize.width < requestedSize.width || boardSize.height < requestedSize.height) {
            final CustomBoardLimits actualLimits = customBoardLimits(frame, usableArea);
            frame.dispose();
            throw new IllegalArgumentException(actualLimits.sizeMessage());
        }

        frame.showCentered(usableArea);
    }

    private CustomBoardLimits customBoardLimits(final GameFrame frame, final Rectangle usableArea) {
        final int horizontalInsets = frame.getWidth() - frame.getContentPane().getWidth();
        final int verticalOverhead = frame.getHeight() - frame.getContentPane().getHeight();
        return CustomBoardLimits.calculate(usableArea, horizontalInsets, verticalOverhead);
    }

    private void showFeedback(final JLabel feedback, final String message) {
        feedback.setText(message);
        pack();
    }
}
