package io.github.pavelapis.minesweeper.frames;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.*;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;

import static org.assertj.core.api.Assertions.assertThat;

@SuppressWarnings({"PMD.BeanMembersShouldSerialize", "PMD.JUnitTestsShouldIncludeAssert"})
class WelcomeFrameTest {

    private WelcomeFrame welcomeFrame;
    private JComboBox<?> difficultyInput;
    private JTextField rowInputField;
    private JTextField columnInputField;
    private JTextField minesInputField;
    private JButton startGame;
    private JLabel feedback;

    @BeforeEach
    void createFrameAndGetComponents() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> welcomeFrame = new WelcomeFrame());
        final JPanel introPanel = (JPanel) welcomeFrame.getContentPane().getComponent(0);
        final JPanel inputs = (JPanel) introPanel.getComponent(0);
        difficultyInput = (JComboBox<?>) inputs.getComponent(1);
        rowInputField = (JTextField) inputs.getComponent(3);
        columnInputField = (JTextField) inputs.getComponent(5);
        minesInputField = (JTextField) inputs.getComponent(7);
        final JPanel actions = (JPanel) introPanel.getComponent(1);
        final JPanel startPanel = (JPanel) actions.getComponent(0);
        startGame = (JButton) startPanel.getComponent(0);
        feedback = (JLabel) actions.getComponent(1);
    }

    @AfterEach
    void closeWindows() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            welcomeFrame.dispose();
            Arrays.stream(Window.getWindows())
                    .filter(window -> window instanceof GameFrame || window instanceof WinFrame ||
                            window instanceof LoseFrame)
                    .forEach(Window::dispose);
        });
    }

    @Test
    void startsOnEasy() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            assertThat(difficultyInput.getSelectedItem()).hasToString("Easy");
            assertThat(rowInputField.getText()).isEqualTo("10");
            assertThat(columnInputField.getText()).isEqualTo("10");
            assertThat(minesInputField.getText()).isEqualTo("10");
        });
    }

    @ParameterizedTest
    @CsvSource({"0, Easy, 10, 10, 10", "1, Medium, 16, 16, 40", "2, Hard, 16, 30, 99"})
    void presetsFillAndLockFields(final int index, final String name, final String rows,
                                  final String columns, final String mines)
            throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            difficultyInput.setSelectedIndex(3);
            difficultyInput.setSelectedIndex(index);

            assertThat(difficultyInput.getSelectedItem()).hasToString(name);
            assertThat(rowInputField.getText()).isEqualTo(rows);
            assertThat(columnInputField.getText()).isEqualTo(columns);
            assertThat(minesInputField.getText()).isEqualTo(mines);
            assertThat(rowInputField.isEditable()).isFalse();
            assertThat(columnInputField.isEditable()).isFalse();
            assertThat(minesInputField.isEditable()).isFalse();
        });
    }

    @Test
    void customUnlocksTheCurrentValues() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            difficultyInput.setSelectedIndex(2);
            difficultyInput.setSelectedIndex(3);

            assertThat(difficultyInput.getSelectedItem()).hasToString("Custom");
            assertThat(rowInputField.isEditable()).isTrue();
            assertThat(columnInputField.isEditable()).isTrue();
            assertThat(minesInputField.isEditable()).isTrue();
            assertThat(rowInputField.getText()).isEqualTo("16");
            assertThat(columnInputField.getText()).isEqualTo("30");
            assertThat(minesInputField.getText()).isEqualTo("99");
        });
    }

    @ParameterizedTest
    @CsvSource({"7, '', 'Enter whole numbers for rows, columns, and mines.'",
        "7, 4.5, 'Enter whole numbers for rows, columns, and mines.'",
        "0, 9, Number of rows must be more than 0.",
        "7, -2147483649, Number of columns must be more than 0."})
    void rejectsInvalidDimensions(final String rows, final String columns, final String message)
            throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            difficultyInput.setSelectedIndex(3);
            rowInputField.setText(rows);
            columnInputField.setText(columns);
            startGame.doClick(0);
            assertThat(feedback.getText()).isEqualTo(message);
            assertThat(welcomeFrame.isShowing()).isTrue();
            assertThat(Window.getWindows()).noneMatch(window -> window instanceof GameFrame && window.isDisplayable());
        });
    }

    @ParameterizedTest
    @CsvSource({"2147483647, 2147483647", "7, 2147483647", "7, +2147483648"})
    void rejectsAnOversizedBoardAndLetsThePlayerRetry(final String rows, final String columns)
            throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            difficultyInput.setSelectedIndex(3);
            rowInputField.setText(rows);
            columnInputField.setText(columns);
            minesInputField.setText("0");
            startGame.doClick(0);

            final Rectangle usableArea = CustomBoardLimits.usableArea(welcomeFrame.getGraphicsConfiguration());
            final CustomBoardLimits limits = CustomBoardLimits.calculate(usableArea,
                    welcomeFrame.getWidth() - welcomeFrame.getContentPane().getWidth(),
                    welcomeFrame.getHeight() - welcomeFrame.getContentPane().getHeight());
            assertThat(feedback.getText()).isEqualTo(limits.sizeMessage());
            assertThat(welcomeFrame.isShowing()).isTrue();
            assertThat(rowInputField.getText()).isEqualTo(rows);
            assertThat(columnInputField.getText()).isEqualTo(columns);
            assertThat(minesInputField.getText()).isEqualTo("0");
            assertThat(Window.getWindows()).noneMatch(window -> window instanceof GameFrame && window.isDisplayable());

            rowInputField.setText(Integer.toString(limits.maxRows()));
            columnInputField.setText(Integer.toString(limits.maxColumns()));
            startGame.doClick(0);

            final GameFrame frame = assertGameStarted();
            final Container board = (Container) frame.getContentPane().getComponent(0);
            assertGridDimensions(board, limits.maxRows(), limits.maxColumns());
            assertThat(board.getSize()).isEqualTo(new Dimension(limits.maxColumns() * 45, limits.maxRows() * 45));
            assertThat(usableArea.contains(frame.getBounds())).isTrue();
        });
    }

    @ParameterizedTest
    @CsvSource({"0, 10, 10", "1, 16, 16", "2, 16, 30"})
    void startsPresets(final int index, final int rows, final int columns)
            throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            difficultyInput.setSelectedIndex(index);
            startGame.doClick(0);
            assertGridDimensions(assertGameStarted().getContentPane(), rows, columns);
        });
    }

    private GameFrame assertGameStarted() {
        assertThat(welcomeFrame.isDisplayable()).isFalse();
        final List<GameFrame> games = Arrays.stream(Window.getWindows()).filter(GameFrame.class::isInstance)
                .map(GameFrame.class::cast).filter(Window::isShowing).toList();
        assertThat(games).hasSize(1);
        return games.get(0);
    }

    private void assertGridDimensions(final Container board, final int rows, final int columns) {
        final GridLayout layout = (GridLayout) board.getLayout();
        assertThat(layout.getRows()).isEqualTo(rows);
        assertThat(layout.getColumns()).isEqualTo(columns);
    }
}
