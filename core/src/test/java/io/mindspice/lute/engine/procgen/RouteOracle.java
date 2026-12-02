package io.mindspice.lute.engine.procgen;

import static io.mindspice.lute.engine.procgen.GeneratedMap.*;
import static io.mindspice.lute.engine.procgen.ProcgenCatalog.*;
import static io.mindspice.lute.engine.procgen.ProcgenTest.check;

import java.util.BitSet;
import java.util.HashSet;

/** Verify the published edge certificate by direct swept-box overlap, independent of the generator's raster/BFS. */
public final class RouteOracle {
    /** Also run the independent oracle on the exact map sent to the provisioned export test. */
    public static int verifyEdges(GeneratedMap map) {
        var oracle = new RouteOracle(map);
        oracle.verify();
        return oracle.east.cardinality() + oracle.south.cardinality();
    }
    private final GeneratedMap map;
    private final int w, h, cell;
    private final double hx, hy;
    private final BitSet east = new BitSet(), south = new BitSet();
    private final int[] roots;
    RouteOracle(GeneratedMap map) {
        this.map = map;
        w = map.settings().width();
        h = map.settings().height();
        cell = map.catalog().cellSize();
        var c = map.movement().collision();
        var b = c.bounds();
        double a = c.shape().name().equals("CIRCLE") ? 0 : Math.toRadians(c.rotation());
        double cos = Math.abs(Math.cos(a)), sin = Math.abs(Math.sin(a));
        // Player and obstacle each contribute a 0.01 m Box2D polygon skin, converted to map pixels.
        double padding = 2 * .01 / map.movement().unitScale();
        hx = (cos * (b.x2() - b.x1()) + sin * (b.y2() - b.y1())) * .5 + padding;
        hy = (sin * (b.x2() - b.x1()) + cos * (b.y2() - b.y1())) * .5 + padding;
        roots = new int[w * h];
        for (int i = 0; i < roots.length; i++) { roots[i] = i; }
    }
    void verify() {
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = x + y * w;
                if (map.routeEast(x, y)) {
                    east.set(i);
                    link(x, y, 1, 0);
                }
                if (map.routeSouth(x, y)) {
                    south.set(i);
                    link(x, y, 0, 1);
                }
            }
        }
        var targets = new HashSet<Cell>();
        for (var landmark : map.landmarks()) { targets.add(landmark.cell()); }
        check(targets.size() > 1, "degenerate network");
        int target = -1;
        for (var c : targets) {
            int root = root(c.x() + c.y() * w);
            check(target == -1 || root == target, "disconnected final route certificate");
            target = root;
        }
        var movement = map.movement();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                var tile = map.tile(Layer.WALL_CORE, x, y);
                if (tile != null) {
                    check(!tile.fixtures().isEmpty(), "wall core without collision");
                    for (int j = 0; j < tile.fixtures().size(); j++) {
                        var local = tile.fixtures().get(j);
                        double left = x * cell + local.x() * movement.terrainScaleX();
                        double fromBottom = (cell - local.bottom()) * movement.terrainScaleY();
                        double bottom = (y + 1) * cell - fromBottom,
                               top = bottom - local.height() * movement.terrainScaleY();
                        var box = map.terrainFixture(x, y, j);
                        close(box.x(), left);
                        close(box.y(), top);
                        close(box.bottom(), bottom);
                        check(box.getClass() == local.getClass(), "lost terrain fixture kind");
                        obstacle(local instanceof Ellipse, left, top, left + local.width() * movement.terrainScaleX(), bottom);
                    }
                }
                var rim = map.tile(Layer.WALL_EDGE, x, y);
                if (rim != null) {
                    check(tile != null && rim.set().equals(tile.set()) && rim.fixtures().isEmpty(),
                          "wall-edge layering");
                    groundFacing(x, y, rim.edge(), true);
                }
                for (var layer : NON_SOLID) {
                    var t = map.tile(layer, x, y);
                    if (t == null) {
                        check(layer != Layer.FLOOR, "missing floor");
                        continue;
                    }
                    check(t.fixtures().isEmpty(), "unexpected tile fixtures");
                    if (layer == Layer.FLOOR && t.role() == Role.TRANSITION) { groundFacing(x, y, t.edge(), false); }
                    if (layer == Layer.DECOR) {
                        check(
                            t.role() == Role.DECOR && x * cell + t.width() <= w * cell && (y + 1) * cell >= t.height(),
                            "decor image clipped");
                    }
                }
            }
        }
        for (var p : map.objects()) {
            var t = p.tile();
            double top = p.bottom() - t.height();
            check(p.x() >= 0 && top >= 0 && p.x() + t.width() <= w * cell && p.bottom() <= h * cell,
                  "native image clipped");
            check(t.role() == Role.BUILDING || t.role() == Role.SOLID_PROP, "non-solid object placement");
            for (int j = 0; j < t.fixtures().size(); j++) {
                var r = t.fixtures().get(j);
                var actual = p.fixture(j);
                close(actual.x(), p.x() + r.x());
                close(actual.y(), top + r.y());
                close(actual.width(), r.width());
                close(actual.height(), r.height());
                check(actual.getClass() == r.getClass(), "lost object fixture kind");
                obstacle(r instanceof Ellipse, p.x() + r.x(), top + r.y(), p.x() + r.right(), top + r.bottom());
            }
            if (t.role() == Role.BUILDING) {
                check(targets.contains(p.door()), "unreached building door");
                double dx = (p.door().x() + .5) * cell, dy = (p.door().y() + .5) * cell;
                boolean horizontal = t.streetSide().equals("s") || t.streetSide().equals("n");
                close(horizontal ? dx - p.x() : dy - top, t.doorOffsetPx());
                double gap = switch (t.streetSide()) {
                    case "s" -> dy - p.bottom();
                    case "n" -> top - dy;
                    case "e" -> dx - p.x() - t.width();
                    case "w" -> p.x() - dx;
                    default -> throw new AssertionError();
                };
                check(gap >= 0 && gap <= cell + Math.max(hx, hy), "door approach not on authored street face");
                var street = map.tile(Layer.FLOOR, p.door().x(), p.door().y());
                check(street.role() == Role.ROUTE || street.role() == Role.TRANSITION, "door not on street");
            }
        }
    }
    private boolean background(int x, int y, boolean wall) {
        if (x < 0 || y < 0 || x >= w || y >= h) { return false; }
        return wall ? map.tile(Layer.WALL_CORE, x, y) == null : map.tile(Layer.FLOOR, x, y).role() == Role.GROUND;
    }
    private void groundFacing(int x, int y, String edge, boolean wall) {
        boolean inner = edge.startsWith("inner-");
        String direction = inner ? edge.substring(6) : edge;
        int dx = direction.contains("w") ? -1 : direction.contains("e") ? 1 : 0;
        int dy = direction.contains("n") ? -1 : direction.contains("s") ? 1 : 0;
        if (inner) {
            check(background(x + dx, y + dy, wall) && !background(x + dx, y, wall) && !background(x, y + dy, wall),
                  "misplaced notch");
        } else {
            check((dx == 0 || background(x + dx, y, wall)) && (dy == 0 || background(x, y + dy, wall)),
                  "transition faces material, not background");
        }
    }
    private static final Layer[] NON_SOLID = {Layer.FLOOR, Layer.DECOR};
    // Independent cross-section oracle: restrict the oval to the sweep's Y band, then test its widest chord.
    private static boolean clear(boolean ellipse, double l, double t, double r, double b,
                                 double x0, double y0, double x1, double y1) {
        if (x1 < l || x0 > r || y1 < t || y0 > b) { return true; }
        if (!ellipse) { return false; }
        double cx = (l + r) / 2, cy = (t + b) / 2;
        double s = (Math.clamp(cy, y0, y1) - cy) / ((b - t) / 2);
        double halfChord = (r - l) / 2 * Math.sqrt(Math.max(0, 1 - s * s));
        return x1 < cx - halfChord || x0 > cx + halfChord;
    }
    private static void close(double a, double b) { check(Math.abs(a - b) < .00001, "native transform mismatch"); }
    private int root(int i) {
        while (roots[i] != i) { i = roots[i] = roots[roots[i]]; }
        return i;
    }
    private void link(int x, int y, int dx, int dy) {
        int a = x + y * w, b = a + dx + w * dy;
        check(x + dx < w && y + dy < h && (x + .5) * cell - hx > 0 && (y + .5) * cell - hy > 0
                  && (x + dx + .5) * cell + hx < w * cell && (y + dy + .5) * cell + hy < h * cell,
              "boundary clearance");
        roots[root(a)] = root(b);
    }
    private void obstacle(boolean ellipse, double l, double t, double r, double b) {
        check(l >= 0 && t >= 0 && r <= w * cell && b <= h * cell, "fixture out of bounds");
        for (int y = Math.max(0, (int) ((t - hy) / cell) - 2); y < h && y <= (b + hy) / cell + 1; y++) {
            for (int x = Math.max(0, (int) ((l - hx) / cell) - 2); x < w && x <= (r + hx) / cell + 1; x++) {
                int i = x + y * w;
                double cx = (x + .5) * cell, cy = (y + .5) * cell;
                if (east.get(i)) {
                    check(clear(ellipse, l, t, r, b, cx - hx, cy - hy, cx + cell + hx, cy + hy),
                          "swept east edge hits fixture");
                }
                if (south.get(i)) {
                    check(clear(ellipse, l, t, r, b, cx - hx, cy - hy, cx + hx, cy + cell + hy),
                          "swept south edge hits fixture");
                }
            }
        }
    }
}
