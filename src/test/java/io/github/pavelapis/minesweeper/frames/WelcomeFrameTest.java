package io.github.pavelapis.minesweeper.frames;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.*;
import java.util.Arrays;
import javax.swing.*;

import static org.assertj.core.api.Assertions.assertThat;

@SuppressWarnings("PMD.BeanMembersShouldSerialize")
class WelcomeFrameTest {

    private WelcomeFrame welcomeFrame;
    private JComboBox<?> difficultyInput;
    private JTextField rowInputField;
    private JTextField columnInputField;
    private JTextField minesInputField;
    private JButton startGame;
    private JLabel feedback;

    @BeforeEach
    void createFrameAndGetComponents() {
        welcomeFrame = new WelcomeFrame();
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
    void closeWindows() {
        welcomeFrame.dispose();
        Arrays.stream(Window.getWindows()).filter(GameFrame.class::isInstance).forEach(Window::dispose);
    }

    @Test
    void startsOnEasy() {
        assertThat(difficultyInput.getSelectedItem()).hasToString("Easy");
        assertThat(rowInputField.getText()).isEqualTo("10");
        assertThat(columnInputField.getText()).isEqualTo("10");
        assertThat(minesInputField.getText()).isEqualTo("10");
    }

    @ParameterizedTest
    @CsvSource({"0, Easy, 10, 10, 10", "1, Medium, 16, 16, 40", "2, Hard, 16, 30, 99"})
    void presetsFillAndLockFields(final int index, final String name, final String rows,
                                  final String columns, final String mines) {
        difficultyInput.setSelectedIndex(3);
        difficultyInput.setSelectedIndex(index);

        assertThat(difficultyInput.getSelectedItem()).hasToString(name);
        assertThat(rowInputField.getText()).isEqualTo(rows);
        assertThat(columnInputField.getText()).isEqualTo(columns);
        assertThat(minesInputField.getText()).isEqualTo(mines);
        assertThat(rowInputField.isEditable()).isFalse();
        assertThat(columnInputField.isEditable()).isFalse();
        assertThat(minesInputField.isEditable()).isFalse();
    }

    @Test
    void customUnlocksTheCurrentValues() {
        difficultyInput.setSelectedIndex(2);
        difficultyInput.setSelectedIndex(3);

        assertThat(difficultyInput.getSelectedItem()).hasToString("Custom");
        assertThat(rowInputField.isEditable()).isTrue();
        assertThat(columnInputField.isEditable()).isTrue();
        assertThat(minesInputField.isEditable()).isTrue();
        assertThat(rowInputField.getText()).isEqualTo("16");
        assertThat(columnInputField.getText()).isEqualTo("30");
        assertThat(minesInputField.getText()).isEqualTo("99");
    }

    @Test
    void testWrongStartParameters() {
        difficultyInput.setSelectedIndex(3);
        columnInputField.setText("");
        startGame.doClick();
        assertThat(feedback.getText()).isEqualTo("Enter whole numbers for rows, columns, and mines.");

        columnInputField.setText("-20");
        startGame.doClick();
        assertThat(feedback.getText()).isEqualTo("Number of columns must be more than 0.");
        assertThat(welcomeFrame.isShowing()).isTrue();
    }

    @Test
    void testCorrectStartParameters() {
        difficultyInput.setSelectedIndex(3);
        rowInputField.setText("7");
        columnInputField.setText("9");
        minesInputField.setText("12");
        startGame.doClick();

        assertThat(welcomeFrame.isDisplayable()).isFalse();
        final GameFrame frame = Arrays.stream(Window.getWindows()).filter(GameFrame.class::isInstance)
                .map(GameFrame.class::cast).filter(Window::isShowing).findFirst().orElseThrow();
        final GridLayout layout = (GridLayout) frame.getContentPane().getLayout();
        assertThat(layout.getRows()).isEqualTo(7);
        assertThat(layout.getColumns()).isEqualTo(9);
    }
}
