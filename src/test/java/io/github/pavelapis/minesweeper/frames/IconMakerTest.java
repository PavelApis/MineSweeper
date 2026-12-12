package io.github.pavelapis.minesweeper.frames;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.swing.Icon;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


class IconMakerTest {

    @ParameterizedTest
    @CsvSource({"1, 009be8", "2, 087609", "3, f56f07", "4, f56f07", "5, a900ed",
        "6, 84006e", "7, f68182", "8, 51037e", "mine, 080808"})
    void paintsSpritesAtStandardAndHighDpi(final String name, final String color) {
        final Icon icon = IconManager.get(name);
        assertThat(icon.getIconWidth()).isEqualTo(45);
        assertThat(icon.getIconHeight()).isEqualTo(45);
        final int foreground = (int) Long.parseLong("ff" + color, 16);
        assertThat(paintAtScale(icon, 1)).as(name + " sprite at 1x").contains(foreground).contains(0xffd0d0d0);
        assertThat(paintAtScale(icon, 2)).as(name + " sprite at 2x").contains(foreground).contains(0xffd0d0d0);
    }

    @ParameterizedTest
    @CsvSource({"flag, 1", "flag, 2", "question, 1", "question, 2", "mine, 1", "mine, 2"})
    void keepsSymbolsInsideCellPadding(final String name, final int scale) {
        final Icon icon = IconManager.get(name);
        assertThat(icon.getIconWidth()).isEqualTo(45);
        assertThat(icon.getIconHeight()).isEqualTo(45);
        final int width = 45 * scale;
        final int[] pixels = paintAtScale(icon, scale);
        final int background = "mine".equals(name) ? 0xffd0d0d0 : 0;
        final Rectangle paddedArea = new Rectangle(6 * scale, 6 * scale, 33 * scale, 33 * scale);
        for (int index = 0; index < pixels.length; index++) {
            if (pixels[index] != background) {
                assertThat(paddedArea.contains(index % width, index / width))
                        .as(name + " fits inside padding").isTrue();
            }
        }
        if ("flag".equals(name)) {
            assertThat(pixels[35 * scale * width + 13 * scale]).isEqualTo(0xff000000);
            assertThat(pixels[15 * scale * width + 20 * scale]).isEqualTo(0xffed1c24);
        } else if ("question".equals(name)) {
            assertThat(pixels[29 * scale * width + 22 * scale]).isEqualTo(0xff000000);
            assertThat(pixels[33 * scale * width + 22 * scale]).isZero();
            assertThat(pixels[36 * scale * width + 22 * scale]).isEqualTo(0xff000000);
        }
    }

    private int[] paintAtScale(final Icon icon, final int scale) {
        final int width = icon.getIconWidth() * scale;
        final int height = icon.getIconHeight() * scale;
        final BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        final Graphics2D graphics = image.createGraphics();
        try {
            graphics.scale(scale, scale);
            icon.paintIcon(null, graphics, 0, 0);
        } finally {
            graphics.dispose();
        }
        return image.getRGB(0, 0, width, height, null, 0, width);
    }

    @Test
    void testNonExistentFile() {
        final String nonExistentName = "notExist";
        assertThatThrownBy(() -> IconManager.get(nonExistentName)).isInstanceOf(IllegalStateException.class)
                .hasMessage("No such file named " + nonExistentName + ".svg in the resources directory.");
    }
}
