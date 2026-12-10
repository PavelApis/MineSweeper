package io.github.pavelapis.minesweeper.frames;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;

import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import javax.swing.*;

@UtilityClass
public class IconManager {
    private static final Map<String, ImageIcon> ICONS = new ConcurrentHashMap<>();

    public static ImageIcon get(final String name) {
        return ICONS.computeIfAbsent(name, IconManager::load);
    }

    @SneakyThrows
    private static ImageIcon load(final String name) {
        try (InputStream stream = Thread.currentThread().getContextClassLoader().getResourceAsStream(name + ".jpg")) {
            if (stream != null) {
                return new ImageIcon(ImageIO.read(stream));
            } else {
                throw new IllegalStateException("No such file named " + name + ".jpg in the resources directory.");
            }
        }
    }
}

