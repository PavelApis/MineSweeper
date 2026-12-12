package io.github.pavelapis.minesweeper.frames;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.Rectangle;

import static org.assertj.core.api.Assertions.assertThat;

class CustomBoardLimitsTest {

    private static final int FRAME_WIDTH = 20;
    private static final int FRAME_HEIGHT = 40;

    @ParameterizedTest
    @CsvSource({"30, 1, true", "1, 56, true", "30, 56, true", "0, 1, false", "1, 0, false",
        "31, 56, false", "30, 57, false", "100, 100, false", "2147483647, 2147483647, false"})
    void acceptsBothMaximumDimensionsTogether(final int rows, final int columns, final boolean expected) {
        final CustomBoardLimits limits = CustomBoardLimits.calculate(new Rectangle(2_540, 1_390),
                FRAME_WIDTH, FRAME_HEIGHT);

        assertThat(limits).isEqualTo(new CustomBoardLimits(30, 56));
        assertThat(limits.fits(rows, columns)).isEqualTo(expected);
    }

    @Test
    void usesTheCurrentWorkArea() {
        final Rectangle usableArea = new Rectangle(-1_000, 30, 470, 490);
        final CustomBoardLimits limits = CustomBoardLimits.calculate(usableArea, FRAME_WIDTH, FRAME_HEIGHT);
        usableArea.height--;
        final CustomBoardLimits smallerLimits = CustomBoardLimits.calculate(usableArea, FRAME_WIDTH, FRAME_HEIGHT);

        assertThat(limits).isEqualTo(new CustomBoardLimits(10, 10));
        assertThat(limits.fits(10, 10)).isTrue();
        assertThat(smallerLimits.fits(10, 10)).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"64, 1660", "2540, 84"})
    void rejectsBoardsIfEitherAxisCannotFitOneTile(final int width, final int height) {
        final CustomBoardLimits limits = CustomBoardLimits.calculate(new Rectangle(width, height),
                FRAME_WIDTH, FRAME_HEIGHT);

        assertThat(limits.fits(1, 1)).isFalse();
        assertThat(limits.sizeMessage()).isEqualTo("This display has no room for a Custom board.");
    }
}
