package io.github.pavelapis.minesweeper.frames;

import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;

record CustomBoardLimits(int maxRows, int maxColumns) {

    static final int CELL_SIZE = 45;

    static Rectangle usableArea(final GraphicsConfiguration configuration) {
        final Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(configuration);
        final Rectangle bounds = configuration.getBounds();
        return new Rectangle(bounds.x + insets.left, bounds.y + insets.top,
                bounds.width - insets.left - insets.right, bounds.height - insets.top - insets.bottom);
    }

    static CustomBoardLimits calculate(final Rectangle usableArea, final int frameWidth, final int frameHeight) {
        final int rows = Math.max(0, usableArea.height - frameHeight) / CELL_SIZE;
        final int columns = Math.max(0, usableArea.width - frameWidth) / CELL_SIZE;
        return new CustomBoardLimits(rows, columns);
    }

    boolean fits(final int rows, final int columns) {
        return rows > 0 && columns > 0 && rows <= maxRows && columns <= maxColumns;
    }

    String sizeMessage() {
        return maxRows == 0 || maxColumns == 0 ? "This display has no room for a Custom board." :
                "This display fits a board up to %d rows × %d columns.".formatted(maxRows, maxColumns);
    }
}
