package io.github.pavelapis.minesweeper.frames;

import io.github.pavelapis.minesweeper.gameclasses.Minesweeper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.awt.Window;
import java.lang.reflect.InvocationTargetException;
import javax.swing.JButton;
import javax.swing.SwingUtilities;

import static org.assertj.core.api.Assertions.assertThat;

@SuppressWarnings("PMD.JUnitTestsShouldIncludeAssert")
class GameFrameTest {

    @AfterEach
    void disposeGameWindows() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            for (final Window window : Window.getWindows()) {
                if (window instanceof GameFrame || window instanceof WinFrame || window instanceof LoseFrame) {
                    window.dispose();
                }
            }
        });
    }

    @Test
    void rendersNumberAndShowsWinWindow() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            final Minesweeper game = new Minesweeper(2, 1, 1);
            final GameFrame frame = new GameFrame(game);
            final int safeColumn = game.getCell(0, 0).isMined() ? 1 : 0;
            final JButton button = (JButton) frame.getContentPane().getComponent(safeColumn);
            button.doClick();

            assertThat(button.getIcon()).isNotNull();
            assertThat(frame.isEnabled()).isFalse();
            assertThat(Window.getWindows()).anyMatch(window -> window instanceof WinFrame && window.isShowing());
        });
    }

    @Test
    void rendersMineAndShowsLossWindow() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            final GameFrame frame = new GameFrame(new Minesweeper(1, 1, 1));
            final JButton button = (JButton) frame.getContentPane().getComponent(0);
            button.doClick();

            assertThat(button.getIcon()).isNotNull();
            assertThat(frame.isEnabled()).isFalse();
            assertThat(Window.getWindows()).anyMatch(window -> window instanceof LoseFrame && window.isShowing());
        });
    }
}
