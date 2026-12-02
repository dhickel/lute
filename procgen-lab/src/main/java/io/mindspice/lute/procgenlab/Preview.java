package io.mindspice.lute.procgenlab;

import static io.mindspice.lute.engine.procgen.GeneratedMap.Layer.*;
import static io.mindspice.lute.procgenlab.CatalogArt.LOD;

import io.mindspice.lute.engine.procgen.GeneratedMap;
import io.mindspice.lute.engine.procgen.GeneratedMap.Layer;
import io.mindspice.lute.engine.procgen.GeneratedMap.Placement;
import io.mindspice.lute.engine.procgen.ProcgenCatalog.Ellipse;
import io.mindspice.lute.engine.procgen.ProcgenCatalog.Fixture;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.util.Comparator;

/** Render indices and reduced-resolution overview derived from (never a replacement for) a validated model. */
final class Preview {
    final GeneratedMap map;
    final CatalogArt art;
    final CatalogArt.Pixels overview;
    final byte[] mask;
    final Placement[] sorted;
    final int cell, w, h, maxWidth, maxHeight;

    Preview(GeneratedMap map, CatalogArt art) {
        this.map = map;
        this.art = art;
        cell = map.catalog().cellSize();
        w = map.settings().width();
        h = map.settings().height();
        maxWidth = artMax(true);
        maxHeight = artMax(false);
        // Tiled's objectgroup default is topdown: increasing bottom Y, preserving source order for ties.
        sorted = map.objects().toArray(Placement[]::new);
        java.util.Arrays.sort(sorted, Comparator.comparingDouble(Placement::bottom));
        var image = new BufferedImage(w * LOD, h * LOD, BufferedImage.TYPE_INT_ARGB_PRE);
        var solids = new BufferedImage(w * LOD, h * LOD, BufferedImage.TYPE_BYTE_GRAY);
        var g = image.createGraphics();
        var m = solids.createGraphics();
        try {
            m.setColor(Color.WHITE);
            m.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (var layer : Layer.values()) { paintLayer(g, m, layer); }
            for (var p : sorted) {
                g.drawImage(art.mini[p.tile().code()], mini(p.x()), mini(p.bottom()) - art.mini[p.tile().code()].getHeight(), null);
                for (int i = 0; i < p.tile().fixtures().size(); i++) { cover(m, p.fixture(i)); }
            }
        } finally { g.dispose(); m.dispose(); }
        overview = CatalogArt.Pixels.from(image);
        mask = ((DataBufferByte)solids.getRaster().getDataBuffer()).getData();
    }

    private int artMax(boolean horizontal) {
        return map.catalog().tiles().stream().mapToInt(t -> horizontal ? t.width() : t.height()).max().orElseThrow();
    }

    // Binary search the visible bottom interval. A tall sprite anchored below the viewport can still intersect it.
    int firstObject(double top) {
        int lo = 0, hi = sorted.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (sorted[mid].bottom() < top) { lo = mid + 1; } else { hi = mid; }
        }
        return lo;
    }

    private void paintLayer(Graphics2D g, Graphics2D m, Layer layer) {
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                var t = map.tile(layer, x, y);
                if (t == null) { continue; }
                var stamp = art.mini[t.code()];
                g.drawImage(stamp, x * LOD, (y + 1) * LOD - stamp.getHeight(), null);
                if (layer == WALL_CORE) {
                    for (int i = 0; i < t.fixtures().size(); i++) { cover(m, map.terrainFixture(x, y, i)); }
                }
            }
        }
    }
    private int mini(double p) { return (int)Math.round(p * LOD / cell); }
    private void cover(Graphics2D m, Fixture r) {
        if (r instanceof Ellipse) {
            double scale = (double)LOD / cell;
            m.fill(new Ellipse2D.Double(r.x() * scale, r.y() * scale, r.width() * scale, r.height() * scale));
            return;
        }
        int x = mini(r.x()), y = mini(r.y());
        m.fillRect(x, y, Math.max(1, mini(r.right()) - x), Math.max(1, mini(r.bottom()) - y));
    }
}
