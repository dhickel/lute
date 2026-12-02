package io.mindspice.lute.engine.procgen;

import static io.mindspice.lute.engine.procgen.GeneratedMap.*;
import static io.mindspice.lute.engine.procgen.ProcgenCatalog.*;

import java.util.Arrays;
import java.util.BitSet;
import java.util.List;

/** Configuration-space raster on cardinal cell-center edges, NOT occupancy sampled at their endpoints. */
final class SweptRoutes {
    record Certificate(BitSet east, BitSet south) {}
    private final int w, h, cell;
    private final double rx, ry;
    private final BitSet east = new BitSet(), south = new BitSet();
    SweptRoutes(int w, int h, int cell, MovementProfile player) {
        this.w = w;
        this.h = h;
        this.cell = cell;
        rx = player.halfExtent(true);
        ry = player.halfExtent(false);
        add(new Rect(0, 0, w * cell, 0));
        add(new Rect(0, h * cell, w * cell, 0));
        add(new Rect(0, 0, 0, h * cell));
        add(new Rect(w * cell, 0, 0, h * cell));
    }
    void add(Fixture f) {
        edges(f, east, 1, 0, true);
        edges(f, south, 0, 1, true);
    }
    boolean cuts(Fixture f, Certificate keep) {
        return edges(f, keep.east, 1, 0, false) || edges(f, keep.south, 0, 1, false);
    }
    private boolean edges(Fixture f, BitSet bits, int dx, int dy, boolean write) {
        // Candidate starting cells whose entire east/south player sweep touches the fixture's bounds.
        int left = Math.max(0, (int)Math.ceil((f.x() - rx) / cell - .5) - dx);
        int top = Math.max(0, (int)Math.ceil((f.y() - ry) / cell - .5) - dy);
        int right = Math.min(w - 1, (int)Math.floor((f.right() + rx) / cell - .5));
        int bottom = Math.min(h - 1, (int)Math.floor((f.bottom() + ry) / cell - .5));
        if (right < left) { return false; }
        for (int y = top; y <= bottom; y++) {
            int from = y * w + left, end = y * w + right + 1;
            if (f instanceof Ellipse ellipse) {
                // A cardinal sweep of the padded player box is itself a box. Test it against the oval,
                // not the AABB corners. The authored oval also encloses the runtime's inscribed octagon.
                double cy = (y + .5) * cell;
                for (int x = left; x <= right; x++) {
                    int i = y * w + x;
                    if (!write && !bits.get(i)) { continue; }
                    double cx = (x + .5) * cell;
                    if (ellipse.touchesBox(cx - rx, cy - ry, cx + dx * cell + rx, cy + dy * cell + ry)) {
                        if (!write) { return true; }
                        bits.set(i);
                    }
                }
            } else if (write) {
                bits.set(from, end);
            } else {
                int i = bits.nextSetBit(from);
                if (i >= 0 && i < end) { return true; }
            }
        }
        return false;
    }
    Certificate connect(BitSet walk, List<Landmark> targets) {
        int[] parent = new int[w * h], queue = new int[w * h];
        Arrays.fill(parent, -1);
        int start = index(targets.getFirst().cell());
        if (!walk.get(start)) { throw new IllegalArgumentException("Route start is outside the explorable network"); }
        parent[start] = start;
        queue[0] = start;
        for (int head = 0, tail = 1; head < tail; head++) {
            int i = queue[head];
            if (i % w + 1 < w && !east.get(i)) { tail = visit(i, i + 1, walk, parent, queue, tail); }
            if (i % w > 0 && !east.get(i - 1)) { tail = visit(i, i - 1, walk, parent, queue, tail); }
            if (i + w < w * h && !south.get(i)) { tail = visit(i, i + w, walk, parent, queue, tail); }
            if (i >= w && !south.get(i - w)) { tail = visit(i, i - w, walk, parent, queue, tail); }
        }
        var tree = new BitSet();
        tree.set(start);
        var result = new Certificate(new BitSet(), new BitSet());
        for (var target : targets) {
            int i = index(target.cell());
            if (parent[i] == -1) { throw new IllegalArgumentException("No swept player-clear route to " + target); }
            while (!tree.get(i)) {
                tree.set(i);
                int p = parent[i];
                (Math.abs(i - p) == 1 ? result.east : result.south).set(Math.min(i, p));
                i = p;
            }
        }
        return result;
    }
    private int index(Cell c) { return c.x() + c.y() * w; }
    private static int visit(int from, int i, BitSet walk, int[] parent, int[] queue, int tail) {
        if (parent[i] < 0 && walk.get(i)) {
            parent[i] = from;
            queue[tail++] = i;
        }
        return tail;
    }
}
