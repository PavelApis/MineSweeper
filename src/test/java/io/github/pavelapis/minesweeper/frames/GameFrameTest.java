package io.github.pavelapis.minesweeper.frames;

import io.github.pavelapis.minesweeper.gameclasses.Minesweeper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import static org.assertj.core.api.Assertions.assertThat;

@SuppressWarnings("PMD.JUnitTestsShouldIncludeAssert")
class GameFrameTest {

    private static final String FLAG = "flag";

    @AfterEach
    void disposeGameWindows() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            for (final Window window : Window.getWindows()) {
                if (window instanceof GameFrame || window instanceof WinFrame || window instanceof LoseFrame ||
                        window instanceof WelcomeFrame) {
                    window.dispose();
                }
            }
        });
    }

    @Test
    void rightClickCyclesVisibleMarkAndRevealClearsQuestion() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            final GameFrame frame = new GameFrame(new Minesweeper(4, 1, 0));
            final JButton button = (JButton) frame.getBoard().getComponent(0);
            assertThat(button.getWidth()).isEqualTo(45);
            assertThat(button.getHeight()).isEqualTo(45);
            assertThat(button.getIcon()).isNull();
            rightClick(button);
            assertThat(button.getIcon()).isSameAs(IconManager.get(FLAG));
            button.doClick();
            assertThat(button.getIcon()).isSameAs(IconManager.get(FLAG));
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
    void rendersWinAndReplaysTheSameMode() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            final Minesweeper game = new Minesweeper(2, 1, 1);
            final GameFrame frame = new GameFrame(game);
            final int safeColumn = game.getCell(0, 0).isMined() ? 1 : 0;
            final JButton button = (JButton) frame.getBoard().getComponent(safeColumn);
            button.doClick();

            assertThat(button.getIcon()).isNotNull();
            assertThat(frame.isEnabled()).isFalse();
            acceptReplay(frame, WinFrame.class);
            assertThat(button.getIcon()).isNull();
            assertThat(frame).extracting("game").isNotSameAs(game)
                    .extracting("rows", "columns", "numberOfMines").containsExactly(1, 2, 1);
        });
    }

    @Test
    void rendersLossAndReplaysTheSameMode() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            final GameFrame frame = new GameFrame(new Minesweeper(1, 1, 1));
            final JButton button = (JButton) frame.getBoard().getComponent(0);
            button.doClick();

            assertThat(button.getIcon()).isNotNull();
            assertThat(frame.isEnabled()).isFalse();
            acceptReplay(frame, LoseFrame.class);
            assertThat(button.getIcon()).isNull();
            button.doClick(0);
            assertThat(button.getIcon()).isSameAs(IconManager.get("mine"));
            assertThat(frame.isEnabled()).isFalse();
        });
    }

    private void acceptReplay(final GameFrame game, final Class<? extends JFrame> resultType) {
        final JFrame result = Arrays.stream(Window.getWindows()).filter(Window::isShowing)
                .filter(resultType::isInstance).map(resultType::cast).findFirst().orElseThrow();
        final JPanel panel = (JPanel) result.getContentPane().getComponent(0);
        final JButton yes = (JButton) panel.getComponent(2);
        assertThat(yes.getText()).isEqualTo("Yes");
        yes.doClick(0);
        assertThat(result.isDisplayable()).isFalse();
        assertThat(game.isShowing()).isTrue();
        assertThat(game.isEnabled()).isTrue();
        assertThat(Window.getWindows()).noneMatch(window -> window instanceof WelcomeFrame && window.isShowing());
    }

    @Test
    void keepsCustomTilesAtSpriteSizeInNarrowWindows() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            final GraphicsConfiguration display = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().getDefaultConfiguration();
            final GameFrame frame = new GameFrame(new Minesweeper(2, 1, 1), display);
            frame.setVisible(true);

            final JButton tile = (JButton) frame.getBoard().getComponent(0);
            assertThat(tile.getSize()).isEqualTo(new Dimension(45, 45));
            tile.doClick(0);
            assertThat(tile.getIcon()).isNotNull();
            assertThat(tile.getIcon().getIconWidth()).isEqualTo(45);
            assertThat(tile.getIcon().getIconHeight()).isEqualTo(45);
        });
    }

    @Test
    void newGameResetsTilesAndKeepsTheirListeners() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            final Minesweeper original = new Minesweeper(4, 2, 0);
            final GameFrame frame = new GameFrame(original);
            final JButton flagged = (JButton) frame.getBoard().getComponent(0);
            final JButton questioned = (JButton) frame.getBoard().getComponent(1);
            final JButton revealed = (JButton) frame.getBoard().getComponent(2);
            final Color coveredColor = revealed.getBackground();
            rightClick(flagged);
            rightClick(questioned);
            revealed.doClick(0);
            rightClick(questioned);
            assertThat(flagged.getIcon()).isSameAs(IconManager.get(FLAG));
            assertThat(questioned.getIcon()).isSameAs(IconManager.get("question"));
            assertThat(revealed.getBackground()).isNotEqualTo(coveredColor);

            final JMenu menu = frame.getJMenuBar().getMenu(0);
            assertThat(frame.getJMenuBar().isShowing()).isTrue();
            assertThat(menu.getText()).isEqualTo("Game");
            assertThat(menu.getItem(0).getText()).isEqualTo("New Game");
            assertThat(menu.getItem(1).getText()).isEqualTo("Select Mode");
            final Rectangle originalBounds = frame.getBounds();
            menu.getItem(0).doClick(0);
            assertThat(frame.isShowing()).isTrue();
            assertThat(frame.getBounds()).isEqualTo(originalBounds);
            assertThat(frame.getBoard().getSize()).isEqualTo(new Dimension(180, 90));
            assertThat(flagged.getIcon()).isNull();
            assertThat(questioned.getIcon()).isNull();
            assertThat(revealed.getBackground()).isEqualTo(coveredColor);
            assertThat(frame).extracting("game").isNotSameAs(original)
                    .extracting("rows", "columns", "numberOfMines", "leftCellsToOpen")
                    .containsExactly(2, 4, 0, 8);

            rightClick(flagged);
            assertThat(flagged.getIcon()).isSameAs(IconManager.get(FLAG));
            menu.getItem(0).doClick(0);
            revealed.doClick(0);
            assertThat(frame.isEnabled()).isFalse();
            assertThat(Window.getWindows()).anyMatch(window -> window instanceof WinFrame && window.isShowing());
        });
    }

    @Test
    void oversizedPresetScrollsToTheLastTile() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            final GameFrame frame = new GameFrame(new Minesweeper(30, 16, 99), null);
            final Rectangle screenArea = CustomBoardLimits.usableArea(frame.getGraphicsConfiguration());
            // Simulate a smaller display inside the real work area so the OS can honor the window bounds.
            final Rectangle usableArea = new Rectangle(Math.min(520, screenArea.width),
                    Math.min(380, screenArea.height));
            usableArea.setLocation(screenArea.x + (screenArea.width - usableArea.width) / 2,
                    screenArea.y + (screenArea.height - usableArea.height) / 2);
            frame.showPreset(usableArea);

            assertThat(usableArea.contains(frame.getBounds()))
                    .as("preset window %s fits in %s", frame.getBounds(), usableArea).isTrue();
            final JScrollPane scrollPane = (JScrollPane) frame.getContentPane();
            assertThat(scrollPane.getHorizontalScrollBar().isShowing()).isTrue();
            assertThat(scrollPane.getVerticalScrollBar().isShowing()).isTrue();
            final JButton lastTile = (JButton) frame.getBoard().getComponent(479);
            frame.getBoard().scrollRectToVisible(lastTile.getBounds());
            assertThat(frame.getBoard().getVisibleRect().contains(lastTile.getBounds())).isTrue();
            assertThat(lastTile.getSize()).isEqualTo(new Dimension(45, 45));
            assertThat(frame.getJMenuBar().isShowing()).isTrue();
            frame.getJMenuBar().getMenu(0).getItem(0).doClick(0);
            assertThat(frame).extracting("game.numberOfMines").isEqualTo(99);
        });
    }
}
