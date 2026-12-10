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
        startGame.addActionListener(event -> startGame(rowInputField, columnInputField, minesInputField, feedback));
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

    private void startGame(final JTextField rows, final JTextField columns,
                           final JTextField mines, final JLabel feedback) {
        try {
            final Minesweeper game = new Minesweeper(Integer.parseInt(columns.getText().trim()),
                    Integer.parseInt(rows.getText().trim()), Integer.parseInt(mines.getText().trim()));
            new GameFrame(game);
            dispose();
        } catch (NumberFormatException exception) {
            showFeedback(feedback, "Enter whole numbers for rows, columns, and mines.");
        } catch (IllegalArgumentException exception) {
            showFeedback(feedback, exception.getMessage());
        }
    }

    private void showFeedback(final JLabel feedback, final String message) {
        feedback.setText(message);
        pack();
    }
}
