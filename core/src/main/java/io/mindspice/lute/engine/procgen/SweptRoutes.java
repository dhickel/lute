package io.mindspice.lute.engine.procgen;

import static io.mindspice.lute.engine.procgen.GeneratedMap.*;
import static io.mindspice.lute.engine.procgen.ProcgenCatalog.Rect;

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
    void add(Rect r) { edges(r, east, south, true); }
    boolean cuts(Rect r, Certificate keep) { return edges(r, keep.east, keep.south, false); }
    private boolean edges(Rect r, BitSet horizontal, BitSet vertical, boolean write) {
        // A horizontal segment intersects the expanded fixture iff its left endpoint is in
        // [left-rx-cell,right+rx] x [top-ry,bottom+ry]. Analogous for its vertical counterpart.
        double left = (r.x() - rx) / cell - .5, top = (r.y() - ry) / cell - .5;
        int x = (int) Math.ceil(left), y = (int) Math.ceil(top);
        int lastX = (int) Math.floor((r.right() + rx) / cell - .5),
            lastY = (int) Math.floor((r.bottom() + ry) / cell - .5);
        boolean hit = ranges(horizontal, x - 1, y, lastX, lastY, write);
        return ranges(vertical, x, y - 1, lastX, lastY, write) || hit;
    }
    private boolean ranges(BitSet bits, int x, int y, int right, int bottom, boolean write) {
        x = Math.max(0, x);
        right = Math.min(w - 1, right);
        if (right < x) { return false; }
        for (int j = Math.max(0, y); j <= Math.min(h - 1, bottom); j++) {
            int from = j * w + x, to = j * w + right + 1;
            if (write) {
                bits.set(from, to);
            } else {
                int i = bits.nextSetBit(from);
                if (i >= 0 && i < to) { return true; }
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
