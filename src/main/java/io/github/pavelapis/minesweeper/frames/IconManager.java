package io.github.pavelapis.minesweeper.frames;

import com.github.weisj.jsvg.SVGDocument;
import com.github.weisj.jsvg.parser.SVGLoader;
import com.github.weisj.jsvg.view.ViewBox;
import lombok.experimental.UtilityClass;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.Icon;

@UtilityClass
public class IconManager {
    private static final Map<String, Icon> ICONS = new ConcurrentHashMap<>();

    public static Icon get(final String name) {
        return ICONS.computeIfAbsent(name, IconManager::load);
    }

    private static Icon load(final String name) {
        final String filename = name + ".svg";
        final URL resource = IconManager.class.getResource("/" + filename);
        if (resource == null) {
            throw new IllegalStateException("No such file named " + filename + " in the resources directory.");
        }

        final SVGDocument document = new SVGLoader().load(resource);
        if (document == null) {
            throw new IllegalStateException("Could not load sprite " + filename + ".");
        }
        return new SvgIcon(document);
    }

    private record SvgIcon(SVGDocument document) implements Icon {
        @Override
        public int getIconWidth() {
            return (int) document.size().width;
        }

        @Override
        public int getIconHeight() {
            return (int) document.size().height;
        }

        @Override
        public void paintIcon(final Component component, final Graphics graphics, final int left, final int top) {
            final Graphics2D sprite = (Graphics2D) graphics.create();
            try {
                sprite.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                final ViewBox viewport = new ViewBox((float) left, (float) top,
                        (float) getIconWidth(), (float) getIconHeight());
                document.render(component, sprite, viewport);
            } finally {
                sprite.dispose();
            }
        }
    }
}

