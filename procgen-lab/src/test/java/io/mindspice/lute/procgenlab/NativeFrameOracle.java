package io.mindspice.lute.procgenlab;

import static io.mindspice.lute.engine.procgen.GeneratedMap.Layer.*;
import static org.junit.jupiter.api.Assertions.*;

import io.mindspice.lute.engine.procgen.*;
import io.mindspice.lute.engine.procgen.GeneratedMap.*;
import io.mindspice.lute.engine.procgen.ProcgenCatalog.*;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import javax.imageio.ImageIO;

/** Independent Java2D composition of original TSX crops, not lab atlas/overview data. */
final class NativeFrameOracle {
    private final HashMap<String, BufferedImage> sources = new HashMap<>();
    private final int left, top, cell;
    private final GeneratedMap map;
    private final BufferedImage expected;
    private final Graphics2D g;

    NativeFrameOracle(GeneratedMap map, int left, int top, int w, int h, boolean overlay) throws IOException {
        this.map = map; this.left = left; this.top = top; cell = map.catalog().cellSize();
        expected = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        g = expected.createGraphics();
        try {
            g.setColor(new Color(.04f, .065f, .085f)); g.fillRect(0, 0, w, h);
            g.translate(-left, -top);
            layer(FLOOR); layer(WALL_CORE); layer(WALL_EDGE);
            for (var p : map.objects().stream().sorted(Comparator.comparingDouble(Placement::bottom)).toList()) {
                tile(p.tile(), (int)p.x(), (int)p.bottom());
            }
            layer(DECOR);
            if (overlay) {
                g.setColor(new Color(1f, .18f, .36f, .53f));
                for (int y = 0; y < map.settings().height(); y++) {
                    for (int x = 0; x < map.settings().width(); x++) {
                        var t = map.tile(WALL_CORE, x, y);
                        if (t != null) { for (int i = 0; i < t.fixtures().size(); i++) { fill(map.terrainFixture(x, y, i)); } }
                    }
                }
                for (var p : map.objects()) { for (int i = 0; i < p.tile().fixtures().size(); i++) { fill(p.fixture(i)); } }
            }
        } finally { g.dispose(); }
    }
    private void fill(Rect r) { g.fill(new Rectangle2D.Double(r.x(), r.y(), r.width(), r.height())); }
    private void layer(Layer layer) throws IOException {
        for (int y = 0; y < map.settings().height(); y++) {
            for (int x = 0; x < map.settings().width(); x++) {
                var t = map.tile(layer, x, y);
                if (t != null) { tile(t, x * cell, (y + 1) * cell); }
            }
        }
    }
    private void tile(Tile t, int x, int bottom) throws IOException {
        int y = bottom - t.height(), r = x + t.width();
        if (r <= left || x >= left + expected.getWidth() || bottom <= top || y >= top + expected.getHeight()) { return; }
        var sheet = sources.get(t.image());
        if (sheet == null) {
            sheet = ImageIO.read(map.catalog().directory().resolve(t.image()).toFile()); sources.put(t.image(), sheet);
        }
        g.drawImage(sheet, x, y, r, bottom, t.sourceX(), t.sourceY(), t.sourceX() + t.width(), t.sourceY() + t.height(), null);
    }
    void compare(Path png) throws IOException {
        var actual = ImageIO.read(png.toFile());
        int margin = actual.getWidth() - expected.getWidth();
        for (int y = 0; y < expected.getHeight(); y++) {
            for (int x = 0; x < expected.getWidth(); x++) {
                int a = actual.getRGB(margin + x, y), e = expected.getRGB(x, y);
                // Permit framebuffer/Java2D alpha rounding only, not wrong pixels, fixtures, silhouettes or layers.
                for (int shift = 0; shift < 24; shift += 8) {
                    if (Math.abs((a >> shift & 255) - (e >> shift & 255)) > 3) {
                        fail(png.getFileName() + ": native pixel " + x + "," + y + " world " + (left + x) + "," + (top + y)
                            + " expected " + Integer.toHexString(e) + " got " + Integer.toHexString(a));
                    }
                }
            }
        }
    }
}
