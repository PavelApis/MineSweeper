package io.github.pavelapis.minesweeper.frames;

import io.github.pavelapis.minesweeper.gameclasses.Minesweeper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.awt.event.MouseEvent;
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
    void rightClickCyclesVisibleMarkAndRevealClearsQuestion() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            final GameFrame frame = new GameFrame(new Minesweeper(4, 1, 0));
            final JButton button = (JButton) frame.getContentPane().getComponent(0);
            assertThat(button.getWidth()).isEqualTo(45);
            assertThat(button.getHeight()).isEqualTo(45);
            assertThat(button.getIcon()).isNull();
            rightClick(button);
            assertThat(button.getIcon()).isSameAs(IconManager.get("flag"));
            button.doClick();
            assertThat(button.getIcon()).isSameAs(IconManager.get("flag"));
            rightClick(button);
            assertThat(button.getIcon()).isSameAs(IconManager.get("question"));
            rightClick(button);
            assertThat(button.getIcon()).isNull();
            rightClick(button);
            rightClick(button);
            button.doClick();
            assertThat(button.getIcon()).isNull();
            assertThat(frame.isEnabled()).isFalse();
        });
    }

    private void rightClick(final JButton button) {
        dispatchRightMouseEvent(button, MouseEvent.MOUSE_PRESSED);
        dispatchRightMouseEvent(button, MouseEvent.MOUSE_RELEASED);
        dispatchRightMouseEvent(button, MouseEvent.MOUSE_CLICKED);
    }

    private void dispatchRightMouseEvent(final JButton button, final int eventId) {
        button.dispatchEvent(new MouseEvent(button, eventId, System.currentTimeMillis(), 0,
                1, 1, 1, false, MouseEvent.BUTTON3));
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

    @Test
    void keepsCustomTilesAtSpriteSizeInNarrowWindows() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            final GraphicsConfiguration display = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().getDefaultConfiguration();
            final GameFrame frame = new GameFrame(new Minesweeper(2, 1, 1), display);
            frame.setVisible(true);

            final Container board = (Container) frame.getContentPane().getComponent(0);
            final JButton tile = (JButton) board.getComponent(0);
            assertThat(tile.getSize()).isEqualTo(new Dimension(45, 45));
            tile.doClick(0);
            assertThat(tile.getIcon()).isNotNull();
            assertThat(tile.getIcon().getIconWidth()).isEqualTo(45);
            assertThat(tile.getIcon().getIconHeight()).isEqualTo(45);
        });
    }
}
